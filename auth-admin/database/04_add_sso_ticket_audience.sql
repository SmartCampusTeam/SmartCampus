ALTER TABLE public.smartcampus_sso_ticket
ADD COLUMN IF NOT EXISTS audience VARCHAR(20) NOT NULL DEFAULT 'student'
CHECK (audience IN ('student', 'professor'));