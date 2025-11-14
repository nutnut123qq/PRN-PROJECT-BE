package com.se.hub.application.projectmanagementservice.profilemanagement.service.impl;

import com.se.hub.application.common.constant.GlobalVariable;
import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.constant.MessageConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.common.dto.request.PagingRequest;
import com.se.hub.application.common.dto.response.PagingResponse;
import com.se.hub.application.common.utils.PagingUtil;
import com.se.hub.application.projectmanagementservice.profilemanagement.entity.Achievement;
import com.se.hub.application.projectmanagementservice.profilemanagement.entity.UserStats;
import com.se.hub.application.projectmanagementservice.profilemanagement.mapper.AchievementMapper;
import com.se.hub.application.projectmanagementservice.profilemanagement.repository.AchievementRepository;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.CreateAchievementRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.request.UpdateAchievementRequest;
import com.se.hub.application.projectmanagementservice.profilemanagement.dto.response.AchievementResponse;
import com.se.hub.application.projectmanagementservice.profilemanagement.service.AchievementService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class AchievementServiceImpl implements AchievementService {
    AchievementRepository achievementRepository;
    AchievementMapper  achievementMapper;


    @Override
    public AchievementResponse createAchievement(CreateAchievementRequest request) {
        //check for achievement existed
        if(achievementRepository.existsByAchievementType(request.getAchievementType())) {
            throw new AppException(MessageCodeConstant.M028_EXISTED, MessageCodeConstant.M028_EXISTED);
        }
        Achievement achievement = achievementMapper.toAchievement(request);
        return achievementMapper.toAchievementResponse(achievementRepository.save(achievement));
    }

    /**
     * Get achievements for set to profile.
     * Uses optimized database query to filter at database level instead of loading all achievements.
     *
     * @param userStats UserStats
     * @return List<Achievement>
     */
    @Override
    @Transactional(readOnly = true)
    public List<Achievement> getAchievementsByUserStats(UserStats userStats) {
        if (userStats == null) {
            throw new AppException(MessageCodeConstant.M005_INVALID, MessageConstant.INVALID);
        }
        
        log.debug("Finding earned achievements for user stats: points={}, examsDone={}, cmtCount={}, docsUploaded={}, postsUploaded={}, postShared={}",
                userStats.getPoints(), userStats.getExamsDone(), userStats.getCmtCount(),
                userStats.getDocsUploaded(), userStats.getPostsUploaded(), userStats.getPostShared());
        
        // Use optimized query that filters at database level
        return achievementRepository.findEarnedAchievements(
                userStats.getPoints(),
                userStats.getExamsDone(),
                userStats.getCmtCount(),
                userStats.getDocsUploaded(),
                userStats.getPostsUploaded(),
                userStats.getPostShared()
        );
    }

    @Override
    public AchievementResponse updateById(String achievementId, UpdateAchievementRequest request) {
        // check for achievement existed
        Achievement existingAchievement = getExistingAchievementById(achievementId);
        
        // check for new achievementType existed
        if (isNewAchievementTypeExisted(existingAchievement, request.getAchievementType())) {
            throw new AppException(MessageCodeConstant.M028_EXISTED, MessageConstant.EXISTED);
        }
        achievementMapper.updateAchievementFromRequest(request, existingAchievement);
        return achievementMapper.toAchievementResponse(achievementRepository.save(existingAchievement));
    }

    @Override
    public AchievementResponse updateByAchievementType(String achievementType, UpdateAchievementRequest request) {
        Achievement existingAchievement = getExistingAchievementByType(achievementType);

        if (isNewAchievementTypeExisted(existingAchievement, request.getAchievementType())) {
            throw new AppException(MessageCodeConstant.M028_EXISTED, MessageConstant.EXISTED);
        }

        achievementMapper.updateAchievementFromRequest(request, existingAchievement);
        return achievementMapper.toAchievementResponse(achievementRepository.save(existingAchievement));
    }

    @Override
    public void deleteById(String achievementId) {
        // check for existed
        if (!achievementRepository.existsById(achievementId)) {
            throw new AppException(MessageCodeConstant.M003_NOT_FOUND, MessageConstant.DATA_NOT_FOUND);
        }

        achievementRepository.deleteById(achievementId);
    }

    @Override
    public void deleteByAchievementType(String achievementType) {
        Achievement existingAchievement = getExistingAchievementByType(achievementType);
        achievementRepository.delete(existingAchievement);
    }

    private boolean isNewAchievementTypeExisted(Achievement existingAchievement, String achievementType) {
        return !existingAchievement.getAchievementType().equals(achievementType)
                && achievementRepository.existsByAchievementType(achievementType);
    }

    private Achievement getExistingAchievementById(String achievementId) {
        return achievementRepository.findById(achievementId)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, MessageConstant.DATA_NOT_FOUND));
    }

    private Achievement getExistingAchievementByType(String achievementType) {
        return achievementRepository.findByAchievementType(achievementType)
                .orElseThrow(() -> new AppException(MessageCodeConstant.M003_NOT_FOUND, MessageConstant.DATA_NOT_FOUND));
    }


    @Override
    public PagingResponse<AchievementResponse> getAllAchievements(PagingRequest pagingRequest) {
        Pageable pageable = PageRequest.of(
                pagingRequest.getPage() - GlobalVariable.PAGE_SIZE_INDEX,
                pagingRequest.getSize(),
                PagingUtil.createSort(pagingRequest));
        
        Page<Achievement> achievementPage = achievementRepository.findAll(pageable);
        
        return PagingResponse.<AchievementResponse>builder()
                .content(achievementPage.getContent().stream()
                        .map(achievementMapper::toAchievementResponse)
                        .toList())
                .request(pagingRequest)
                .totalElement(achievementPage.getTotalElements())
                .build();
    }

    @Override
    public AchievementResponse getAchievementById(String id) {
        Achievement achievement = getExistingAchievementById(id);
        return achievementMapper.toAchievementResponse(achievement);
    }

}
