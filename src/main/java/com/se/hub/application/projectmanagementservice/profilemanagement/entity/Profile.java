package com.se.hub.application.projectmanagementservice.profilemanagement.entity;

import com.se.hub.application.common.constant.BaseFieldConstant;
import com.se.hub.application.common.constant.DataPatternConstant;
import com.se.hub.application.common.constant.FieldNames;
import com.se.hub.application.common.entity.BaseEntity;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.ProfileColumnNames;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.ProfileValidationLimits;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.ProfileValidationMessages;
import com.se.hub.application.projectmanagementservice.profilemanagement.constant.UserLevelValidationMessages;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.util.Set;


@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@jakarta.persistence.Table(name = "profile", indexes = {
    @jakarta.persistence.Index(name = "idx_profile_user_id", columnList = "user_id", unique = true)
})
public class Profile extends BaseEntity {

    @Column(name = ProfileColumnNames.FULL_NAME)
    @Size(min = ProfileValidationLimits.FULL_NAME_MIN,
            max = ProfileValidationLimits.FULL_NAME_MAX,
            message = ProfileValidationMessages.FULL_NAME_SIZE_INVALID)
    @Pattern(regexp = DataPatternConstant.FULL_NAME_PATTERN,
            message = ProfileValidationMessages.FULL_NAME_PATTERN_INVALID)
    // Validation chỉ apply khi fullName không null và không empty
    // Nếu fullName là null hoặc empty, validation sẽ bỏ qua (do @Size và @Pattern không validate null)
    String fullName;

    @Column(name = ProfileColumnNames.PHONE_NUM)
    @Pattern(regexp = DataPatternConstant.PHONE_NUMBER_PATTERN,
            message = ProfileValidationMessages.FULL_NAME_NOT_BLANK)
    String phoneNum;

    @Column(name = ProfileColumnNames.EMAIL)
    @Email(message = ProfileValidationMessages.EMAIL_INVALID_FORMAT)
    @Size(max = ProfileValidationLimits.EMAIL_MAX_LENGTH,
            message = ProfileValidationMessages.EMAIL_SIZE_INVALID)
    String email;

    @Column(name = ProfileColumnNames.AVATAR_URL)
    @Size(max = ProfileValidationLimits.URL_MAX_LENGTH,
            message = ProfileValidationMessages.AVATAR_URL_SIZE_INVALID)
    @Pattern(regexp = DataPatternConstant.URL_PATTERN,
            message = ProfileValidationMessages.AVATAR_URL_PATTERN_INVALID)
    String avtUrl;

    @Column(name = ProfileColumnNames.GENDER)
    String gender;

    @Column(name = ProfileColumnNames.BIO, length = 500)
    @Size(max = ProfileValidationLimits.BIO_MAX,
            message = ProfileValidationMessages.BIO_SIZE_INVALID)
    String bio;

    @Column(name = ProfileColumnNames.ADDRESS)
    @Size(max = ProfileValidationLimits.ADDRESS_MAX,
            message = ProfileValidationMessages.ADDRESS_SIZE_INVALID)
    String address;

    @Column(name = ProfileColumnNames.WEBSITE)
    @Size(max = ProfileValidationLimits.URL_MAX_LENGTH,
            message = ProfileValidationMessages.WEBSITE_SIZE_INVALID)
    @Pattern(regexp = DataPatternConstant.URL_PATTERN,
            message = ProfileValidationMessages.WEBSITE_PATTERN_INVALID)
    String website;

    @Column(name = ProfileColumnNames.SOCIAL_LINKS, columnDefinition = "TEXT")
    String socialLinks; // JSON string containing social links

    @Column(name = ProfileColumnNames.DATE_OF_BIRTH)
    java.time.LocalDate dateOfBirth;

    @Column(name = ProfileColumnNames.MAJOR)
    @Size(max = ProfileValidationLimits.MAJOR_MAX,
            message = ProfileValidationMessages.MAJOR_SIZE_INVALID)
    String major;

    @Column(name = ProfileColumnNames.USERNAME)
    @Size(max = ProfileValidationLimits.USERNAME_MAX,
            message = ProfileValidationMessages.USERNAME_SIZE_INVALID)
    String username;

    @Column(name = ProfileColumnNames.GITHUB)
    @Size(max = ProfileValidationLimits.URL_MAX_LENGTH,
            message = ProfileValidationMessages.GITHUB_SIZE_INVALID)
    @Pattern(regexp = DataPatternConstant.URL_PATTERN,
            message = ProfileValidationMessages.GITHUB_PATTERN_INVALID)
    String github;

    @Column(name = ProfileColumnNames.WEB)
    @Size(max = ProfileValidationLimits.URL_MAX_LENGTH,
            message = ProfileValidationMessages.WEB_SIZE_INVALID)
    @Pattern(regexp = DataPatternConstant.URL_PATTERN,
            message = ProfileValidationMessages.WEB_PATTERN_INVALID)
    String web;

    @Column(name = ProfileColumnNames.IS_VERIFIED)
    boolean isVerified;

    @Column(name = ProfileColumnNames.IS_BLOCKED)
    boolean isBlocked;

    @Column(name = ProfileColumnNames.IS_ACTIVE)
    boolean isActive;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = ProfileColumnNames.USER_LEVEL_ID, referencedColumnName = BaseFieldConstant.ID)
    @NotNull(message = UserLevelValidationMessages.LEVEL_NOT_BLANK)
    UserLevel level;

    @OneToOne(mappedBy = "profile",
            cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    UserStats userStats;

    @ManyToMany
    Set<Achievement> achievements;

    @OneToOne(cascade = CascadeType.REMOVE, fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = FieldNames.USER_ID, referencedColumnName = BaseFieldConstant.ID)
    @NotNull(message = ProfileValidationMessages.USER_NOT_NULL)
    User user;
}
