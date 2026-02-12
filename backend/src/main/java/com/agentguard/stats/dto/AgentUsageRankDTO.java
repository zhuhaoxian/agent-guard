package com.agentguard.stats.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Agent使用排行数据传输对象
 *
 * @author zhuhx
 */
@Data
@Schema(description = "Agent使用排行")
public class AgentUsageRankDTO {

    @Schema(description = "AgentID")
    private String agentId;

    @Schema(description = "Agent名称")
    private String agentName;

    @Schema(description = "总Token数")
    private Long totalTokens;

    @Schema(description = "调用次数")
    private Integer apiCalls;

    @Schema(description = "平均RPM")
    private Double averageRpm;

    @Schema(description = "峰值RPM")
    private Integer peakRpm;

    @Schema(description = "排名")
    private Integer rank;
}
