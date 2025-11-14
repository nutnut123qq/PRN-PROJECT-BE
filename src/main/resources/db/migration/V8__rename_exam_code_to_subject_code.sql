-- Migration V8: Rename exam_code to subject_code for consistency
-- This migration renames the table and columns from exam_code to subject_code
-- to match the new SubjectCode entity naming

DO $$
BEGIN
    -- ============================================
    -- STEP 1: Rename exam_code table to subject_code
    -- ============================================
    IF EXISTS (
        SELECT 1 
        FROM information_schema.tables 
        WHERE table_name = 'exam_code'
    ) AND NOT EXISTS (
        SELECT 1 
        FROM information_schema.tables 
        WHERE table_name = 'subject_code'
    ) THEN
        ALTER TABLE exam_code RENAME TO subject_code;
        
        -- Rename indexes
        IF EXISTS (
            SELECT 1 
            FROM pg_indexes 
            WHERE indexname = 'idx_exam_code_semester_major'
        ) THEN
            ALTER INDEX idx_exam_code_semester_major RENAME TO idx_subject_code_semester_major;
        END IF;
        
        IF EXISTS (
            SELECT 1 
            FROM pg_indexes 
            WHERE indexname = 'idx_exam_code_semester'
        ) THEN
            ALTER INDEX idx_exam_code_semester RENAME TO idx_subject_code_semester;
        END IF;
        
        IF EXISTS (
            SELECT 1 
            FROM pg_indexes 
            WHERE indexname = 'idx_exam_code_major'
        ) THEN
            ALTER INDEX idx_exam_code_major RENAME TO idx_subject_code_major;
        END IF;
        
        -- Rename constraints (after table rename, so check subject_code table)
        IF EXISTS (
            SELECT 1 
            FROM information_schema.table_constraints 
            WHERE constraint_name = 'exam_code_code_key'
            AND table_name = 'subject_code'
        ) THEN
            ALTER TABLE subject_code RENAME CONSTRAINT exam_code_code_key TO subject_code_code_key;
        END IF;
        
        IF EXISTS (
            SELECT 1 
            FROM information_schema.table_constraints 
            WHERE constraint_name = 'uk_exam_code_code'
            AND table_name = 'subject_code'
        ) THEN
            ALTER TABLE subject_code RENAME CONSTRAINT uk_exam_code_code TO uk_subject_code_code;
        END IF;
    END IF;

    -- ============================================
    -- STEP 2: Rename exam_code_id to subject_code_id in exam table
    -- ============================================
    IF EXISTS (
        SELECT 1 
        FROM information_schema.tables 
        WHERE table_name = 'exam'
    ) AND EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'exam' 
        AND column_name = 'exam_code_id'
    ) AND NOT EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'exam' 
        AND column_name = 'subject_code_id'
    ) THEN
        -- Drop foreign key constraint first
        IF EXISTS (
            SELECT 1 
            FROM information_schema.table_constraints 
            WHERE constraint_name = 'fk_exam_exam_code'
            AND table_name = 'exam'
        ) THEN
            ALTER TABLE exam DROP CONSTRAINT fk_exam_exam_code;
        END IF;
        
        -- Drop index
        IF EXISTS (
            SELECT 1 
            FROM pg_indexes 
            WHERE indexname = 'idx_exam_exam_code_id'
        ) THEN
            DROP INDEX idx_exam_exam_code_id;
        END IF;
        
        -- Rename column
        ALTER TABLE exam RENAME COLUMN exam_code_id TO subject_code_id;
        
        -- Recreate foreign key constraint
        IF EXISTS (
            SELECT 1 
            FROM information_schema.tables 
            WHERE table_name = 'subject_code'
        ) THEN
            ALTER TABLE exam
            ADD CONSTRAINT fk_exam_subject_code 
            FOREIGN KEY (subject_code_id) 
            REFERENCES subject_code(id)
            ON DELETE RESTRICT;
        END IF;
        
        -- Recreate index
        CREATE INDEX idx_exam_subject_code_id ON exam(subject_code_id);
    END IF;

    -- ============================================
    -- STEP 3: Rename exam_code_id to subject_code_id in document table
    -- ============================================
    IF EXISTS (
        SELECT 1 
        FROM information_schema.tables 
        WHERE table_name = 'document'
    ) AND EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'document' 
        AND column_name = 'exam_code_id'
    ) AND NOT EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'document' 
        AND column_name = 'subject_code_id'
    ) THEN
        -- Drop foreign key constraint first
        IF EXISTS (
            SELECT 1 
            FROM information_schema.table_constraints 
            WHERE constraint_name = 'fk_document_exam_code'
            AND table_name = 'document'
        ) THEN
            ALTER TABLE document DROP CONSTRAINT fk_document_exam_code;
        END IF;
        
        -- Drop index
        IF EXISTS (
            SELECT 1 
            FROM pg_indexes 
            WHERE indexname = 'idx_document_exam_code_id'
        ) THEN
            DROP INDEX idx_document_exam_code_id;
        END IF;
        
        -- Rename column
        ALTER TABLE document RENAME COLUMN exam_code_id TO subject_code_id;
        
        -- Recreate foreign key constraint
        IF EXISTS (
            SELECT 1 
            FROM information_schema.tables 
            WHERE table_name = 'subject_code'
        ) THEN
            ALTER TABLE document
            ADD CONSTRAINT fk_document_subject_code 
            FOREIGN KEY (subject_code_id) 
            REFERENCES subject_code(id)
            ON DELETE SET NULL;
        END IF;
        
        -- Recreate index
        CREATE INDEX idx_document_subject_code_id ON document(subject_code_id);
    END IF;

    -- ============================================
    -- STEP 4: Ensure is_approved column exists in exam table
    -- ============================================
    IF EXISTS (
        SELECT 1 
        FROM information_schema.tables 
        WHERE table_name = 'exam'
    ) AND NOT EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'exam' 
        AND column_name = 'is_approved'
    ) THEN
        ALTER TABLE exam ADD COLUMN is_approved BOOLEAN NOT NULL DEFAULT false;
    END IF;

    -- Create index on is_approved for filtering approved exams
    IF EXISTS (
        SELECT 1 
        FROM information_schema.tables 
        WHERE table_name = 'exam'
    ) AND EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'exam' 
        AND column_name = 'is_approved'
    ) AND NOT EXISTS (
        SELECT 1 
        FROM pg_indexes 
        WHERE indexname = 'idx_exam_is_approved'
    ) THEN
        CREATE INDEX idx_exam_is_approved ON exam(is_approved);
    END IF;

    -- ============================================
    -- STEP 5: Ensure is_approved column exists in document table
    -- ============================================
    IF EXISTS (
        SELECT 1 
        FROM information_schema.tables 
        WHERE table_name = 'document'
    ) AND NOT EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'document' 
        AND column_name = 'is_approved'
    ) THEN
        ALTER TABLE document ADD COLUMN is_approved BOOLEAN NOT NULL DEFAULT false;
    END IF;

    -- Create index on is_approved for filtering approved documents
    IF EXISTS (
        SELECT 1 
        FROM information_schema.tables 
        WHERE table_name = 'document'
    ) AND EXISTS (
        SELECT 1 
        FROM information_schema.columns 
        WHERE table_name = 'document' 
        AND column_name = 'is_approved'
    ) AND NOT EXISTS (
        SELECT 1 
        FROM pg_indexes 
        WHERE indexname = 'idx_document_is_approved'
    ) THEN
        CREATE INDEX idx_document_is_approved ON document(is_approved);
    END IF;
END $$;

