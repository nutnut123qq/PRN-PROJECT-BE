package com.se.hub.application.projectmanagementservice.paymentmanagement.service;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.constant.MessageConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.paymentmanagement.entity.Deposit;
import com.se.hub.application.projectmanagementservice.paymentmanagement.entity.DepositStatus;
import com.se.hub.application.projectmanagementservice.paymentmanagement.repository.DepositRepository;
import com.se.hub.application.projectmanagementservice.paymentmanagement.request.CreateDepositRequest;
import com.se.hub.application.projectmanagementservice.paymentmanagement.response.DepositResponse;
import com.se.hub.application.projectmanagementservice.usermanagement.entity.User;
import com.se.hub.application.projectmanagementservice.usermanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DepositServiceImpl implements DepositService {
    
    private final DepositRepository depositRepository;
    private final UserRepository userRepository;
    private final VietQRService vietQRService;
    
    @Override
    @Transactional
    public DepositResponse createDeposit(CreateDepositRequest request) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, MessageConstant.DATA_NOT_FOUND));
        
        // Generate unique description for this deposit
        String depositCode = "DEP" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String description = depositCode;
        
        // Generate QR code
        String qrCodeUrl = vietQRService.generateQR(request.getAmount(), description);
        
        // Create deposit
        Deposit deposit = Deposit.builder()
                .user(user)
                .amount(request.getAmount())
                .description(description)
                .status(DepositStatus.PENDING)
                .qrCodeUrl(qrCodeUrl)
                .build();
        
        Deposit savedDeposit = depositRepository.save(deposit);
        
        return mapToResponse(savedDeposit);
    }
    
    @Override
    public DepositResponse getDepositById(String depositId) {
        Deposit deposit = depositRepository.findById(depositId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, "Deposit not found"));
        
        // Check if user owns this deposit
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!deposit.getUser().getId().equals(userId)) {
            throw new AppException(MessageCodeConstant.M007_FORBIDDEN, "Unauthorized access");
        }
        
        return mapToResponse(deposit);
    }
    
    @Override
    public PagingResponse<DepositResponse> getMyDeposits(int page, int size) {
        String userId = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, MessageConstant.DATA_NOT_FOUND));
        
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<Deposit> depositPage = depositRepository.findByUserId(user.getId(), pageable);
        
        List<DepositResponse> content = depositPage.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        
        PagingRequest pagingRequest = new PagingRequest(page, size);
        
        return PagingResponse.<DepositResponse>builder()
                .content(content)
                .request(pagingRequest)
                .totalElement(depositPage.getTotalElements())
                .build();
    }
    
    private DepositResponse mapToResponse(Deposit deposit) {
        return DepositResponse.builder()
                .id(deposit.getId())
                .userId(deposit.getUser().getId())
                .amount(deposit.getAmount())
                .description(deposit.getDescription())
                .status(deposit.getStatus())
                .qrCodeUrl(deposit.getQrCodeUrl())
                .createdDate(deposit.getCreatedDate())
                .completedDate(deposit.getCompletedDate())
                .build();
    }
}
