package com.se.hub.application.common.utils;

import com.se.hub.application.common.constant.SortMessageConstant;
import com.se.hub.application.common.dto.request.PagingRequest;
import org.springframework.data.domain.Sort;
import org.springframework.util.StringUtils;

public class PagingUtil {
    public static Sort createSort(PagingRequest pagingRequest) {
        if (pagingRequest.getSortRequest() != null && StringUtils.hasText(pagingRequest.getSortRequest().getField())) {
            // Use field name as-is (camelCase for entity fields in HQL/JPQL)
            String field = pagingRequest.getSortRequest().getField();
            return Sort.by(
                    SortMessageConstant.SORT_DESC.equalsIgnoreCase(pagingRequest.getSortRequest().getDirection()) ?
                            Sort.Direction.DESC : Sort.Direction.ASC,
                    field
            );
        }
        return Sort.unsorted();
    }

    private PagingUtil() {
    }
}
