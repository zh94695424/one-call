SET LOCAL ROLE ivr_owner;

ALTER TABLE ivr.call_record
    ALTER COLUMN caller_ciphertext DROP NOT NULL,
    ALTER COLUMN caller_number_hmac DROP NOT NULL,
    ALTER COLUMN caller_masked DROP NOT NULL,
    ADD CONSTRAINT ck_call_record_caller_shape
        CHECK (num_nonnulls(caller_ciphertext, caller_number_hmac, caller_masked) IN (0, 3)),
    ADD CONSTRAINT ck_call_record_caller_presence
        CHECK (status = 'REJECTED'
            OR num_nonnulls(caller_ciphertext, caller_number_hmac, caller_masked) = 3);

RESET ROLE;
