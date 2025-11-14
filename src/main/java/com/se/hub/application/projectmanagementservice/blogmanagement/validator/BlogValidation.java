package com.se.hub.application.projectmanagementservice.blogmanagement.validator;

import com.se.hub.application.projectmanagementservice.blogmanagement.constant.BlogMessageConstants;
import com.se.hub.application.projectmanagementservice.blogmanagement.repository.CategoryRepository;
import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

public final class BlogValidation {

    private BlogValidation() {
    }

    @Documented
    @Constraint(validatedBy = CategoryIdValidator.class)
    @Target({FIELD})
    @Retention(RUNTIME)
    public @interface ValidCategoryId {
        String message() default BlogMessageConstants.CATEGORY_INVALID_MESSAGE;
        Class<?>[] groups() default {};
        Class<? extends Payload>[] payload() default {};
    }

    @Component
    public static class CategoryIdValidator implements ConstraintValidator<ValidCategoryId, String> {

        private final CategoryRepository categoryRepository;

        public CategoryIdValidator(CategoryRepository categoryRepository) {
            this.categoryRepository = categoryRepository;
        }

        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (!StringUtils.hasText(value)) {
                return true;
            }
            return categoryRepository.existsById(value);
        }
    }

    @Documented
    @Constraint(validatedBy = SemesterValidator.class)
    @Target({FIELD})
    @Retention(RUNTIME)
    public @interface ValidSemester {
        String message() default BlogMessageConstants.SEMESTER_INVALID_MESSAGE;
        Class<?>[] groups() default {};
        Class<? extends Payload>[] payload() default {};
    }

    @Component
    public static class SemesterValidator implements ConstraintValidator<ValidSemester, Integer> {

        @Override
        public boolean isValid(Integer value, ConstraintValidatorContext context) {
            if (value == null) {
                return true;
            }
            return value >= BlogMessageConstants.MIN_SEMESTER_VALUE;
        }
    }
}

