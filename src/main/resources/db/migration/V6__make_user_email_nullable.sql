-- Drop user.email column
-- Email has been moved to Profile entity, so user.email is no longer needed
-- This migration fixes the NOT NULL constraint violation when creating new users

DO $$
BEGIN
    -- Check if email column exists
    IF EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_schema = 'public'
        AND table_name = 'user' 
        AND column_name = 'email'
    ) THEN
        -- Drop the email column
        ALTER TABLE "user" DROP COLUMN email;
        
        RAISE NOTICE 'Successfully dropped user.email column';
    ELSE
        RAISE NOTICE 'user.email column does not exist';
    END IF;
END $$;

