package com.se.hub.application.projectmanagementservice.paymentmanagement.service;

public interface VietQRService {
    String generateQR(double amount, String description);
}
