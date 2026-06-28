package com.auction.dto;

import lombok.Data;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ItemDTO {
    @NotBlank(message = "标题不能为空")
    private String title;
    private String description;
    private String images;
    private Long categoryId;
    @NotNull(message = "起拍价不能为空")
    @DecimalMin(value = "0.01", message = "起拍价必须大于0")
    private BigDecimal startPrice;
    private BigDecimal reservePrice;
    private BigDecimal bidIncrement;
    private BigDecimal deposit;
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;
}
