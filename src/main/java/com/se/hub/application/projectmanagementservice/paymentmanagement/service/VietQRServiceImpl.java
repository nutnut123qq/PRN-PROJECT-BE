package com.se.hub.application.projectmanagementservice.paymentmanagement.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class VietQRServiceImpl implements VietQRService {
    private static final String BANK_CODE = "970418";
    private static final String ACCOUNT_NUMBER = "V3CASSFUNNYCODE";
    private static final String ACCOUNT_NAME = "NGUYEN%20ANH%20KHOA";
    private static final String VIETQR_URL = "https://api.vietqr.io/image/";
    private static final String QRCODE_PATTERN = "%s%s-%s-f3ga1Gt.jpg?accountName=%s&amount=%f&addInfo=%s";

    public String generateQR(double amount, String description) {
        String encodedDescription = URLEncoder.encode(description, StandardCharsets.UTF_8);
        return String.format(QRCODE_PATTERN,
                VIETQR_URL, BANK_CODE, ACCOUNT_NUMBER, ACCOUNT_NAME, amount, encodedDescription);
    }
}
