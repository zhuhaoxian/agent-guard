package com.agentguard.stats.mapper;

import com.agentguard.stats.dto.AgentUsageRankDTO;
import com.agentguard.stats.dto.UsageTrendDTO;
import com.agentguard.stats.dto.StatsOverviewDTO;
import com.agentguard.stats.entity.UsageRecordDO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 使用记录数据访问层
 *
 * @author zhuhx
 */
@Mapper
public interface UsageRecordMapper extends BaseMapper<UsageRecordDO> {

    /**
     * 查询使用概览
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 使用概览
     */
    @Select("""
            SELECT
                COALESCE(SUM(token_input + token_output), 0) as totalTokens,
                COALESCE(SUM(token_input), 0) as tokenInput,
                COALESCE(SUM(token_output), 0) as tokenOutput,
                COALESCE(SUM(api_calls), 0) as totalCalls,
                COUNT(DISTINCT agent_id) as agentCount
            FROM usage_record
            WHERE date >= #{startDate} AND date <= #{endDate}
            """)
    StatsOverviewDTO selectOverview(@Param("startDate") LocalDate startDate,
                                    @Param("endDate") LocalDate endDate);

    /**
     * 查询使用趋势
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 使用趋势列表
     */
    @Select("""
            SELECT
                date,
                COALESCE(SUM(api_calls), 0) as apiCalls,
                COALESCE(SUM(token_input + token_output), 0) as totalTokens
            FROM usage_record
            WHERE date >= #{startDate} AND date <= #{endDate}
            GROUP BY date
            ORDER BY date ASC
            """)
    List<UsageTrendDTO> selectTrends(@Param("startDate") LocalDate startDate,
                                    @Param("endDate") LocalDate endDate);

    /**
     * 查询Agent使用排行
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param limit     限制数量
     * @return Agent使用排行列表
     */
    @Select("""
            SELECT
                ur.agent_id as agentId,
                a.name as agentName,
                COALESCE(SUM(ur.token_input + ur.token_output), 0) as totalTokens,
                COALESCE(SUM(ur.api_calls), 0) as apiCalls
            FROM usage_record ur
            LEFT JOIN agent a ON ur.agent_id = a.id
            WHERE ur.date >= #{startDate} AND ur.date <= #{endDate}
            GROUP BY ur.agent_id, a.name
            ORDER BY totalTokens DESC
            LIMIT #{limit}
            """)
    List<AgentUsageRankDTO> selectTopAgents(@Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate,
                                           @Param("limit") int limit);

    /**
     * 根据AgentID、日期、模型查询使用记录
     *
     * @param agentId AgentID
     * @param date    日期
     * @param model   模型
     * @return 使用记录
     */
    @Select("""
            SELECT * FROM usage_record
            WHERE agent_id = #{agentId} AND date = #{date} AND model = #{model}
            """)
    UsageRecordDO selectByAgentDateModel(@Param("agentId") String agentId,
                                        @Param("date") LocalDate date,
                                        @Param("model") String model);

    /**
     * 统计时间窗口内的请求总数（用于RPM计算）
     *
     * @param agentId   AgentID（null表示所有Agent）
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 请求总数
     */
    @Select("""
            SELECT COUNT(*) FROM agent_log
            WHERE created_at >= #{startTime} AND created_at <= #{endTime}
            AND (#{agentId} IS NULL OR agent_id = #{agentId})
            """)
    Long countRequestsByTimeWindow(@Param("agentId") String agentId,
                                   @Param("startTime") LocalDateTime startTime,
                                   @Param("endTime") LocalDateTime endTime);

    /**
     * 查询时间窗口内的峰值RPM（按分钟分组，取最大值）
     *
     * @param agentId   AgentID（null表示所有Agent）
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 峰值RPM
     */
    @Select("""
            SELECT COALESCE(MAX(minute_count), 0) as peakRpm
            FROM (
                SELECT COUNT(*) as minute_count
                FROM agent_log
                WHERE created_at >= #{startTime} AND created_at <= #{endTime}
                AND (#{agentId} IS NULL OR agent_id = #{agentId})
                GROUP BY DATE_FORMAT(created_at, '%Y-%m-%d %H:%i')
            ) as minute_stats
            """)
    Integer selectPeakRpmByMinute(@Param("agentId") String agentId,
                                  @Param("startTime") LocalDateTime startTime,
                                  @Param("endTime") LocalDateTime endTime);

    /**
     * 查询Agent使用趋势（按日期和Agent分组）
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return Agent使用趋势列表
     */
    @Select("""
            SELECT
                ur.date,
                ur.agent_id as agentId,
                a.name as agentName,
                COALESCE(SUM(ur.token_input + ur.token_output), 0) as totalTokens,
                COALESCE(SUM(ur.api_calls), 0) as apiCalls
            FROM usage_record ur
            LEFT JOIN agent a ON ur.agent_id = a.id
            WHERE ur.date >= #{startDate} AND ur.date <= #{endDate}
            GROUP BY ur.date, ur.agent_id, a.name
            ORDER BY ur.date ASC, totalTokens DESC
            """)
    List<com.agentguard.stats.dto.AgentUsageTrendDTO> selectAgentTrends(@Param("startDate") LocalDate startDate,
                                                                         @Param("endDate") LocalDate endDate);
}
