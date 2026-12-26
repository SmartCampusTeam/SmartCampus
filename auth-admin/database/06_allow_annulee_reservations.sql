ALTER TABLE public.reservation
    DROP CONSTRAINT IF EXISTS reservation_statut_check,
    ADD CONSTRAINT reservation_statut_check
        CHECK (statut IN ('EN_ATTENTE', 'VALIDEE', 'REFUSEE', 'ANNULEE'));