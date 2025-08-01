<template>
  <el-card class="language-support-card">
    <template #header>
      <div class="card-header">
        <span>多语言支持设置</span>
      </div>
    </template>

    <el-form :model="languageSettings" label-width="120px" class="max-w-md">
      <el-form-item label="当前语言">
        <el-select v-model="languageSettings.currentLanguage" placeholder="请选择语言">
          <el-option label="简体中文" value="zh-CN"></el-option>
          <el-option label="English" value="en"></el-option>
          <!-- 更多语言选项可以在这里添加 -->
        </el-select>
      </el-form-item>
      <el-form-item label="启用语言切换器">
        <el-switch v-model="languageSettings.enableSwitcher"></el-switch>
      </el-form-item>
      <el-form-item label="默认语言">
        <el-select v-model="languageSettings.defaultLanguage" placeholder="请选择默认语言">
          <el-option label="简体中文" value="zh-CN"></el-option>
          <el-option label="English" value="en"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="saveLanguageSettings">保存设置</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue';
import { ElMessage } from 'element-plus';

const languageSettings = reactive({
  currentLanguage: 'zh-CN',
  enableSwitcher: true,
  defaultLanguage: 'zh-CN',
});

const saveLanguageSettings = () => {
  console.log('保存多语言设置:', languageSettings);
  ElMessage.success('多语言设置保存成功！');
};
</script>

<style scoped>
.language-support-card {
  margin: 20px;
  min-height: calc(100vh - 100px); /* 减去header和footer的大致高度 */
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style> 