-- Database Indexes for Blog Management Module
-- These indexes improve query performance for common blog operations

-- Index for filtering approved blogs by creation date (used in getAllBlogs, findMostPopularBlogs, etc.)
CREATE INDEX IF NOT EXISTS idx_blog_approved_created 
ON blog(is_approved, created_date DESC);

-- Index for filtering approved blogs by view count (used in findMostPopularBlogs)
CREATE INDEX IF NOT EXISTS idx_blog_approved_viewcount 
ON blog(is_approved, view_count DESC);

-- Index for filtering approved blogs by react count (used in findMostLikedBlogs)
CREATE INDEX IF NOT EXISTS idx_blog_approved_reactcount 
ON blog(is_approved, react_count DESC);

-- Index for finding blogs by user ID (used in getBlogsByUserId)
CREATE INDEX IF NOT EXISTS idx_blog_user_created 
ON blog(user_id, created_date DESC);

-- Index for blog_vote table - supports the unique constraint and vote lookups
-- Note: This may already exist if the unique constraint was created with an index
CREATE INDEX IF NOT EXISTS idx_blog_vote_blog_user 
ON blog_vote(blog_id, user_id);

-- Index for counting votes by blog and vote type (used in getVoteStats)
CREATE INDEX IF NOT EXISTS idx_blog_vote_blog_type 
ON blog_vote(blog_id, vote_type);

