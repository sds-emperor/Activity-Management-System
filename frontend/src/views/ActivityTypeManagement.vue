<template>
  <el-card class="activity-type-management-card">
    <template #header>
      <div class="card-header">
        <span>活动类型管理</span>
        <el-button type="primary" @click="handleAdd">新增类型</el-button>
      </div>
    </template>

    <!-- 搜索表单 -->
    <div class="search-bar">
      <el-input placeholder="请输入类型名称" v-model="searchTypeName" clearable @keyup.enter="handleSearch" class="search-input"></el-input>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="resetSearch">重置</el-button>
    </div>

    <!-- 活动类型表格 -->
    <el-table :data="activityTypes" style="width: 100%" border stripe>
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="name" label="类型名称"></el-table-column>
      <el-table-column prop="description" label="描述"></el-table-column>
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
        :total="totalActivityTypes"
        :page-sizes="[10, 20, 50, 100]"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      ></el-pagination>
    </div>

    <!-- 新增/编辑活动类型模态框 -->
    <el-dialog
      v-model="showFormDialog"
      :title="isEditMode ? '编辑活动类型' : '新增活动类型'"
      width="500px"
      @close="resetForm(formRef)"
    >
      <el-form :model="currentActivityType" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="类型名称" prop="name">
          <el-input v-model="currentActivityType.name"></el-input>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input type="textarea" v-model="currentActivityType.description"></el-input>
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
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';

interface ActivityType {
  id: number;
  name: string;
  description: string;
}

const activityTypes = ref<ActivityType[]>([]);
const totalActivityTypes = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 搜索相关数据
const searchTypeName = ref('');

// 模态框和表单相关数据
const showFormDialog = ref(false);
const isEditMode = ref(false);
const currentActivityType = reactive<ActivityType>({
  id: 0,
  name: '',
  description: '',
});
const formRef = ref<FormInstance>();

// 模拟数据获取函数
const fetchActivityTypes = () => {
  // 实际应用中会调用后端接口，并根据 currentPage, pageSize, searchTypeName 传递参数
  const mockData: ActivityType[] = Array.from({ length: 20 }, (_, i) => ({
    id: i + 1,
    name: `类型${i + 1}`,
    description: `这是活动类型${i + 1}的描述。`,
  }));

  let filteredData = mockData;

  if (searchTypeName.value) {
    filteredData = filteredData.filter(t => t.name.includes(searchTypeName.value));
  }

  totalActivityTypes.value = filteredData.length;
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  activityTypes.value = filteredData.slice(start, end);
};

onMounted(() => {
  fetchActivityTypes();
});

// 搜索和重置
const handleSearch = () => {
  currentPage.value = 1;
  fetchActivityTypes();
};

const resetSearch = () => {
  searchTypeName.value = '';
  currentPage.value = 1;
  fetchActivityTypes();
};

// 表单验证规则
const formRules = reactive<FormRules>({
  name: [{ required: true, message: '请输入类型名称', trigger: 'blur' }],
  description: [{ required: false, message: '请输入描述', trigger: 'blur' }],
});

// 表单操作
const handleAdd = () => {
  isEditMode.value = false;
  resetForm(formRef.value);
  showFormDialog.value = true;
};

const handleEdit = (type: ActivityType) => {
  isEditMode.value = true;
  Object.assign(currentActivityType, type); // 复制数据到表单
  showFormDialog.value = true;
};

const handleDelete = (id: number) => {
  ElMessageBox.confirm(
    `确定要删除ID为 ${id} 的活动类型吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      // 模拟删除逻辑
      activityTypes.value = activityTypes.value.filter(t => t.id !== id);
      totalActivityTypes.value--;
      ElMessage.success('活动类型删除成功！');
      fetchActivityTypes();
    })
    .catch(() => {
      ElMessage.info('已取消删除');
    });
};

const submitForm = (formEl: FormInstance | undefined) => {
  if (!formEl) return;
  formEl.validate((valid) => {
    if (valid) {
      if (isEditMode.value) {
        // 模拟编辑逻辑
        const index = activityTypes.value.findIndex(t => t.id === currentActivityType.id);
        if (index !== -1) {
          Object.assign(activityTypes.value[index], currentActivityType);
        }
        ElMessage.success('活动类型信息更新成功！');
      } else {
        // 模拟新增逻辑
        const newId = Math.max(...activityTypes.value.map(t => t.id), 0) + 1;
        activityTypes.value.push({ ...currentActivityType, id: newId });
        totalActivityTypes.value++;
        ElMessage.success('活动类型新增成功！');
      }
      showFormDialog.value = false;
      fetchActivityTypes();
    } else {
      ElMessage.error('请检查表单输入');
      return false;
    }
  });
};

const resetForm = (formEl: FormInstance | undefined) => {
  if (!formEl) return;
  formEl.resetFields();
  // 重置 currentActivityType 到初始状态
  Object.assign(currentActivityType, {
    id: 0,
    name: '',
    description: '',
  });
};

// 分页事件
const handleSizeChange = (val: number) => {
  pageSize.value = val;
  fetchActivityTypes();
};

const handleCurrentChange = (val: number) => {
  currentPage.value = val;
  fetchActivityTypes();
};
</script>

<style scoped>
.activity-type-management-card {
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

/* 确保el-select在el-dialog中宽度正常 */
.el-dialog .el-select {
  width: 100%;
}
</style> 