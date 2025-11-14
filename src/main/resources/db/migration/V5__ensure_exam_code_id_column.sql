-- Ensure exam_code table and exam_code_id column exist
-- This migration fixes the case where V3 migration was marked as applied but tables/columns were not created

DO $$
BEGIN
    -- Step 1: Create exam_code table if it doesn't exist
    IF NOT EXISTS (
        SELECT 1 
        FROM information_schema.tables 
        WHERE table_name = 'exam_code'
    ) THEN
        CREATE TABLE exam_code (
            id VARCHAR(36) PRIMARY KEY,
            code VARCHAR(100) NOT NULL UNIQUE,
            semester VARCHAR(50) NOT NULL,
            major VARCHAR(100) NOT NULL,
            created_by VARCHAR(255),
            updated_by VARCHAR(255),
            created_date TIMESTAMP NOT NULL,
            updated_date TIMESTAMP NOT NULL
        );
        
        -- Migrate data from exam.exam_code to exam_code table if exam table exists
        IF EXISTS (
            SELECT 1 
            FROM information_schema.tables 
            WHERE table_name = 'exam'
        ) THEN
            INSERT INTO exam_code (id, code, semester, major, created_by, updated_by, created_date, updated_date)
            SELECT 
                CAST(gen_random_uuid() AS VARCHAR(36)) AS id,
                exam_code AS code,
                '0' AS semester,
                'PRN232' AS major,
                MIN(created_by) AS created_by,
                MIN(updated_by) AS updated_by,
                MIN(created_date) AS created_date,
                MAX(updated_date) AS updated_date
            FROM exam
            WHERE exam_code IS NOT NULL AND exam_code != ''
            GROUP BY exam_code
            ON CONFLICT (code) DO NOTHING;
        END IF;
        
        -- Create indexes for exam_code table
        CREATE INDEX IF NOT EXISTS idx_exam_code_semester_major ON exam_code(semester, major);
        CREATE INDEX IF NOT EXISTS idx_exam_code_semester ON exam_code(semester);
        CREATE INDEX IF NOT EXISTS idx_exam_code_major ON exam_code(major);
    END IF;
    
    -- Step 2: Add exam_code_id column to exam table if it doesn't exist
    IF EXISTS (
        SELECT 1 
        FROM information_schema.tables 
        WHERE table_name = 'exam'
    ) AND NOT EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'exam' 
        AND column_name = 'exam_code_id'
    ) THEN
        ALTER TABLE exam ADD COLUMN exam_code_id VARCHAR(36);
        
        -- Update exam_code_id based on exam_code matching with exam_code.code
        IF EXISTS (
            SELECT 1 
            FROM information_schema.tables 
            WHERE table_name = 'exam_code'
        ) THEN
            UPDATE exam e
            SET exam_code_id = ec.id
            FROM exam_code ec
            WHERE e.exam_code = ec.code
              AND e.exam_code IS NOT NULL
              AND e.exam_code != '';
        END IF;
        
        -- Create foreign key constraint if it doesn't exist
        IF NOT EXISTS (
            SELECT 1 
            FROM information_schema.table_constraints 
            WHERE constraint_name = 'fk_exam_exam_code'
        ) AND EXISTS (
            SELECT 1 
            FROM information_schema.tables 
            WHERE table_name = 'exam_code'
        ) THEN
            ALTER TABLE exam
            ADD CONSTRAINT fk_exam_exam_code 
            FOREIGN KEY (exam_code_id) 
            REFERENCES exam_code(id)
            ON DELETE RESTRICT;
        END IF;
        
        -- Create index if it doesn't exist
        IF NOT EXISTS (
            SELECT 1 
            FROM pg_indexes 
            WHERE indexname = 'idx_exam_exam_code_id'
        ) THEN
            CREATE INDEX idx_exam_exam_code_id ON exam(exam_code_id);
        END IF;
    END IF;
END $$;

