<template>
  <div class="system-settings-container p-4">
    <h1 class="text-2xl font-bold mb-4">系统设置</h1>

    <el-tabs v-model="activeTab" class="mb-4">
      <el-tab-pane label="基本设置" name="general">
        <el-form :model="generalSettings" label-width="120px" class="max-w-md">
          <el-form-item label="系统名称">
            <el-input v-model="generalSettings.systemName"></el-input>
          </el-form-item>
          <el-form-item label="联系邮箱">
            <el-input v-model="generalSettings.contactEmail"></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveGeneralSettings">保存</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <el-tab-pane label="通知设置" name="notifications">
        <el-form :model="notificationSettings" label-width="120px" class="max-w-md">
          <el-form-item label="启用邮件通知">
            <el-switch v-model="notificationSettings.emailNotifications"></el-switch>
          </el-form-item>
          <el-form-item label="启用短信通知">
            <el-switch v-model="notificationSettings.smsNotifications"></el-switch>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="saveNotificationSettings">保存</el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <el-tab-pane label="关于" name="about">
        <el-card class="box-card">
          <template #header>
            <div class="card-header">
              <span>系统信息</span>
            </div>
          </template>
          <p><strong>版本:</strong> 1.0.0</p>
          <p><strong>开发者:</strong> 环保志愿者活动管理系统开发团队</p>
          <p><strong>版权所有:</strong> &copy; 2023</p>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue';
import { ElMessage } from 'element-plus';

const activeTab = ref('general');

const generalSettings = reactive({
  systemName: '环保志愿者活动管理系统',
  contactEmail: 'admin@example.com',
});

const notificationSettings = reactive({
  emailNotifications: true,
  smsNotifications: false,
});

const saveGeneralSettings = () => {
  console.log('保存基本设置:', generalSettings);
  ElMessage.success('基本设置保存成功！');
};

const saveNotificationSettings = () => {
  console.log('保存通知设置:', notificationSettings);
  ElMessage.success('通知设置保存成功！');
};
</script>

<style scoped>
.system-settings-container {
  background-color: #ffffff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
</style> 