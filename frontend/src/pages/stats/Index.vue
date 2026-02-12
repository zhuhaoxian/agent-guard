<script setup lang="ts">
/**
 * 使用统计页面
 *
 * @author zhuhx
 */
import { ref, onMounted, watch } from 'vue'
import * as echarts from 'echarts'
import { getStatsOverview, getUsageTrends, getTopAgents } from '@/api/stats'
import type { StatsOverview, UsageTrend, AgentUsageRank } from '@/types/stats'

// 日期范围
const dateRange = ref<[Date, Date] | null>(null)

// 数据状态
const loading = ref(false)
const overview = ref<StatsOverview | null>(null)
const trends = ref<UsageTrend[]>([])
const topAgents = ref<AgentUsageRank[]>([])

// 图表实例
let chartInstance: echarts.ECharts | null = null
const chartRef = ref<HTMLDivElement | null>(null)

// 格式化日期为 yyyy-MM-dd
const formatDate = (date: Date): string => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// 获取查询参数
const getQueryParams = () => {
  if (dateRange.value && dateRange.value[0] && dateRange.value[1]) {
    return {
      startDate: formatDate(dateRange.value[0]),
      endDate: formatDate(dateRange.value[1])
    }
  }
  // 默认最近30天
  const endDate = new Date()
  const startDate = new Date()
  startDate.setDate(startDate.getDate() - 30)
  return {
    startDate: formatDate(startDate),
    endDate: formatDate(endDate)
  }
}

// 加载使用统计概览
const loadOverview = async () => {
  try {
    const params = getQueryParams()
    overview.value = await getStatsOverview(params)
  } catch (error) {
    console.error('加载使用统计概览失败:', error)
  }
}

// 加载使用趋势
const loadTrends = async () => {
  try {
    const params = getQueryParams()
    trends.value = await getUsageTrends(params)
    renderChart()
  } catch (error) {
    console.error('加载使用趋势失败:', error)
  }
}

// 加载 TOP Agent
const loadTopAgents = async () => {
  try {
    const params = { ...getQueryParams(), limit: 10 }
    topAgents.value = await getTopAgents(params)
  } catch (error) {
    console.error('加载TOP Agent失败:', error)
  }
}

// 加载所有数据
const loadAllData = async () => {
  loading.value = true
  try {
    await Promise.all([
      loadOverview(),
      loadTrends(),
      loadTopAgents()
    ])
  } finally {
    loading.value = false
  }
}

// 渲染图表
const renderChart = () => {
  if (!chartRef.value) return

  if (!chartInstance) {
    chartInstance = echarts.init(chartRef.value)
  }

  const dates = trends.value.map(item => item.date)
  const tokens = trends.value.map(item => item.totalTokens)
  const apiCalls = trends.value.map(item => item.apiCalls)
  const avgRpm = trends.value.map(item => item.averageRpm || 0)
  const peakRpm = trends.value.map(item => item.peakRpm || 0)

  const option: echarts.EChartsOption = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['Token 使用量', '调用次数', '平均 RPM', '峰值 RPM']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates
    },
    yAxis: [
      {
        type: 'value',
        name: 'Token/调用次数',
        position: 'left',
        axisLabel: {
          formatter: (value: number) => {
            if (value >= 1000000) return (value / 1000000).toFixed(1) + 'M'
            if (value >= 1000) return (value / 1000).toFixed(1) + 'K'
            return value.toString()
          }
        }
      },
      {
        type: 'value',
        name: 'RPM',
        position: 'right',
        axisLabel: {
          formatter: '{value}'
        }
      }
    ],
    series: [
      {
        name: 'Token 使用量',
        type: 'line',
        smooth: true,
        data: tokens,
        itemStyle: {
          color: '#67c23a'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
          ])
        }
      },
      {
        name: '调用次数',
        type: 'bar',
        data: apiCalls,
        itemStyle: {
          color: '#409eff'
        }
      },
      {
        name: '平均 RPM',
        type: 'line',
        smooth: true,
        yAxisIndex: 1,
        data: avgRpm,
        itemStyle: {
          color: '#e6a23c'
        }
      },
      {
        name: '峰值 RPM',
        type: 'line',
        smooth: true,
        yAxisIndex: 1,
        data: peakRpm,
        itemStyle: {
          color: '#f56c6c'
        },
        lineStyle: {
          type: 'dashed'
        }
      }
    ]
  }

  chartInstance.setOption(option)
}

// 格式化数字
const formatNumber = (num: number): string => {
  if (num >= 1000000) return (num / 1000000).toFixed(2) + 'M'
  if (num >= 1000) return (num / 1000).toFixed(2) + 'K'
  return num.toLocaleString()
}

// 格式化RPM
const formatRpm = (rpm: number): string => {
  return rpm.toFixed(1)
}

// 监听日期范围变化
watch(dateRange, () => {
  loadOverview()
  loadTrends()
  loadTopAgents()
})

// 窗口大小变化时重新渲染图表
const handleResize = () => {
  chartInstance?.resize()
}

onMounted(() => {
  loadAllData()
  window.addEventListener('resize', handleResize)
})
</script>

<template>
  <div class="stats-page" v-loading="loading">
    <!-- 使用统计概览卡片 -->
    <el-row :gutter="20" class="overview-row">
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="overview-card" shadow="hover">
          <div class="overview-icon" style="background: linear-gradient(135deg, #67c23a, #85ce61)">
            <el-icon size="24"><Coin /></el-icon>
          </div>
          <div class="overview-content">
            <div class="overview-label">总 Token</div>
            <div class="overview-value">{{ formatNumber(overview?.totalTokens || 0) }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="overview-card" shadow="hover">
          <div class="overview-icon" style="background: linear-gradient(135deg, #409eff, #66b1ff)">
            <el-icon size="24"><Connection /></el-icon>
          </div>
          <div class="overview-content">
            <div class="overview-label">总调用次数</div>
            <div class="overview-value">{{ formatNumber(overview?.totalCalls || 0) }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="overview-card" shadow="hover">
          <div class="overview-icon" style="background: linear-gradient(135deg, #e6a23c, #f0c78a)">
            <el-icon size="24"><TrendCharts /></el-icon>
          </div>
          <div class="overview-content">
            <div class="overview-label">平均 RPM</div>
            <div class="overview-value">{{ formatRpm(overview?.averageRpm || 0) }}</div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <el-card class="overview-card" shadow="hover">
          <div class="overview-icon" style="background: linear-gradient(135deg, #f56c6c, #f89898)">
            <el-icon size="24"><Lightning /></el-icon>
          </div>
          <div class="overview-content">
            <div class="overview-label">峰值 RPM</div>
            <div class="overview-value">{{ overview?.peakRpm || 0 }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 使用趋势图表 -->
    <el-card class="chart-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>使用趋势</span>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            size="default"
            value-format="YYYY-MM-DD"
            :shortcuts="[
              { text: '最近7天', value: () => { const end = new Date(); const start = new Date(); start.setDate(start.getDate() - 7); return [start, end] } },
              { text: '最近30天', value: () => { const end = new Date(); const start = new Date(); start.setDate(start.getDate() - 30); return [start, end] } },
              { text: '本月', value: () => { const end = new Date(); const start = new Date(end.getFullYear(), end.getMonth(), 1); return [start, end] } }
            ]"
          />
        </div>
      </template>
      <div ref="chartRef" class="chart-container"></div>
    </el-card>

    <!-- TOP Agent 排行 -->
    <el-card class="rank-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span>TOP Agent 使用排行</span>
        </div>
      </template>
      <el-table :data="topAgents" stripe>
        <el-table-column label="排名" width="80" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.rank === 1" type="danger" effect="dark" round>{{ row.rank }}</el-tag>
            <el-tag v-else-if="row.rank === 2" type="warning" effect="dark" round>{{ row.rank }}</el-tag>
            <el-tag v-else-if="row.rank === 3" type="success" effect="dark" round>{{ row.rank }}</el-tag>
            <span v-else>{{ row.rank }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="agentName" label="Agent 名称" min-width="150" />
        <el-table-column label="Token 使用量" min-width="120" align="right">
          <template #default="{ row }">
            {{ formatNumber(row.totalTokens) }}
          </template>
        </el-table-column>
        <el-table-column label="调用次数" min-width="100" align="right">
          <template #default="{ row }">
            {{ formatNumber(row.apiCalls) }}
          </template>
        </el-table-column>
        <el-table-column label="平均 RPM" min-width="100" align="right">
          <template #default="{ row }">
            {{ formatRpm(row.averageRpm || 0) }}
          </template>
        </el-table-column>
        <el-table-column label="峰值 RPM" min-width="100" align="right">
          <template #default="{ row }">
            {{ row.peakRpm || 0 }}
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="topAgents.length === 0" description="暂无数据" />
    </el-card>
  </div>
</template>

<style scoped>
.overview-row {
  margin-bottom: 20px;
}

.overview-card {
  display: flex;
  align-items: center;
  padding: 20px;
  margin-bottom: 20px;
  border-radius: 12px;
  overflow: hidden;
}

.overview-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  width: 100%;
  padding: 20px;
}

.overview-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-right: 16px;
  flex-shrink: 0;
}

.overview-content {
  flex: 1;
}

.overview-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.overview-value {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-card {
  margin-bottom: 20px;
  border-radius: 12px;
  overflow: hidden;
}

.chart-card :deep(.el-card__header) {
  border-radius: 12px 12px 0 0;
}

.chart-container {
  height: 350px;
  width: 100%;
}

.rank-card {
  margin-bottom: 20px;
  border-radius: 12px;
  overflow: hidden;
}

.rank-card :deep(.el-card__header) {
  border-radius: 12px 12px 0 0;
}
</style>
