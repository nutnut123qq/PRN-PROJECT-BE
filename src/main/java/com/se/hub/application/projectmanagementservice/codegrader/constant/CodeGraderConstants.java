package com.se.hub.application.projectmanagementservice.codegrader.constant;

import java.util.Arrays;
import java.util.List;

public final class CodeGraderConstants {
    
    public static final List<String> SUPPORTED_EXTENSIONS = Arrays.asList(
        ".py", ".pyx", ".pyi", ".pyw",
        ".js", ".jsx", ".ts", ".tsx", ".mjs", ".cjs",
        ".html", ".htm", ".css", ".scss", ".sass", ".less",
        ".java", ".class", ".jar",
        ".c", ".cpp", ".h", ".hpp",
        ".cs", ".csx",
        ".rb", ".erb",
        ".php", ".phtml",
        ".swift",
        ".go",
        ".rs",
        ".sh", ".bash", ".zsh",
        ".md", ".rst",
        ".json", ".yaml", ".yml", ".toml", ".ini",
        ".sql",
        ".xml", ".xhtml",
        ".dockerfile", ".docker",
        ".kt", ".kts",
        ".dart",
        ".txt", ".env"
    );
    
    public static final String REPO_FOLDER = "repo";
    public static final int DEFAULT_TOKEN_LIMIT = 4000;
    public static final int MAX_TOKEN_LIMIT = 5000;
    public static final long REPOSITORY_SIZE_LIMIT_BYTES = 500L * 1024 * 1024;
    public static final long SESSION_TIMEOUT_MINUTES = 30L;
    public static final long SESSION_CLEANUP_INTERVAL_MINUTES = 10L;
    
    public static final String GEMINI_MODEL_NAME = "gemini-2.0-flash-exp";
    public static final String AI_ENGINE_NAME = "Gemini via WebClient";
    public static final double DEFAULT_AI_TEMPERATURE = 0.7;
    public static final int DEFAULT_MAX_TOKENS = 1000;
    public static final int PROJECT_DESCRIPTION_CONTENT_LIMIT = 2000;
    public static final int STREAMING_DELAY_MILLISECONDS = 100;
    
    public static final int RATING_POOR = 1;
    public static final int RATING_BELOW_AVERAGE = 2;
    public static final int RATING_AVERAGE = 3;
    public static final int RATING_GOOD = 4;
    public static final int RATING_EXCELLENT = 5;
    
    public static final String GRADE_A = "A";
    public static final String GRADE_B = "B";
    public static final String GRADE_C = "C";
    public static final String GRADE_D = "D";
    public static final String GRADE_F = "F";
    
    public static final int CORE_POOL_SIZE = 10;
    public static final int MAX_POOL_SIZE = 50;
    public static final int QUEUE_CAPACITY = 100;
    public static final long KEEP_ALIVE_SECONDS = 60L;
    
    public static final int MAX_RETRY_ATTEMPTS = 3;
    public static final long RETRY_DELAY_MILLISECONDS = 1000L;
    
    public static final int MAX_CONCURRENT_SESSIONS_PER_USER = 5;
    public static final int MAX_REQUESTS_PER_MINUTE_PER_USER = 10;
    public static final int MAX_GLOBAL_CONCURRENT_SESSIONS = 100;
    
    // Timeouts (seconds)
    public static final long CLONE_JOB_TIMEOUT_SECONDS = 120L;
    public static final long GRADING_JOB_TIMEOUT_SECONDS = 180L;
    
    public static final String FILE_CONTENT_PREFIX = "File: ";
    public static final String CONTENT_TRUNCATED_SUFFIX = "...";
    public static final String SESSION_PREFIX = "Session: ";
    
    public static final String JSON_START_MARKER = "{";
    public static final String JSON_END_MARKER = "}";
    public static final String LINE_SEPARATOR = "\n";
    
    public static final String CODE_GRADING_SUCCESS = "CODE_GRADE_001";
    public static final String CODE_GRADING_FAILED = "CODE_GRADE_E001";
    public static final String REPO_CLONE_SUCCESS = "REPO_CLONE_001";
    public static final String REPO_CLONE_FAILED = "REPO_CLONE_E001";
    public static final String FILE_ANALYSIS_SUCCESS = "FILE_ANALYSIS_001";
    public static final String FILE_ANALYSIS_FAILED = "FILE_ANALYSIS_E001";
    
    private CodeGraderConstants() {
    }
}
