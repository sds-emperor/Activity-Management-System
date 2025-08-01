<template>
  <div class="login-register-container">
    <el-card class="box-card">
      <el-tabs v-model="activeTab" class="login-register-tabs">
        <el-tab-pane label="登录" name="login">
          <el-form :model="loginForm" :rules="loginRules" ref="loginFormRef" label-width="80px" class="login-form">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="loginForm.username" placeholder="请输入用户名"></el-input>
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input type="password" v-model="loginForm.password" placeholder="请输入密码" show-password></el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleLogin">登录</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="注册" name="register">
          <el-form :model="registerForm" :rules="registerRules" ref="registerFormRef" label-width="80px" class="register-form">
            <el-form-item label="用户名" prop="username">
              <el-input v-model="registerForm.username" placeholder="请输入用户名"></el-input>
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input type="password" v-model="registerForm.password" placeholder="请输入密码" show-password></el-input>
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input type="password" v-model="registerForm.confirmPassword" placeholder="请再次输入密码" show-password></el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleRegister">注册</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue';
import { ElMessage } from 'element-plus';
import type { FormInstance, FormRules } from 'element-plus';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../stores/auth';

const activeTab = ref('login');
const router = useRouter();
const authStore = useAuthStore();

// 登录表单数据和规则
const loginFormRef = ref<FormInstance>();
const loginForm = reactive({
  username: '',
  password: '',
});

const loginRules = reactive<FormRules>({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 15, message: '用户名长度在 3 到 15 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' },
  ],
});

const handleLogin = () => {
  loginFormRef.value?.validate(async (valid) => {
    if (valid) {
      // 模拟登录逻辑，实际应调用后端接口
      try {
        // 假设登录成功后后端返回 token 和用户信息
        const mockToken = 'mock-jwt-token';
        const mockUser = { username: loginForm.username, role: 'volunteer' };
        authStore.login(mockToken, mockUser);
        ElMessage.success('登录成功！');
        router.push('/home'); // 登录成功后跳转到首页
      } catch (error) {
        ElMessage.error('登录失败，请检查用户名或密码。');
        console.error('Login error:', error);
      }
    } else {
      ElMessage.error('请检查登录表单');
      return false;
    }
  });
};

// 注册表单数据和规则
const registerFormRef = ref<FormInstance>();
const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
});

const registerRules = reactive<FormRules>({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 15, message: '用户名长度在 3 到 15 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: (rule, value, callback) => {
      if (value === '') {
        callback(new Error('请再次输入密码'));
      } else if (value !== registerForm.password) {
        callback(new Error('两次输入的密码不一致!'));
      } else {
        callback();
      }
    }, trigger: 'blur' },
  ],
});

const handleRegister = () => {
  registerFormRef.value?.validate(async (valid) => {
    if (valid) {
      // 模拟注册逻辑，实际应调用后端接口
      try {
        // 注册成功后可以自动登录，或者提示用户前往登录
        ElMessage.success('注册成功！请登录。');
        console.log('注册数据:', registerForm);
        activeTab.value = 'login'; // 注册成功后切换回登录标签页
      } catch (error) {
        ElMessage.error('注册失败，请稍后再试。');
        console.error('Register error:', error);
      }
    } else {
      ElMessage.error('请检查注册表单');
      return false;
    }
  });
};
</script>

<style scoped>
.login-register-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f0f2f5; /* 页面背景色 */
}

.box-card {
  width: 480px; /* 卡片宽度 */
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1); /* 阴影效果 */
}

.login-register-tabs .el-tab-pane {
  padding: 20px;
}

.login-form, .register-form {
  padding-right: 20px; /* 调整表单内边距 */
}

.el-button {
  width: 100%; /* 按钮宽度填充 */
}
</style> 