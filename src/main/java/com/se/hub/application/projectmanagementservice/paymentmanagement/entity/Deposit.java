package com.se.hub.application.projectmanagementservice.paymentmanagement.entity;

import com.se.hub.application.common.entity.BaseEntity;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "deposits")
public class Deposit extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    User user;

    @Column(name = "amount", nullable = false)
    double amount;

    @Column(name = "description", nullable = false)
    String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    DepositStatus status;

    @Column(name = "qr_code_url")
    String qrCodeUrl;

    @Column(name = "completed_date")
    LocalDateTime completedDate;
}
