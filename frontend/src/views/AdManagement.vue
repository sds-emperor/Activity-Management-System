<template>
  <el-card class="ad-management-card">
    <template #header>
      <div class="card-header">
        <span>广告位管理</span>
        <el-button type="primary" @click="handleAdd">新增广告</el-button>
      </div>
    </template>

    <!-- 搜索表单 -->
    <div class="search-bar">
      <el-input placeholder="请输入广告名称" v-model="searchName" clearable @keyup.enter="handleSearch" class="search-input"></el-input>
      <el-select v-model="searchStatus" placeholder="请选择状态" clearable class="search-select">
        <el-option label="启用中" value="启用中"></el-option>
        <el-option label="已禁用" value="已禁用"></el-option>
      </el-select>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="resetSearch">重置</el-button>
    </div>

    <!-- 广告表格 -->
    <el-table :data="ads" style="width: 100%" border stripe>
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="name" label="广告名称"></el-table-column>
      <el-table-column prop="image" label="图片" width="120">
        <template #default="scope">
          <el-image style="width: 100px; height: 100px" :src="scope.row.image" fit="cover" />
        </template>
      </el-table-column>
      <el-table-column prop="link" label="链接" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getAdStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="publishDate" label="发布日期" width="120"></el-table-column>
      <el-table-column prop="endDate" label="结束日期" width="120"></el-table-column>
      <el-table-column label="操作" width="200">
        <template #default="scope">
          <el-button size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button
            size="small"
            :type="scope.row.status === '启用中' ? 'warning' : 'success'"
            @click="toggleStatus(scope.row)"
          >
            {{ scope.row.status === '启用中' ? '禁用' : '启用' }}
          </el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="totalAds"
        :page-sizes="[10, 20, 50, 100]"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      ></el-pagination>
    </div>

    <!-- 新增/编辑广告模态框 -->
    <el-dialog
      v-model="showFormDialog"
      :title="isEditMode ? '编辑广告' : '新增广告'"
      width="700px"
      @close="resetForm(formRef)"
    >
      <el-form :model="currentAd" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="广告名称" prop="name">
          <el-input v-model="currentAd.name"></el-input>
        </el-form-item>
        <el-form-item label="图片URL" prop="image">
          <el-input v-model="currentAd.image" placeholder="请输入图片URL"></el-input>
          <el-upload
            class="upload-demo"
            action="https://jsonplaceholder.typicode.com/posts/"
            :on-success="handleImageUploadSuccess"
            :show-file-list="false"
            accept="image/*"
          >
            <el-button size="small" type="primary">点击上传图片</el-button>
          </el-upload>
        </el-form-item>
        <el-form-item label="链接" prop="link">
          <el-input v-model="currentAd.link"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="currentAd.status" placeholder="请选择状态" style="width: 100%;">
            <el-option label="启用中" value="启用中"></el-option>
            <el-option label="已禁用" value="已禁用"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="发布日期" prop="publishDate">
          <el-date-picker
            v-model="currentAd.publishDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%;"
          ></el-date-picker>
        </el-form-item>
        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker
            v-model="currentAd.endDate"
            type="date"
            placeholder="选择日期"
            style="width: 100%;"
          ></el-date-picker>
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

interface Ad {
  id: number;
  name: string;
  image: string; // 图片 URL
  link: string;
  status: '启用中' | '已禁用';
  publishDate: string;
  endDate: string;
}

const ads = ref<Ad[]>([]);
const totalAds = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 搜索相关数据
const searchName = ref('');
const searchStatus = ref<Ad['status'] | ''>('');

// 模态框和表单相关数据
const showFormDialog = ref(false);
const isEditMode = ref(false);
const currentAd = reactive<Ad>({
  id: 0,
  name: '',
  image: '/images/default_ad.jpg', // 默认图片
  link: '',
  status: '启用中',
  publishDate: '',
  endDate: '',
});
const formRef = ref<FormInstance>();

// 模拟数据获取函数
const fetchAds = () => {
  // 实际应用中会调用后端接口，并根据 currentPage, pageSize, searchName, searchStatus 传递参数
  const mockData: Ad[] = Array.from({ length: 20 }, (_, i) => ({
    id: i + 1,
    name: `广告${i + 1}`,
    image: `/images/carousel${(i % 3) + 1}.jpg`, // 假设有 carousel1.jpg, carousel2.jpg, carousel3.jpg
    link: `https://example.com/ad${i + 1}`,
    status: ['启用中', '已禁用'][i % 2] as Ad['status'],
    publishDate: `2025-0${(i % 6) + 1}-01`,
    endDate: `2025-0${(i % 6) + 1}-30`,
  }));

  let filteredData = mockData;

  if (searchName.value) {
    filteredData = filteredData.filter(a => a.name.includes(searchName.value));
  }
  if (searchStatus.value) {
    filteredData = filteredData.filter(a => a.status === searchStatus.value);
  }

  totalAds.value = filteredData.length;
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  ads.value = filteredData.slice(start, end);
};

onMounted(() => {
  fetchAds();
});

// 根据状态返回 Element Plus Tag 的类型
const getAdStatusType = (status: Ad['status']) => {
  switch (status) {
    case '启用中': return 'success';
    case '已禁用': return 'danger';
    default: return '';
  }
};

// 搜索和重置
const handleSearch = () => {
  currentPage.value = 1;
  fetchAds();
};

const resetSearch = () => {
  searchName.value = '';
  searchStatus.value = '';
  currentPage.value = 1;
  fetchAds();
};

// 表单验证规则
const formRules = reactive<FormRules>({
  name: [{ required: true, message: '请输入广告名称', trigger: 'blur' }],
  image: [{ required: true, message: '请输入图片URL', trigger: 'blur' }],
  link: [{ required: true, message: '请输入链接', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
  publishDate: [{ required: true, message: '请选择发布日期', trigger: 'change' }],
  endDate: [
    { required: true, message: '请选择结束日期', trigger: 'change' },
    {
      validator: (rule, value, callback) => {
        if (currentAd.publishDate && value && new Date(value) < new Date(currentAd.publishDate)) {
          callback(new Error('结束日期不能早于发布日期'));
        } else {
          callback();
        }
      },
      trigger: 'change',
    },
  ],
});

// 图片上传成功回调 (模拟)
const handleImageUploadSuccess = (response: any, file: any) => {
  // 实际应用中，这里会处理后端返回的图片 URL
  ElMessage.success('图片上传成功！');
  currentAd.image = URL.createObjectURL(file.raw); // 仅用于预览
};

// 表单操作
const handleAdd = () => {
  isEditMode.value = false;
  resetForm(formRef.value);
  showFormDialog.value = true;
};

const handleEdit = (ad: Ad) => {
  isEditMode.value = true;
  Object.assign(currentAd, {
    ...ad,
    publishDate: new Date(ad.publishDate), // 将日期字符串转换为 Date 对象以便 el-date-picker 正常显示
    endDate: new Date(ad.endDate), // 将日期字符串转换为 Date 对象以便 el-date-picker 正常显示
  });
  showFormDialog.value = true;
};

const toggleStatus = (ad: Ad) => {
  ElMessageBox.confirm(
    `确定要${ad.status === '启用中' ? '禁用' : '启用'}广告 "${ad.name}" 吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      ad.status = ad.status === '启用中' ? '已禁用' : '启用中';
      ElMessage.success(`广告 "${ad.name}" 已${ad.status === '启用中' ? '启用' : '禁用'}！`);
      fetchAds();
    })
    .catch(() => {
      ElMessage.info('已取消操作');
    });
};

const handleDelete = (id: number) => {
  ElMessageBox.confirm(
    `确定要删除ID为 ${id} 的广告吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      // 模拟删除逻辑
      ads.value = ads.value.filter(a => a.id !== id);
      totalAds.value--;
      ElMessage.success('广告删除成功！');
      fetchAds();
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
      const adToSubmit = {
        ...currentAd,
        publishDate: currentAd.publishDate instanceof Date ? currentAd.publishDate.toISOString().split('T')[0] : currentAd.publishDate,
        endDate: currentAd.endDate instanceof Date ? currentAd.endDate.toISOString().split('T')[0] : currentAd.endDate,
      };

      if (isEditMode.value) {
        // 模拟编辑逻辑
        const index = ads.value.findIndex(a => a.id === adToSubmit.id);
        if (index !== -1) {
          Object.assign(ads.value[index], adToSubmit);
        }
        ElMessage.success('广告信息更新成功！');
      } else {
        // 模拟新增逻辑
        const newId = Math.max(...ads.value.map(a => a.id), 0) + 1;
        ads.value.push({ ...adToSubmit, id: newId });
        totalAds.value++;
        ElMessage.success('广告新增成功！');
      }
      showFormDialog.value = false;
      fetchAds();
    } else {
      ElMessage.error('请检查表单输入');
      return false;
    }
  });
};

const resetForm = (formEl: FormInstance | undefined) => {
  if (!formEl) return;
  formEl.resetFields();
  // 重置 currentAd 到初始状态
  Object.assign(currentAd, {
    id: 0,
    name: '',
    image: '/images/default_ad.jpg',
    link: '',
    status: '启用中',
    publishDate: '',
    endDate: '',
  });
};

// 分页事件
const handleSizeChange = (val: number) => {
  pageSize.value = val;
  fetchAds();
};

const handleCurrentChange = (val: number) => {
  currentPage.value = val;
  fetchAds();
};
</script>

<style scoped>
.ad-management-card {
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
.el-dialog .el-select,
.el-dialog .el-input-number {
  width: 100%;
}

.upload-demo {
  margin-top: 10px;
}

.el-image {
  border-radius: 4px;
}
</style> 