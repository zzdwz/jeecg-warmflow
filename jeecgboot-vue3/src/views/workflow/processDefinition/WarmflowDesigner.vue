<template>
  <div class="size-full">
    <iframe :src="iframeSrc" class="size-full"></iframe>
  </div>
</template>

<script lang="ts" setup>
  import { computed } from 'vue';
  import { useRoute } from 'vue-router';
  import { useUserStoreWithOut } from '/@/store/modules/user';

  const route = useRoute();
  const userStore = useUserStoreWithOut();

  const id = computed(() => String(route.params.id || route.query.id || ''));
  const isViewer = computed(() => route.name === 'ProcessViewer');

  const disabled = computed(() => (isViewer.value ? 'true' : 'false'));

  const token = computed(() => encodeURIComponent(`${userStore.getToken || ''}`));

  const backendBase = (import.meta.env.VITE_GLOB_DOMAIN_URL || '').replace(/\/+$/, '');
  const iframeSrc = computed(() => {
    const params = [
      `id=${id.value}`,
      `disabled=${disabled.value}`,
      `X-Access-Token=${token.value}`,
      'onlyDesignShow=true', // 直接到设计模式
    ];
    return `${backendBase}/warm-flow-ui/index.html?${params.join('&')}`;
  });
</script>
