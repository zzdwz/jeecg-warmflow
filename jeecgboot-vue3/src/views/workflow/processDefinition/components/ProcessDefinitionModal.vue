<template>
  <BasicModal v-bind="$attrs" @register="registerModal" title="新增加/编辑流程" width="600px" :footer="false">
    <BasicForm @register="registerForm" @submit="handleSubmit" />
    <div class="text-right mt-4">
      <a-space>
        <a-button @click="closeModal">取消</a-button>
        <a-button type="primary" @click="submit">确认</a-button>
      </a-space>
    </div>
  </BasicModal>
</template>

<script lang="ts" setup>
  import { ref, watch } from 'vue';
  import { BasicModal, useModalInner } from '/@/components/Modal';
  import { BasicForm, useForm } from '/@/components/Form';
  import { saveOrUpdate } from '../processDefinition.api';
  import { useMessage } from '/@/hooks/web/useMessage';

  const emit = defineEmits(['success']);
  const { createMessage } = useMessage();

  const isUpdate = ref(false);
  const record = ref<Recordable>({});

  const [registerForm, { setFieldsValue, validate, submit, resetFields }] = useForm({
    labelWidth: 100,
    showActionButtonGroup: false,
    schemas: [
      {
        field: 'category',
        label: '流程分类',
        component: 'JCategorySelect',
        componentProps: {
          pcode: 'FlowCode',
          placeholder: '请选择流程分类',
        },
        required: true,
      },
      {
        field: 'flowCode',
        label: '流程编号',
        component: 'Input',
        required: true,
        componentProps: { placeholder: '请输入流程编码' },
      },
      {
        field: 'flowName',
        label: '流程名称',
        component: 'Input',
        required: true,
        componentProps: { placeholder: '请输入流程名称' },
      },
      {
        field: 'modelValue',
        label: '设计器模式',
        component: 'RadioGroup',
        componentProps: {
          options: [
            { label: '经典模式', value: 'CLASSICS' },
            { label: '仿钉钉模式', value: 'MIMIC' },
          ],
          buttonStyle: 'solid',
          disabled: true,
        },
        defaultValue: 'CLASSICS',
        required: true,
      },
      {
        field: 'formPath',
        label: '表单路径',
        component: 'Input',
        //required: true,
        componentProps: { placeholder: '示例：/views/demo/form/index.vue 或路由path' },
      },
    ],
  });

  const [registerModal, { setModalProps, closeModal }] = useModalInner((data) => {
    setModalProps({ confirmLoading: false });
    isUpdate.value = !!data?.isUpdate;
    record.value = data?.record || {};
    resetFields();
    if (isUpdate.value && record.value) {
      console.log('record.value', record.value);

      setFieldsValue({
        category: record.value.category,
        flowCode: record.value.flowCode,
        flowName: record.value.flowName,
        // 设计器模式固定为经典
        modelValue: record.value.modelValue,
        formPath: record.value.formPath,
      });
    }
  });

  async function handleSubmit(values: Recordable) {
    await validate();
    const params = { ...record.value, ...values };

    const res = await saveOrUpdate(params);
    if (res && res.success) {
      createMessage.success(isUpdate.value ? '编辑流程定义成功' : '新增流程定义成功');
      closeModal();
      emit('success', { isUpdate: isUpdate.value });
    } else {
      createMessage.error(res?.message || '操作失败');
    }
  }
</script>

<style scoped></style>
