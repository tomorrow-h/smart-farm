package com.api.smartfarm.dto.request.shared;

import com.api.smartfarm.common.constants.MessageConstant;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SearchRequest<T> {
    @Valid
    private PaginationRequest pagination;
    private List<SortRequest> sortedBy;
    @Size(max = 100, message = MessageConstant.KEY_WORD_TOO_LONG)
    private String searchedBy;
    private T filter;
}