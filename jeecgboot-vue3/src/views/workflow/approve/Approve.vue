<template>
  <div class="size-full flex flex-col">
    <div style="height: 70%; overflow-y: auto; border-bottom: 1px solid #e8e8e8; padding: 10px">
      <!-- 渲染传入的表单组件，设置为只读 -->
      <component v-if="innerForm" :is="innerForm" :taskId="taskId" :businessId="businessId" :instanceId="instanceId" :disabled="true" />
    </div>
    <div style="height: 30%; padding: 10px">
      <a-form :label-col="{ style: { width: '80px' } }" :wrapper-col="{ style: { flex: 1 } }">
        <a-form-item label="审批结果">
          <JDictSelectTag v-model:value="approveResult" dictCode="approve_result" type="radio" />
        </a-form-item>
        <a-form-item label="审批意见" :validate-status="commentError ? 'error' : ''" :help="commentError">
          <a-textarea v-model:value="approveComment" placeholder="请输入审批意见" :rows="4" :maxlength="2000" show-count />
        </a-form-item>
      </a-form>
    </div>
  </div>
</template>

<script lang="ts" setup>
  import { defineProps, defineEmits, ref, watch } from 'vue';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { JDictSelectTag } from '/@/components/Form';
  import { saveFlowApprove } from './approve.api';

  const props = defineProps({
    taskId: { type: [String, Number] },
    businessId: { type: [String, Number] },
    instanceId: { type: [String, Number] },
    innerForm: { type: Object }, // 接收原本应该显示的表单组件
  });

  const emit = defineEmits(['back']);
  const { createMessage } = useMessage();

  const approveResult = ref('1'); // 默认同意
  const approveComment = ref('');
  const commentError = ref('');

  // 监听审批结果变化，如果变为同意，且没有手动输入过意见，可以自动清除错误
  watch(approveResult, (val) => {
    if (val === '1') {
      commentError.value = '';
    }
  });

  function handleBack() {
    emit('back');
  }

  async function processPass() {
    // 校验
    if (approveResult.value === '2' && !approveComment.value) {
      commentError.value = '请填写审批意见';
      return false;
    }
    commentError.value = '';

    try {
      // 保存审批记录
      const res = await saveFlowApprove({
        instanceId: props.instanceId,
        taskId: props.taskId,
        approveResult: approveResult.value,
        approveComment: approveComment.value,
      });
      if (res.success) {
        return true;
      } else {
        createMessage.warning(res.message || '保存审批记录失败');
        return false;
      }
    } catch (e) {
      console.error(e);
      createMessage.error('保存审批记录失败');
      return false;
    }
  }

  defineExpose({
    processPass,
  });
</script>
