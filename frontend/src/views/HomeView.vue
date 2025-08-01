<template>
  <el-container class="common-layout">
    <el-header class="app-header">
      <!-- 顶部导航栏内容 -->
      <div class="header-content">
        <div class="logo">环保志愿者系统</div>
        <el-menu mode="horizontal" :ellipsis="false" router>
          <el-menu-item index="/home">首页</el-menu-item>
          <el-menu-item index="/management/activity-release">活动</el-menu-item>
          <el-menu-item index="/management">管理</el-menu-item>
        </el-menu>
        <div class="flex-grow" />
        <el-dropdown>
          <span class="el-dropdown-link">
            用户 <el-icon class="el-icon--right"><arrow-down /></el-icon>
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
    <el-main class="app-main">
      <!-- 轮播图区域 -->
      <section class="carousel-section">
        <h2>环保宣传轮播</h2>
        <div class="swiper-container-wrapper">
          <swiper
            :modules="modules"
            :slides-per-view="1"
            :space-between="0"
            :loop="true"
            :autoplay="{ delay: 3000, disableOnInteraction: false }"
            :pagination="{ clickable: true }"
            :navigation="true"
            class="mySwiper"
          >
            <swiper-slide v-for="(image, index) in carouselImages" :key="index">
              <img :src="image.src" :alt="image.alt" class="carousel-image" />
              <div class="carousel-overlay">{{ image.alt }}</div>
            </swiper-slide>
          </swiper>
        </div>
      </section>

      <!-- 数据概览卡片 -->
      <section class="data-overview-section">
        <h2>数据概览</h2>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-card shadow="hover">
              <template #header><div>当前活动数</div></template>
              <div class="card-content">123</div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover">
              <template #header><div>已报名人数</div></template>
              <div class="card-content">456</div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover">
              <template #header><div>最新活动列表</div></template>
              <div class="card-content">
                <ul>
                  <li>活动A - 2023-10-26</li>
                  <li>活动B - 2023-10-25</li>
                  <li>活动C - 2023-10-24</li>
                </ul>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </section>

      <!-- 快捷入口按钮 -->
      <section class="quick-access-section">
        <h2>快捷入口</h2>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-button type="primary" size="large" @click="goToActivityRelease">发布活动</el-button>
          </el-col>
          <el-col :span="6">
            <el-button type="success" size="large" @click="goToVolunteerManagement">管理志愿者</el-button>
          </el-col>
          <el-col :span="6">
            <el-button type="warning" size="large" @click="goToEnrollmentManagement">查看报名</el-button>
          </el-col>
          <el-col :span="6">
            <el-button type="info" size="large" @click="goToDataStatistics">统计报表</el-button>
          </el-col>
        </el-row>
      </section>

    </el-main>
    <el-footer class="app-footer">
      <!-- 底部信息栏内容 -->
      <p>&copy; 2023 环保志愿者活动管理系统. All rights reserved.</p>
      <p>联系方式: example@example.com | 备案号: XXX-XXXXXX</p>
    </el-footer>
  </el-container>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router';
import { useAuthStore } from '../stores/auth';
import { ArrowDown } from '@element-plus/icons-vue';

// Swiper 相关的导入
import { Swiper, SwiperSlide } from 'swiper/vue';
import { Autoplay, Pagination, Navigation } from 'swiper/modules';
// Swiper 样式
import 'swiper/css';
import 'swiper/css/pagination';
import 'swiper/css/navigation';

const router = useRouter();
const authStore = useAuthStore();

const logout = () => {
  authStore.logout();
  router.push('/login');
};

// 快捷入口导航函数
const goToActivityRelease = () => {
  router.push('/management/activity-release');
};

const goToVolunteerManagement = () => {
  router.push('/management/volunteers');
};

const goToEnrollmentManagement = () => {
  router.push('/management/enrollments');
};

const goToDataStatistics = () => {
  router.push('/management/data-statistics');
};

// Swiper 模块
const modules = [Autoplay, Pagination, Navigation];

// 轮播图图片数据 (模拟)
const carouselImages = [
  { src: '/images/carousel1.jpg', alt: '保护地球，从我做起' },
  { src: '/images/carousel2.jpg', alt: '绿色出行，低碳生活' },
  { src: '/images/carousel3.jpg', alt: '垃圾分类，变废为宝' },
  { src: '/images/carousel4.jpg', alt: '节约能源，共创未来' },
  { src: '/images/carousel5.jpg', alt: '爱护森林，守护自然生态' },
  { src: '/images/carousel6.jpg', alt: '减少污染，让空气更清新' },
  { src: '/images/carousel7.jpg', alt: '环保志愿者，行动在身边' },
  { src: '/images/carousel8.jpg', alt: '关爱环境，共建美好家园' }
];
</script>

<style scoped>
.common-layout {
  min-height: 100vh;
}

.app-header {
  background-color: #409eff; /* Element Plus Primary Color */
  color: #fff;
  display: flex;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.header-content {
  display: flex;
  width: 100%;
  align-items: center;
}

.logo {
  font-size: 24px;
  font-weight: bold;
  margin-right: 30px;
}

.el-menu {
  background-color: transparent;
  border-bottom: none;
}

.el-menu--horizontal > .el-menu-item {
  color: #fff;
}

.el-menu--horizontal > .el-menu-item:hover {
  background-color: #50aaff;
}

.flex-grow {
  flex-grow: 1;
}

.el-dropdown-link {
  color: #fff;
  cursor: pointer;
  display: flex;
  align-items: center;
}

.app-main {
  padding: 20px;
  background-color: #f5f7fa;
}

.app-footer {
  background-color: #333;
  color: #eee;
  text-align: center;
  padding: 20px;
  font-size: 14px;
}

.carousel-section,
.data-overview-section,
.quick-access-section {
  margin-bottom: 30px;
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.carousel-section h2,
.data-overview-section h2,
.quick-access-section h2 {
  margin-top: 0;
  margin-bottom: 20px;
  color: #333;
  font-size: 20px;
  border-bottom: 1px solid #eee;
  padding-bottom: 10px;
}

.card-content {
  font-size: 28px;
  font-weight: bold;
  text-align: center;
  color: #606266;
}

.card-content ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.card-content ul li {
  padding: 8px 0;
  border-bottom: 1px dashed #eee;
  font-size: 16px;
  color: #909399;
}

.card-content ul li:last-child {
  border-bottom: none;
}

.quick-access-section .el-button {
  width: 100%;
}

/* Swiper 样式 */
.swiper-container-wrapper {
  width: 100%;
  height: 300px; /* 控制轮播图高度 */
  border-radius: 8px;
  overflow: hidden;
}

.mySwiper {
  width: 100%;
  height: 100%;
}

.carousel-image {
  width: 100%;
  height: 100%;
  object-fit: cover; /* 确保图片覆盖整个区域并保持比例 */
}

.carousel-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  background: rgba(0, 0, 0, 0.5); /* 半透明背景 */
  color: #fff;
  padding: 10px;
  font-size: 18px;
  text-align: center;
}
</style>
