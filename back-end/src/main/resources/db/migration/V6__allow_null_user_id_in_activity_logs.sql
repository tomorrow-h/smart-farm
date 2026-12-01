
-- Allow system-generated activity logs without an authenticated user.
-- Keep the foreign key: non-null user_id values must reference users(id).

ALTER TABLE activity_logs
    ALTER COLUMN user_id DROP NOT NULL;