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
        log.info("开始计算平均RPM: agentId={}, startTime={}, endTime={}", agentId, startTime, endTime);

        // 计算时间窗口（分钟数）
        long totalMinutes = ChronoUnit.MINUTES.between(startTime, endTime);
        log.info("时间窗口: {} 分钟", totalMinutes);

        if (totalMinutes == 0) {
            log.warn("时间窗口为0分钟，无法计算平均RPM");
            return 0.0;
        }

        // 统计时间窗口内的总请求数
        Long totalRequests = usageRecordMapper.countRequestsByTimeWindow(agentId, startTime, endTime);
        log.info("查询到的总请求数: {}", totalRequests);

        if (totalRequests == null || totalRequests == 0) {
            log.info("时间窗口内没有请求记录，返回RPM=0");
            return 0.0;
        }

        // 计算平均RPM = 总请求数 / 时间窗口（分钟）
        double averageRpm = totalRequests.doubleValue() / totalMinutes;
        log.info("计算平均RPM: agentId={}, 时间窗口={}分钟, 总请求数={}, 平均RPM={}",
                agentId, totalMinutes, totalRequests, averageRpm);

        return averageRpm;
    }

    @Override
    public Integer calculatePeakRpm(String agentId, LocalDateTime startTime, LocalDateTime endTime) {
        log.info("开始计算峰值RPM: agentId={}, startTime={}, endTime={}", agentId, startTime, endTime);

        // 查询时间窗口内的峰值RPM（按分钟分组，取最大值）
        Integer peakRpm = usageRecordMapper.selectPeakRpmByMinute(agentId, startTime, endTime);
        log.info("查询到的峰值RPM: {}", peakRpm);

        if (peakRpm == null) {
            log.info("时间窗口内没有峰值RPM数据，返回0");
            return 0;
        }

        log.info("计算峰值RPM: agentId={}, 峰值RPM={}", agentId, peakRpm);
        return peakRpm;
    }
}
