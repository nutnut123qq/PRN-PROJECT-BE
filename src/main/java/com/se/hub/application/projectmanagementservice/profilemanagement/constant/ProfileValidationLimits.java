package com.se.hub.application.projectmanagementservice.profilemanagement.constant;

public class ProfileValidationLimits {
    private ProfileValidationLimits() {}

    // full Name
    public static final int FULL_NAME_MIN = 2;
    public static final int FULL_NAME_MAX = 50;

    // phone Number
    public static final int PHONE_NUMBER_MIN = 10;
    public static final int PHONE_NUMBER_MAX = 15;

    //email
    public static final int EMAIL_MAX_LENGTH = 255;

    //avatar
    public static final int URL_MAX_LENGTH = 500;
    //bio
    public static final int BIO_MAX = 500;
    //address
    public static final int ADDRESS_MAX = 255;
    
    //major
    public static final int MAJOR_MAX = 100;
    
    //username
    public static final int USERNAME_MAX = 50;
}
