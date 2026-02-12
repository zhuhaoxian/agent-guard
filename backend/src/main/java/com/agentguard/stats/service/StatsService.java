package com.agentguard.stats.service;

import com.agentguard.stats.dto.AgentUsageRankDTO;
import com.agentguard.stats.dto.UsageTrendDTO;
import com.agentguard.stats.dto.StatsOverviewDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * 统计服务接口
 *
 * @author zhuhx
 */
public interface StatsService {

    /**
     * 获取使用统计概览
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 使用统计概览
     */
    StatsOverviewDTO getOverview(LocalDate startDate, LocalDate endDate);

    /**
     * 获取使用趋势
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 使用趋势列表
     */
    List<UsageTrendDTO> getTrends(LocalDate startDate, LocalDate endDate);

    /**
     * 获取Agent使用排行
     *
     * @param limit     限制数量
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return Agent使用排行列表
     */
    List<AgentUsageRankDTO> getTopAgents(int limit, LocalDate startDate, LocalDate endDate);

    /**
     * 获取Agent使用趋势（按日期和Agent分组，用于堆叠图）
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return Agent使用趋势列表
     */
    List<com.agentguard.stats.dto.AgentUsageTrendDTO> getAgentTrends(LocalDate startDate, LocalDate endDate);

    /**
     * 更新使用记录（根据日志数据）
     *
     * @param agentId     AgentID
     * @param model       模型
     * @param tokenInput  输入token数
     * @param tokenOutput 输出token数
     * @param isApiCall   是否为API调用
     */
    void updateUsageRecord(String agentId, String model, Integer tokenInput,
                          Integer tokenOutput, boolean isApiCall);
}
