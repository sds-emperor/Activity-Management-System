import { defineStore } from 'pinia';

export const useAuthStore = defineStore('auth', {
  state: () => ({
    isAuthenticated: false, // 用户是否已认证
    token: null as string | null, // 认证令牌
    user: null as any | null, // 用户信息
  }),
  actions: {
    // 模拟登录
    login(token: string, user: any) {
      this.isAuthenticated = true;
      this.token = token;
      this.user = user;
      // 实际应用中，这里会存储 token 到 localStorage 或 sessionStorage
      localStorage.setItem('token', token);
      localStorage.setItem('user', JSON.stringify(user));
    },
    // 模拟登出
    logout() {
      this.isAuthenticated = false;
      this.token = null;
      this.user = null;
      localStorage.removeItem('token');
      localStorage.removeItem('user');
    },
    // 检查本地存储，用于页面刷新后恢复登录状态
    checkAuth() {
      const token = localStorage.getItem('token');
      const user = localStorage.getItem('user');
      if (token && user) {
        this.isAuthenticated = true;
        this.token = token;
        this.user = JSON.parse(user);
      }
    },
  },
}); 