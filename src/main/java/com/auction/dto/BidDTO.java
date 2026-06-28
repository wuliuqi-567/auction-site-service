package com.auction.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class BidDTO {
    @NotNull(message = "拍卖品ID不能为空")
    private Long itemId;
    @NotNull(message = "出价金额不能为空")
    private BigDecimal amount;
}
