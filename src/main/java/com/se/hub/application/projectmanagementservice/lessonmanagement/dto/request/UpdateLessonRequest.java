package com.se.hub.application.projectmanagementservice.lessonmanagement.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateLessonRequest {

    @NotBlank(message = "Lesson name is required")
    private String lessonName;

    @NotBlank(message = "Link is required")
    @URL(message = "Link must be a valid URL")
    private String link;

    private Integer lessonOrder;
}
