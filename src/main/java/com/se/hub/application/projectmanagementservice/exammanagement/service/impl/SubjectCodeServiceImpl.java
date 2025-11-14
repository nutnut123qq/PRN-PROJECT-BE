package com.se.hub.application.projectmanagementservice.exammanagement.service.impl;

import com.se.hub.application.common.constant.MessageCodeConstant;
import com.se.hub.application.common.exception.AppException;
import com.se.hub.application.projectmanagementservice.exammanagement.constant.SubjectCodeMessageConstant;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.request.CreateSubjectCodeRequest;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.request.UpdateSubjectCodeRequest;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.SubjectCodeResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.dto.response.ExamResponse;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.Exam;
import com.se.hub.application.projectmanagementservice.exammanagement.entity.SubjectCode;
import com.se.hub.application.projectmanagementservice.exammanagement.mapper.SubjectCodeMapper;
import com.se.hub.application.projectmanagementservice.exammanagement.mapper.ExamMapper;
import com.se.hub.application.projectmanagementservice.exammanagement.repository.SubjectCodeRepository;
import com.se.hub.application.projectmanagementservice.exammanagement.repository.ExamRepository;
import com.se.hub.application.projectmanagementservice.exammanagement.service.SubjectCodeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * SubjectCode Service Implementation.
 * 
 * Virtual Thread Best Practice: All methods use synchronous blocking I/O operations.
 * Virtual threads automatically yield during database queries, enabling high concurrency
 * without blocking platform threads.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SubjectCodeServiceImpl implements SubjectCodeService {

    private final SubjectCodeRepository subjectCodeRepository;
    private final ExamRepository examRepository;
    private final SubjectCodeMapper subjectCodeMapper;
    private final ExamMapper examMapper;

    /**
     * Create a new SubjectCode.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operations.
     * Virtual thread yields during database queries.
     */
    @Override
    @Transactional
    public SubjectCodeResponse createSubjectCode(CreateSubjectCodeRequest request) {
        // Blocking I/O - virtual thread yields here
        // Check if code already exists
        if (subjectCodeRepository.existsByCode(request.getCode())) {
            throw new AppException(
                    MessageCodeConstant.M004_DUPLICATE,
                    SubjectCodeMessageConstant.SUBJECT_CODE_ALREADY_EXISTS
            );
        }

        // Create new SubjectCode
        SubjectCode subjectCode = new SubjectCode();
        subjectCode.setCode(request.getCode());
        subjectCode.setSemester(request.getSemester());
        subjectCode.setMajor(request.getMajor());

        // Blocking I/O - virtual thread yields here
        SubjectCode savedSubjectCode = subjectCodeRepository.save(subjectCode);
        return subjectCodeMapper.toSubjectCodeResponse(savedSubjectCode);
    }

    /**
     * Update an existing SubjectCode.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operations.
     * Virtual thread yields during database queries.
     */
    @Override
    @Transactional
    public SubjectCodeResponse updateSubjectCode(String id, UpdateSubjectCodeRequest request) {
        // Blocking I/O - virtual thread yields here
        SubjectCode subjectCode = subjectCodeRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        SubjectCodeMessageConstant.SUBJECT_CODE_NOT_FOUND
                ));

        // Check if new code already exists (excluding current SubjectCode)
        if (request.getCode() != null && !subjectCode.getCode().equals(request.getCode()) && 
            subjectCodeRepository.existsByCode(request.getCode())) {
            throw new AppException(
                    MessageCodeConstant.M004_DUPLICATE,
                    SubjectCodeMessageConstant.SUBJECT_CODE_ALREADY_EXISTS
            );
        }

        // Update fields
        if (request.getCode() != null) {
            subjectCode.setCode(request.getCode());
        }
        if (request.getSemester() != null) {
            subjectCode.setSemester(request.getSemester());
        }
        if (request.getMajor() != null) {
            subjectCode.setMajor(request.getMajor());
        }

        // Blocking I/O - virtual thread yields here
        SubjectCode updatedSubjectCode = subjectCodeRepository.save(subjectCode);
        return subjectCodeMapper.toSubjectCodeResponse(updatedSubjectCode);
    }

    /**
     * Delete a SubjectCode.
     * Throws exception if SubjectCode has associated exams.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operations.
     * Virtual thread yields during database queries.
     */
    @Override
    @Transactional
    public void deleteSubjectCode(String id) {
        // Blocking I/O - virtual thread yields here
        SubjectCode subjectCode = subjectCodeRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        SubjectCodeMessageConstant.SUBJECT_CODE_NOT_FOUND
                ));

        // Check if SubjectCode has associated exams
        // Blocking I/O - virtual thread yields here
        long examCount = examRepository.countBySubjectCodeId(id);
        if (examCount > 0) {
            throw new AppException(
                    MessageCodeConstant.M008_BAD_REQUEST,
                    SubjectCodeMessageConstant.SUBJECT_CODE_CANNOT_BE_DELETED
            );
        }

        // Blocking I/O - virtual thread yields here
        subjectCodeRepository.delete(subjectCode);
    }

    /**
     * Get SubjectCode by ID.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     * Virtual thread yields during database query.
     */
    @Override
    @Transactional(readOnly = true)
    public SubjectCodeResponse getSubjectCodeById(String id) {
        // Blocking I/O - virtual thread yields here
        SubjectCode subjectCode = subjectCodeRepository.findById(id)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        SubjectCodeMessageConstant.SUBJECT_CODE_NOT_FOUND
                ));

        return subjectCodeMapper.toSubjectCodeResponse(subjectCode);
    }

    /**
     * Get SubjectCodes filtered by semester and major.
     * Both parameters are optional - if null, filter is not applied.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     * Virtual thread yields during database query.
     */
    @Override
    @Transactional(readOnly = true)
    public List<SubjectCodeResponse> getSubjectCodesBySemesterAndMajor(String semester, String major) {
        List<SubjectCode> subjectCodes;

        // Blocking I/O - virtual thread yields here
        if (semester != null && major != null) {
            subjectCodes = subjectCodeRepository.findBySemesterAndMajor(semester, major);
        } else if (semester != null) {
            subjectCodes = subjectCodeRepository.findBySemester(semester);
        } else if (major != null) {
            subjectCodes = subjectCodeRepository.findByMajor(major);
        } else {
            subjectCodes = subjectCodeRepository.findAll();
        }

        return subjectCodeMapper.toListSubjectCodeResponse(subjectCodes);
    }

    /**
     * Get all Exams associated with a SubjectCode.
     * 
     * Virtual Thread Best Practice: Synchronous blocking I/O operation.
     * Virtual thread yields during database query.
     */
    @Override
    @Transactional(readOnly = true)
    public List<ExamResponse> getExamsBySubjectCodeId(String subjectCodeId) {
        // Blocking I/O - virtual thread yields here
        // Validate SubjectCode exists (throws exception if not found)
        subjectCodeRepository.findById(subjectCodeId)
                .orElseThrow(() -> new AppException(
                        MessageCodeConstant.M003_NOT_FOUND,
                        SubjectCodeMessageConstant.SUBJECT_CODE_NOT_FOUND
                ));

        log.info("[SubjectCodeService.getExamsBySubjectCodeId] Request - subjectCodeId: {}", subjectCodeId);
        
        // Blocking I/O - virtual thread yields here (only approved exams)
        List<Exam> exams = examRepository.findBySubjectCodeId(subjectCodeId);
        
        log.info("[SubjectCodeService.getExamsBySubjectCodeId] Repository returned {} exams", exams.size());

        return examMapper.toListExamResponse(exams);
    }
}


