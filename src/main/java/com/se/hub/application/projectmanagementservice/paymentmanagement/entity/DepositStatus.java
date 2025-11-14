package com.se.hub.application.projectmanagementservice.paymentmanagement.entity;

public enum DepositStatus {
    PENDING,    // Đang chờ thanh toán
    SUCCESS,    // Đã thanh toán thành công
    FAILED,     // Thanh toán thất bại
    CANCELLED   // Đã hủy
}
