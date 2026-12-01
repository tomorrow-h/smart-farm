package com.api.smartfarm.dto.request.shared;

import com.api.smartfarm.common.constants.MessageConstant;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaginationRequest {
    @Min(value = 0, message = MessageConstant.PAGE_MIN)
    private int page;

    @Max(value = 100, message = MessageConstant.PAGE_SIZE_MAX)
    private int pageSize;

    public Pageable toPageable() {
        return PageRequest.of(page, pageSize);
    }
}