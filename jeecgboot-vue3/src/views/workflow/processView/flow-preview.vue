<!-- 流程图预览组件 -->
<template>
  <div class="h-full w-full">
    <iframe v-if="url" ref="iframeRef" :src="url" class="h-full w-full rounded-[6px] border-none" @load="onIframeLoad"></iframe>
  </div>
</template>

<script setup lang="ts">
  import { computed, ref, unref, watch } from 'vue';
  import { useGlobSetting } from '/@/hooks/setting';
  import { useUserStore } from '/@/store/modules/user';
  import { useAppStore } from '/@/store/modules/app';

  defineOptions({ name: 'FlowPreview' });

  const props = defineProps({
    instanceId: {
      type: String,
      required: true,
    },
  });

  const globSetting = useGlobSetting();
  const userStore = useUserStore();
  const appStore = useAppStore();
  const iframeRef = ref(null);

  const isDark = computed(() => appStore.getDarkMode === 'dark');

  const url = computed(() => {
    if (!props.instanceId) {
      return '';
    }
    let domainUrl = (globSetting.domainUrl || '').replace(/\/+$/, '');
    // 兼容处理：如果配置的是 localhost，但当前是通过 IP 访问的，则替换为当前 IP
    if (domainUrl.includes('localhost') || domainUrl.includes('127.0.0.1')) {
      const hostname = window.location.hostname;
      if (hostname !== 'localhost' && hostname !== '127.0.0.1') {
        domainUrl = domainUrl.replace(/localhost|127\.0\.0\.1/g, hostname);
      }
    }
    const token = userStore.getToken || '';

    // 构建参数
    const params = new URLSearchParams();
    params.append('id', props.instanceId);
    params.append('type', 'FlowChart');
    params.append('X-Access-Token', token);

    return `${domainUrl}/warm-flow-ui/index.html?${params.toString()}`;
  });

  function onIframeLoad() {
    const iframe = unref(iframeRef);
    if (!iframe?.contentWindow) return;

    setTimeout(() => {
      const theme = isDark.value ? 'theme-dark' : 'theme-light';
      iframe.contentWindow?.postMessage({ type: theme }, '*');
      iframe.contentWindow?.postMessage({ method: 'adaptive' }, '*');
    }, 500);
  }

  function adaptive() {
    const iframe = unref(iframeRef);
    if (!iframe?.contentWindow) return;
    iframe.contentWindow.postMessage({ method: 'adaptive' }, '*');
  }

  watch(isDark, (dark) => {
    const iframe = unref(iframeRef);
    if (!iframe?.contentWindow) return;
    const theme = dark ? 'theme-dark' : 'theme-light';
    iframe.contentWindow?.postMessage({ type: theme }, '*');
  });

  defineExpose({ adaptive });
</script>

<style scoped></style>
