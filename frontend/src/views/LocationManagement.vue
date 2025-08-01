<template>
  <el-card class="location-management-card">
    <template #header>
      <div class="card-header">
        <span>地点管理</span>
        <el-button type="primary" @click="handleAdd">新增地点</el-button>
      </div>
    </template>

    <!-- 搜索表单 -->
    <div class="search-bar">
      <el-input placeholder="请输入地点名称" v-model="searchLocationName" clearable @keyup.enter="handleSearch" class="search-input"></el-input>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="resetSearch">重置</el-button>
    </div>

    <!-- 地点表格 -->
    <el-table :data="locations" style="width: 100%" border stripe>
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="name" label="地点名称"></el-table-column>
      <el-table-column prop="address" label="详细地址"></el-table-column>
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
        :total="totalLocations"
        :page-sizes="[10, 20, 50, 100]"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      ></el-pagination>
    </div>

    <!-- 新增/编辑地点模态框 -->
    <el-dialog
      v-model="showFormDialog"
      :title="isEditMode ? '编辑地点' : '新增地点'"
      width="500px"
      @close="resetForm(formRef)"
    >
      <el-form :model="currentLocation" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="地点名称" prop="name">
          <el-input v-model="currentLocation.name"></el-input>
        </el-form-item>
        <el-form-item label="详细地址" prop="address">
          <el-input v-model="currentLocation.address"></el-input>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input type="textarea" v-model="currentLocation.description"></el-input>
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

interface Location {
  id: number;
  name: string;
  address: string;
  description: string;
}

const locations = ref<Location[]>([]);
const totalLocations = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 搜索相关数据
const searchLocationName = ref('');

// 模态框和表单相关数据
const showFormDialog = ref(false);
const isEditMode = ref(false);
const currentLocation = reactive<Location>({
  id: 0,
  name: '',
  address: '',
  description: '',
});
const formRef = ref<FormInstance>();

// 模拟数据获取函数
const fetchLocations = () => {
  // 实际应用中会调用后端接口，并根据 currentPage, pageSize, searchLocationName 传递参数
  const mockData: Location[] = Array.from({ length: 30 }, (_, i) => ({
    id: i + 1,
    name: `地点${i + 1}`,
    address: `城市A街道B${(i % 10) + 1}号`,
    description: `这是地点${i + 1}的描述信息。`,
  }));

  let filteredData = mockData;

  if (searchLocationName.value) {
    filteredData = filteredData.filter(l => l.name.includes(searchLocationName.value));
  }

  totalLocations.value = filteredData.length;
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  locations.value = filteredData.slice(start, end);
};

onMounted(() => {
  fetchLocations();
});

// 搜索和重置
const handleSearch = () => {
  currentPage.value = 1;
  fetchLocations();
};

const resetSearch = () => {
  searchLocationName.value = '';
  currentPage.value = 1;
  fetchLocations();
};

// 表单验证规则
const formRules = reactive<FormRules>({
  name: [{ required: true, message: '请输入地点名称', trigger: 'blur' }],
  address: [{ required: true, message: '请输入详细地址', trigger: 'blur' }],
});

// 表单操作
const handleAdd = () => {
  isEditMode.value = false;
  resetForm(formRef.value);
  showFormDialog.value = true;
};

const handleEdit = (location: Location) => {
  isEditMode.value = true;
  Object.assign(currentLocation, location); // 复制数据到表单
  showFormDialog.value = true;
};

const handleDelete = (id: number) => {
  ElMessageBox.confirm(
    `确定要删除ID为 ${id} 的地点吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      // 模拟删除逻辑
      locations.value = locations.value.filter(l => l.id !== id);
      totalLocations.value--;
      ElMessage.success('地点删除成功！');
      fetchLocations();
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
        const index = locations.value.findIndex(l => l.id === currentLocation.id);
        if (index !== -1) {
          Object.assign(locations.value[index], currentLocation);
        }
        ElMessage.success('地点信息更新成功！');
      } else {
        // 模拟新增逻辑
        const newId = Math.max(...locations.value.map(l => l.id), 0) + 1;
        locations.value.push({ ...currentLocation, id: newId });
        totalLocations.value++;
        ElMessage.success('地点新增成功！');
      }
      showFormDialog.value = false;
      fetchLocations();
    } else {
      ElMessage.error('请检查表单输入');
      return false;
    }
  });
};

const resetForm = (formEl: FormInstance | undefined) => {
  if (!formEl) return;
  formEl.resetFields();
  // 重置 currentLocation 到初始状态
  Object.assign(currentLocation, {
    id: 0,
    name: '',
    address: '',
    description: '',
  });
};

// 分页事件
const handleSizeChange = (val: number) => {
  pageSize.value = val;
  fetchLocations();
};

const handleCurrentChange = (val: number) => {
  currentPage.value = val;
  fetchLocations();
};
</script>

<style scoped>
.location-management-card {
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