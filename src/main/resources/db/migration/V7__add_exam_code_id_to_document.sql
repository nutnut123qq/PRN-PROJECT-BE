-- Database Migration: Add exam_code_id column to document table
-- This migration adds the relationship between Document and ExamCode entities
-- Version: V7
-- Date: 2025-01-09

-- ============================================
-- STEP 1: Add exam_code_id column to document table
-- ============================================
DO $$
BEGIN
    -- Check if document table exists
    IF EXISTS (
        SELECT 1 
        FROM information_schema.tables 
        WHERE table_name = 'document'
    ) THEN
        -- Add exam_code_id column if it doesn't exist
        IF NOT EXISTS (
            SELECT 1 
            FROM information_schema.columns 
            WHERE table_name = 'document' 
            AND column_name = 'exam_code_id'
        ) THEN
            ALTER TABLE document 
            ADD COLUMN exam_code_id VARCHAR(36);
            
            -- Add comment for documentation
            COMMENT ON COLUMN document.exam_code_id IS 'Foreign key reference to exam_code table';
        END IF;
    END IF;
END $$;

-- ============================================
-- STEP 2: Create foreign key constraint
-- ============================================
DO $$
BEGIN
    -- Check if both tables exist
    IF EXISTS (
        SELECT 1 
        FROM information_schema.tables 
        WHERE table_name = 'document'
    ) AND EXISTS (
        SELECT 1 
        FROM information_schema.tables 
        WHERE table_name = 'exam_code'
    ) THEN
        -- Create foreign key constraint if it doesn't exist
        IF NOT EXISTS (
            SELECT 1 
            FROM information_schema.table_constraints 
            WHERE constraint_name = 'fk_document_exam_code'
            AND table_name = 'document'
        ) THEN
            ALTER TABLE document
            ADD CONSTRAINT fk_document_exam_code 
            FOREIGN KEY (exam_code_id) 
            REFERENCES exam_code(id)
            ON DELETE SET NULL;
        END IF;
    END IF;
END $$;

-- ============================================
-- STEP 3: Create index for performance
-- ============================================
DO $$
BEGIN
    -- Check if document table exists
    IF EXISTS (
        SELECT 1 
        FROM information_schema.tables 
        WHERE table_name = 'document'
    ) THEN
        -- Create index if it doesn't exist
        IF NOT EXISTS (
            SELECT 1 
            FROM pg_indexes 
            WHERE indexname = 'idx_document_exam_code_id'
        ) THEN
            CREATE INDEX idx_document_exam_code_id 
            ON document(exam_code_id);
        END IF;
    END IF;
END $$;

