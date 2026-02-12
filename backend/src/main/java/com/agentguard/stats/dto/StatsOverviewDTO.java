package com.agentguard.stats.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 使用统计概览数据传输对象
 *
 * @author zhuhx
 */
@Data
@Schema(description = "使用统计概览")
public class StatsOverviewDTO {

    @Schema(description = "总Token数")
    private Long totalTokens;

    @Schema(description = "输入Token数")
    private Long tokenInput;

    @Schema(description = "输出Token数")
    private Long tokenOutput;

    @Schema(description = "总调用次数")
    private Integer totalCalls;

    @Schema(description = "Agent数量")
    private Integer agentCount;

    @Schema(description = "平均RPM")
    private Double averageRpm;

    @Schema(description = "峰值RPM")
    private Integer peakRpm;

    @Schema(description = "当前RPM")
    private Double currentRpm;
}
