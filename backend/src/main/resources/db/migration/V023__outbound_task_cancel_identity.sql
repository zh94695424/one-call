SET LOCAL ROLE ivr_owner;

ALTER TABLE ivr.outbound_call_task
    ADD COLUMN cancel_idempotency_key text,
    ADD COLUMN cancel_request_fingerprint text,
    ADD CONSTRAINT ck_outbound_task_cancel_pair
        CHECK ((cancel_idempotency_key IS NULL) = (cancel_request_fingerprint IS NULL)),
    ADD CONSTRAINT ck_outbound_task_cancel_key
        CHECK (cancel_idempotency_key IS NULL OR
            (length(cancel_idempotency_key) BETWEEN 1 AND 512 AND
             cancel_idempotency_key ~ '[^[:space:]]')),
    ADD CONSTRAINT ck_outbound_task_cancel_fingerprint
        CHECK (cancel_request_fingerprint IS NULL OR
            cancel_request_fingerprint ~ '^[0-9a-f]{64}$');

CREATE UNIQUE INDEX uq_outbound_task_cancel_idempotency
    ON ivr.outbound_call_task (created_by_account_id, cancel_idempotency_key)
    WHERE cancel_idempotency_key IS NOT NULL;

CREATE OR REPLACE FUNCTION ivr.guard_outbound_call_task() RETURNS trigger
LANGUAGE plpgsql
SECURITY INVOKER
SET search_path = ivr, pg_temp
AS $fn$
BEGIN
    IF TG_OP = 'INSERT' THEN
        IF NEW.cancel_idempotency_key IS NOT NULL
            OR NEW.cancel_request_fingerprint IS NOT NULL THEN
            RAISE EXCEPTION 'OUTBOUND_CALL_TASK_CANCEL_IDENTITY' USING ERRCODE = 'P0001';
        END IF;
        RETURN NEW;
    END IF;
    IF NEW.id IS DISTINCT FROM OLD.id
        OR NEW.task_id IS DISTINCT FROM OLD.task_id
        OR NEW.caller_binding_id IS DISTINCT FROM OLD.caller_binding_id
        OR NEW.subject_id IS DISTINCT FROM OLD.subject_id
        OR NEW.owner_account_id IS DISTINCT FROM OLD.owner_account_id
        OR NEW.owner_organization_id IS DISTINCT FROM OLD.owner_organization_id
        OR NEW.created_by_account_id IS DISTINCT FROM OLD.created_by_account_id
        OR NEW.caller_number_hmac IS DISTINCT FROM OLD.caller_number_hmac
        OR NEW.callee_ciphertext IS DISTINCT FROM OLD.callee_ciphertext
        OR NEW.callee_masked IS DISTINCT FROM OLD.callee_masked
        OR NEW.business_type IS DISTINCT FROM OLD.business_type
        OR NEW.ttl_seconds IS DISTINCT FROM OLD.ttl_seconds
        OR NEW.expires_at IS DISTINCT FROM OLD.expires_at
        OR NEW.idempotency_key IS DISTINCT FROM OLD.idempotency_key
        OR NEW.request_fingerprint IS DISTINCT FROM OLD.request_fingerprint
        OR NEW.created_at IS DISTINCT FROM OLD.created_at THEN
        RAISE EXCEPTION 'OUTBOUND_CALL_TASK_IMMUTABLE' USING ERRCODE = 'P0001';
    END IF;
    IF (NEW.cancel_idempotency_key, NEW.cancel_request_fingerprint)
        IS DISTINCT FROM
        (OLD.cancel_idempotency_key, OLD.cancel_request_fingerprint) THEN
        IF OLD.status <> 'PENDING' OR NEW.status <> 'CANCELLED'
            OR OLD.cancel_idempotency_key IS NOT NULL
            OR OLD.cancel_request_fingerprint IS NOT NULL
            OR NEW.cancel_idempotency_key IS NULL
            OR NEW.cancel_request_fingerprint IS NULL THEN
            RAISE EXCEPTION 'OUTBOUND_CALL_TASK_CANCEL_IDENTITY' USING ERRCODE = 'P0001';
        END IF;
    END IF;
    IF OLD.status NOT IN ('PENDING','CLAIMED') AND NEW.status IN ('PENDING','CLAIMED') THEN
        RAISE EXCEPTION 'OUTBOUND_CALL_TASK_TERMINAL' USING ERRCODE = 'P0001';
    END IF;
    IF OLD.status NOT IN ('PENDING','CLAIMED')
        AND (NEW.status, NEW.reason_code, NEW.claimed_call_id, NEW.claimed_at,
             NEW.terminal_at, NEW.updated_at, NEW.revision)
            IS DISTINCT FROM
            (OLD.status, OLD.reason_code, OLD.claimed_call_id, OLD.claimed_at,
             OLD.terminal_at, OLD.updated_at, OLD.revision) THEN
        RAISE EXCEPTION 'OUTBOUND_CALL_TASK_TERMINAL' USING ERRCODE = 'P0001';
    END IF;
    IF NEW.claimed_call_id IS DISTINCT FROM OLD.claimed_call_id THEN
        IF OLD.claimed_call_id IS NOT NULL OR NEW.claimed_call_id IS NULL THEN
            RAISE EXCEPTION 'OUTBOUND_CALL_TASK_CLAIM_IMMUTABLE' USING ERRCODE = 'P0001';
        END IF;
        IF NOT EXISTS (SELECT 1 FROM ivr.call_record c WHERE c.call_id = NEW.claimed_call_id) THEN
            RAISE EXCEPTION 'OUTBOUND_CALL_TASK_CLAIM_INVALID' USING ERRCODE = 'P0001';
        END IF;
    END IF;
    RETURN NEW;
END;
$fn$;

DROP TRIGGER trg_outbound_call_task_guard ON ivr.outbound_call_task;
CREATE TRIGGER trg_outbound_call_task_guard
BEFORE INSERT OR UPDATE ON ivr.outbound_call_task
FOR EACH ROW EXECUTE FUNCTION ivr.guard_outbound_call_task();

GRANT UPDATE (cancel_idempotency_key, cancel_request_fingerprint)
    ON TABLE ivr.outbound_call_task TO ivr_role;

RESET ROLE;
