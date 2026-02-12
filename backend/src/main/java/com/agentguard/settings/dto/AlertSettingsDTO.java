package com.agentguard.settings.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 告警配置 DTO
 *
 * @author zhuhx
 */
@Data
@Schema(description = "告警配置")
public class AlertSettingsDTO {

    @Schema(description = "RPM告警是否启用")
    private Boolean rpmAlertEnabled;

    @Schema(description = "RPM告警阈值（每分钟请求数）")
    private Integer rpmThreshold;

    @Schema(description = "错误率告警是否启用")
    private Boolean errorRateAlertEnabled;

    @Schema(description = "错误率告警阈值（百分比，如10表示10%）")
    private Integer errorRateThreshold;

    @Schema(description = "错误率统计时间窗口（分钟）")
    private Integer errorRateWindow;

    @Schema(description = "审批提醒是否启用")
    private Boolean approvalReminderEnabled;

    @Schema(description = "审批提醒提前时间（分钟）")
    private Integer approvalReminderMinutes;

    @Schema(description = "审批记录过期时间（分钟）")
    private Integer approvalExpirationMinutes;

    @Schema(description = "RPM告警通知冷却时间（分钟）")
    private Integer rpmAlertCooldownMinutes;

    @Schema(description = "错误率告警通知冷却时间（分钟）")
    private Integer errorRateAlertCooldownMinutes;

    @Schema(description = "审批提醒通知冷却时间（分钟）")
    private Integer approvalReminderCooldownMinutes;
}
