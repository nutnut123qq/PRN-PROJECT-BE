package com.se.hub.application.projectmanagementservice.interactionmanagement.constant;

public class CommentConstant {
    public static final String COMMENT_ID = "commentId";
    public static final String PARENT_COMMENT_ID = "parentCommentId";
    
    /**
     * Maximum number of replies to load per comment to prevent memory issues.
     * Comments with more replies will only show the first N replies.
     */
    public static final int MAX_REPLIES_PER_COMMENT = 10;
}
