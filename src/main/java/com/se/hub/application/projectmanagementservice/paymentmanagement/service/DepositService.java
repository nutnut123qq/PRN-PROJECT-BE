package com.se.hub.application.projectmanagementservice.paymentmanagement.service;

import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.projectmanagementservice.paymentmanagement.request.CreateDepositRequest;
import com.se.hub.application.projectmanagementservice.paymentmanagement.response.DepositResponse;

public interface DepositService {
    DepositResponse createDeposit(CreateDepositRequest request);
    DepositResponse getDepositById(String depositId);
    PagingResponse<DepositResponse> getMyDeposits(int page, int size);
}
