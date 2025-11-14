package com.se.hub.application.projectmanagementservice.profilemanagement.service.impl;

import com.se.hub.application.common.constant.GlobalVariable;
import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.constant.MessageConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.common.utils.PagingUtil;
import com.se.hub.application.projectmanagementservice.profilemanagement.entity.UserLevel;
import com.se.hub.application.projectmanagementservice.profilemanagement.mapper.UserLevelMapper;
import com.se.hub.application.projectmanagementservice.profilemanagement.repository.UserLevelRepository;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.CreateUserLevelRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.UpdateUserLevelRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.UserLevelResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.UserLevelService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class UserLevelServiceImpl implements UserLevelService {
    UserLevelRepository userLevelRepository;
    UserLevelMapper userLevelMapper;

    @Override
    public UserLevel createUserLevel(CreateUserLevelRequest request) {
        //validate level existed
        if (userLevelRepository.existsByLevel(request.getLevel())) {
            throw new AppException(MessageCodeConstant.M028_EXISTED, MessageConstant.EXISTED);
        }

        UserLevel userLevel = userLevelMapper.toUserLevel(request);
        return userLevelRepository.save(userLevel);
    }

    @Override
    public UserLevel getUserLevelByPoints(int points) {
        if (points < 0) {
            log.error("Invalid points provided: points < 0");
            throw new AppException(MessageCodeConstant.M005_INVALID, MessageConstant.INVALID);
        }

        return userLevelRepository.findLevelByPoints(points)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, MessageConstant.DATA_NOT_FOUND));
    }

    @Override
    public UserLevelResponse updateById(String id, UpdateUserLevelRequest request) {
        // check for user level existed
        UserLevel existingUserLevel = getExistingUserLevelById(id);

        // check for new level existed
        if (isNewLevelExisted(existingUserLevel, request.getLevel())) {
            throw new AppException(MessageCodeConstant.M028_EXISTED, MessageConstant.EXISTED);
        }

        userLevelMapper.updateUserLevelFromRequest(request, existingUserLevel);
        return userLevelMapper.toUserLevelResponse(userLevelRepository.save(existingUserLevel));
    }

    @Override
    public void deleteById(String id) {
        // check for existed
        if (!userLevelRepository.existsById(id)) {
            throw new AppException(MessageCodeConstant.M003_NOT_FOUND, MessageConstant.DATA_NOT_FOUND);
        }

        // delete user level
        userLevelRepository.deleteById(id);
    }

    private boolean isNewLevelExisted(UserLevel existingUserLevel, String level) {
        return !existingUserLevel.getLevel().equals(level)
                && userLevelRepository.existsByLevel(level);
    }

    private UserLevel getExistingUserLevelById(String id) {
        return userLevelRepository.findById(id)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, MessageConstant.DATA_NOT_FOUND));
    }

    @Override
    public PagingResponse<UserLevelResponse> getAllUserLevels(PagingRequest pagingRequest) {
        Pageable pageable = PageRequest.of(
                pagingRequest.getPage() - GlobalVariable.PAGE_SIZE_INDEX,
                pagingRequest.getSize(),
                PagingUtil.createSort(pagingRequest));

        Page<UserLevel> userLevelPage = userLevelRepository.findAll(pageable);

        return PagingResponse.<UserLevelResponse>builder()
                .content(userLevelPage.getContent().stream()
                        .map(userLevelMapper::toUserLevelResponse)
                        .toList())
                .request(pagingRequest)
                .totalElement(userLevelPage.getTotalElements())
                .build();
    }

    @Override
    public UserLevelResponse getUserLevelById(String id) {
        UserLevel userLevel = getExistingUserLevelById(id);
        return userLevelMapper.toUserLevelResponse(userLevel);
    }
}
