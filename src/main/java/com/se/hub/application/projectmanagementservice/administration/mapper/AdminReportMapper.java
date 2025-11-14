package com.se.hub.application.projectmanagementservice.administration.mapper;

import com.se.hub.application.projectmanagementservice.administration.dto.response.AdminReportResponse;
import com.se.hub.application.projectmanagementservice.interactionmanagement.entity.Report;
import com.se.hub.application.projectmanagementservice.interactionmanagement.entity.ReportReason;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface AdminReportMapper {
    
    @Mapping(source = "reporter.id", target = "reporterId")
    @Mapping(source = "reporter.profile.email", target = "reporterUsername")
    @Mapping(source = "status", target = "status")
    @Mapping(target = "reasons", expression = "java(mapReasons(report.getReasons()))")
    AdminReportResponse toResponse(Report report);
    
    @Mapping(source = "reporter.id", target = "reporterId")
    @Mapping(source = "reporter.profile.email", target = "reporterUsername")
    @Mapping(source = "status", target = "status")
    @Mapping(target = "reasons", expression = "java(mapReasons(report.getReasons()))")
    List<AdminReportResponse> toListResponse(List<Report> reports);
    
    default List<String> mapReasons(Set<ReportReason> reasons) {
        if (reasons == null) {
            return List.of();
        }
        return reasons.stream()
                .map(ReportReason::getDescription)
                .collect(Collectors.toList());
    }
}
