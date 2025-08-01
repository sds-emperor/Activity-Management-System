<template>
  <el-card class="data-statistics-card">
    <template #header>
      <div class="card-header">
        <span>数据统计面板</span>
      </div>
    </template>
    <div class="statistics-content">
      <el-row :gutter="20" class="data-cards">
        <el-col :span="8">
          <el-card shadow="hover">
            <div class="card-item">
              <el-icon :size="30" color="#409eff"><UserFilled /></el-icon>
              <div class="text-content">
                <div class="label">注册志愿者总数</div>
                <div class="value">{{ totalVolunteers }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover">
            <div class="card-item">
              <el-icon :size="30" color="#67c23a"><Operation /></el-icon>
              <div class="text-content">
                <div class="label">已发布活动总数</div>
                <div class="value">{{ totalActivities }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover">
            <div class="card-item">
              <el-icon :size="30" color="#e6a23c"><Checked /></el-icon>
              <div class="text-content">
                <div class="label">累计参与人次</div>
                <div class="value">{{ totalParticipations }}</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="chart-section">
        <el-col :span="12">
          <el-card shadow="hover">
            <template #header>
              <div class="card-header-chart">
                <span>活动类型分布</span>
              </div>
            </template>
            <div id="activityTypeChart" style="height: 300px;"></div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card shadow="hover">
            <template #header>
              <div class="card-header-chart">
                <span>每月活动发布趋势</span>
              </div>
            </template>
            <div id="monthlyActivityChart" style="height: 300px;"></div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { UserFilled, Operation, Checked } from '@element-plus/icons-vue';
// 假设引入 ECharts (如果已安装)
// import * as echarts from 'echarts';
// import type { EChartsOption } from 'echarts';

const totalVolunteers = ref(1200);
const totalActivities = ref(350);
const totalParticipations = ref(8500);

// 模拟图表数据
const activityTypeData = [
  { value: 335, name: '环保宣讲' },
  { value: 310, name: '社区清理' },
  { value: 234, name: '植树造林' },
  { value: 135, name: '野生动物保护' },
  { value: 1548, name: '其他' }
];

const monthlyActivityData = [
  { month: '一月', count: 20 },
  { month: '二月', count: 25 },
  { month: '三月', count: 30 },
  { month: '四月', count: 40 },
  { month: '五月', count: 35 },
  { month: '六月', count: 45 },
];

onMounted(() => {
  // 这里可以初始化 ECharts 图表
  // initActivityTypeChart();
  // initMonthlyActivityChart();
});

// 模拟活动类型分布图表初始化
const initActivityTypeChart = () => {
  // if (document.getElementById('activityTypeChart')) {
  //   const chartDom = document.getElementById('activityTypeChart')!;
  //   const myChart = echarts.init(chartDom);
  //   const option: EChartsOption = {
  //     tooltip: {
  //       trigger: 'item'
  //     },
  //     legend: {
  //       orient: 'vertical',
  //       left: 'left'
  //     },
  //     series: [
  //       {
  //         name: '活动类型',
  //         type: 'pie',
  //         radius: '50%',
  //         data: activityTypeData,
  //         emphasis: {
  //           itemStyle: {
  //             shadowBlur: 10,
  //             shadowOffsetX: 0,
  //             shadowColor: 'rgba(0, 0, 0, 0.5)'
  //           }
  //         }
  //       }
  //     ]
  //   };
  //   myChart.setOption(option);
  // }
};

// 模拟每月活动发布趋势图表初始化
const initMonthlyActivityChart = () => {
  // if (document.getElementById('monthlyActivityChart')) {
  //   const chartDom = document.getElementById('monthlyActivityChart')!;
  //   const myChart = echarts.init(chartDom);
  //   const option: EChartsOption = {
  //     tooltip: {
  //       trigger: 'axis',
  //       axisPointer: {
  //         type: 'shadow'
  //       }
  //     },
  //     xAxis: {
  //       type: 'category',
  //       data: monthlyActivityData.map(item => item.month)
  //     },
  //     yAxis: {
  //       type: 'value'
  //     },
  //     series: [
  //       {
  //         name: '活动数量',
  //         type: 'bar',
  //         data: monthlyActivityData.map(item => item.count)
  //       }
  //     ]
  //   };
  //   myChart.setOption(option);
  // }
};
</script>

<style scoped>
.data-statistics-card {
  margin: 20px;
  min-height: calc(100vh - 100px);
}

.card-header {
  font-size: 20px;
  font-weight: bold;
}

.data-cards {
  margin-bottom: 20px;
}

.card-item {
  display: flex;
  align-items: center;
  padding: 20px;
}

.card-item .el-icon {
  margin-right: 15px;
}

.text-content .label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 5px;
}

.text-content .value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.chart-section {
  margin-top: 20px;
}

.card-header-chart {
  font-size: 18px;
  font-weight: bold;
}
</style> 