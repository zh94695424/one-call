SET LOCAL ROLE entitlement_metering_owner;

ALTER TABLE entitlement_metering.trial_policy_version
    ALTER COLUMN published_by_employee_id DROP NOT NULL;

ALTER TABLE entitlement_metering.trial_policy_version
    ADD CONSTRAINT ck_trial_policy_published_publisher
        CHECK (published_at IS NULL OR published_by_employee_id IS NOT NULL),
    ADD CONSTRAINT ck_trial_policy_draft_shape
        CHECK (NOT enabled OR published_at IS NOT NULL) NOT VALID;

CREATE OR REPLACE FUNCTION entitlement_metering.guard_trial_policy_version() RETURNS trigger
LANGUAGE plpgsql
SECURITY INVOKER
SET search_path = entitlement_metering, pg_temp
AS $fn$
BEGIN
    IF TG_OP = 'DELETE' THEN
        RAISE EXCEPTION 'TRIAL_POLICY_IMMUTABLE' USING ERRCODE = 'P0001';
    END IF;
    IF NEW.id IS DISTINCT FROM OLD.id
        OR NEW.campaign_key IS DISTINCT FROM OLD.campaign_key
        OR NEW.version_no IS DISTINCT FROM OLD.version_no THEN
        RAISE EXCEPTION 'TRIAL_POLICY_IMMUTABLE' USING ERRCODE = 'P0001';
    END IF;
    IF OLD.published_at IS NULL AND NEW.published_at IS NULL THEN
        IF OLD.enabled IS DISTINCT FROM FALSE OR NEW.enabled IS DISTINCT FROM FALSE
            OR OLD.published_by_employee_id IS NOT NULL
            OR NEW.published_by_employee_id IS NOT NULL
            OR NEW.revision::bigint IS DISTINCT FROM OLD.revision::bigint + 1 THEN
            RAISE EXCEPTION 'TRIAL_POLICY_IMMUTABLE' USING ERRCODE = 'P0001';
        END IF;
        RETURN NEW;
    END IF;
    IF NEW.granted_seconds IS DISTINCT FROM OLD.granted_seconds
        OR NEW.valid_days IS DISTINCT FROM OLD.valid_days
        OR NEW.snapshot IS DISTINCT FROM OLD.snapshot
        OR NEW.snapshot_sha256 IS DISTINCT FROM OLD.snapshot_sha256 THEN
        RAISE EXCEPTION 'TRIAL_POLICY_IMMUTABLE' USING ERRCODE = 'P0001';
    END IF;
    IF OLD.published_at IS NULL AND NEW.published_at IS NOT NULL THEN
        IF OLD.enabled IS DISTINCT FROM FALSE OR OLD.published_by_employee_id IS NOT NULL
            OR NEW.published_by_employee_id IS NULL
            OR NEW.enabled IS DISTINCT FROM TRUE
            OR NEW.revision::bigint IS DISTINCT FROM OLD.revision::bigint + 1 THEN
            RAISE EXCEPTION 'TRIAL_POLICY_PUBLICATION_INVALID' USING ERRCODE = 'P0001';
        END IF;
        RETURN NEW;
    END IF;
    IF OLD.published_at IS NOT NULL THEN
        IF NEW.published_by_employee_id IS DISTINCT FROM OLD.published_by_employee_id
            OR NEW.published_at IS DISTINCT FROM OLD.published_at
            OR NEW.enabled IS DISTINCT FROM FALSE
            OR (OLD.enabled IS TRUE AND NEW.revision::bigint IS DISTINCT FROM OLD.revision::bigint + 1)
            OR (OLD.enabled IS FALSE AND NEW.revision IS DISTINCT FROM OLD.revision) THEN
            RAISE EXCEPTION 'TRIAL_POLICY_IMMUTABLE' USING ERRCODE = 'P0001';
        END IF;
        RETURN NEW;
    END IF;
    RAISE EXCEPTION 'TRIAL_POLICY_PUBLICATION_INVALID' USING ERRCODE = 'P0001';
END;
$fn$;

DROP TRIGGER trg_trial_policy_version_guard ON entitlement_metering.trial_policy_version;
CREATE TRIGGER trg_trial_policy_version_guard
BEFORE UPDATE OR DELETE ON entitlement_metering.trial_policy_version
FOR EACH ROW EXECUTE FUNCTION entitlement_metering.guard_trial_policy_version();

REVOKE ALL ON FUNCTION entitlement_metering.guard_trial_policy_version() FROM PUBLIC;
GRANT UPDATE (granted_seconds, valid_days, snapshot, snapshot_sha256)
    ON entitlement_metering.trial_policy_version TO entitlement_metering_role;

RESET ROLE;
