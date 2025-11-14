package com.se.hub.application.projectmanagementservice.lessonmanagement.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LessonResponse {

    private String id;
    private String lessonName;
    private String link;
    private String documentId;
    private String documentName;
    private Integer lessonOrder;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
}
