package com.agentguard.stats.rpm.impl;

import com.agentguard.stats.mapper.UsageRecordMapper;
import com.agentguard.stats.rpm.RpmCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * RPM计算器实现类
 *
 * @author zhuhx
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RpmCalculatorImpl implements RpmCalculator {

    private final UsageRecordMapper usageRecordMapper;

    @Override
    public Double calculateAverageRpm(String agentId, LocalDateTime startTime, LocalDateTime endTime) {
        // 计算时间窗口（分钟数）
        long totalMinutes = ChronoUnit.MINUTES.between(startTime, endTime);
        if (totalMinutes == 0) {
            log.warn("时间窗口为0分钟，无法计算平均RPM");
            return 0.0;
        }

        // 统计时间窗口内的总请求数
        Long totalRequests = usageRecordMapper.countRequestsByTimeWindow(agentId, startTime, endTime);
        if (totalRequests == null || totalRequests == 0) {
            return 0.0;
        }

        // 计算平均RPM = 总请求数 / 时间窗口（分钟）
        double averageRpm = totalRequests.doubleValue() / totalMinutes;
        log.debug("计算平均RPM: agentId={}, 时间窗口={}分钟, 总请求数={}, 平均RPM={}",
                agentId, totalMinutes, totalRequests, averageRpm);

        return averageRpm;
    }

    @Override
    public Integer calculatePeakRpm(String agentId, LocalDateTime startTime, LocalDateTime endTime) {
        // 查询时间窗口内的峰值RPM（按分钟分组，取最大值）
        Integer peakRpm = usageRecordMapper.selectPeakRpmByMinute(agentId, startTime, endTime);
        if (peakRpm == null) {
            return 0;
        }

        log.debug("计算峰值RPM: agentId={}, 峰值RPM={}", agentId, peakRpm);
        return peakRpm;
    }
}
