<script lang="ts" setup>
  import { ref } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import LeaveForm from './LeaveForm.vue';

  const leaveFormRef = ref();
  const leaveId = ref('');
  const emit = defineEmits(['success', 'register']);

  const [registerModal, { setModalProps, closeModal }] = useModalInner(async (data) => {
    setModalProps({ confirmLoading: false });
    leaveId.value = data?.record?.id || '';

    // 如果是新增，且表单组件已挂载，调用重置
    // 注意：如果是首次打开，LeaveForm 可能还未挂载，id 变化会自动触发 LeaveForm 的 watch
    // 但为了保险起见，如果组件已存在，手动重置一下
    if (!leaveId.value && leaveFormRef.value) {
      await leaveFormRef.value.resetFields();
    }
  });

  async function handleSubmit() {
    setModalProps({ confirmLoading: true });
    try {
      if (!leaveFormRef.value) return;

      // 调用 LeaveForm 的 submit 方法
      const success = await leaveFormRef.value.submit();

      if (success) {
        closeModal();
        emit('success');
      }
    } finally {
      setModalProps({ confirmLoading: false });
    }
  }
</script>

<template>
  <BasicModal title="请假申请" @register="registerModal" @ok="handleSubmit">
    <LeaveForm ref="leaveFormRef" :id="leaveId" />
  </BasicModal>
</template>
