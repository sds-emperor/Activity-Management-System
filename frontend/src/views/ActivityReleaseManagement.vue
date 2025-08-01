<template>
  <el-card class="activity-management-card">
    <template #header>
      <div class="card-header">
        <span>活动发布管理</span>
        <el-button type="primary" @click="handleAdd">新增活动</el-button>
      </div>
    </template>

    <!-- 搜索表单 -->
    <div class="search-bar">
      <el-input placeholder="请输入活动名称" v-model="searchName" clearable @keyup.enter="handleSearch" class="search-input"></el-input>
      <el-select v-model="searchStatus" placeholder="请选择活动状态" clearable class="search-select">
        <el-option label="已发布" value="已发布"></el-option>
        <el-option label="进行中" value="进行中"></el-option>
        <el-option label="已结束" value="已结束"></el-option>
        <el-option label="已取消" value="已取消"></el-option>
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

    <!-- 活动表格 -->
    <el-table :data="activities" style="width: 100%" border stripe>
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="name" label="活动名称"></el-table-column>
      <el-table-column prop="date" label="活动日期" width="120"></el-table-column>
      <el-table-column prop="location" label="活动地点"></el-table-column>
      <el-table-column prop="leader" label="负责人" width="100"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getActivityStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="participants" label="报名人数" width="100"></el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="totalActivities"
        :page-sizes="[10, 20, 50, 100]"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      ></el-pagination>
    </div>

    <!-- 新增/编辑活动模态框 -->
    <el-dialog
      v-model="showFormDialog"
      :title="isEditMode ? '编辑活动' : '新增活动'"
      width="600px"
      @close="resetForm(formRef)"
    >
      <el-form :model="currentActivity" :rules="formRules" ref="formRef" label-width="120px">
        <el-form-item label="活动名称" prop="name">
          <el-input v-model="currentActivity.name"></el-input>
        </el-form-item>
        <el-form-item label="活动日期" prop="date">
          <el-date-picker
            v-model="currentActivity.date"
            type="date"
            placeholder="选择日期"
            style="width: 100%;"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="活动地点" prop="location">
          <el-input v-model="currentActivity.location"></el-input>
        </el-form-item>
        <el-form-item label="负责人" prop="leader">
          <el-input v-model="currentActivity.leader"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="currentActivity.status" placeholder="请选择活动状态" style="width: 100%;">
            <el-option label="已发布" value="已发布"></el-option>
            <el-option label="进行中" value="进行中"></el-option>
            <el-option label="已结束" value="已结束"></el-option>
            <el-option label="已取消" value="已取消"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="报名人数" prop="participants">
          <el-input-number v-model="currentActivity.participants" :min="0"></el-input-number>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showFormDialog = false">取消</el-button>
          <el-button type="primary" @click="submitForm(formRef)">提交</el-button>
        </span>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';

interface Activity {
  id: number;
  name: string;
  date: string;
  location: string;
  leader: string;
  status: '已发布' | '进行中' | '已结束' | '已取消';
  participants: number;
}

const activities = ref<Activity[]>([]);
const totalActivities = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 搜索相关数据
const searchName = ref('');
const searchStatus = ref<Activity['status'] | ''>('');
const searchDateRange = ref<[Date, Date] | null>(null);

// 模态框和表单相关数据
const showFormDialog = ref(false);
const isEditMode = ref(false);
const currentActivity = reactive<Activity>({
  id: 0,
  name: '',
  date: '',
  location: '',
  leader: '',
  status: '已发布',
  participants: 0,
});
const formRef = ref<FormInstance>();

// 模拟数据获取函数
const fetchActivities = () => {
  // 实际应用中会调用后端接口，并根据 currentPage, pageSize, searchName, searchStatus, searchDateRange 传递参数
  const mockData: Activity[] = Array.from({ length: 100 }, (_, i) => ({
    id: i + 1,
    name: `环保活动${i + 1}`,
    date: `2025-0${(i % 12) + 1}-${(i % 28) + 1}`,
    location: `地点${(i % 10) + 1}`,
    leader: `负责人${(i % 5) + 1}`,
    status: ['已发布', '进行中', '已结束', '已取消'][i % 4] as Activity['status'],
    participants: Math.floor(Math.random() * 100) + 10,
  }));

  let filteredData = mockData;

  if (searchName.value) {
    filteredData = filteredData.filter(a => a.name.includes(searchName.value));
  }
  if (searchStatus.value) {
    filteredData = filteredData.filter(a => a.status === searchStatus.value);
  }
  if (searchDateRange.value && searchDateRange.value.length === 2) {
    const [startDate, endDate] = searchDateRange.value;
    filteredData = filteredData.filter(a => {
      const activityDate = new Date(a.date);
      return activityDate >= startDate && activityDate <= endDate;
    });
  }

  totalActivities.value = filteredData.length;
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  activities.value = filteredData.slice(start, end);
};

onMounted(() => {
  fetchActivities();
});

// 根据状态返回 Element Plus Tag 的类型
const getActivityStatusType = (status: Activity['status']) => {
  switch (status) {
    case '已发布': return 'success';
    case '进行中': return ''; // default
    case '已结束': return 'info';
    case '已取消': return 'danger';
    default: return '';
  }
};

// 搜索和重置
const handleSearch = () => {
  currentPage.value = 1;
  fetchActivities();
};

const resetSearch = () => {
  searchName.value = '';
  searchStatus.value = '';
  searchDateRange.value = null;
  currentPage.value = 1;
  fetchActivities();
};

// 表单操作
const handleAdd = () => {
  isEditMode.value = false;
  resetForm(formRef.value);
  showFormDialog.value = true;
};

const handleEdit = (activity: Activity) => {
  isEditMode.value = true;
  // 复制数据，确保日期对象正确复制
  Object.assign(currentActivity, {
    ...activity,
    date: new Date(activity.date), // 将日期字符串转换为 Date 对象以便 el-date-picker 正常显示
  });
  showFormDialog.value = true;
};

const handleDelete = (id: number) => {
  ElMessageBox.confirm(
    `确定要删除ID为 ${id} 的活动吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      // 模拟删除逻辑
      activities.value = activities.value.filter(a => a.id !== id);
      totalActivities.value--;
      ElMessage.success('活动删除成功！');
      fetchActivities();
    })
    .catch(() => {
      ElMessage.info('已取消删除');
    });
};

const submitForm = (formEl: FormInstance | undefined) => {
  if (!formEl) return;
  formEl.validate((valid) => {
    if (valid) {
      // 在提交前将日期对象转换为字符串，或者保持Date对象，取决于后端接口要求
      const activityToSubmit = { ...currentActivity, date: currentActivity.date instanceof Date ? currentActivity.date.toISOString().split('T')[0] : currentActivity.date };

      if (isEditMode.value) {
        // 模拟编辑逻辑
        const index = activities.value.findIndex(a => a.id === activityToSubmit.id);
        if (index !== -1) {
          Object.assign(activities.value[index], activityToSubmit);
        }
        ElMessage.success('活动信息更新成功！');
      } else {
        // 模拟新增逻辑
        const newId = Math.max(...activities.value.map(a => a.id), 0) + 1;
        activities.value.push({ ...activityToSubmit, id: newId });
        totalActivities.value++;
        ElMessage.success('活动新增成功！');
      }
      showFormDialog.value = false;
      fetchActivities();
    } else {
      ElMessage.error('请检查表单输入');
      return false;
    }
  });
};

const resetForm = (formEl: FormInstance | undefined) => {
  if (!formEl) return;
  formEl.resetFields();
  // 重置 currentActivity 到初始状态
  Object.assign(currentActivity, {
    id: 0,
    name: '',
    date: '',
    location: '',
    leader: '',
    status: '已发布',
    participants: 0,
  });
};

// 分页事件
const handleSizeChange = (val: number) => {
  pageSize.value = val;
  fetchActivities();
};

const handleCurrentChange = (val: number) => {
  currentPage.value = val;
  fetchActivities();
};
</script>

<style scoped>
.activity-management-card {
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
  flex-wrap: wrap; /* 允许换行 */
  gap: 10px;
  margin-bottom: 20px;
}

.search-input,
.search-select,
.search-date-picker {
  flex: 1; /* 弹性布局 */
  min-width: 180px; /* 最小宽度 */
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

/* 确保el-select在el-dialog中宽度正常 */
.el-dialog .el-select,
.el-dialog .el-input-number {
  width: 100%;
}

.dialog-footer {
  text-align: right;
}
</style> 