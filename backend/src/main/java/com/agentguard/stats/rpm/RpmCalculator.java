package com.agentguard.stats.rpm;

import java.time.LocalDateTime;

/**
 * RPM计算器接口
 *
 * @author zhuhx
 */
public interface RpmCalculator {

    /**
     * 计算平均RPM
     *
     * @param agentId   AgentID（null表示所有Agent）
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 平均RPM
     */
    Double calculateAverageRpm(String agentId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 计算峰值RPM（任意1分钟窗口内的最大请求数）
     *
     * @param agentId   AgentID（null表示所有Agent）
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 峰值RPM
     */
    Integer calculatePeakRpm(String agentId, LocalDateTime startTime, LocalDateTime endTime);
}
