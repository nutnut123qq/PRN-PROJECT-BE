package com.se.hub.application.projectmanagementservice.codegrader.constant;

public final class CodeGraderMessages {
    
    public static final String CLONE_SUCCESS_CODE = "CLONE_SUCCESS";
    public static final String CLONE_SUCCESS_MESSAGE = "Clone repository và lấy cây thư mục thành công";
    
    public static final String GRADE_SUCCESS_CODE = "GRADE_SUCCESS";
    public static final String GRADE_SUCCESS_MESSAGE = "Đánh giá code thành công";
    
    public static final String STREAM_SUCCESS_CODE = "STREAM_SUCCESS";
    public static final String STREAM_SUCCESS_MESSAGE = "Streaming đánh giá code thành công";
    
    public static final String REPOSITORY_NOT_FOUND_CODE = "REPO_NOT_FOUND";
    public static final String REPOSITORY_NOT_FOUND_MESSAGE = "Repository không tồn tại hoặc không thể truy cập";
    
    public static final String SESSION_NOT_FOUND_CODE = "SESSION_NOT_FOUND";
    public static final String SESSION_NOT_FOUND_MESSAGE = "Repository session không tồn tại hoặc đã hết hạn";
    
    public static final String REPOSITORY_TOO_LARGE_CODE = "REPO_TOO_LARGE";
    public static final String REPOSITORY_TOO_LARGE_MESSAGE = "Repository quá lớn, vượt quá giới hạn cho phép";
    
    public static final String CLONE_FAILED_CODE = "CLONE_FAILED";
    public static final String CLONE_FAILED_MESSAGE = "Không thể clone repository";
    
    public static final String FILE_READ_FAILED_CODE = "FILE_READ_FAILED";
    public static final String FILE_READ_FAILED_MESSAGE = "Không thể đọc file từ repository";
    
    public static final String AI_SERVICE_FAILED_CODE = "AI_SERVICE_FAILED";
    public static final String AI_SERVICE_FAILED_MESSAGE = "Dịch vụ AI gặp lỗi trong quá trình xử lý";
    
    public static final String AI_RESPONSE_PARSE_FAILED_CODE = "AI_PARSE_FAILED";
    public static final String AI_RESPONSE_PARSE_FAILED_MESSAGE = "Không thể parse response từ AI service";
    
    public static final String EXERCISE_ALREADY_SUBMITTED_CODE = "EXERCISE_ALREADY_SUBMITTED";
    public static final String EXERCISE_ALREADY_SUBMITTED_MESSAGE = "Exercise này đã được submit, không thể clone hoặc grade lại";
    
    public static final String EXERCISE_NOT_FOUND_CODE = "EXERCISE_NOT_FOUND";
    public static final String EXERCISE_NOT_FOUND_MESSAGE = "Exercise không tồn tại trong hệ thống";
    
    public static final String CLEANUP_FAILED_CODE = "CLEANUP_FAILED";
    public static final String CLEANUP_FAILED_MESSAGE = "Không thể dọn dẹp repository sau khi xử lý";
    
    public static final String VALIDATION_FAILED_CODE = "VALIDATION_FAILED";
    public static final String VALIDATION_FAILED_MESSAGE = "Dữ liệu đầu vào không hợp lệ";
    
    public static final String RATE_LIMIT_EXCEEDED_CODE = "RATE_LIMIT_EXCEEDED";
    public static final String RATE_LIMIT_EXCEEDED_MESSAGE = "Vượt quá giới hạn số lượng request cho phép";
    
    public static final String CONCURRENT_LIMIT_EXCEEDED_CODE = "CONCURRENT_LIMIT_EXCEEDED";
    public static final String CONCURRENT_LIMIT_EXCEEDED_MESSAGE = "Vượt quá giới hạn số lượng xử lý đồng thời";
    
    public static final String SYSTEM_OVERLOAD_MESSAGE = "Hệ thống đang quá tải. Vui lòng thử lại sau ít phút.";
    public static final String USER_CONCURRENT_LIMIT_MESSAGE = "Bạn đang xử lý quá nhiều repository cùng lúc. Vui lòng đợi hoàn thành trước khi tiếp tục.";
    public static final String USER_RATE_LIMIT_MESSAGE = "Bạn đã gửi quá nhiều requests. Vui lòng đợi 1 phút trước khi tiếp tục.";
    public static final String UTILITY_CLASS_INSTANTIATION_MESSAGE = "Utility class cannot be instantiated";
    public static final String REPOSITORY_PATH_NOT_EXIST_MESSAGE = "Repository path does not exist: ";
    public static final String FILE_NOT_EXIST_MESSAGE = "File does not exist: ";
    public static final String GEMINI_API_EMPTY_RESPONSE_MESSAGE = "Gemini API returned empty response";
    public static final String AI_RESPONSE_EMPTY_MESSAGE = "AI response is empty";
    
    private CodeGraderMessages() {
    }
}
