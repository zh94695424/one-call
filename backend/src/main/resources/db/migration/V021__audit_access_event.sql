SET LOCAL ROLE audit_owner;

CREATE TABLE audit.audit_access_event (
    id uuid NOT NULL,
    trace_id uuid NOT NULL,
    occurred_at timestamptz NOT NULL,
    action_code text NOT NULL,
    actor_type text NOT NULL,
    actor_id uuid,
    object_type text NOT NULL,
    reason_code text,
    request_fingerprint text NOT NULL,
    CONSTRAINT pk_audit_access_event PRIMARY KEY (id),
    CONSTRAINT uq_audit_access_event_trace UNIQUE (trace_id),
    CONSTRAINT ck_audit_access_event_action CHECK (action_code IN ('AUDIT_READ','AUDIT_READ_DENIED')),
    CONSTRAINT ck_audit_access_event_actor_type CHECK (actor_type IN ('EMPLOYEE','SERVICE')),
    CONSTRAINT ck_audit_access_event_object_type CHECK (object_type = 'AUDIT'),
    CONSTRAINT ck_audit_access_event_reason CHECK (reason_code IS NULL OR reason_code IN ('UNAUTHENTICATED','FORBIDDEN','VALIDATION_FAILED','CURSOR_INVALID','CURSOR_FILTER_MISMATCH')),
    CONSTRAINT ck_audit_access_event_fingerprint CHECK (request_fingerprint ~ '^[0-9a-f]{64}$'),
    CONSTRAINT ck_audit_access_event_lifecycle CHECK ((
        (action_code = 'AUDIT_READ' AND actor_type = 'EMPLOYEE' AND actor_id IS NOT NULL AND reason_code IS NULL)
        OR (action_code = 'AUDIT_READ_DENIED' AND reason_code = 'UNAUTHENTICATED' AND actor_type = 'SERVICE' AND actor_id IS NULL)
        OR (action_code = 'AUDIT_READ_DENIED' AND reason_code IN ('FORBIDDEN','VALIDATION_FAILED','CURSOR_INVALID','CURSOR_FILTER_MISMATCH') AND actor_type = 'EMPLOYEE' AND actor_id IS NOT NULL)
    ) IS TRUE)
);

CREATE TRIGGER trg_audit_access_event_immutable
BEFORE UPDATE OR DELETE ON audit.audit_access_event
FOR EACH ROW EXECUTE FUNCTION audit.reject_row_mutation();

CREATE TRIGGER trg_audit_access_event_no_truncate
BEFORE TRUNCATE ON audit.audit_access_event
FOR EACH STATEMENT EXECUTE FUNCTION audit.reject_row_mutation();

CREATE FUNCTION audit.append_access_event(
    p_trace_id uuid,
    p_occurred_at timestamptz,
    p_action_code text,
    p_actor_type text,
    p_actor_id uuid,
    p_reason_code text,
    p_request_fingerprint text
) RETURNS uuid
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = audit, pg_temp
AS $fn$
#variable_conflict use_column
DECLARE
    v_id uuid;
    v_fingerprint text;
BEGIN
    IF p_trace_id IS NULL
        OR p_occurred_at IS NULL
        OR p_action_code IS NULL OR p_action_code NOT IN ('AUDIT_READ','AUDIT_READ_DENIED')
        OR p_actor_type IS NULL OR p_actor_type NOT IN ('EMPLOYEE','SERVICE')
        OR p_request_fingerprint IS NULL OR p_request_fingerprint !~ '^[0-9a-f]{64}$'
        OR (p_reason_code IS NOT NULL AND p_reason_code NOT IN ('UNAUTHENTICATED','FORBIDDEN','VALIDATION_FAILED','CURSOR_INVALID','CURSOR_FILTER_MISMATCH'))
        OR (p_action_code = 'AUDIT_READ' AND (p_actor_type <> 'EMPLOYEE' OR p_actor_id IS NULL OR p_reason_code IS NOT NULL))
        OR (p_action_code = 'AUDIT_READ_DENIED' AND p_reason_code IS NULL)
        OR (p_action_code = 'AUDIT_READ_DENIED' AND p_reason_code = 'UNAUTHENTICATED' AND (p_actor_type <> 'SERVICE' OR p_actor_id IS NOT NULL))
        OR (p_action_code = 'AUDIT_READ_DENIED' AND p_reason_code IN ('FORBIDDEN','VALIDATION_FAILED','CURSOR_INVALID','CURSOR_FILTER_MISMATCH') AND (p_actor_type <> 'EMPLOYEE' OR p_actor_id IS NULL))
        OR (p_actor_type = 'SERVICE' AND p_actor_id IS NOT NULL) THEN
        RAISE EXCEPTION 'AUDIT_ACCESS_ARGUMENT_INVALID' USING ERRCODE = 'P0001';
    END IF;

    INSERT INTO audit.audit_access_event AS e
        (id, trace_id, occurred_at, action_code, actor_type, actor_id, object_type, reason_code, request_fingerprint)
    VALUES
        (pg_catalog.gen_random_uuid(), p_trace_id, p_occurred_at, p_action_code, p_actor_type, p_actor_id, 'AUDIT', p_reason_code, p_request_fingerprint)
    ON CONFLICT (trace_id) DO NOTHING
    RETURNING e.id INTO v_id;

    IF FOUND THEN
        RETURN v_id;
    END IF;

    SELECT e.id, e.request_fingerprint
    INTO v_id, v_fingerprint
    FROM audit.audit_access_event AS e
    WHERE e.trace_id = p_trace_id
    FOR UPDATE;

    IF NOT FOUND THEN
        RAISE EXCEPTION 'AUDIT_ACCESS_EVENT_CONFLICT' USING ERRCODE = 'P0001';
    END IF;

    IF v_fingerprint = p_request_fingerprint THEN
        RETURN v_id;
    END IF;

    RAISE EXCEPTION 'AUDIT_ACCESS_EVENT_CONFLICT' USING ERRCODE = 'P0001';
END;
$fn$;

REVOKE ALL ON TABLE audit.audit_access_event FROM PUBLIC;
REVOKE ALL ON FUNCTION audit.append_access_event(uuid, timestamptz, text, text, uuid, text, text) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION audit.append_access_event(uuid, timestamptz, text, text, uuid, text, text) TO operations_iam_role;

RESET ROLE;
