package com.se.hub.application.projectmanagementservice.blogmanagement.validator;

import com.se.hub.application.projectmanagementservice.blogmanagement.constant.CategoryConstants;
import com.se.hub.application.projectmanagementservice.blogmanagement.constant.CategoryValidationMessages;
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
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

public final class CategoryValidation {

    private CategoryValidation() {
    }

    @Documented
    @Constraint(validatedBy = CategoryNameValidator.class)
    @Target({FIELD, PARAMETER})
    @Retention(RUNTIME)
    public @interface ValidCategoryName {
        String message() default CategoryValidationMessages.NAME_REQUIRED;
        Class<?>[] groups() default {};
        Class<? extends Payload>[] payload() default {};
    }

    @Component
    public static class CategoryNameValidator implements ConstraintValidator<ValidCategoryName, String> {

        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (!StringUtils.hasText(value)) {
                buildViolation(context, CategoryValidationMessages.NAME_REQUIRED);
                return false;
            }
            String trimmed = value.trim();
            if (trimmed.length() > CategoryConstants.NAME_MAX_LENGTH) {
                buildViolation(context, CategoryValidationMessages.NAME_MAX_LENGTH);
                return false;
            }
            return true;
        }

        private void buildViolation(ConstraintValidatorContext context, String message) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
        }
    }

    @Documented
    @Constraint(validatedBy = CategoryDescriptionValidator.class)
    @Target({FIELD, PARAMETER})
    @Retention(RUNTIME)
    public @interface ValidCategoryDescription {
        String message() default CategoryValidationMessages.DESCRIPTION_MAX_LENGTH;
        Class<?>[] groups() default {};
        Class<? extends Payload>[] payload() default {};
    }

    @Component
    public static class CategoryDescriptionValidator implements ConstraintValidator<ValidCategoryDescription, String> {

        @Override
        public boolean isValid(String value, ConstraintValidatorContext context) {
            if (!StringUtils.hasText(value)) {
                return true;
            }
            if (value.trim().length() > CategoryConstants.DESCRIPTION_MAX_LENGTH) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(CategoryValidationMessages.DESCRIPTION_MAX_LENGTH)
                        .addConstraintViolation();
                return false;
            }
            return true;
        }
    }
}

