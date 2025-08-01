<template>
  <el-container class="management-container">
    <el-aside width="200px" class="sidebar">
      <el-menu
        default-active="/management/volunteers"
        class="el-menu-vertical-demo"
        router
      >
        <el-menu-item index="/home">
          <el-icon><HomeFilled /></el-icon>
          <span>返回首页</span>
        </el-menu-item>
        <el-sub-menu index="1">
          <template #title>
            <el-icon><UserFilled /></el-icon>
            <span>用户管理</span>
          </template>
          <el-menu-item index="/management/volunteers">志愿者管理</el-menu-item>
          <!-- <el-menu-item index="/management/administrators">管理员管理</el-menu-item> -->
        </el-sub-menu>
        <el-sub-menu index="2">
          <template #title>
            <el-icon><Operation /></el-icon>
            <span>活动管理</span>
          </template>
          <el-menu-item index="/management/activity-release">活动发布管理</el-menu-item>
          <el-menu-item index="/management/enrollments">活动报名管理</el-menu-item>
          <el-menu-item index="/management/activity-records">活动参与记录</el-menu-item>
          <el-menu-item index="/management/activity-types">活动类型管理</el-menu-item>
          <el-menu-item index="/management/locations">地点管理</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="3">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统设置</span>
          </template>
          <el-menu-item index="/management/announcements">公告通知发布</el-menu-item>
          <el-menu-item index="/management/ad-management">广告位管理</el-menu-item>
          <el-menu-item index="/management/data-statistics">数据统计面板</el-menu-item>
          <el-menu-item index="/management/log-management">日志管理</el-menu-item>
          <el-menu-item index="/management/file-center">文件上传中心</el-menu-item>
          <el-menu-item index="/management/permission-management">权限管理</el-menu-item>
          <el-menu-item index="/management/system-settings">系统设置</el-menu-item>
          <el-menu-item index="/management/comments">评论留言管理</el-menu-item>
          <el-menu-item index="/management/language-support">多语言支持</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/management/leaderboard">
          <el-icon><Medal /></el-icon>
          <span>志愿者积分排行榜</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="management-header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/management' }">管理</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentRouteName }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown>
            <span class="el-dropdown-link">
              管理员 <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>个人中心</el-dropdown-item>
                <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="management-main">
        <router-view></router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { useRouter, useRoute } from 'vue-router';
import { useAuthStore } from '../stores/auth';
import { computed } from 'vue';
import { HomeFilled, UserFilled, Operation, Setting, Medal, ArrowDown } from '@element-plus/icons-vue';

const router = useRouter();
const route = useRoute();
const authStore = useAuthStore();

const logout = () => {
  authStore.logout();
  router.push('/login');
};

const currentRouteName = computed(() => {
  // 根据当前路由的元信息或路径来显示面包屑名称
  // 这里可以根据实际路由配置进行更复杂的逻辑
  if (route.meta.title) {
    return route.meta.title; // 假设路由元信息中定义了 title
  } else if (route.name) {
    // 将路由名称转换为更友好的显示
    return String(route.name).replace(/([A-Z])/g, ' $1').replace(/^./, (str) => str.toUpperCase());
  }
  return '未知页面';
});

</script>

<style scoped>
.management-container {
  min-height: 100vh;
}

.sidebar {
  background-color: #545c64;
  color: #fff;
}

.el-menu-vertical-demo {
  border-right: none;
  background-color: #545c64;
}

.el-menu-vertical-demo:not(.el-menu--collapse) {
  width: 200px;
  min-height: 400px;
}

.el-menu-item, .el-sub-menu {
  color: #fff;
}

.el-menu-item.is-active {
  background-color: #409eff;
}

.el-menu-item:hover, .el-sub-menu__title:hover {
  background-color: #434a50;
}

.management-header {
  background-color: #fff;
  color: #333;
  border-bottom: 1px solid #eee;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.management-main {
  background-color: #f5f7fa;
  padding: 20px;
}

.header-left {
  display: flex;
  align-items: center;
}

.el-breadcrumb {
  font-size: 16px;
}

.el-dropdown-link {
  cursor: pointer;
  color: #606266;
  display: flex;
  align-items: center;
}
</style> 