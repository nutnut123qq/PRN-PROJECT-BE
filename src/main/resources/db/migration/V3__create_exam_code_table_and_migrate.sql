-- Database Migration: Create ExamCode table and migrate data from Exam
-- This migration creates the exam_code table, migrates existing data,
-- and establishes the relationship between Exam and ExamCode

-- ============================================
-- STEP 1: Create exam_code table
-- ============================================
CREATE TABLE IF NOT EXISTS exam_code (
    id VARCHAR(36) PRIMARY KEY,
    code VARCHAR(100) NOT NULL UNIQUE,
    semester VARCHAR(50) NOT NULL,
    major VARCHAR(100) NOT NULL,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    created_date TIMESTAMP NOT NULL,
    updated_date TIMESTAMP NOT NULL
);

-- ============================================
-- STEP 2: Migrate data from exam.exam_code to exam_code table
-- Group by exam_code to create unique ExamCode records
-- Default semester = '8' and major = 'PRN232' for existing data
-- ============================================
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

-- ============================================
-- STEP 3: Add exam_code_id column to exam table
-- ============================================
ALTER TABLE exam 
ADD COLUMN IF NOT EXISTS exam_code_id VARCHAR(36);

-- ============================================
-- STEP 4: Update exam.exam_code_id based on exam.exam_code matching with exam_code.code
-- ============================================
UPDATE exam e
SET exam_code_id = ec.id
FROM exam_code ec
WHERE e.exam_code = ec.code
  AND e.exam_code IS NOT NULL
  AND e.exam_code != '';

-- ============================================
-- STEP 5: Create foreign key constraint from exam.exam_code_id -> exam_code.id
-- ============================================
ALTER TABLE exam
ADD CONSTRAINT fk_exam_exam_code 
FOREIGN KEY (exam_code_id) 
REFERENCES exam_code(id)
ON DELETE RESTRICT;

-- ============================================
-- STEP 6: Create indexes for performance
-- ============================================

-- Index for exam_code table - filtering by semester and major
CREATE INDEX IF NOT EXISTS idx_exam_code_semester_major 
ON exam_code(semester, major);

-- Index for exam_code table - filtering by semester
CREATE INDEX IF NOT EXISTS idx_exam_code_semester 
ON exam_code(semester);

-- Index for exam_code table - filtering by major
CREATE INDEX IF NOT EXISTS idx_exam_code_major 
ON exam_code(major);

-- Index for exam table - foreign key lookup
CREATE INDEX IF NOT EXISTS idx_exam_exam_code_id 
ON exam(exam_code_id);

-- ============================================
-- STEP 7: Drop old exam_code column from exam table
-- Note: This step is commented out to allow gradual migration
-- Uncomment after verifying the migration is successful
-- ============================================
-- ALTER TABLE exam DROP COLUMN IF EXISTS exam_code;
