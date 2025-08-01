<template>
  <el-card class="permission-management-card">
    <template #header>
      <div class="card-header">
        <span>权限管理</span>
        <el-button type="primary" @click="handleAddRole">新增角色</el-button>
      </div>
    </template>

    <!-- 角色表格 -->
    <el-table :data="roles" style="width: 100%" border stripe>
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="name" label="角色名称"></el-table-column>
      <el-table-column prop="description" label="描述"></el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="handleEditRole(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDeleteRole(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="totalRoles"
        :page-sizes="[10, 20, 50, 100]"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      ></el-pagination>
    </div>

    <!-- 新增/编辑角色模态框 -->
    <el-dialog
      v-model="showFormDialog"
      :title="isEditMode ? '编辑角色' : '新增角色'"
      width="600px"
      @close="resetForm(formRef)"
    >
      <el-form :model="currentRole" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="角色名称" prop="name">
          <el-input v-model="currentRole.name"></el-input>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input type="textarea" v-model="currentRole.description"></el-input>
        </el-form-item>
        <el-form-item label="权限分配">
          <el-tree
            :data="permissionTreeData"
            show-checkbox
            node-key="id"
            :default-expanded-keys="[1, 2, 3]"
            :default-checked-keys="currentRole.permissions"
            ref="permissionTreeRef"
          ></el-tree>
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
import { ref, reactive, onMounted, nextTick } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import type { FormInstance, FormRules, ElTree } from 'element-plus';

interface Role {
  id: number;
  name: string;
  description: string;
  permissions: number[]; // 存储权限ID
}

interface PermissionTreeNode {
  id: number;
  label: string;
  children?: PermissionTreeNode[];
}

const roles = ref<Role[]>([]);
const totalRoles = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 模态框和表单相关数据
const showFormDialog = ref(false);
const isEditMode = ref(false);
const currentRole = reactive<Role>({
  id: 0,
  name: '',
  description: '',
  permissions: [],
});
const formRef = ref<FormInstance>();
const permissionTreeRef = ref<InstanceType<typeof ElTree>>();

// 模拟权限树数据
const permissionTreeData: PermissionTreeNode[] = [
  {
    id: 1,
    label: '用户管理',
    children: [
      { id: 11, label: '查看用户' },
      { id: 12, label: '新增用户' },
      { id: 13, label: '编辑用户' },
      { id: 14, label: '删除用户' },
    ],
  },
  {
    id: 2,
    label: '活动管理',
    children: [
      { id: 21, label: '查看活动' },
      { id: 22, label: '发布活动' },
      { id: 23, label: '编辑活动' },
      { id: 24, label: '删除活动' },
      { id: 25, label: '审核报名' },
    ],
  },
  {
    id: 3,
    label: '系统管理',
    children: [
      { id: 31, label: '查看日志' },
      { id: 32, label: '管理文件' },
      { id: 33, label: '设置系统参数' },
      { id: 34, label: '管理权限' },
    ],
  },
];

// 模拟数据获取函数
const fetchRoles = () => {
  const mockData: Role[] = [
    { id: 1, name: '超级管理员', description: '拥有所有权限', permissions: [1, 11, 12, 13, 14, 2, 21, 22, 23, 24, 25, 3, 31, 32, 33, 34] },
    { id: 2, name: '活动管理员', description: '管理活动相关功能', permissions: [2, 21, 22, 23, 24, 25] },
    { id: 3, name: '普通用户', description: '基本操作权限', permissions: [11, 21] },
  ];

  totalRoles.value = mockData.length;
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  roles.value = mockData.slice(start, end);
};

onMounted(() => {
  fetchRoles();
});

// 表单验证规则
const formRules = reactive<FormRules>({
  name: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
});

// 表单操作
const handleAddRole = () => {
  isEditMode.value = false;
  resetForm(formRef.value);
  showFormDialog.value = true;
  nextTick(() => {
    // 清空树的选中状态
    permissionTreeRef.value?.setCheckedKeys([], false);
  });
};

const handleEditRole = (role: Role) => {
  isEditMode.value = true;
  Object.assign(currentRole, role);
  showFormDialog.value = true;
  nextTick(() => {
    // 设置树的选中状态
    permissionTreeRef.value?.setCheckedKeys(role.permissions, false);
  });
};

const handleDeleteRole = (id: number) => {
  ElMessageBox.confirm(
    `确定要删除ID为 ${id} 的角色吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      // 模拟删除逻辑
      roles.value = roles.value.filter(r => r.id !== id);
      totalRoles.value--;
      ElMessage.success('角色删除成功！');
      fetchRoles();
    })
    .catch(() => {
      ElMessage.info('已取消删除');
    });
};

const submitForm = (formEl: FormInstance | undefined) => {
  if (!formEl) return;
  formEl.validate((valid) => {
    if (valid) {
      // 获取选中权限
      const checkedKeys = permissionTreeRef.value?.getCheckedKeys(false) as number[];
      currentRole.permissions = checkedKeys;

      if (isEditMode.value) {
        // 模拟编辑逻辑
        const index = roles.value.findIndex(r => r.id === currentRole.id);
        if (index !== -1) {
          Object.assign(roles.value[index], currentRole);
        }
        ElMessage.success('角色信息更新成功！');
      } else {
        // 模拟新增逻辑
        const newId = Math.max(...roles.value.map(r => r.id), 0) + 1;
        roles.value.push({ ...currentRole, id: newId });
        totalRoles.value++;
        ElMessage.success('角色新增成功！');
      }
      showFormDialog.value = false;
      fetchRoles();
    } else {
      ElMessage.error('请检查表单输入');
      return false;
    }
  });
};

const resetForm = (formEl: FormInstance | undefined) => {
  if (!formEl) return;
  formEl.resetFields();
  Object.assign(currentRole, {
    id: 0,
    name: '',
    description: '',
    permissions: [],
  });
  // 清空树的选中状态
  permissionTreeRef.value?.setCheckedKeys([], false);
};

// 分页事件
const handleSizeChange = (val: number) => {
  pageSize.value = val;
  fetchRoles();
};

const handleCurrentChange = (val: number) => {
  currentPage.value = val;
  fetchRoles();
};
</script>

<style scoped>
.permission-management-card {
  margin: 20px;
  min-height: calc(100vh - 100px); /* 减去header和footer的大致高度 */
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.el-tree {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 10px;
}
</style> 