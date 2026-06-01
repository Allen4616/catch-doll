<template>
  <slot />
</template>

<script setup>
</script>

<style>
page {
  background: #f6f7fb;
  color: #111827;
  font-size: 28rpx;
}

.page {
  min-height: 100vh;
  padding: 24rpx;
  box-sizing: border-box;
  background: #f6f7fb;
}

.toolbar {
  display: flex;
  gap: 16rpx;
  align-items: center;
  margin-bottom: 20rpx;
}

.input {
  min-height: 72rpx;
  padding: 0 20rpx;
  background: #fff;
  border: 1rpx solid #edf0f5;
  border-radius: 8rpx;
  box-sizing: border-box;
}

.button {
  min-height: 72rpx;
  padding: 0 24rpx;
  border-radius: 8rpx;
  color: #fff;
  background: #ff5a1f;
  border: 1rpx solid transparent;
  box-sizing: border-box;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  line-height: 1;
  white-space: nowrap;
}

.button.secondary {
  color: #ff5a1f;
  background: #fff1e8;
  border-color: #ffd4bf;
}

.button.danger {
  color: #fff;
  background: #dc2626;
}

.button.success {
  background: #16a34a;
}

.list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.item {
  background: #fff;
  border-radius: 8rpx;
  padding: 24rpx;
  border: 1rpx solid #edf0f5;
  box-shadow: 0 10rpx 28rpx rgba(15, 23, 42, 0.05);
}

.row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16rpx;
}

.title {
  font-size: 32rpx;
  font-weight: 700;
  color: #111827;
}

.muted {
  color: #6b7280;
  font-size: 24rpx;
}

.price {
  color: #ff5a1f;
  font-weight: 800;
}

.image {
  width: 160rpx;
  height: 160rpx;
  border-radius: 8rpx;
  background: #eef2f7;
}

.form {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
}

.tag {
  display: inline-flex;
  align-items: center;
  min-height: 36rpx;
  max-width: 100%;
  padding: 0 12rpx;
  color: #ff5a1f;
  background: #fff1e8;
  border-radius: 999rpx;
  font-size: 22rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.status-tag {
  display: inline-flex;
  align-items: center;
  min-height: 40rpx;
  max-width: 180rpx;
  padding: 0 14rpx;
  color: #b45309;
  background: #fff7d6;
  border-radius: 999rpx;
  font-size: 22rpx;
  font-weight: 700;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.empty-state {
  margin-top: 120rpx;
  padding: 48rpx 32rpx;
  text-align: center;
  background: #fff;
  border-radius: 8rpx;
  border: 1rpx solid #edf0f5;
}

.empty-title {
  color: #1f2937;
  font-size: 32rpx;
  font-weight: 800;
}

.empty-desc {
  margin: 12rpx 0 28rpx;
  color: #9ca3af;
  font-size: 24rpx;
  line-height: 36rpx;
}
</style>
