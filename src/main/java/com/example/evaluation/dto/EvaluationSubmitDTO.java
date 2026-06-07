package com.example.evaluation.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class EvaluationSubmitDTO {
    @NotNull(message = "商品ID不能为空")
    private Long productId;

    @NotNull(message = "星级评分不能为空")
    @Min(1) @Max(5)
    private Integer starScore;

    @Size(max = 2000, message = "评价内容不能超过2000字")
    private String content;

    /** 图片URL列表, 逗号分隔 */
    private String imgUrls;
}
