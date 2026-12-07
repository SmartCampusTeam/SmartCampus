CREATE TABLE IF NOT EXISTS public.smartcampus_sso_ticket (
    ticket_hash CHAR(64) PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMPTZ NOT NULL,
    consumed_at TIMESTAMPTZ,
    CONSTRAINT smartcampus_sso_ticket_hash_format
        CHECK (ticket_hash ~ '^[0-9a-f]{64}$')
);

CREATE INDEX IF NOT EXISTS smartcampus_sso_ticket_expires_at_idx
    ON public.smartcampus_sso_ticket (expires_at);
