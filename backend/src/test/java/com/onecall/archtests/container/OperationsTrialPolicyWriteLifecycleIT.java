package com.onecall.archtests.container;

import static org.assertj.core.api.Assertions.*;
import static com.onecall.archtests.container.OperationsTrialPolicyWriteFixture.*;
import static com.onecall.archtests.container.CustomerBusinessNumbersFixture.execute;
import static com.onecall.core.operations_iam.trialpolicycommand.OperationsTrialPolicyCommand.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;

class OperationsTrialPolicyWriteLifecycleIT {
    static final OperationsTrialPolicyWriteFixture fixture=new OperationsTrialPolicyWriteFixture();
    @BeforeAll static void start() throws Exception {fixture.start();}
    @AfterAll static void stop(){fixture.close();}
    @BeforeEach void reset() throws Exception {fixture.reset();}
    void failure(Runnable action,Code code){assertThatThrownBy(action::run).isInstanceOfSatisfying(Failure.class,failure -> assertThat(failure.code()).isEqualTo(code));}
    @Test void createReplaysOnlyExactSevenFieldContent() throws Exception {var first=fixture.create(1,PROMPT,CONTENT);fixture.success(first,201);fixture.counts(1,0);var replay=fixture.create(1,PROMPT,CONTENT);fixture.success(replay,200);assertThat(replay.body()).isEqualTo(first.body());for(String prompt:List.of("other","é","e\u0301"))fixture.problem(fixture.create(1,prompt,CONTENT),409,"TRIAL_POLICY_DRAFT_CONFLICT");fixture.problem(fixture.create(1,PROMPT,"b".repeat(64)),409,"TRIAL_POLICY_DRAFT_CONFLICT");fixture.counts(1,0);assertThat(fixture.value("SELECT published_by_employee_id IS NULL AND published_at IS NULL AND NOT enabled FROM entitlement_metering.trial_policy_version")).isEqualTo("t");}
    @Test void replaceMetadataUsesCasNoopAndImmediateSuccessorReplay() throws Exception {UUID policy=fixture.draft(1);fixture.success(fixture.replace(policy,1,PROMPT,CONTENT),200);fixture.counts(1,0);var changed=fixture.replace(policy,1,"new-prompt","b".repeat(64));assertThat(fixture.success(changed,200).path("revision").asInt()).isEqualTo(2);assertThat(fixture.replace(policy,1,"new-prompt","b".repeat(64)).body()).isEqualTo(changed.body());fixture.counts(2,0);fixture.success(fixture.replace(policy,2,"third",CONTENT),200);fixture.problem(fixture.replace(policy,1,"third",CONTENT),409,"TRIAL_POLICY_DRAFT_STALE_VIEW");fixture.problem(fixture.replace(UUID.randomUUID(),1,PROMPT,CONTENT),404,"NOT_FOUND");fixture.counts(3,0);}
    @Test void publicationRetiresPriorFirstAndUsesActualPublisherAndExactFacts() throws Exception {UUID first=fixture.draft(1);fixture.success(fixture.publish(first,1,null),200);UUID second=fixture.draft(2);var published=fixture.request("POST","/"+second+"/publications","{\"expectedRevision\":1,\"expectedEnabledPolicyVersionId\":\""+first+"\"}","other-admin");fixture.success(published,200);fixture.counts(5,3);assertThat(fixture.value("SELECT published_by_employee_id FROM entitlement_metering.trial_policy_version WHERE id=?",second)).isEqualTo(fixture.otherAdmin.toString());assertThat(fixture.value("SELECT count(*) FROM entitlement_metering.trial_policy_version WHERE enabled AND published_at IS NOT NULL")).isEqualTo("1");assertThat(fixture.value("SELECT revision FROM entitlement_metering.trial_policy_version WHERE id=?",first)).isEqualTo("3");fixture.problem(fixture.publish(first,3,second),409,"TRIAL_POLICY_PUBLICATION_CONFLICT");fixture.success(fixture.publish(second,2,second),200);fixture.problem(fixture.publish(second,1,first),409,"TRIAL_POLICY_STALE_VIEW");fixture.counts(5,3);assertThat(fixture.value("SELECT count(*) FROM audit.audit_fact WHERE request_id IN (?,?)","trial_policy_version:"+first+":disabled","trial_policy_version:"+second+":published")).isEqualTo("2");
        var facts=fixture.json.readTree(fixture.value("SELECT jsonb_agg(to_jsonb(fact) ORDER BY request_id)::text FROM audit.audit_fact fact"));
        var identities=new HashSet<String>();
        for(var fact:facts) {
            String identity=fact.path("request_id").asString();assertThat(identities.add(identity)).isTrue();assertThat(fact.path("actor_type").asString()).isEqualTo("EMPLOYEE");assertThat(fact.path("object_type").asString()).isEqualTo("TRIAL_POLICY");assertThat(fact.path("reason_code").asString()).isEqualTo("ACTION_DERIVED");
            var after=fact.path("after_snapshot");assertThat(after.size()).isEqualTo(11);assertThat(after.has("promptVersion")).isFalse();assertThat(after.has("contentSha256")).isFalse();
            if(identity.endsWith(":draft:create:1")) assertThat(fact.path("before_snapshot").isNull()).isTrue();
            if(identity.equals("trial_policy_version:"+second+":published")||identity.equals("trial_policy_version:"+first+":disabled")) assertThat(fact.path("actor_id").asString()).isEqualTo(fixture.otherAdmin.toString());
        }
        assertThat(identities).containsExactlyInAnyOrder("trial_policy_version:"+first+":draft:create:1","trial_policy_version:"+first+":published","trial_policy_version:"+first+":disabled","trial_policy_version:"+second+":draft:create:1","trial_policy_version:"+second+":published");
        var events=fixture.json.readTree(fixture.value("SELECT jsonb_agg(to_jsonb(event) ORDER BY dedupe_key)::text FROM platform.outbox_event event"));
        for(var event:events) {
            assertThat(event.path("event_domain").asString()).isEqualTo("OPERATIONS");assertThat(event.path("aggregate_type").asString()).isEqualTo("TRIAL_POLICY_VERSION");assertThat(event.path("payload_ciphertext").isNull()).isTrue();
            var payload=event.path("payload_redacted");assertThat(payload.size()).isEqualTo(8);assertThat(payload.path("trialPolicyVersionId").asString()).isEqualTo(event.path("aggregate_id").asString());assertThat(payload.has("promptVersion")).isFalse();assertThat(payload.has("publishedByEmployeeId")).isFalse();
            var canonical=new TreeMap<String,Object>();payload.properties().forEach(entry -> canonical.put(entry.getKey(),entry.getValue()));
            String hash=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(fixture.json.writeValueAsString(canonical).getBytes(java.nio.charset.StandardCharsets.UTF_8)));assertThat(event.path("payload_sha256").asString()).isEqualTo(hash);
        }
    }
    @Test void disableChecksPublicationAndRevisionBeforeDisabledReplay() throws Exception {UUID policy=fixture.draft(1);fixture.problem(fixture.disable(policy,1),409,"TRIAL_POLICY_PUBLICATION_CONFLICT");fixture.success(fixture.publish(policy,1,null),200);fixture.success(fixture.disable(policy,2),200);fixture.success(fixture.disable(policy,3),200);fixture.problem(fixture.disable(policy,2),409,"TRIAL_POLICY_STALE_VIEW");fixture.counts(3,2);fixture.problem(fixture.replace(policy,3,PROMPT,CONTENT),409,"TRIAL_POLICY_DRAFT_CONFLICT");}
    @Test void authorityAndStructuralPrecedenceHaveZeroOwnerEffects() throws Exception {var before=fixture.facts();fixture.problem(fixture.request("POST","","{}",null),401,"UNAUTHENTICATED");fixture.problem(fixture.request("POST","","{}","ops"),422,"VALIDATION_FAILED");fixture.problem(fixture.request("POST","",fixture.createBody(1,PROMPT,CONTENT),"ops"),403,"FORBIDDEN");fixture.sql("UPDATE operations_iam.employee_account SET status='DISABLED',revision=revision+1 WHERE id=?",fixture.activation.employee);fixture.problem(fixture.create(1,PROMPT,CONTENT),403,"FORBIDDEN");assertThat(fixture.facts()).isEqualTo(before);}
    @Test void revokedAdminDuringRealCampaignWaitCannotMutate() throws Exception {fixture.problem(fixture.waiting(()->fixture.create(1,PROMPT,CONTENT),true),403,"FORBIDDEN");fixture.counts(0,0);assertThat(fixture.trace.stream().filter(row -> row.contains("FROM operations_iam.employee_account"))).hasSize(2);assertThat(fixture.policies()).isEqualTo("[]");}
    @Test void unchangedAdminWaiterSucceedsAndRealLockTimeoutIsConflict() throws Exception {fixture.success(fixture.waiting(()->fixture.create(1,PROMPT,CONTENT),false),201);try(var lock=fixture.admin()){lock.setAutoCommit(false);execute(lock,"SELECT pg_advisory_xact_lock(hashtextextended(?,0))",LOCK);var future=CompletableFuture.supplyAsync(()->{try{return fixture.create(2,PROMPT,CONTENT);}catch(Exception failure){throw new CompletionException(failure);}});fixture.problem(future.get(30,TimeUnit.SECONDS),409,"TRIAL_POLICY_DRAFT_CONFLICT");lock.rollback();}fixture.counts(1,0);
        for(String operation:List.of("create","replay","replace","publish","publishPrior","publishReplay","disable")) {
            fixture.reset();UUID prior=fixture.draft(1);
            if(operation.equals("publishPrior"))fixture.success(fixture.publish(prior,1,null),200);
            UUID target=fixture.draft(2),unrelated=fixture.draft(3);
            if(operation.equals("disable")||operation.equals("publishReplay"))fixture.success(fixture.publish(target,1,null),200);
            fixture.trace.clear();
            try(var held=fixture.admin()) {
                held.setAutoCommit(false);execute(held,"SELECT id FROM entitlement_metering.trial_policy_version WHERE id=? FOR UPDATE",unrelated);
                switch(operation) {
                    case "create" -> fixture.success(fixture.create(4,PROMPT,CONTENT),201);
                    case "replay" -> fixture.success(fixture.create(2,PROMPT,CONTENT),200);
                    case "replace" -> fixture.success(fixture.replace(target,1,"changed",CONTENT),200);
                    case "disable" -> fixture.success(fixture.disable(target,2),200);
                    case "publishReplay" -> fixture.success(fixture.publish(target,2,target),200);
                    default -> fixture.success(fixture.publish(target,1,operation.equals("publishPrior")?prior:null),200);
                }
                held.rollback();
            }
            var locks=fixture.trace.stream().filter(row -> row.contains("FOR UPDATE")).toList();
            assertThat(locks).hasSize(operation.equals("create")?0:1);
            for(String query:locks)assertThat(query).contains(" AND id IN (", " ORDER BY id FOR UPDATE");
            if(!locks.isEmpty())assertThat(locks.getFirst().substring(0,locks.getFirst().indexOf("|"))).contains(operation.equals("publishPrior")?"id IN (?,?)":"id IN (?)");
            int advisory=-1;
            for(int index=0;index<fixture.trace.size();index++) {
                if(fixture.trace.get(index).contains("pg_advisory_xact_lock"))advisory=index;
                if(fixture.trace.get(index).contains("FOR UPDATE")){assertThat(advisory).isNotNegative();assertThat(index).isGreaterThan(advisory);}
            }
        }
        for(String operation:List.of("replay","replace","publishTarget","publishPrior","disable")) {
            fixture.reset();UUID prior=fixture.draft(1);
            if(operation.equals("publishPrior"))fixture.success(fixture.publish(prior,1,null),200);
            UUID target=fixture.draft(2);
            if(operation.equals("disable"))fixture.success(fixture.publish(target,1,null),200);
            String before=fixture.policies();var facts=fixture.facts();
            try(var held=fixture.admin()) {
                held.setAutoCommit(false);execute(held,"SELECT id FROM entitlement_metering.trial_policy_version WHERE id=? FOR UPDATE",operation.equals("publishPrior")?prior:target);
                var response=switch(operation) {
                    case "replay" -> fixture.create(2,PROMPT,CONTENT);
                    case "replace" -> fixture.replace(target,1,"changed",CONTENT);
                    case "disable" -> fixture.disable(target,2);
                    default -> fixture.publish(target,1,operation.equals("publishPrior")?prior:null);
                };
                fixture.problem(response,409,Set.of("replay","replace").contains(operation)?"TRIAL_POLICY_DRAFT_CONFLICT":"TRIAL_POLICY_PUBLICATION_CONFLICT");held.rollback();
            }
            assertThat(fixture.policies()).isEqualTo(before);assertThat(fixture.facts()).isEqualTo(facts);
        }
    }
    @Test void failureAfterEachDmlAuditAndOutboxRollsBackWholeTransition() throws Exception {
        for(String operation:List.of("create","replace","publish","publishPrior","disable")) {
            var stages=operation.equals("create")?List.of("INSERT INTO entitlement_metering.trial_policy_version","audit.append_fact"):operation.equals("replace")?List.of("UPDATE entitlement_metering.trial_policy_version","audit.append_fact"):List.of("UPDATE entitlement_metering.trial_policy_version","audit.append_fact","platform.outbox_append");
            for(String stage:stages) for(int occurrence=1;occurrence<=(operation.equals("publishPrior")?2:1);occurrence++) {
                fixture.reset();UUID prior=null,policy=null;
                if(operation.equals("publishPrior")){prior=fixture.draft(1);fixture.success(fixture.publish(prior,1,null),200);policy=fixture.draft(2);}
                else if(!operation.equals("create"))policy=fixture.draft(1);
                if(operation.equals("disable"))fixture.success(fixture.publish(policy,1,null),200);
                String before=fixture.policies();var facts=fixture.facts();fixture.fault=stage;fixture.faultRemaining=occurrence;
                var response=switch(operation){case "create" -> fixture.create(1,PROMPT,CONTENT);case "replace" -> fixture.replace(policy,1,"other",CONTENT);case "disable" -> fixture.disable(policy,2);default -> fixture.publish(policy,1,prior);};
                fixture.problem(response,500,"INTERNAL");assertThat(fixture.policies()).isEqualTo(before);assertThat(fixture.facts()).isEqualTo(facts);
            }
        }
    }
    @Test void storedMetadataHashAndRelationalTamperFailClosedWithoutRepair() throws Exception {UUID policy=fixture.draft(1);String original=fixture.value("SELECT snapshot::text FROM entitlement_metering.trial_policy_version WHERE id=?",policy);for(String bad:List.of(original.replace(PROMPT,"other"),original.replace("FIRST-TRIAL","OTHER"),original.replace("{","{\"extra\":null,"),"{}")){fixture.sql("UPDATE entitlement_metering.trial_policy_version SET snapshot=?::jsonb,revision=revision+1 WHERE id=?",bad,policy);var before=fixture.facts();fixture.problem(fixture.create(1,PROMPT,CONTENT),503,"SERVICE_UNAVAILABLE");fixture.problem(fixture.publish(policy,Integer.parseInt(fixture.value("SELECT revision FROM entitlement_metering.trial_policy_version WHERE id=?",policy)),null),503,"SERVICE_UNAVAILABLE");assertThat(fixture.facts()).isEqualTo(before);fixture.sql("UPDATE entitlement_metering.trial_policy_version SET snapshot=?::jsonb,revision=revision+1 WHERE id=?",original,policy);}}
    @Test void revisionOverflowCannotPartiallyRetireOrPublish() throws Exception {UUID policy=fixture.draft(1);fixture.sql("ALTER TABLE entitlement_metering.trial_policy_version DISABLE TRIGGER trg_trial_policy_version_guard");try{fixture.sql("UPDATE entitlement_metering.trial_policy_version SET revision=2147483647 WHERE id=?",policy);}finally{fixture.sql("ALTER TABLE entitlement_metering.trial_policy_version ENABLE TRIGGER trg_trial_policy_version_guard");}var before=fixture.facts();fixture.problem(fixture.publish(policy,Integer.MAX_VALUE,null),503,"SERVICE_UNAVAILABLE");fixture.problem(fixture.replace(policy,Integer.MAX_VALUE,"other",CONTENT),503,"SERVICE_UNAVAILABLE");assertThat(fixture.facts()).isEqualTo(before);}
    @Test void actualCommitThenLostAcknowledgementNeverResendsAnyMutation() throws Exception {var caller=fixture.caller();var create=new CreateCommand(1,60,1,PROMPT,CONTENT,caller);var created=fixture.commitAcknowledgementLoss().create(create);assertThat(created.created()).isFalse();fixture.counts(1,0);UUID policy=created.draft().policyVersionId();var replace=new ReplaceCommand(policy,1,60,1,"other",CONTENT,caller);assertThat(fixture.commitAcknowledgementLoss().replace(replace).revision()).isEqualTo(2);fixture.counts(2,0);failure(()->{try{fixture.commitAcknowledgementLoss().publish(new PublishCommand(policy,null,2,caller));}catch(RuntimeException failure){throw failure;}catch(Exception failure){throw new IllegalStateException(failure);}},Code.TRIAL_POLICY_STALE_VIEW);fixture.counts(3,1);failure(()->{try{fixture.commitAcknowledgementLoss().disable(new DisableCommand(policy,3,caller));}catch(RuntimeException failure){throw failure;}catch(Exception failure){throw new IllegalStateException(failure);}},Code.TRIAL_POLICY_STALE_VIEW);fixture.counts(4,2);
        assertThat(fixture.trace.stream().filter(row -> row.startsWith("INSERT INTO entitlement_metering.trial_policy_version")||row.startsWith("UPDATE entitlement_metering.trial_policy_version"))).hasSize(4);
        assertThat(fixture.trace.stream().filter(row -> row.contains("audit.append_fact"))).hasSize(4);
        assertThat(fixture.trace.stream().filter(row -> row.contains("platform.outbox_append"))).hasSize(2);
        assertThat(fixture.trace.stream().filter(row -> row.contains("pg_advisory_xact_lock"))).hasSize(8);
        for(String operation:List.of("create","replace","publish","publishPrior","disable")) {
            fixture.reset();UUID prior=null,target=null;
            if(operation.equals("publishPrior")){prior=fixture.draft(1);fixture.success(fixture.publish(prior,1,null),200);target=fixture.draft(2);} else if(!operation.equals("create"))target=fixture.draft(1);
            if(operation.equals("disable"))fixture.success(fixture.publish(target,1,null),200);
            String state=fixture.policies();var facts=fixture.facts();var rollback=fixture.commitAcknowledgementLoss(false,()->{});UUID policyId=target,current=prior;
            failure(()->{switch(operation){case "create" ->rollback.create(new CreateCommand(1,60,1,PROMPT,CONTENT,caller));case "replace" ->rollback.replace(new ReplaceCommand(policyId,1,60,1,"other",CONTENT,caller));case "disable" ->rollback.disable(new DisableCommand(policyId,2,caller));default ->rollback.publish(new PublishCommand(policyId,current,1,caller));}},Code.SERVICE_UNAVAILABLE);
            assertThat(fixture.policies()).isEqualTo(state);assertThat(fixture.facts()).isEqualTo(facts);
        }
        fixture.reset();UUID noOp=fixture.draft(1);assertThat(fixture.commitAcknowledgementLoss().replace(new ReplaceCommand(noOp,1,60,1,PROMPT,CONTENT,caller)).revision()).isEqualTo(1);fixture.counts(1,0);
        fixture.success(fixture.publish(noOp,1,null),200);assertThat(fixture.commitAcknowledgementLoss().publish(new PublishCommand(noOp,noOp,2,caller)).revision()).isEqualTo(2);fixture.counts(2,1);
        fixture.success(fixture.disable(noOp,2),200);assertThat(fixture.commitAcknowledgementLoss().disable(new DisableCommand(noOp,3,caller)).revision()).isEqualTo(3);fixture.counts(3,2);
        fixture.reset();var revoked=fixture.commitAcknowledgementLoss(true,()->{try{fixture.sql("UPDATE operations_iam.employee_account SET role='OPS',revision=revision+1 WHERE id=?",fixture.activation.employee);}catch(Exception failure){throw new IllegalStateException(failure);}});failure(()->revoked.create(create),Code.FORBIDDEN);fixture.counts(1,0);
        fixture.reset();var corrupt=fixture.commitAcknowledgementLoss(true,()->{try{fixture.sql("UPDATE entitlement_metering.trial_policy_version SET snapshot='{}',revision=revision+1");}catch(Exception failure){throw new IllegalStateException(failure);}});failure(()->corrupt.create(create),Code.SERVICE_UNAVAILABLE);fixture.counts(1,0);
        fixture.reset();try(var held=fixture.admin()){held.setAutoCommit(false);var timeout=fixture.commitAcknowledgementLoss(true,()->{try{execute(held,"SELECT pg_advisory_xact_lock(hashtextextended(?,0))",LOCK);}catch(Exception failure){throw new IllegalStateException(failure);}});failure(()->timeout.create(create),Code.SERVICE_UNAVAILABLE);held.rollback();}fixture.counts(1,0);
    }
    @Test void realHttpCreateReplacePublishActivatesOnlyExactCurrentConsentTuple() throws Exception {
        UUID policy=fixture.draft(7);fixture.success(fixture.replace(policy,1,"new-prompt","b".repeat(64)),200);fixture.success(fixture.publish(policy,2,null),200);String stored=fixture.value("SELECT snapshot::text FROM entitlement_metering.trial_policy_version WHERE id=?",policy);var snapshot=fixture.json.readTree(stored);assertThat(snapshot.size()).isEqualTo(7);String hash=fixture.value("SELECT snapshot_sha256 FROM entitlement_metering.trial_policy_version WHERE id=?",policy);assertThat(hash).isNotEqualTo("b".repeat(64));
        var current=fixture.activation.transaction.execute(status->{fixture.activation.repository.enter(fixture.activation.dsl);return fixture.activation.trials.readCurrentPolicy().policy();});assertThat(current.id()).isEqualTo(policy);assertThat(current.policyVersion()).isEqualTo("7");assertThat(current.promptVersion()).isEqualTo("new-prompt");assertThat(current.contentSha256()).isEqualTo("b".repeat(64));assertThat(current.snapshotSha256()).isEqualTo(hash);
        var body=new HashMap<String,Object>(Map.of("activationEventId","pa49-activation","decision","ACCEPT","policyCode","FIRST-TRIAL","policyVersion","7","promptVersion","new-prompt","contentSha256","b".repeat(64)));
        for(String field:List.of("policyCode","policyVersion","promptVersion","contentSha256")){var changed=new HashMap<>(body);changed.put(field,field.equals("contentSha256")?CONTENT:field.equals("policyVersion")?"8":"other");UUID subject=fixture.activation.subject(fixture.activation.account,null);var before=fixture.facts();fixture.problem(fixture.activation.post("personal",subject,fixture.json.writeValueAsString(changed)),409,"CONSENT_REQUIRED");assertThat(fixture.facts()).isEqualTo(before);}
        UUID subject=fixture.activation.subject(fixture.activation.account,null);String exact=fixture.json.writeValueAsString(body);var response=fixture.activation.post("personal",subject,exact);fixture.success(response,200);var before=fixture.facts();assertThat(before).isEqualTo(List.of(1L,1L,1L,1L,1L,1L,3L,3L));fixture.success(fixture.activation.post("personal",subject,exact),200);assertThat(fixture.facts()).isEqualTo(before);body.put("promptVersion",PROMPT);fixture.problem(fixture.activation.post("personal",subject,fixture.json.writeValueAsString(body)),409,"CONSENT_REQUIRED");assertThat(fixture.facts()).isEqualTo(before);assertThat(fixture.value("SELECT trial_policy_version_id FROM entitlement_metering.trial_grant WHERE subject_id=?",subject)).isEqualTo(policy.toString());assertThat(fixture.value("SELECT granted_units FROM entitlement_metering.entitlement_grant WHERE subject_id=?",subject)).isEqualTo("60");
    }
    @Test void concurrentNaturalKeyCreatesHaveOneInsertionAndOneReplay() throws Exception {
        race(() -> fixture.create(1,PROMPT,CONTENT), () -> fixture.create(1,PROMPT,CONTENT), 200,201); fixture.counts(1,0);
        fixture.reset(); race(() -> fixture.create(1,PROMPT,CONTENT), () -> fixture.create(1,"other",CONTENT), 201,409); fixture.counts(1,0);
        fixture.reset(); UUID identical=fixture.draft(1); race(() -> fixture.replace(identical,1,"other",CONTENT), () -> fixture.replace(identical,1,"other",CONTENT),200,200); fixture.counts(2,0);
        fixture.reset(); UUID different=fixture.draft(1); race(() -> fixture.replace(different,1,"left",CONTENT), () -> fixture.replace(different,1,"right",CONTENT),200,409); fixture.counts(2,0);
        fixture.reset(); UUID first=fixture.draft(1),second=fixture.draft(2); race(() -> fixture.publish(first,1,null), () -> fixture.publish(second,1,null),200,409); fixture.counts(3,1); assertThat(fixture.value("SELECT count(*) FROM entitlement_metering.trial_policy_version WHERE enabled")).isEqualTo("1");
        fixture.reset(); UUID disabled=fixture.draft(1);fixture.success(fixture.publish(disabled,1,null),200);race(() -> fixture.disable(disabled,2), () -> fixture.disable(disabled,2),200,409);fixture.counts(3,2);
        fixture.reset(); UUID candidate=fixture.draft(1);race(() -> fixture.replace(candidate,1,"other",CONTENT), () -> fixture.publish(candidate,1,null),200,409);assertThat(fixture.value("SELECT revision FROM entitlement_metering.trial_policy_version WHERE id=?",candidate)).isEqualTo("2");
        fixture.reset(); UUID prior=fixture.draft(1);fixture.success(fixture.publish(prior,1,null),200);UUID next=fixture.draft(2);race(() -> fixture.publish(next,1,prior), () -> fixture.disable(prior,2),200,409);assertThat(fixture.value("SELECT count(*) FROM entitlement_metering.trial_policy_version WHERE enabled")).isIn("0","1");
    }
    void race(Callable<java.net.http.HttpResponse<String>> first, Callable<java.net.http.HttpResponse<String>> second, Integer... statuses) throws Exception {
        var ready=new CountDownLatch(2);var release=new CountDownLatch(1);
        java.util.function.Function<Callable<java.net.http.HttpResponse<String>>,CompletableFuture<Integer>> start=action -> CompletableFuture.supplyAsync(() -> {try {ready.countDown();assertThat(release.await(5,TimeUnit.SECONDS)).isTrue();return action.call().statusCode();} catch(Exception failure){throw new CompletionException(failure);}});
        var left=start.apply(first);var right=start.apply(second);assertThat(ready.await(5,TimeUnit.SECONDS)).isTrue();release.countDown();assertThat(List.of(left.get(30,TimeUnit.SECONDS),right.get(30,TimeUnit.SECONDS))).containsExactlyInAnyOrder(statuses);
    }
    @Test void roleTraceShowsSameWitnessAndPoolRestoresLogin() throws Exception {UUID policy=fixture.draft(1);fixture.trace.clear();fixture.success(fixture.publish(policy,1,null),200);assertThat(fixture.trace).anyMatch(row -> row.contains("audit.append_fact")&&row.contains("|entitlement_metering_role|"));assertThat(fixture.trace).anyMatch(row -> row.contains("UPDATE entitlement_metering.trial_policy_version")&&row.contains("|entitlement_metering_role|"));assertThat(fixture.trace).anyMatch(row -> row.contains("SET LOCAL ROLE NONE")&&row.contains("|pa36_operations|pa36_operations|"));assertThat(fixture.trace).anyMatch(row -> row.contains("platform.outbox_append")&&row.contains("|entitlement_metering_role|"));assertThat(fixture.trace).noneMatch(row -> (row.contains("audit.append_fact")||row.contains("platform.outbox_append"))&&row.contains("|operations_iam_role|"));try(var connection=fixture.runtime();var statement=connection.createStatement();var rows=statement.executeQuery("SELECT session_user=current_user,current_setting('transaction_read_only')")){assertThat(rows.next()).isTrue();assertThat(rows.getBoolean(1)).isTrue();}assertThat(fixture.trace.stream().map(row -> row.substring(row.indexOf('|')).split("\\|"))).allSatisfy(fields -> { assertThat(fields[1]).isEqualTo("pa36_operations"); assertThat(fields[5]).isEqualTo("off"); }); assertThat(fixture.trace.stream().map(row -> { var fields=row.substring(row.indexOf('|')).split("\\|"); return fields[3]+"|"+fields[4]; }).distinct()).hasSize(1);}
}
