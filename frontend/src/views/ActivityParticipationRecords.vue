<template>
  <el-card class="participation-records-card">
    <template #header>
      <div class="card-header">
        <span>活动参与记录</span>
      </div>
    </template>

    <!-- 搜索表单 -->
    <div class="search-bar">
      <el-input placeholder="请输入志愿者姓名" v-model="searchVolunteerName" clearable @keyup.enter="handleSearch" class="search-input"></el-input>
      <el-input placeholder="请输入活动名称" v-model="searchActivityName" clearable @keyup.enter="handleSearch" class="search-input"></el-input>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="resetSearch">重置</el-button>
    </div>

    <!-- 参与记录表格 -->
    <el-table :data="records" style="width: 100%" border stripe>
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="volunteerName" label="志愿者姓名"></el-table-column>
      <el-table-column prop="activityName" label="活动名称"></el-table-column>
      <el-table-column prop="participationDate" label="参与日期" width="120"></el-table-column>
      <el-table-column prop="score" label="积分" width="80"></el-table-column>
      <el-table-column prop="comment" label="备注"></el-table-column>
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
        :total="totalRecords"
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

interface ActivityRecord {
  id: number;
  volunteerName: string;
  activityName: string;
  participationDate: string;
  score: number;
  comment: string;
}

const records = ref<ActivityRecord[]>([]);
const totalRecords = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 搜索相关数据
const searchVolunteerName = ref('');
const searchActivityName = ref('');

// 模拟数据获取函数
const fetchRecords = () => {
  // 实际应用中会调用后端接口，并根据 currentPage, pageSize, searchVolunteerName, searchActivityName 传递参数
  const mockData: ActivityRecord[] = Array.from({ length: 120 }, (_, i) => ({
    id: i + 1,
    volunteerName: `志愿者${(i % 30) + 1}`,
    activityName: `环保活动${(i % 15) + 1}`,
    participationDate: `2025-0${(i % 6) + 1}-${(i % 28) + 1}`,
    score: Math.floor(Math.random() * 50) + 10,
    comment: i % 5 === 0 ? '表现优秀，积极配合' : ''
  }));

  let filteredData = mockData;

  if (searchVolunteerName.value) {
    filteredData = filteredData.filter(r => r.volunteerName.includes(searchVolunteerName.value));
  }
  if (searchActivityName.value) {
    filteredData = filteredData.filter(r => r.activityName.includes(searchActivityName.value));
  }

  totalRecords.value = filteredData.length;
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  records.value = filteredData.slice(start, end);
};

onMounted(() => {
  fetchRecords();
});

// 搜索和重置
const handleSearch = () => {
  currentPage.value = 1;
  fetchRecords();
};

const resetSearch = () => {
  searchVolunteerName.value = '';
  searchActivityName.value = '';
  currentPage.value = 1;
  fetchRecords();
};

const handleViewDetails = (record: ActivityRecord) => {
  ElMessage.info(`查看记录详情: ${record.volunteerName} 参与 ${record.activityName}`);
  // 实际应用中可以跳转到详情页或打开一个详情模态框
};

// 分页事件
const handleSizeChange = (val: number) => {
  pageSize.value = val;
  fetchRecords();
};

const handleCurrentChange = (val: number) => {
  currentPage.value = val;
  fetchRecords();
};
</script>

<style scoped>
.participation-records-card {
  margin: 20px;
  min-height: calc(100vh - 100px); /* 减去header和footer的大致高度 */
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 20px;
}

.search-input {
  flex: 1;
  min-width: 180px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style> 