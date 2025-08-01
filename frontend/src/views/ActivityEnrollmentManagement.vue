<template>
  <el-card class="enrollment-management-card">
    <template #header>
      <div class="card-header">
        <span>活动报名管理</span>
      </div>
    </template>

    <!-- 搜索表单 -->
    <div class="search-bar">
      <el-input placeholder="请输入活动名称" v-model="searchActivityName" clearable @keyup.enter="handleSearch" class="search-input"></el-input>
      <el-input placeholder="请输入志愿者姓名" v-model="searchVolunteerName" clearable @keyup.enter="handleSearch" class="search-input"></el-input>
      <el-select v-model="searchStatus" placeholder="请选择报名状态" clearable class="search-select">
        <el-option label="待审核" value="待审核"></el-option>
        <el-option label="已通过" value="已通过"></el-option>
        <el-option label="已拒绝" value="已拒绝"></el-option>
      </el-select>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="resetSearch">重置</el-button>
    </div>

    <!-- 报名表格 -->
    <el-table :data="enrollments" style="width: 100%" border stripe>
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="activityName" label="活动名称"></el-table-column>
      <el-table-column prop="volunteerName" label="志愿者姓名"></el-table-column>
      <el-table-column prop="enrollmentDate" label="报名日期" width="120"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getEnrollmentStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <el-button
            v-if="scope.row.status === '待审核'"
            size="small"
            type="success"
            @click="handleApprove(scope.row.id)"
          >通过</el-button>
          <el-button
            v-if="scope.row.status === '待审核'"
            size="small"
            type="danger"
            @click="handleReject(scope.row.id)"
          >拒绝</el-button>
          <el-button
            v-if="scope.row.status !== '待审核'"
            size="small"
            @click="handleViewDetails(scope.row)"
          >查看</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="totalEnrollments"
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
import { ElMessage, ElMessageBox } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';

interface Enrollment {
  id: number;
  activityName: string;
  volunteerName: string;
  enrollmentDate: string;
  status: '待审核' | '已通过' | '已拒绝';
}

const enrollments = ref<Enrollment[]>([]);
const totalEnrollments = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 搜索相关数据
const searchActivityName = ref('');
const searchVolunteerName = ref('');
const searchStatus = ref<Enrollment['status'] | ''>('');

// 模拟数据获取函数
const fetchEnrollments = () => {
  // 实际应用中会调用后端接口，并根据 currentPage, pageSize, searchActivityName, searchVolunteerName, searchStatus 传递参数
  const mockData: Enrollment[] = Array.from({ length: 80 }, (_, i) => ({
    id: i + 1,
    activityName: `环保活动${(i % 10) + 1}`,
    volunteerName: `志愿者${(i % 20) + 1}`,
    enrollmentDate: `2025-0${(i % 6) + 1}-${(i % 28) + 1}`,
    status: ['待审核', '已通过', '已拒绝'][i % 3] as Enrollment['status'],
  }));

  let filteredData = mockData;

  if (searchActivityName.value) {
    filteredData = filteredData.filter(e => e.activityName.includes(searchActivityName.value));
  }
  if (searchVolunteerName.value) {
    filteredData = filteredData.filter(e => e.volunteerName.includes(searchVolunteerName.value));
  }
  if (searchStatus.value) {
    filteredData = filteredData.filter(e => e.status === searchStatus.value);
  }

  totalEnrollments.value = filteredData.length;
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  enrollments.value = filteredData.slice(start, end);
};

onMounted(() => {
  fetchEnrollments();
});

// 根据状态返回 Element Plus Tag 的类型
const getEnrollmentStatusType = (status: Enrollment['status']) => {
  switch (status) {
    case '待审核': return 'warning';
    case '已通过': return 'success';
    case '已拒绝': return 'danger';
    default: return '';
  }
};

// 搜索和重置
const handleSearch = () => {
  currentPage.value = 1;
  fetchEnrollments();
};

const resetSearch = () => {
  searchActivityName.value = '';
  searchVolunteerName.value = '';
  searchStatus.value = '';
  currentPage.value = 1;
  fetchEnrollments();
};

// 审核操作
const handleApprove = (id: number) => {
  ElMessageBox.confirm(
    `确定要通过ID为 ${id} 的报名吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      const index = enrollments.value.findIndex(e => e.id === id);
      if (index !== -1) {
        enrollments.value[index].status = '已通过';
        ElMessage.success('报名已通过！');
      }
    })
    .catch(() => {
      ElMessage.info('已取消操作');
    });
};

const handleReject = (id: number) => {
  ElMessageBox.confirm(
    `确定要拒绝ID为 ${id} 的报名吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      const index = enrollments.value.findIndex(e => e.id === id);
      if (index !== -1) {
        enrollments.value[index].status = '已拒绝';
        ElMessage.warning('报名已拒绝！');
      }
    })
    .catch(() => {
      ElMessage.info('已取消操作');
    });
};

const handleViewDetails = (enrollment: Enrollment) => {
  ElMessage.info(`查看报名详情: ${enrollment.activityName} - ${enrollment.volunteerName}`);
  // 实际应用中可以跳转到详情页或打开一个详情模态框
};

// 分页事件
const handleSizeChange = (val: number) => {
  pageSize.value = val;
  fetchEnrollments();
};

const handleCurrentChange = (val: number) => {
  currentPage.value = val;
  fetchEnrollments();
};
</script>

<style scoped>
.enrollment-management-card {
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

.search-input,
.search-select {
  flex: 1;
  min-width: 150px;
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