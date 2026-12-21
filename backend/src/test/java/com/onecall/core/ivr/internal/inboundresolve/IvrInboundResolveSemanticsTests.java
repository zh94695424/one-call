package com.onecall.core.ivr.internal.inboundresolve;

import static org.assertj.core.api.Assertions.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveService.*;
import com.onecall.core.ivr.internal.inboundresolve.IvrInboundResolveSemantics.*;
import com.onecall.core.ivr.internal.customeroutboundtask.OutboundCallTaskSemantics;
import java.util.*;
import org.junit.jupiter.api.Test;

class IvrInboundResolveSemanticsTests {
    private final Command command = new Command("call-1", "INBOUND_RESOLVE", "v1", null);
    private final UUID session = UUID.fromString("00000000-0000-0000-0000-000000000001");
    @Test void fingerprintsExactlyInitialResolveSemanticFields() {
        var values = new TreeMap<String,Object>();
        values.put("purpose", "INBOUND_RESOLVE"); values.put("protocolVersion", "v1"); values.put("callId", "call-1");
        values.put("sessionId", session.toString()); values.put("callerNumberHmac", null); values.put("accessNumberHmac", "b".repeat(64));
        values.put("subjectId", null); values.put("callerBindingId", null); values.put("entryMode", "INBOUND"); values.put("nodeId", "node");
        assertThat(IvrInboundResolveSemantics.fingerprint(command,session,null,"b".repeat(64),null,null,"INBOUND","node"))
                .isEqualTo(OutboundCallTaskSemantics.sha256(OutboundCallTaskSemantics.canonical(values)));
        assertThat(IvrInboundResolveSemantics.fingerprint(new Command("call-1","INBOUND_RESOLVE","v1","new-prompt"),session,null,"b".repeat(64),null,null,"INBOUND","node"))
                .isEqualTo(IvrInboundResolveSemantics.fingerprint(command,session,null,"b".repeat(64),null,null,"INBOUND","node"));
    }
    @Test void distinguishesSameMaskAccessAndCurrentBindingIdentity() {
        String first = "12345678", second = "12355678";
        assertThat(IvrInboundResolveSemantics.mask(first)).isEqualTo(IvrInboundResolveSemantics.mask(second));
        String base = IvrInboundResolveSemantics.fingerprint(command,session,"a".repeat(64),"b".repeat(64),session,session,"INBOUND","node");
        assertThat(IvrInboundResolveSemantics.fingerprint(command,session,"a".repeat(64),"c".repeat(64),session,session,"INBOUND","node")).isNotEqualTo(base);
        assertThat(IvrInboundResolveSemantics.fingerprint(command,session,"a".repeat(64),"b".repeat(64),session,UUID.randomUUID(),"INBOUND","node")).isNotEqualTo(base);
    }
    @Test void validatesProtocolTextWithoutCoercionOrDefaults() {
        for (String invalid : Arrays.asList(null,""," ","\u0000","\ud800","\udc00","x".repeat(33)))
            assertThatThrownBy(() -> IvrInboundResolveSemantics.text(invalid,32)).isInstanceOf(IvrInboundResolveException.class);
        IvrInboundResolveSemantics.text("😀".repeat(32),32);
        IvrInboundResolveSemantics.text(" v1 ",32);
    }
    @Test void ordersCallerCallSuspensionConsentAccessAndEntitlement() {
        assertThat(select(false,true,true,"SUSPENDED",false,false,"TASK_ACCESS_REVOKED",true,"CLAIMED","NO_AVAILABLE_ENTITLEMENT").reason()).isEqualTo("CALLER_UNTRUSTED");
        assertThat(select(true,true,true,"SUSPENDED",false,false,"TASK_ACCESS_REVOKED",true,"CLAIMED","NO_AVAILABLE_ENTITLEMENT").reason()).isEqualTo("CALL_IN_PROGRESS");
        assertThat(select(true,false,true,"SUSPENDED",false,false,null,false,null,null).reason()).isEqualTo("CALL_STATE_UNRESOLVED");
        assertThat(select(true,false,false,"SUSPENDED",false,false,null,false,null,null).action()).isEqualTo(Action.REJECT_SUSPENDED);
        assertThat(select(true,false,false,null,false,false,null,false,null,null).reason()).isEqualTo("ACTIVATION_REQUIRED");
        assertThat(select(true,false,false,"ACTIVE",false,false,null,false,null,null).reason()).isEqualTo("CONSENT_REQUIRED");
        assertThat(select(true,false,false,"ACTIVE",true,false,null,false,null,null).reason()).isEqualTo("CALLER_BINDING_REVOKED");
        assertThat(select(true,false,false,"ACTIVE",true,true,"ACCOUNT_DISABLED",false,null,null).reason()).isEqualTo("ACCOUNT_DISABLED");
    }
    @Test void requiresPositiveNoLiveTaskProofForEnterCallee() {
        assertThat(select(true,false,false,"ACTIVE",true,true,null,false,null,null).action()).isEqualTo(Action.ENTER_CALLEE);
        assertThat(select(true,false,false,"ACTIVE",true,true,null,true,null,null).reason()).isEqualTo("TASK_CONFLICT");
        assertThat(select(true,false,false,"ACTIVE",true,true,null,false,"CLAIMED",null).reason()).isEqualTo("TASK_UNAVAILABLE");
        assertThat(select(true,false,false,"ACTIVE",true,true,null,false,"PENDING",null).action()).isEqualTo(Action.DIAL_TASK_CALLEE);
        assertThat(select(true,false,false,"ACTIVE",true,true,null,false,null,"NO_AVAILABLE_ENTITLEMENT").action()).isEqualTo(Action.GUIDE_PURCHASE);
    }
    @Test void keepsAllNoDialReservationFieldsNull() {
        var at = java.time.Instant.parse("2026-12-18T00:00:00Z");
        for (Action action : Action.values()) {
            if (action == Action.DIAL_TASK_CALLEE) continue;
            var decision = new Decision(UUID.randomUUID(),"call",action,CallerState.ACTIVE,TaskMatch.NONE,"NO_VALID_TASK",0,at,null,null,null,at,null);
            var projection = IvrInboundDecisionCodec.projection(decision,true);
            assertThat(projection).containsEntry("reservationId",null).containsEntry("authorizedRecordingSeconds",null).containsEntry("authorizationExpiresAt",null);
        }
    }
    private Selection select(boolean trusted,boolean other,boolean unresolved,String activation,boolean consent,boolean binding,String access,boolean conflict,String task,String balance) {
        return IvrInboundResolveSemantics.select(new Predicates(trusted,other,unresolved,activation,false,consent,binding,access,conflict,task,false,balance,balance==null));
    }
}
