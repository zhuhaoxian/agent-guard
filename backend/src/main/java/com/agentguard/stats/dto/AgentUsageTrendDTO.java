package com.agentguard.stats.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

/**
 * Agent使用趋势数据传输对象
 *
 * @author zhuhx
 */
@Data
@Schema(description = "Agent使用趋势")
public class AgentUsageTrendDTO {

    @Schema(description = "日期")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;

    @Schema(description = "AgentID")
    private String agentId;

    @Schema(description = "Agent名称")
    private String agentName;

    @Schema(description = "Token总数")
    private Long totalTokens;

    @Schema(description = "调用次数")
    private Integer apiCalls;
}
