package com.se.hub.application.projectmanagementservice.paymentmanagement.response;

import com.se.hub.application.projectmanagementservice.paymentmanagement.entity.DepositStatus;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DepositResponse {
    String id;
    String userId;
    double amount;
    String description;
    DepositStatus status;
    String qrCodeUrl;
    LocalDateTime createdDate;
    LocalDateTime completedDate;
}
