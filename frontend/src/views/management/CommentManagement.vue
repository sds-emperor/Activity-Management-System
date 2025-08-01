<template>
  <el-card class="comment-management-card">
    <template #header>
      <div class="card-header">
        <span>评论留言管理</span>
      </div>
    </template>

    <!-- 搜索表单 -->
    <div class="search-bar">
      <el-input placeholder="请输入评论内容" v-model="searchContent" clearable @keyup.enter="handleSearch" class="search-input"></el-input>
      <el-input placeholder="请输入用户昵称" v-model="searchUserName" clearable @keyup.enter="handleSearch" class="search-input"></el-input>
      <el-select v-model="searchStatus" placeholder="请选择状态" clearable class="search-select">
        <el-option label="待审核" value="待审核"></el-option>
        <el-option label="已通过" value="已通过"></el-option>
        <el-option label="已拒绝" value="已拒绝"></el-option>
      </el-select>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="resetSearch">重置</el-button>
    </div>

    <!-- 评论表格 -->
    <el-table :data="comments" style="width: 100%" border stripe>
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="content" label="评论内容" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column prop="userName" label="用户昵称" width="120"></el-table-column>
      <el-table-column prop="target" label="评论目标" width="150" :show-overflow-tooltip="true"></el-table-column>
      <el-table-column prop="commentDate" label="评论日期" width="120"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getCommentStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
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
            type="warning"
            @click="handleReject(scope.row.id)"
          >拒绝</el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        background
        layout="total, sizes, prev, pager, next, jumper"
        :total="totalComments"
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

interface Comment {
  id: number;
  content: string;
  userName: string;
  target: string; // 例如：活动名称、文章标题
  commentDate: string;
  status: '待审核' | '已通过' | '已拒绝';
}

const comments = ref<Comment[]>([]);
const totalComments = ref(0);
const currentPage = ref(1);
const pageSize = ref(10);

// 搜索相关数据
const searchContent = ref('');
const searchUserName = ref('');
const searchStatus = ref<Comment['status'] | ''>('');

// 模拟数据获取函数
const fetchComments = () => {
  const mockData: Comment[] = Array.from({ length: 50 }, (_, i) => ({
    id: i + 1,
    content: `这是一条关于环保活动${(i % 10) + 1}的评论内容，ID为${i + 1}。`,
    userName: `用户${(i % 20) + 1}`,
    target: `环保活动${(i % 10) + 1}`,
    commentDate: `2025-06-${(i % 28) + 1}`,
    status: ['待审核', '已通过', '已拒绝'][i % 3] as Comment['status'],
  }));

  let filteredData = mockData;

  if (searchContent.value) {
    filteredData = filteredData.filter(c => c.content.includes(searchContent.value));
  }
  if (searchUserName.value) {
    filteredData = filteredData.filter(c => c.userName.includes(searchUserName.value));
  }
  if (searchStatus.value) {
    filteredData = filteredData.filter(c => c.status === searchStatus.value);
  }

  totalComments.value = filteredData.length;
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  comments.value = filteredData.slice(start, end);
};

onMounted(() => {
  fetchComments();
});

// 根据评论状态返回 Element Plus Tag 的类型
const getCommentStatusType = (status: Comment['status']) => {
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
  fetchComments();
};

const resetSearch = () => {
  searchContent.value = '';
  searchUserName.value = '';
  searchStatus.value = '';
  currentPage.value = 1;
  fetchComments();
};

// 审核操作
const handleApprove = (id: number) => {
  ElMessageBox.confirm(
    `确定要通过ID为 ${id} 的评论吗？`,
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      const index = comments.value.findIndex(c => c.id === id);
      if (index !== -1) {
        comments.value[index].status = '已通过';
        ElMessage.success('评论已通过！');
      }
    })
    .catch(() => {
      ElMessage.info('已取消操作');
    });
};

const handleReject = (id: number) => {
  ElMessageBox.confirm(
    `确定要拒绝ID为 ${id} 的评论吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      const index = comments.value.findIndex(c => c.id === id);
      if (index !== -1) {
        comments.value[index].status = '已拒绝';
        ElMessage.warning('评论已拒绝！');
      }
    })
    .catch(() => {
      ElMessage.info('已取消操作');
    });
};

const handleDelete = (id: number) => {
  ElMessageBox.confirm(
    `确定要删除ID为 ${id} 的评论吗？`,
    '警告',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      // 模拟删除逻辑
      comments.value = comments.value.filter(c => c.id !== id);
      totalComments.value--;
      ElMessage.success('评论删除成功！');
      fetchComments();
    })
    .catch(() => {
      ElMessage.info('已取消删除');
    });
};

// 分页事件
const handleSizeChange = (val: number) => {
  pageSize.value = val;
  fetchComments();
};

const handleCurrentChange = (val: number) => {
  currentPage.value = val;
  fetchComments();
};
</script>

<style scoped>
.comment-management-card {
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
</style> 