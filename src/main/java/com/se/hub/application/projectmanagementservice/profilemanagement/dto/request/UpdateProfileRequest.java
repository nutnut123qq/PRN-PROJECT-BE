package com.se.hub.application.projectmanagementservice.profilemanagement.dto.request;

import com.se.hub.application.common.anotation.TrimmedNotBlank;
import com.se.hub.application.common.constant.DataPatternConstant;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.ProfileValidationLimits;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.ProfileValidationMessages;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateProfileRequest {
    @Size(min = ProfileValidationLimits.FULL_NAME_MIN,
            max = ProfileValidationLimits.FULL_NAME_MAX,
            message = ProfileValidationMessages.FULL_NAME_SIZE_INVALID)
    @Pattern(regexp = DataPatternConstant.FULL_NAME_PATTERN,
            message = ProfileValidationMessages.FULL_NAME_PATTERN_INVALID)
    String fullName;

    @Pattern(regexp = DataPatternConstant.PHONE_NUMBER_PATTERN,
            message = ProfileValidationMessages.FULL_NAME_NOT_BLANK)
    String phoneNum;

    @Email(message = ProfileValidationMessages.EMAIL_INVALID_FORMAT)
    @Size(max = ProfileValidationLimits.EMAIL_MAX_LENGTH,
            message = ProfileValidationMessages.EMAIL_SIZE_INVALID)
    String email;

    @Size(max = ProfileValidationLimits.URL_MAX_LENGTH,
            message = ProfileValidationMessages.AVATAR_URL_SIZE_INVALID)
    @Pattern(regexp = DataPatternConstant.URL_PATTERN,
            message = ProfileValidationMessages.AVATAR_URL_PATTERN_INVALID)
    String avtUrl;

    String gender;

    @Size(max = ProfileValidationLimits.BIO_MAX,
            message = ProfileValidationMessages.BIO_SIZE_INVALID)
    String bio;

    @Size(max = ProfileValidationLimits.ADDRESS_MAX,
            message = ProfileValidationMessages.ADDRESS_SIZE_INVALID)
    String address;

    @Size(max = ProfileValidationLimits.URL_MAX_LENGTH,
            message = ProfileValidationMessages.WEBSITE_SIZE_INVALID)
    @Pattern(regexp = DataPatternConstant.URL_PATTERN,
            message = ProfileValidationMessages.WEBSITE_PATTERN_INVALID)
    String website;

    String socialLinks; // JSON string containing social links

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate dateOfBirth;

    @Size(max = ProfileValidationLimits.MAJOR_MAX,
            message = ProfileValidationMessages.MAJOR_SIZE_INVALID)
    String major;

    boolean isVerified;
    boolean isBlocked;
    boolean isActive;
}
