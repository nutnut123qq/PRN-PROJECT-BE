package com.se.hub.application.projectmanagementservice.paymentmanagement.controller;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.dto.response.GenericResponse;
import com.se.hub.application.common.dto.MessageDTO;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.paymentmanagement.request.CreateDepositRequest;
import com.se.hub.application.projectmanagementservice.paymentmanagement.response.DepositResponse;
import com.se.hub.application.projectmanagementservice.paymentmanagement.service.DepositService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class DepositController {
    
    private final DepositService depositService;
    
    @PostMapping
    public ResponseEntity<GenericResponse<DepositResponse>> createDeposit(
            @Valid @RequestBody CreateDepositRequest request) {
        DepositResponse response = depositService.createDeposit(request);
        return ResponseEntity.ok(GenericResponse.<DepositResponse>builder()
                .isSuccess(true)
                .message(new MessageDTO(MessageCodeConstant.M001_SUCCESS, "Deposit created successfully"))
                .data(response)
                .build());
    }
    
    @GetMapping("/{depositId}")
    public ResponseEntity<GenericResponse<DepositResponse>> getDepositById(
            @PathVariable String depositId) {
        DepositResponse response = depositService.getDepositById(depositId);
        return ResponseEntity.ok(GenericResponse.<DepositResponse>builder()
                .isSuccess(true)
                .message(new MessageDTO(MessageCodeConstant.M001_SUCCESS, "Get deposit successfully"))
                .data(response)
                .build());
    }
    
    @GetMapping("/my-deposits")
    public ResponseEntity<GenericResponse<PagingResponse<DepositResponse>>> getMyDeposits(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PagingResponse<DepositResponse> response = depositService.getMyDeposits(page, size);
        return ResponseEntity.ok(GenericResponse.<PagingResponse<DepositResponse>>builder()
                .isSuccess(true)
                .message(new MessageDTO(MessageCodeConstant.M001_SUCCESS, "Get my deposits successfully"))
                .data(response)
                .build());
    }
}
