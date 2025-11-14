package com.se.hub.application.projectmanagementservice.exammanagement.entity;

import com.se.hub.application.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "exam_question")
public class ExamQuestion extends BaseEntity {

    @Column(name = "exam_id", nullable = false, length = 36)
    private String examId;

    @Column(name = "question_text", columnDefinition = "TEXT", nullable = false)
    private String questionText;

    @Column(name = "question_type", length = 20, nullable = false)
    private String questionType; // SINGLE_CHOICE or MULTIPLE_CHOICE

    @OneToMany(mappedBy = "examQuestion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ExamAnswer> answers = new ArrayList<>();

    @Column(name = "correct_answers", columnDefinition = "TEXT")
    private String correctAnswers; // Stored as comma-separated values: "A,B" or "A"

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ExamQuestion examQuestion)) return false;
        return getId() != null && getId().equals(examQuestion.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
