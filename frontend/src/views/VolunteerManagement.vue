<template>
  <el-card class="volunteer-management-card">
    <template #header>
      <div class="card-header">
        <span>志愿者管理</span>
        <el-button type="primary" @click="showAddDialog = true">新增志愿者</el-button>
      </div>
    </template>
    <div class="search-bar">
      <el-input placeholder="请输入志愿者姓名" v-model="searchName" clearable @keyup.enter="handleSearch" class="search-input"></el-input>
      <el-button type="primary" @click="handleSearch">查询</el-button>
    </div>
    <el-table :data="volunteers" style="width: 100%" border stripe>
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="name" label="姓名"></el-table-column>
      <el-table-column prop="gender" label="性别" width="80"></el-table-column>
      <el-table-column prop="phone" label="电话"></el-table-column>
      <el-table-column prop="email" label="邮箱"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.status === '活跃' ? 'success' : 'info'">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template #default="scope">
          <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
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

    <!-- 新增/编辑志愿者模态框 -->
    <el-dialog
      v-model="showFormDialog"
      :title="isEditMode ? '编辑志愿者' : '新增志愿者'"
      width="500px"
      @close="resetForm(formRef)"
    >
      <el-form :model="currentVolunteer" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="姓名" prop="name">
          <el-input v-model="currentVolunteer.name"></el-input>
        </el-form-item>
        <el-form-item label="性别" prop="gender">
          <el-select v-model="currentVolunteer.gender" placeholder="请选择">
            <el-option label="男" value="男"></el-option>
            <el-option label="女" value="女"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="电话" prop="phone">
          <el-input v-model="currentVolunteer.phone"></el-input>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="currentVolunteer.email"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="currentVolunteer.status">
            <el-radio label="活跃"></el-radio>
            <el-radio label="不活跃"></el-radio>
          </el-radio-group>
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

interface Volunteer {
  id: number;
  name: string;
  gender: string;
  phone: string;
  email: string;
  status: string;
}

const volunteers = ref<Volunteer[]>([]);
const totalVolunteers = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);
const searchName = ref('');

const showFormDialog = ref(false); // 控制新增/编辑模态框显示
const isEditMode = ref(false); // 是否是编辑模式
const currentVolunteer = reactive<Volunteer>({
  id: 0,
  name: '',
  gender: '',
  phone: '',
  email: '',
  status: '活跃',
});
const formRef = ref<FormInstance>();

// 模拟数据获取
const fetchVolunteers = () => {
  // 实际应用中会调用后端接口
  const mockData: Volunteer[] = Array.from({ length: 50 }, (_, i) => ({
    id: i + 1,
    name: `志愿者${i + 1}`,
    gender: i % 2 === 0 ? '男' : '女',
    phone: `13${String(Math.floor(Math.random() * 1000000000)).padStart(9, '0')}`,
    email: `volunteer${i + 1}@example.com`,
    status: i % 3 === 0 ? '不活跃' : '活跃',
  }));

  const filteredData = searchName.value
    ? mockData.filter(v => v.name.includes(searchName.value))
    : mockData;

  totalVolunteers.value = filteredData.length;
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  volunteers.value = filteredData.slice(start, end);
};

onMounted(() => {
  fetchVolunteers();
});

// 表单验证规则
const formRules = reactive<FormRules>({
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  phone: [
    { required: true, message: '请输入电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' },
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
  ],
});

const handleSearch = () => {
  currentPage.value = 1; // 搜索时重置回第一页
  fetchVolunteers();
};

const handleAdd = () => {
  isEditMode.value = false;
  resetForm(formRef.value);
  showFormDialog.value = true;
};

const handleEdit = (volunteer: Volunteer) => {
  isEditMode.value = true;
  Object.assign(currentVolunteer, volunteer); // 复制数据到表单
  showFormDialog.value = true;
};

const handleDelete = (id: number) => {
  ElMessageBox.confirm(
    `确定要删除ID为 ${id} 的志愿者吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      // 模拟删除逻辑
      volunteers.value = volunteers.value.filter(v => v.id !== id);
      totalVolunteers.value--;
      ElMessage.success('删除成功！');
      fetchVolunteers(); // 重新加载数据，可能需要调整分页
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
        const index = volunteers.value.findIndex(v => v.id === currentVolunteer.id);
        if (index !== -1) {
          Object.assign(volunteers.value[index], currentVolunteer);
        }
        ElMessage.success('志愿者信息更新成功！');
      } else {
        // 模拟新增逻辑
        const newId = Math.max(...volunteers.value.map(v => v.id), 0) + 1;
        volunteers.value.push({ ...currentVolunteer, id: newId });
        totalVolunteers.value++;
        ElMessage.success('志愿者新增成功！');
      }
      showFormDialog.value = false;
      fetchVolunteers(); // 重新加载数据
    } else {
      ElMessage.error('请检查表单输入');
      return false;
    }
  });
};

const resetForm = (formEl: FormInstance | undefined) => {
  if (!formEl) return;
  formEl.resetFields();
  // 重置 currentVolunteer 到初始状态
  Object.assign(currentVolunteer, {
    id: 0,
    name: '',
    gender: '',
    phone: '',
    email: '',
    status: '活跃',
  });
};

const handleSizeChange = (val: number) => {
  pageSize.value = val;
  fetchVolunteers();
};

const handleCurrentChange = (val: number) => {
  currentPage.value = val;
  fetchVolunteers();
};

// 兼容新增按钮直接打开对话框
const showAddDialog = ref(false);
watch(showAddDialog, (newVal) => {
  if (newVal) {
    handleAdd();
  }
});
</script>

<style scoped>
.volunteer-management-card {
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

/* 确保el-select在el-dialog中宽度正常 */
.el-dialog .el-select {
  width: 100%;
}

.dialog-footer {
  text-align: right;
}
</style> 