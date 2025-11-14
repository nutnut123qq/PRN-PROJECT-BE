-- Add missing columns to profile table
-- Hibernate converts camelCase to snake_case automatically

-- Add date_of_birth column (from dateOfBirth)
ALTER TABLE profile 
ADD COLUMN IF NOT EXISTS date_of_birth DATE;

-- Add github column
ALTER TABLE profile 
ADD COLUMN IF NOT EXISTS github VARCHAR(255);

-- Add web column  
ALTER TABLE profile 
ADD COLUMN IF NOT EXISTS web VARCHAR(255);

-- Add major column
ALTER TABLE profile 
ADD COLUMN IF NOT EXISTS major VARCHAR(255);

-- Add username column
ALTER TABLE profile 
ADD COLUMN IF NOT EXISTS username VARCHAR(255);

-- Add social_links column (from socialLinks)
ALTER TABLE profile 
ADD COLUMN IF NOT EXISTS social_links TEXT;

-- Add comments for documentation
COMMENT ON COLUMN profile.date_of_birth IS 'User date of birth';
COMMENT ON COLUMN profile.github IS 'GitHub profile URL';
COMMENT ON COLUMN profile.web IS 'Personal website URL';
COMMENT ON COLUMN profile.major IS 'User major/field of study';
COMMENT ON COLUMN profile.username IS 'Username';
COMMENT ON COLUMN profile.social_links IS 'JSON string containing social links';

