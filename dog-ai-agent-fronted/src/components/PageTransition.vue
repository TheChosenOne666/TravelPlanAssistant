<template>
  <div class="page-transition">
    <Transition name="page" mode="out-in">
      <router-view />
    </Transition>
    
    <!-- 页面切换加载指示器 -->
    <div v-if="isLoading" class="loading-overlay">
      <div class="loading-decoration">
        <div class="floating-dot dot-1"></div>
        <div class="floating-dot dot-2"></div>
        <div class="floating-dot dot-3"></div>
      </div>
      <div class="loading-spinner">
        <div class="spinner-outer">
          <div class="spinner-inner">
            <div class="spinner-core"></div>
          </div>
        </div>
        <div class="spinner-particles">
          <div class="particle"></div>
          <div class="particle"></div>
          <div class="particle"></div>
          <div class="particle"></div>
          <div class="particle"></div>
          <div class="particle"></div>
        </div>
      </div>
      <div class="loading-text-container">
        <p class="loading-text">正在加载</p>
        <div class="loading-dots">
          <span class="dot"></span>
          <span class="dot"></span>
          <span class="dot"></span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();
const isLoading = ref(false);

// 监听路由变化，显示加载动画
watch(() => router.currentRoute.value.path, (newPath, oldPath) => {
  if (newPath !== oldPath) {
    isLoading.value = true;
    
    // 模拟加载时间，实际项目中可以监听组件加载完成
    setTimeout(() => {
      isLoading.value = false;
    }, 600);
  }
});
</script>

<style scoped>
.page-transition {
  position: relative;
  min-height: 100vh;
}

/* 治愈系页面切换动画 */
.page-enter-active,
.page-leave-active {
  transition: all 0.8s cubic-bezier(0.4, 0, 0.2, 1);
}

.page-enter-from {
  opacity: 0;
  transform: translateX(15px) scale(0.98);
}

.page-leave-to {
  opacity: 0;
  transform: translateX(-15px) scale(0.98);
}

/* 治愈系加载覆盖层 */
.loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, 
    rgba(255, 255, 255, 0.95) 0%, 
    rgba(250, 250, 250, 0.95) 50%,
    rgba(245, 245, 245, 0.95) 100%
  );
  backdrop-filter: blur(20px);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  z-index: 9999;
  animation: fadeGentleIn 0.6s cubic-bezier(0.4, 0, 0.2, 1);
}

@keyframes fadeGentleIn {
  from {
    opacity: 0;
    backdrop-filter: blur(0px);
    transform: scale(0.95);
  }
  to {
    opacity: 1;
    backdrop-filter: blur(20px);
    transform: scale(1);
  }
}

/* 炫酷加载动画 */
.loading-spinner {
  position: relative;
  width: 80px;
  height: 80px;
  margin-bottom: var(--space-6);
}

.spinner-outer {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  border: 3px solid transparent;
  border-top: 3px solid rgba(237, 107, 107, 0.8);
  border-right: 3px solid rgba(168, 85, 247, 0.6);
  border-radius: 50%;
  animation: spinOuter 2s linear infinite;
}

.spinner-inner {
  position: absolute;
  top: 8px;
  left: 8px;
  width: 64px;
  height: 64px;
  border: 2px solid transparent;
  border-bottom: 2px solid rgba(34, 197, 94, 0.7);
  border-left: 2px solid rgba(249, 115, 22, 0.5);
  border-radius: 50%;
  animation: spinInner 1.5s linear infinite reverse;
}

.spinner-core {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 12px;
  height: 12px;
  background: linear-gradient(135deg, var(--healing-500), var(--gentle-500));
  border-radius: 50%;
  transform: translate(-50%, -50%);
  animation: pulseCore 1s ease-in-out infinite;
  box-shadow: 0 0 20px rgba(237, 107, 107, 0.5);
}

@keyframes spinOuter {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(360deg);
  }
}

@keyframes spinInner {
  0% {
    transform: rotate(0deg);
  }
  100% {
    transform: rotate(-360deg);
  }
}

@keyframes pulseCore {
  0%, 100% {
    transform: translate(-50%, -50%) scale(1);
    box-shadow: 0 0 20px rgba(237, 107, 107, 0.5);
  }
  50% {
    transform: translate(-50%, -50%) scale(1.3);
    box-shadow: 0 0 30px rgba(168, 85, 247, 0.7);
  }
}

/* 炫酷粒子效果 */
.spinner-particles {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
}

.particle {
  position: absolute;
  width: 4px;
  height: 4px;
  background: linear-gradient(135deg, var(--healing-400), var(--gentle-400));
  border-radius: 50%;
  animation: orbitParticle 3s linear infinite;
}

.particle:nth-child(1) {
  animation-delay: 0s;
  top: 0;
  left: 50%;
  transform: translateX(-50%);
}

.particle:nth-child(2) {
  animation-delay: 0.5s;
  top: 50%;
  right: 0;
  transform: translateY(-50%);
}

.particle:nth-child(3) {
  animation-delay: 1s;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
}

.particle:nth-child(4) {
  animation-delay: 1.5s;
  top: 50%;
  left: 0;
  transform: translateY(-50%);
}

.particle:nth-child(5) {
  animation-delay: 2s;
  top: 25%;
  right: 25%;
}

.particle:nth-child(6) {
  animation-delay: 2.5s;
  bottom: 25%;
  left: 25%;
}

@keyframes orbitParticle {
  0% {
    transform: translateX(-50%) translateY(-50%) rotate(0deg) translateX(40px) rotate(0deg);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    transform: translateX(-50%) translateY(-50%) rotate(360deg) translateX(40px) rotate(-360deg);
    opacity: 0;
  }
}

/* 炫酷文字容器 */
.loading-text-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2);
}

.loading-text {
  color: #4b5563;
  font-size: 1.1rem;
  font-weight: 600;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  animation: textGlow 2s ease-in-out infinite;
  background: linear-gradient(135deg, #6b7280, #9ca3af);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

@keyframes textGlow {
  0%, 100% {
    opacity: 0.8;
    transform: scale(1);
    filter: brightness(1);
  }
  50% {
    opacity: 1;
    transform: scale(1.05);
    filter: brightness(1.2);
  }
}

/* 炫酷点动画 */
.loading-dots {
  display: flex;
  gap: 4px;
  align-items: center;
}

.dot {
  width: 6px;
  height: 6px;
  background: linear-gradient(135deg, var(--healing-400), var(--gentle-400));
  border-radius: 50%;
  animation: dotBounce 1.4s ease-in-out infinite;
  box-shadow: 0 0 8px rgba(237, 107, 107, 0.3);
}

.dot:nth-child(1) {
  animation-delay: 0s;
}

.dot:nth-child(2) {
  animation-delay: 0.2s;
}

.dot:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes dotBounce {
  0%, 80%, 100% {
    transform: scale(0.8);
    opacity: 0.6;
  }
  40% {
    transform: scale(1.2);
    opacity: 1;
  }
}

/* 治愈系浮动装饰 */
.loading-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.floating-dot {
  position: absolute;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  animation: floatGentle 3s ease-in-out infinite;
}

.dot-1 {
  background: rgba(237, 107, 107, 0.6);
  top: 20%;
  left: 15%;
  animation-delay: 0s;
}

.dot-2 {
  background: rgba(168, 85, 247, 0.6);
  top: 60%;
  right: 20%;
  animation-delay: 1s;
}

.dot-3 {
  background: rgba(34, 197, 94, 0.6);
  bottom: 25%;
  left: 25%;
  animation-delay: 2s;
}

@keyframes floatGentle {
  0%, 100% {
    transform: translateY(0px) scale(1);
    opacity: 0.6;
  }
  50% {
    transform: translateY(-20px) scale(1.2);
    opacity: 1;
  }
}

/* 响应式调整 */
@media (max-width: 768px) {
  .loading-spinner {
    width: 70px;
    height: 70px;
  }
  
  .spinner-inner {
    top: 6px;
    left: 6px;
    width: 58px;
    height: 58px;
  }
  
  .spinner-core {
    width: 10px;
    height: 10px;
  }
  
  .particle {
    width: 3px;
    height: 3px;
  }
  
  .loading-text {
    font-size: 1rem;
  }
  
  .dot {
    width: 5px;
    height: 5px;
  }
}

@media (max-width: 480px) {
  .loading-spinner {
    width: 60px;
    height: 60px;
  }
  
  .spinner-inner {
    top: 5px;
    left: 5px;
    width: 50px;
    height: 50px;
  }
  
  .spinner-core {
    width: 8px;
    height: 8px;
  }
  
  .particle {
    width: 2px;
    height: 2px;
  }
  
  .loading-text {
    font-size: 0.9rem;
  }
  
  .dot {
    width: 4px;
    height: 4px;
  }
}
</style>
