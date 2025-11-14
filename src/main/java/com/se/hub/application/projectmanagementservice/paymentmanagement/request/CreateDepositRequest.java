package com.se.hub.application.projectmanagementservice.paymentmanagement.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CreateDepositRequest {
    
    @NotNull(message = "Amount is required")
    @Min(value = 1000, message = "Minimum deposit amount is 1,000 VND")
    Double amount;
}
