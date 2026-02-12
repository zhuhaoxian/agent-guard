package com.agentguard.stats.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.agentguard.stats.dto.AgentUsageRankDTO;
import com.agentguard.stats.dto.UsageTrendDTO;
import com.agentguard.stats.dto.StatsOverviewDTO;
import com.agentguard.stats.entity.UsageRecordDO;
import com.agentguard.stats.mapper.UsageRecordMapper;
import com.agentguard.stats.rpm.RpmCalculator;
import com.agentguard.stats.service.StatsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 统计服务实现类
 *
 * @author zhuhx
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatsServiceImpl implements StatsService {

    private final UsageRecordMapper usageRecordMapper;
    private final RpmCalculator rpmCalculator;

    @Override
    public StatsOverviewDTO getOverview(LocalDate startDate, LocalDate endDate) {
        // 查询基础统计数据
        StatsOverviewDTO overview = usageRecordMapper.selectOverview(startDate, endDate);
        if (ObjectUtil.isNull(overview)) {
            overview = new StatsOverviewDTO();
            overview.setTotalTokens(0L);
            overview.setTokenInput(0L);
            overview.setTokenOutput(0L);
            overview.setTotalCalls(0);
            overview.setAgentCount(0);
        }

        // 计算RPM指标
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(LocalTime.MAX);

        // 计算平均RPM
        Double averageRpm = rpmCalculator.calculateAverageRpm(null, startTime, endTime);
        overview.setAverageRpm(averageRpm);

        // 计算峰值RPM
        Integer peakRpm = rpmCalculator.calculatePeakRpm(null, startTime, endTime);
        overview.setPeakRpm(peakRpm);

        // 计算当前RPM（最近1分钟）
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneMinuteAgo = now.minusMinutes(1);
        Double currentRpm = rpmCalculator.calculateAverageRpm(null, oneMinuteAgo, now);
        overview.setCurrentRpm(currentRpm);

        return overview;
    }

    @Override
    public List<UsageTrendDTO> getTrends(LocalDate startDate, LocalDate endDate) {
        // 查询基础趋势数据
        List<UsageTrendDTO> trends = usageRecordMapper.selectTrends(startDate, endDate);

        // 为每个趋势点计算RPM
        for (UsageTrendDTO trend : trends) {
            LocalDateTime dayStart = trend.getDate().atStartOfDay();
            LocalDateTime dayEnd = trend.getDate().atTime(LocalTime.MAX);

            // 计算当天的平均RPM
            Double averageRpm = rpmCalculator.calculateAverageRpm(null, dayStart, dayEnd);
            trend.setAverageRpm(averageRpm);

            // 计算当天的峰值RPM
            Integer peakRpm = rpmCalculator.calculatePeakRpm(null, dayStart, dayEnd);
            trend.setPeakRpm(peakRpm);
        }

        return trends;
    }

    @Override
    public List<AgentUsageRankDTO> getTopAgents(int limit, LocalDate startDate, LocalDate endDate) {
        // 查询基础排行数据
        List<AgentUsageRankDTO> ranks = usageRecordMapper.selectTopAgents(startDate, endDate, limit);

        // 为每个Agent计算RPM
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(LocalTime.MAX);

        for (AgentUsageRankDTO rank : ranks) {
            // 计算该Agent的平均RPM
            Double averageRpm = rpmCalculator.calculateAverageRpm(rank.getAgentId(), startTime, endTime);
            rank.setAverageRpm(averageRpm);

            // 计算该Agent的峰值RPM
            Integer peakRpm = rpmCalculator.calculatePeakRpm(rank.getAgentId(), startTime, endTime);
            rank.setPeakRpm(peakRpm);
        }

        // 设置排名
        AtomicInteger rankNum = new AtomicInteger(1);
        ranks.forEach(rank -> rank.setRank(rankNum.getAndIncrement()));

        return ranks;
    }

    @Override
    public List<com.agentguard.stats.dto.AgentUsageTrendDTO> getAgentTrends(LocalDate startDate, LocalDate endDate) {
        // 查询Agent使用趋势数据
        List<com.agentguard.stats.dto.AgentUsageTrendDTO> agentTrends = usageRecordMapper.selectAgentTrends(startDate, endDate);

        // 按日期分组，找出每天的Top 5 Agent
        java.util.Map<LocalDate, List<com.agentguard.stats.dto.AgentUsageTrendDTO>> trendsByDate = agentTrends.stream()
                .collect(java.util.stream.Collectors.groupingBy(com.agentguard.stats.dto.AgentUsageTrendDTO::getDate));

        // 找出整个时间段内的Top 5 Agent（按总token排序）
        java.util.Map<String, Long> agentTotalTokens = new java.util.HashMap<>();
        agentTrends.forEach(trend -> {
            agentTotalTokens.merge(trend.getAgentId(), trend.getTotalTokens(), Long::sum);
        });

        java.util.Set<String> top5AgentIds = agentTotalTokens.entrySet().stream()
                .sorted(java.util.Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(5)
                .map(java.util.Map.Entry::getKey)
                .collect(java.util.stream.Collectors.toSet());

        // 重新组织数据：Top 5 Agent单独显示，其他合并为"其他"
        List<com.agentguard.stats.dto.AgentUsageTrendDTO> result = new java.util.ArrayList<>();

        trendsByDate.forEach((date, trends) -> {
            // 添加Top 5 Agent的数据
            trends.stream()
                    .filter(trend -> top5AgentIds.contains(trend.getAgentId()))
                    .forEach(result::add);

            // 合并其他Agent的数据为"其他"
            List<com.agentguard.stats.dto.AgentUsageTrendDTO> otherTrends = trends.stream()
                    .filter(trend -> !top5AgentIds.contains(trend.getAgentId()))
                    .toList();

            if (!otherTrends.isEmpty()) {
                com.agentguard.stats.dto.AgentUsageTrendDTO otherTrend = new com.agentguard.stats.dto.AgentUsageTrendDTO();
                otherTrend.setDate(date);
                otherTrend.setAgentId("others");
                otherTrend.setAgentName("其他");
                otherTrend.setTotalTokens(otherTrends.stream()
                        .mapToLong(com.agentguard.stats.dto.AgentUsageTrendDTO::getTotalTokens)
                        .sum());
                otherTrend.setApiCalls(otherTrends.stream()
                        .mapToInt(com.agentguard.stats.dto.AgentUsageTrendDTO::getApiCalls)
                        .sum());
                result.add(otherTrend);
            }
        });

        // 按日期排序
        result.sort(java.util.Comparator.comparing(com.agentguard.stats.dto.AgentUsageTrendDTO::getDate));

        return result;
    }

    @Override
    @Transactional
    public void updateUsageRecord(String agentId, String model, Integer tokenInput,
                                  Integer tokenOutput, boolean isApiCall) {
        LocalDate today = LocalDate.now();
        String modelKey = ObjectUtil.isNull(model) ? "unknown" : model;

        // 查询当天该Agent该模型的使用记录
        UsageRecordDO existingRecord = usageRecordMapper.selectByAgentDateModel(agentId, today, modelKey);

        if (ObjectUtil.isNull(existingRecord)) {
            // 创建新记录
            UsageRecordDO newRecord = new UsageRecordDO();
            newRecord.setAgentId(agentId);
            newRecord.setDate(today);
            newRecord.setModel(modelKey);
            newRecord.setTokenInput(ObjectUtil.isNull(tokenInput) ? 0L : tokenInput.longValue());
            newRecord.setTokenOutput(ObjectUtil.isNull(tokenOutput) ? 0L : tokenOutput.longValue());
            newRecord.setApiCalls(isApiCall ? 1 : 0);
            usageRecordMapper.insert(newRecord);
            log.debug("创建新的使用记录: agentId={}, model={}, tokenInput={}, tokenOutput={}",
                    agentId, modelKey, tokenInput, tokenOutput);
        } else {
            // 更新现有记录
            existingRecord.setTokenInput(existingRecord.getTokenInput() +
                    (ObjectUtil.isNull(tokenInput) ? 0L : tokenInput.longValue()));
            existingRecord.setTokenOutput(existingRecord.getTokenOutput() +
                    (ObjectUtil.isNull(tokenOutput) ? 0L : tokenOutput.longValue()));
            existingRecord.setApiCalls(existingRecord.getApiCalls() + (isApiCall ? 1 : 0));
            usageRecordMapper.updateById(existingRecord);
            log.debug("更新使用记录: agentId={}, model={}, 累计tokenInput={}, 累计tokenOutput={}",
                    agentId, modelKey, existingRecord.getTokenInput(), existingRecord.getTokenOutput());
        }
    }
}
