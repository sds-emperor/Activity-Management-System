<template>
  <el-card class="file-center-card">
    <template #header>
      <div class="card-header">
        <span>文件上传中心</span>
      </div>
    </template>

    <div class="file-upload-section">
      <el-upload
        class="upload-demo"
        drag
        action="https://jsonplaceholder.typicode.com/posts/"
        multiple
        :on-success="handleUploadSuccess"
        :on-error="handleUploadError"
        :on-remove="handleRemove"
        :before-upload="beforeUpload"
        :file-list="fileList"
      >
        <el-icon class="el-icon--upload"><upload-filled /></el-icon>
        <div class="el-upload__text">
          将文件拖到此处，或 <em>点击上传</em>
        </div>
        <template #tip>
          <div class="el-upload__tip">
            支持图片、文档等多种格式文件，单文件不超过 5MB。
          </div>
        </template>
      </el-upload>

      <el-button type="primary" :disabled="fileList.length === 0" @click="submitUpload" class="upload-button">确认上传</el-button>
    </div>

    <el-divider>已上传文件列表</el-divider>

    <div class="file-list-section">
      <el-table :data="uploadedFiles" style="width: 100%" border stripe>
        <el-table-column prop="name" label="文件名"></el-table-column>
        <el-table-column prop="size" label="大小" width="120">
          <template #default="scope">
            {{ formatFileSize(scope.row.size) }}
          </template>
        </el-table-column>
        <el-table-column prop="uploadDate" label="上传日期" width="180"></el-table-column>
        <el-table-column prop="url" label="预览/下载" width="150">
          <template #default="scope">
            <el-button type="text" size="small" @click="handlePreview(scope.row)">预览/下载</el-button>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="scope">
            <el-button size="small" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next, jumper"
          :total="totalUploadedFiles"
          :page-sizes="[10, 20, 50, 100]"
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        ></el-pagination>
      </div>
    </div>
  </el-card>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { UploadFilled } from '@element-plus/icons-vue';
import type { UploadFile, UploadFiles } from 'element-plus';

interface UploadedFile {
  id: number;
  name: string;
  size: number;
  uploadDate: string;
  url: string;
}

const fileList = ref<UploadFiles>([]);
const uploadedFiles = ref<UploadedFile[]>([]);
const totalUploadedFiles = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 文件上传相关
const beforeUpload = (file: File) => {
  const isLt5M = file.size / 1024 / 1024 < 5;
  if (!isLt5M) {
    ElMessage.error('上传文件大小不能超过 5MB!');
  }
  return isLt5M;
};

const handleUploadSuccess = (response: any, file: UploadFile, files: UploadFiles) => {
  ElMessage.success(`${file.name} 上传成功！`);
  // 模拟添加到已上传文件列表
  uploadedFiles.value.push({
    id: Math.max(...uploadedFiles.value.map(f => f.id), 0) + 1,
    name: file.name,
    size: file.size || 0,
    uploadDate: new Date().toISOString().split('T')[0],
    url: file.url || URL.createObjectURL(file.raw as Blob),
  });
  totalUploadedFiles.value++;
  fileList.value = files; // 更新文件列表
};

const handleUploadError = (error: Error, file: UploadFile) => {
  ElMessage.error(`${file.name} 上传失败: ${error.message}`);
};

const handleRemove = (file: UploadFile, files: UploadFiles) => {
  ElMessage.info(`${file.name} 已移除`);
  fileList.value = files;
};

const submitUpload = () => {
  // 实际项目中，这里会触发真正的上传操作，例如调用后端接口
  ElMessage.success('所有文件已提交上传！');
  fileList.value = []; // 清空待上传列表
  fetchUploadedFiles(); // 重新加载已上传文件列表
};

// 已上传文件列表相关
const fetchUploadedFiles = () => {
  // 模拟数据获取
  const mockData: UploadedFile[] = Array.from({ length: 50 }, (_, i) => ({
    id: i + 1,
    name: `文件${i + 1}.png`,
    size: (i + 1) * 1024 * 100, // 模拟文件大小
    uploadDate: `2025-05-${(i % 28) + 1}`,
    url: `/public/files/file${(i % 5) + 1}.png`, // 模拟文件URL
  }));

  totalUploadedFiles.value = mockData.length;
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  uploadedFiles.value = mockData.slice(start, end);
};

onMounted(() => {
  fetchUploadedFiles();
});

const formatFileSize = (bytes: number) => {
  if (bytes === 0) return '0 B';
  const k = 1024;
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
};

const handlePreview = (file: UploadedFile) => {
  window.open(file.url, '_blank');
};

const handleDelete = (id: number) => {
  ElMessageBox.confirm(
    `确定要删除ID为 ${id} 的文件吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      // 模拟删除逻辑
      uploadedFiles.value = uploadedFiles.value.filter(f => f.id !== id);
      totalUploadedFiles.value--;
      ElMessage.success('文件删除成功！');
      fetchUploadedFiles();
    })
    .catch(() => {
      ElMessage.info('已取消删除');
    });
};

// 分页事件
const handleSizeChange = (val: number) => {
  pageSize.value = val;
  fetchUploadedFiles();
};

const handleCurrentChange = (val: number) => {
  currentPage.value = val;
  fetchUploadedFiles();
};
</script>

<style scoped>
.file-center-card {
  margin: 20px;
  min-height: calc(100vh - 100px);
}

.card-header {
  font-size: 20px;
  font-weight: bold;
}

.file-upload-section {
  margin-bottom: 30px;
  text-align: center;
}

.upload-demo {
  width: 100%;
  max-width: 600px; /* 限制上传区域宽度 */
  margin: 0 auto 20px auto;
  padding: 20px;
  border: 2px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  transition: border-color 0.3s;
}

.upload-demo:hover {
  border-color: #409eff;
}

.upload-demo .el-upload__text {
  font-size: 16px;
  color: #999;
  margin-top: 10px;
}

.upload-demo .el-icon--upload {
  font-size: 60px;
  color: #c0c4cc;
}

.upload-button {
  margin-top: 20px;
}

.file-list-section {
  margin-top: 20px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.el-button--text {
  padding: 0;
}
</style> 