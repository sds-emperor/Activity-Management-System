import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import LoginRegister from '../views/LoginRegister.vue'
import ManagementLayout from '../views/ManagementLayout.vue'
import VolunteerManagement from '../views/VolunteerManagement.vue'
import ActivityReleaseManagement from '../views/ActivityReleaseManagement.vue'
import ActivityEnrollmentManagement from '../views/ActivityEnrollmentManagement.vue'
import ActivityParticipationRecords from '../views/ActivityParticipationRecords.vue'
import ActivityTypeManagement from '../views/ActivityTypeManagement.vue'
import LocationManagement from '../views/LocationManagement.vue'
import AnnouncementManagement from '../views/AnnouncementManagement.vue'
import AdManagement from '../views/AdManagement.vue'
import DataStatistics from '../views/DataStatistics.vue'
import LogManagement from '../views/LogManagement.vue'
import FileCenter from '../views/FileCenter.vue'
import SystemSettings from '../views/management/SystemSettings.vue'
import PermissionManagement from '../views/management/PermissionManagement.vue'
import CommentManagement from '../views/management/CommentManagement.vue'
import LanguageSupport from '../views/management/LanguageSupport.vue'
import Leaderboard from '../views/management/Leaderboard.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/login'
    },
    {
      path: '/login',
      name: 'login',
      component: LoginRegister,
      meta: { title: '登录/注册' }
    },
    {
      path: '/home',
      name: 'home',
      component: HomeView,
      meta: { title: '首页' }
    },
    {
      path: '/management',
      name: 'management',
      component: ManagementLayout,
      meta: { title: '管理中心' },
      children: [
        {
          path: 'volunteers',
          name: 'volunteer-management',
          component: VolunteerManagement,
          meta: { title: '志愿者管理' }
        },
        {
          path: 'activity-release',
          name: 'activity-release-management',
          component: ActivityReleaseManagement,
          meta: { title: '活动发布管理' }
        },
        {
          path: 'enrollments',
          name: 'activity-enrollment-management',
          component: ActivityEnrollmentManagement,
          meta: { title: '活动报名管理' }
        },
        {
          path: 'activity-records',
          name: 'activity-participation-records',
          component: ActivityParticipationRecords,
          meta: { title: '活动参与记录' }
        },
        {
          path: 'activity-types',
          name: 'activity-type-management',
          component: ActivityTypeManagement,
          meta: { title: '活动类型管理' }
        },
        {
          path: 'locations',
          name: 'location-management',
          component: LocationManagement,
          meta: { title: '地点管理' }
        },
        {
          path: 'announcements',
          name: 'announcement-management',
          component: AnnouncementManagement,
          meta: { title: '公告通知发布' }
        },
        {
          path: 'ad-management',
          name: 'ad-management',
          component: AdManagement,
          meta: { title: '广告位管理' }
        },
        {
          path: 'data-statistics',
          name: 'data-statistics-panel',
          component: DataStatistics,
          meta: { title: '数据统计面板' }
        },
        {
          path: 'log-management',
          name: 'log-management',
          component: LogManagement,
          meta: { title: '日志管理' }
        },
        {
          path: 'file-center',
          name: 'file-center',
          component: FileCenter,
          meta: { title: '文件上传中心' }
        },
        {
          path: 'permission-management',
          name: 'permission-management',
          component: PermissionManagement,
          meta: { title: '权限管理' }
        },
        {
          path: 'settings',
          name: 'SystemSettings',
          component: SystemSettings,
          meta: { title: '系统设置' },
        },
        {
          path: 'comments',
          name: 'CommentManagement',
          component: CommentManagement,
          meta: { title: '评论留言管理' },
        },
        {
          path: 'language-support',
          name: 'LanguageSupport',
          component: LanguageSupport,
          meta: { title: '多语言支持' },
        },
        {
          path: 'leaderboard',
          name: 'Leaderboard',
          component: Leaderboard,
          meta: { title: '志愿者积分排行榜' },
        },
        // 其他管理模块的子路由将在这里添加
      ]
    },
    {
      path: '/about',
      name: 'about',
      // route level code-splitting
      // this generates a separate chunk (About.[hash].js) for this route
      // which is lazy-loaded when the route is visited.
      component: () => import('../views/AboutView.vue'),
      meta: { title: '关于' }
    },
  ],
})

export default router
