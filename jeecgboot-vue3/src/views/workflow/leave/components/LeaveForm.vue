<script lang="ts" setup>
  import { ref, computed, onMounted, watch, unref } from 'vue';
  import { BasicForm, useForm } from '/@/components/Form';
  import { formSchema } from '../leave.data';
  import { addLeaveApi, editLeaveApi, queryLeaveByIdApi } from '../leave.api';
  import { useMessage } from '/@/hooks/web/useMessage';

  const props = defineProps({
    disabled: { type: Boolean, default: false },
    businessId: { type: String, default: '' },
    instanceId: { type: String, default: '' },
    id: { type: String, default: '' },
  });

  const emit = defineEmits(['success', 'register']);
  const { createMessage } = useMessage();
  const formRef = ref();

  const [registerForm, { setFieldsValue, resetFields, validate, getFieldsValue }] = useForm({
    labelWidth: 100,
    schemas: formSchema,
    showActionButtonGroup: false,
    baseColProps: { span: 24 },
  });

  // 监听 businessId 或 id 的变化，加载数据
  watch(
    () => props.businessId || props.id,
    async (val) => {
      if (val) {
        await loadData(val);
      } else {
        await resetFields();
      }
    },
    { immediate: true }
  );

  async function loadData(id: string) {
    try {
      const res = await queryLeaveByIdApi(id);
      if (res) {
        await setFieldsValue(res);
      }
    } catch (e) {
      console.error('加载请假数据失败:', e);
    }
  }

  // 供外部调用（如 Modal）的提交方法
  async function submit() {
    try {
      const values = await validate();
      const isEdit = !!values.id;
      const resp = isEdit ? await editLeaveApi(values) : await addLeaveApi(values);
      const success = resp?.success !== false;
      const msg = resp?.message || (isEdit ? '编辑成功' : '新增成功');
      if (success) {
        if (!props.instanceId) {
          createMessage.success(msg);
          emit('success');
        }
        return true;
      } else {
        createMessage.error(msg || '操作失败');
        return false;
      }
    } catch (e: any) {
      createMessage.error(e?.message || '提交失败');
      return false;
    }
  }

  // 供工作流调用，返回 boolean
  async function processPass() {
    return await submit();
  }

  defineExpose({
    processPass,
    submit,
    validate,
    resetFields,
    setFieldsValue,
  });
</script>

<template>
  <div class="p-2">
    <BasicForm @register="registerForm" :disabled="disabled" />
  </div>
</template>
