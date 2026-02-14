package com.agentguard.alert.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通知渠道接收人信息
 *
 * @author zhuhx
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "通知渠道接收人信息")
public class ChannelRecipientDTO {

    @Schema(description = "通知渠道类型：EMAIL/WEBHOOK/DINGTALK/WECOM")
    private String channelType;

    @Schema(description = "通知渠道名称")
    private String channelName;

    @Schema(description = "接收人/目标地址")
    private String recipient;
}
