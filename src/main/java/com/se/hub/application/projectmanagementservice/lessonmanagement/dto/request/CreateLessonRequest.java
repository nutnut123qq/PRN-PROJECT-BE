package com.se.hub.application.projectmanagementservice.lessonmanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateLessonRequest {

    @NotBlank(message = "Lesson name is required")
    private String lessonName;

    @NotBlank(message = "Link is required")
    @URL(message = "Link must be a valid URL")
    private String link;

    @NotNull(message = "Document ID is required")
    private String documentId;

    private Integer lessonOrder;
}
