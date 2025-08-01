<template>
  <el-card class="log-management-card">
    <template #header>
      <div class="card-header">
        <span>日志管理</span>
      </div>
    </template>

    <!-- 搜索表单 -->
    <div class="search-bar">
      <el-input placeholder="请输入日志内容" v-model="searchContent" clearable @keyup.enter="handleSearch" class="search-input"></el-input>
      <el-select v-model="searchLevel" placeholder="请选择日志级别" clearable class="search-select">
        <el-option label="INFO" value="INFO"></el-option>
        <el-option label="WARN" value="WARN"></el-option>
        <el-option label="ERROR" value="ERROR"></el-option>
      </el-select>
      <el-date-picker
        v-model="searchDateRange"
        type="daterange"
        range-separator="至"
        start-placeholder="开始日期"
        end-placeholder="结束日期"
        class="search-date-picker"
      ></el-date-picker>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="resetSearch">重置</el-button>
    </div>

    <!-- 日志表格 -->
    <el-table :data="logs" style="width: 100%" border stripe>
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="timestamp" label="时间" width="180"></el-table-column>
      <el-table-column prop="level" label="级别" width="100">
        <template #default="scope">
          <el-tag :type="getLogLevelType(scope.row.level)">{{ scope.row.level }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="content" label="内容" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column prop="source" label="来源" width="120"></el-table-column>
      <el-table-column label="操作" width="100">
        <template #default="scope">
          <el-button size="small" @click="handleViewDetails(scope.row)">详情</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="totalLogs"
        :page-sizes="[10, 20, 50, 100]"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      ></el-pagination>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { ElMessage } from 'element-plus';

interface LogEntry {
  id: number;
  timestamp: string;
  level: 'INFO' | 'WARN' | 'ERROR';
  content: string;
  source: string;
}

const logs = ref<LogEntry[]>([]);
const totalLogs = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 搜索相关数据
const searchContent = ref('');
const searchLevel = ref<LogEntry['level'] | ''>('');
const searchDateRange = ref<[Date, Date] | null>(null);

// 模拟数据获取函数
const fetchLogs = () => {
  // 实际应用中会调用后端接口，并根据 currentPage, pageSize, searchContent, searchLevel, searchDateRange 传递参数
  const mockData: LogEntry[] = Array.from({ length: 200 }, (_, i) => ({
    id: i + 1,
    timestamp: `2025-06-${(i % 28) + 1} 10:00:00`,
    level: ['INFO', 'WARN', 'ERROR'][i % 3] as LogEntry['level'],
    content: `这是第${i + 1}条日志内容。${i % 5 === 0 ? '发生了一个错误。' : ''}`,
    source: `模块${(i % 5) + 1}`,
  }));

  let filteredData = mockData;

  if (searchContent.value) {
    filteredData = filteredData.filter(log => log.content.includes(searchContent.value));
  }
  if (searchLevel.value) {
    filteredData = filteredData.filter(log => log.level === searchLevel.value);
  }
  if (searchDateRange.value && searchDateRange.value.length === 2) {
    const [startDate, endDate] = searchDateRange.value;
    filteredData = filteredData.filter(log => {
      const logDate = new Date(log.timestamp);
      return logDate >= startDate && logDate <= endDate;
    });
  }

  totalLogs.value = filteredData.length;
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  logs.value = filteredData.slice(start, end);
};

onMounted(() => {
  fetchLogs();
});

// 根据日志级别返回 Element Plus Tag 的类型
const getLogLevelType = (level: LogEntry['level']) => {
  switch (level) {
    case 'INFO': return 'success';
    case 'WARN': return 'warning';
    case 'ERROR': return 'danger';
    default: return '';
  }
};

// 搜索和重置
const handleSearch = () => {
  currentPage.value = 1;
  fetchLogs();
};

const resetSearch = () => {
  searchContent.value = '';
  searchLevel.value = '';
  searchDateRange.value = null;
  currentPage.value = 1;
  fetchLogs();
};

const handleViewDetails = (log: LogEntry) => {
  ElMessage.info(`查看日志详情: ${log.content}`);
  // 实际应用中可以打开一个模态框显示完整日志内容或跳转到详情页
};

// 分页事件
const handleSizeChange = (val: number) => {
  pageSize.value = val;
  fetchLogs();
};

const handleCurrentChange = (val: number) => {
  currentPage.value = val;
  fetchLogs();
};
</script>

<style scoped>
.log-management-card {
  margin: 20px;
  min-height: calc(100vh - 100px); /* 减去header和footer的大致高度 */
}

.card-header {
  font-size: 20px;
  font-weight: bold;
}

.search-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 20px;
}

.search-input,
.search-select,
.search-date-picker {
  flex: 1;
  min-width: 180px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 确保el-select在el-dialog中宽度正常 */
.el-dialog .el-select {
  width: 100%;
}
</style> 