<template>
  <el-card class="announcement-management-card">
    <template #header>
      <div class="card-header">
        <span>公告通知发布</span>
        <el-button type="primary" @click="handleAdd">发布公告</el-button>
      </div>
    </template>

    <!-- 搜索表单 -->
    <div class="search-bar">
      <el-input placeholder="请输入公告标题" v-model="searchTitle" clearable @keyup.enter="handleSearch" class="search-input"></el-input>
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

    <!-- 公告表格 -->
    <el-table :data="announcements" style="width: 100%" border stripe>
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="title" label="标题"></el-table-column>
      <el-table-column prop="content" label="内容" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column prop="publishDate" label="发布日期" width="120"></el-table-column>
      <el-table-column prop="publisher" label="发布人" width="100"></el-table-column>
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
        :total="totalAnnouncements"
        :page-sizes="[10, 20, 50, 100]"
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      ></el-pagination>
    </div>

    <!-- 新增/编辑公告模态框 -->
    <el-dialog
      v-model="showFormDialog"
      :title="isEditMode ? '编辑公告' : '发布新公告'"
      width="700px"
      @close="resetForm(formRef)"
    >
      <el-form :model="currentAnnouncement" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="currentAnnouncement.title"></el-input>
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input type="textarea" :rows="5" v-model="currentAnnouncement.content"></el-input>
        </el-form-item>
        <el-form-item label="发布人" prop="publisher">
          <el-input v-model="currentAnnouncement.publisher"></el-input>
        </el-form-item>
        <el-form-item label="发布日期" prop="publishDate">
          <el-date-picker
            v-model="currentAnnouncement.publishDate"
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

interface Announcement {
  id: number;
  title: string;
  content: string;
  publishDate: string;
  publisher: string;
}

const announcements = ref<Announcement[]>([]);
const totalAnnouncements = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 搜索相关数据
const searchTitle = ref('');
const searchDateRange = ref<[Date, Date] | null>(null);

// 模态框和表单相关数据
const showFormDialog = ref(false);
const isEditMode = ref(false);
const currentAnnouncement = reactive<Announcement>({
  id: 0,
  title: '',
  content: '',
  publishDate: '',
  publisher: '',
});
const formRef = ref<FormInstance>();

// 模拟数据获取函数
const fetchAnnouncements = () => {
  // 实际应用中会调用后端接口，并根据 currentPage, pageSize, searchTitle, searchDateRange 传递参数
  const mockData: Announcement[] = Array.from({ length: 40 }, (_, i) => ({
    id: i + 1,
    title: `系统公告${i + 1}：关于环保活动的通知`,
    content: `这是系统公告${i + 1}的详细内容，请各位志愿者及时查阅。`,
    publishDate: `2025-0${(i % 6) + 1}-${(i % 28) + 1}`,
    publisher: `管理员${(i % 3) + 1}`,
  }));

  let filteredData = mockData;

  if (searchTitle.value) {
    filteredData = filteredData.filter(a => a.title.includes(searchTitle.value));
  }
  if (searchDateRange.value && searchDateRange.value.length === 2) {
    const [startDate, endDate] = searchDateRange.value;
    filteredData = filteredData.filter(a => {
      const announcementDate = new Date(a.publishDate);
      return announcementDate >= startDate && announcementDate <= endDate;
    });
  }

  totalAnnouncements.value = filteredData.length;
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  announcements.value = filteredData.slice(start, end);
};

onMounted(() => {
  fetchAnnouncements();
});

// 搜索和重置
const handleSearch = () => {
  currentPage.value = 1;
  fetchAnnouncements();
};

const resetSearch = () => {
  searchTitle.value = '';
  searchDateRange.value = null;
  currentPage.value = 1;
  fetchAnnouncements();
};

// 表单验证规则
const formRules = reactive<FormRules>({
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }],
  publisher: [{ required: true, message: '请输入发布人', trigger: 'blur' }],
  publishDate: [{ required: true, message: '请选择发布日期', trigger: 'change' }],
});

// 表单操作
const handleAdd = () => {
  isEditMode.value = false;
  resetForm(formRef.value);
  showFormDialog.value = true;
};

const handleEdit = (announcement: Announcement) => {
  isEditMode.value = true;
  Object.assign(currentAnnouncement, {
    ...announcement,
    publishDate: new Date(announcement.publishDate), // 将日期字符串转换为 Date 对象以便 el-date-picker 正常显示
  });
  showFormDialog.value = true;
};

const handleDelete = (id: number) => {
  ElMessageBox.confirm(
    `确定要删除ID为 ${id} 的公告吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      // 模拟删除逻辑
      announcements.value = announcements.value.filter(a => a.id !== id);
      totalAnnouncements.value--;
      ElMessage.success('公告删除成功！');
      fetchAnnouncements();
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
      const announcementToSubmit = { ...currentAnnouncement, publishDate: currentAnnouncement.publishDate instanceof Date ? currentAnnouncement.publishDate.toISOString().split('T')[0] : currentAnnouncement.publishDate };

      if (isEditMode.value) {
        // 模拟编辑逻辑
        const index = announcements.value.findIndex(a => a.id === announcementToSubmit.id);
        if (index !== -1) {
          Object.assign(announcements.value[index], announcementToSubmit);
        }
        ElMessage.success('公告信息更新成功！');
      } else {
        // 模拟新增逻辑
        const newId = Math.max(...announcements.value.map(a => a.id), 0) + 1;
        announcements.value.push({ ...announcementToSubmit, id: newId });
        totalAnnouncements.value++;
        ElMessage.success('公告发布成功！');
      }
      showFormDialog.value = false;
      fetchAnnouncements();
    } else {
      ElMessage.error('请检查表单输入');
      return false;
    }
  });
};

const resetForm = (formEl: FormInstance | undefined) => {
  if (!formEl) return;
  formEl.resetFields();
  // 重置 currentAnnouncement 到初始状态
  Object.assign(currentAnnouncement, {
    id: 0,
    title: '',
    content: '',
    publishDate: '',
    publisher: '',
  });
};

// 分页事件
const handleSizeChange = (val: number) => {
  pageSize.value = val;
  fetchAnnouncements();
};

const handleCurrentChange = (val: number) => {
  currentPage.value = val;
  fetchAnnouncements();
};
</script>

<style scoped>
.announcement-management-card {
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
.el-dialog .el-select,
.el-dialog .el-input-number {
  width: 100%;
}
</style> 