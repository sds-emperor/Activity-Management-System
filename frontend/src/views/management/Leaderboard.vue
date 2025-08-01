<template>
  <el-card class="leaderboard-card">
    <template #header>
      <div class="card-header">
        <span>志愿者积分排行榜</span>
      </div>
    </template>

    <!-- 搜索和筛选区域 -->
    <div class="search-bar">
      <el-input
        placeholder="按志愿者姓名搜索"
        v-model="searchName"
        clearable
        @keyup.enter="handleSearch"
        class="search-input"
      ></el-input>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="resetSearch">重置</el-button>
    </div>

    <!-- 排行榜表格 -->
    <el-table :data="leaderboardData" style="width: 100%" border stripe>
      <el-table-column prop="rank" label="排名" width="80"></el-table-column>
      <el-table-column prop="name" label="志愿者姓名"></el-table-column>
      <el-table-column prop="points" label="积分" sortable></el-table-column>
      <el-table-column prop="activitiesCount" label="参与活动数"></el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="totalVolunteers"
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
import { ref, reactive, onMounted, computed } from 'vue';
import { ElMessage } from 'element-plus';

interface Volunteer {
  id: number;
  name: string;
  points: number;
  activitiesCount: number;
}

const allVolunteers = ref<Volunteer[]>([]);
const searchName = ref('');
const currentPage = ref(1);
const pageSize = ref(10);

// 模拟生成数据
const generateMockVolunteers = (count: number): Volunteer[] => {
  return Array.from({ length: count }, (_, i) => ({
    id: i + 1,
    name: `志愿者${i + 1}`,
    points: Math.floor(Math.random() * 1000) + 100,
    activitiesCount: Math.floor(Math.random() * 20) + 1,
  }));
};

onMounted(() => {
  allVolunteers.value = generateMockVolunteers(100);
  fetchLeaderboardData();
});

// 筛选和排序数据
const filteredVolunteers = computed(() => {
  let data = allVolunteers.value;

  if (searchName.value) {
    data = data.filter(v => v.name.includes(searchName.value));
  }

  // 按照积分降序排序
  data.sort((a, b) => b.points - a.points);

  return data;
});

const totalVolunteers = computed(() => filteredVolunteers.value.length);

const leaderboardData = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredVolunteers.value.slice(start, end).map((v, index) => ({ ...v, rank: start + index + 1 }));
});

// 模拟数据获取（这里直接用 computed 替代，实际应用中可能需要 API 调用）
const fetchLeaderboardData = () => {
  // 数据已经在 filteredVolunteers 和 leaderboardData computed 中处理
};

const handleSearch = () => {
  currentPage.value = 1;
  fetchLeaderboardData();
};

const resetSearch = () => {
  searchName.value = '';
  currentPage.value = 1;
  fetchLeaderboardData();
};

const handleSizeChange = (val: number) => {
  pageSize.value = val;
  fetchLeaderboardData();
};

const handleCurrentChange = (val: number) => {
  currentPage.value = val;
  fetchLeaderboardData();
};
</script>

<style scoped>
.leaderboard-card {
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
  gap: 10px;
  margin-bottom: 20px;
}

.search-input {
  max-width: 300px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style> 