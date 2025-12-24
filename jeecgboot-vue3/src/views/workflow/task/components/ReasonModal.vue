<template>
  <Modal :visible="visible" :title="title" @ok="handleOk" @cancel="handleCancel" :confirmLoading="loading">
    <a-textarea v-model:value="text" placeholder="请输入原因" :rows="4" />
  </Modal>
</template>

<script lang="ts" setup>
  import { ref, watch } from 'vue';
  import { Modal, Input } from 'ant-design-vue';
  import { useMessage } from '/@/hooks/web/useMessage';

  const ATextarea = Input.TextArea;
  const { createMessage } = useMessage();

  const props = defineProps({
    visible: { type: Boolean, default: false },
    title: { type: String, default: '请输入原因' },
    loading: { type: Boolean, default: false },
  });

  const emit = defineEmits(['update:visible', 'ok']);

  const text = ref('');

  watch(
    () => props.visible,
    (newVal) => {
      if (newVal) {
        text.value = '';
      }
    }
  );

  function handleCancel() {
    emit('update:visible', false);
  }

  function handleOk() {
    if (!text.value) {
      createMessage.warning('请输入原因');
      return;
    }
    emit('ok', text.value);
  }
</script>
