package com.onecall.core.ivr.internal.inboundresolve;

import com.onecall.core.entitlement_metering.ivrreservation.IvrCallUsageReservation;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskPhoneCipher;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundTaskProviderResult;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveRepository.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveSemantics.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.*;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.function.BiPredicate;
import java.util.function.Function;
import org.springframework.transaction.TransactionStatus;

public final class IvrCallActionSelector {
    public enum Mode { INITIAL_RESOLVE, POST_ACTIVATION }
    public record Context(Mode mode, IvrInboundResolveRepository repository, IvrCallUsageReservation usage,
            OutboundTaskPhoneCipher phones, Witness witness, UUID subjectId, UUID bindingId, boolean owned,
            String caller, String activation, boolean consent, boolean binding, boolean competing, boolean unresolved,
            List<Candidate> tasks, IvrCallUsageReservation.ApprovedInput authorization,
            Function<Selection, Call> callFactory, BiPredicate<Candidate, Call> claimAndLink) {
        @Override public String toString() { return "Context[redacted]"; }
    }
    public record Selected(Selection selection, Task task, IvrCallUsageReservation.Reservation reservation,
            IvrCallUsageReservation.Preview preview, Candidate candidate, Call call) {
        @Override public String toString() { return "Selected[redacted]"; }
    }
    public Selected select(Context context, TransactionStatus status, Object attemptSavepoint) {
        if (context == null || context.mode() == null || status == null
                || context.mode() == Mode.POST_ACTIVATION && attemptSavepoint == null) throw IvrInboundResolveException.unavailable();
        var repository = context.repository();
        var usage = context.usage();
        var witness = new IvrCallUsageReservation.Witness(context.witness().login(), context.witness().pid(), context.witness().transactionId());
        boolean expired = false;
        var live = new ArrayList<Candidate>();
        for (Candidate task : context.tasks()) {
            if ("PENDING".equals(task.status()) && repository.expire(task)) expired = true;
            else live.add(task);
        }
        Candidate candidate = live.size() == 1 ? live.getFirst() : null;
        String denial = candidate == null ? null : repository.access(candidate, context.subjectId(), context.bindingId());
        IvrCallUsageReservation.Preview preview = usage.preview(context.subjectId(), context.authorization(), witness);
        Selection selection = IvrInboundResolveSemantics.select(new Predicates(true, context.competing(), context.unresolved(),
                context.activation(), context.owned(), context.consent(), context.binding(), denial, live.size() > 1,
                candidate == null ? null : candidate.status(), expired,
                preview.denial() == IvrCallUsageReservation.Denial.NONE ? null : preview.denial().name(), preview.availableUnits() > 0));
        Call call = context.callFactory().apply(selection);
        IvrCallUsageReservation.Reservation reservation = null;
        Object savepoint = attemptSavepoint;
        boolean rolledBack = false;
        if (selection.action() == Action.DIAL_TASK_CALLEE) {
            if (savepoint == null) savepoint = status.createSavepoint();
            if (context.claimAndLink().test(candidate, call))
                reservation = usage.reserve(call.callId(), context.subjectId(), context.authorization(), preview, witness);
            if (reservation == null || reservation.denial() != IvrCallUsageReservation.Denial.NONE) {
                status.rollbackToSavepoint(savepoint); rolledBack = true;
                if (context.mode() == Mode.POST_ACTIVATION) preview = usage.preview(context.subjectId(), context.authorization(), witness);
                var remaining = repository.tasks(context.caller(), false);
                Call currentCall = repository.call(call.callId(), false).orElseThrow(IvrInboundResolveException::unavailable);
                Candidate original = null;
                for (Candidate observed : remaining) if (observed.id().equals(candidate.id())) original = observed;
                boolean contradiction = remaining.size() > 1 || currentCall.taskId() != null
                        || original != null && original.claimedCallId() != null;
                if (contradiction) selection = new Selection(Action.REJECT, "TASK_CONFLICT", selection.callerState(), TaskMatch.CONFLICT);
                else if (reservation != null) selection = new Selection(
                        reservation.denial() == IvrCallUsageReservation.Denial.NO_AVAILABLE_ENTITLEMENT ? Action.GUIDE_PURCHASE : Action.REJECT,
                        reservation.denial() == IvrCallUsageReservation.Denial.NO_AVAILABLE_ENTITLEMENT ? "NO_AVAILABLE_ENTITLEMENT" : "DATA_INTEGRITY",
                        selection.callerState(), TaskMatch.REJECTED);
                else if (original != null && remaining.size() == 1 && "PENDING".equals(original.status())
                        && !original.expiresAt().isAfter(repository.time()) && repository.expire(original)
                        && preview.denial() == IvrCallUsageReservation.Denial.NONE && preview.availableUnits() > 0)
                    selection = new Selection(Action.ENTER_CALLEE, "TASK_EXPIRED", selection.callerState(), TaskMatch.EXPIRED);
                else selection = new Selection(Action.REJECT, "TASK_UNAVAILABLE", selection.callerState(), TaskMatch.REJECTED);
                reservation = null;
            }
        }
        if (context.mode() == Mode.POST_ACTIVATION && selection.action() != Action.DIAL_TASK_CALLEE && !rolledBack) {
            status.rollbackToSavepoint(savepoint);
        }
        if (savepoint != null) status.releaseSavepoint(savepoint);
        Task safeTask = candidate != null && denial == null && context.binding() && context.consent()
                && "ACTIVE".equals(context.activation()) && !context.competing() && !context.unresolved()
                ? new Task(candidate.taskId(), candidate.businessType(), candidate.calleeMasked(),
                    reservation == null ? null : openPhone(context.phones(), candidate.calleeCiphertext())) : null;
        return new Selected(selection, safeTask, reservation, preview, candidate, call);
    }
    private static String openPhone(OutboundTaskPhoneCipher phones, String ciphertext) {
        byte[] plain = null;
        try {
            var result = phones.open(new OutboundTaskPhoneCipher.SealedPhone(ciphertext), OutboundTaskPhoneCipher.Purpose.PHONE_NUMBER, OutboundTaskPhoneCipher.DataClass.D06);
            if (!(result instanceof OutboundTaskProviderResult.Available<byte[]> available) || available.value() == null) throw IvrInboundResolveException.unavailable();
            plain = available.value();
            String number = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(plain)).toString();
            if (!number.equals(IvrInboundResolveSemantics.normalize(number))) throw IvrInboundResolveException.unavailable();
            return number;
        } catch (Exception failure) { throw IvrInboundResolveException.unavailable(); }
        finally { if (plain != null) Arrays.fill(plain, (byte) 0); }
    }
}
