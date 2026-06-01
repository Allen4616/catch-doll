<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script setup>
</script>

<style>
:root {
  --cd-primary: #ff5a1f;
  --cd-primary-dark: #e64512;
  --cd-primary-soft: #fff1e8;
  --cd-orange: #ff8a3d;
  --cd-bg: #f6f7fb;
  --cd-card: #ffffff;
  --cd-title: #1f2937;
  --cd-text: #4b5563;
  --cd-muted: #9ca3af;
  --cd-line: #edf0f5;
  --cd-success: #16a34a;
  --cd-warning: #f59e0b;
  --cd-danger: #ef4444;
  --cd-info: #2563eb;
  --cd-radius: 8px;
  --cd-shadow: 0 8px 24px rgba(15, 23, 42, 0.07);
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  color: var(--cd-text);
  background: var(--cd-bg);
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", "Microsoft YaHei", sans-serif;
}

#app {
  width: 100%;
  height: 100vh;
}

.el-button--primary {
  --el-button-bg-color: var(--cd-primary);
  --el-button-border-color: var(--cd-primary);
  --el-button-hover-bg-color: var(--cd-primary-dark);
  --el-button-hover-border-color: var(--cd-primary-dark);
  --el-button-active-bg-color: var(--cd-primary-dark);
  --el-button-active-border-color: var(--cd-primary-dark);
}

.el-card {
  border: 1px solid var(--cd-line);
  border-radius: var(--cd-radius);
  box-shadow: var(--cd-shadow);
}

.el-card__header {
  border-bottom-color: var(--cd-line);
}

.el-table {
  --el-table-header-bg-color: #fafafa;
  --el-table-border-color: var(--cd-line);
  --el-table-row-hover-bg-color: #fff8f3;
  border-radius: var(--cd-radius);
}

.el-tag.el-tag--warning {
  --el-tag-bg-color: #fff7d6;
  --el-tag-border-color: #fde68a;
  --el-tag-text-color: #b45309;
}

.el-tag.el-tag--success {
  --el-tag-bg-color: #eaf8ef;
  --el-tag-border-color: #bbf7d0;
  --el-tag-text-color: var(--cd-success);
}

.el-tag.el-tag--danger {
  --el-tag-bg-color: #fff1f2;
  --el-tag-border-color: #fecdd3;
  --el-tag-text-color: var(--cd-danger);
}

.el-tag.el-tag--info {
  --el-tag-bg-color: #eaf1ff;
  --el-tag-border-color: #bfdbfe;
  --el-tag-text-color: var(--cd-info);
}
</style>
