-- Database Indexes for Interaction Management Module
-- These indexes improve query performance for comment and reaction operations

-- ============================================
-- COMMENT TABLE INDEXES
-- ============================================

-- Index for filtering comments by target (used in getCommentsByTarget)
-- Composite index for target_type, target_id, is_deleted, and created_date sorting
CREATE INDEX IF NOT EXISTS idx_comment_target 
ON comment(target_type, target_id, is_deleted, created_date DESC);

-- Index for finding replies by parent comment (used in findRepliesByParentCommentIds)
-- Composite index for parent_comment_id, is_deleted, and created_date sorting
CREATE INDEX IF NOT EXISTS idx_comment_parent 
ON comment(parent_comment_id, is_deleted, created_date ASC);

-- Index for finding comments by user (used in user comment queries)
CREATE INDEX IF NOT EXISTS idx_comment_user 
ON comment(user_id, created_date DESC);

-- Partial index for non-deleted comments (improves performance for active comments)
-- Only indexes rows where is_deleted = false
CREATE INDEX IF NOT EXISTS idx_comment_deleted 
ON comment(is_deleted) 
WHERE is_deleted = false;

-- ============================================
-- REACTION TABLE INDEXES
-- ============================================

-- Unique index to prevent duplicate reactions and fix race conditions
-- This ensures one user can only have one reaction per target
CREATE UNIQUE INDEX IF NOT EXISTS idx_reaction_unique 
ON reaction(target_type, target_id, user_id);

-- Index for counting reactions by target and reaction type (used in getReactionCount)
CREATE INDEX IF NOT EXISTS idx_reaction_target_type 
ON reaction(target_type, target_id, reaction_type);

-- Index for finding reactions by user (used in user reaction queries)
CREATE INDEX IF NOT EXISTS idx_reaction_user 
ON reaction(user_id, created_date DESC);

