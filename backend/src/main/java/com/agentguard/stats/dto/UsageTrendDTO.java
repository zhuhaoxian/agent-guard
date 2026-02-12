package com.agentguard.stats.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * 使用趋势数据传输对象
 *
 * @author zhuhx
 */
@Data
@Schema(description = "使用趋势")
public class UsageTrendDTO {

    @Schema(description = "日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @Schema(description = "调用次数")
    private Integer apiCalls;

    @Schema(description = "Token总数")
    private Long totalTokens;

    @Schema(description = "平均RPM")
    private Double averageRpm;

    @Schema(description = "峰值RPM")
    private Integer peakRpm;
}
