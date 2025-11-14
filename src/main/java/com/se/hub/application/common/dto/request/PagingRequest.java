package com.se.hub.application.common.dto.request;

import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PagingRequest {
    @Min(value = 1)
    private int page;
    @Min(value = 1)
    private int size;

    private SortRequest sortRequest;

    public PagingRequest(int page, int size){
        this.page = page;
        this.size = size;
    }
}
