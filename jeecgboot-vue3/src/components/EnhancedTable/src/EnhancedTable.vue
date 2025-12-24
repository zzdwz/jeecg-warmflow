<template>
  <div ref="wrapRef" :class="getWrapperClass" :style="getWrapperStyle">
    <BasicTable ref="tableRef" v-bind="$attrs" @register="handleRegister" @change="handleChange" @fetch-success="handleFetchSuccess">
      <!-- 透传所有插槽 -->
      <template #[item]="data" v-for="item in Object.keys($slots)" :key="item">
        <slot :name="item" v-bind="data || {}"></slot>
      </template>
    </BasicTable>
  </div>
</template>

<script lang="ts">
  import type { TableActionType } from '/@/components/Table';

  import { defineComponent, ref, computed, unref, onMounted, onUnmounted, nextTick, watch } from 'vue';
  import { BasicTable, useTable } from '/@/components/Table';
  import { useWindowSizeFn } from '/@/hooks/event/useWindowSizeFn';
  import { useDesign } from '/@/hooks/web/useDesign';
  import { propTypes } from '/@/utils/propTypes';

  export default defineComponent({
    name: 'EnhancedTable',
    components: { BasicTable },
    inheritAttrs: false,
    props: {
      // 是否铺满父容器
      fullToParent: propTypes.bool.def(false),
      // 最小高度（当fullToParent为true时有效）
      minHeight: propTypes.number.def(200),
      // 高度偏移量（当fullToParent为true时有效）
      heightOffset: propTypes.number.def(0),
    },
    emits: ['register', 'change'],
    setup(props, { emit, attrs, expose }) {
      const wrapRef = ref<HTMLElement | null>(null);
      const tableRef = ref<InstanceType<typeof BasicTable> | null>(null);
      const [registerTable, tableAction] = useTable();
      const tableReadyRef = ref(false);

      const { prefixCls } = useDesign('enhanced-table');

      // 存储父容器高度
      const parentHeightRef = ref<number | null>(null);
      let parentResizeObserver: ResizeObserver | null = null;
      let formResizeObserver: ResizeObserver | null = null;

      // 获取包装类名
      const getWrapperClass = computed(() => {
        return [
          prefixCls,
          attrs.class,
          {
            [`${prefixCls}-full-parent`]: props.fullToParent,
          },
        ];
      });

      const getWrapperStyle = computed(() => {
        const style: Recordable = {};
        if (props.fullToParent && parentHeightRef.value) {
          style.height = `${parentHeightRef.value}px`;
          style.display = 'flex';
          style.flexDirection = 'column';
          style.overflow = 'hidden';
          style.boxSizing = 'border-box';
        }
        return style;
      });

      function calcParentHeight() {
        if (!props.fullToParent) return;

        nextTick(() => {
          const wrapperEl = unref(wrapRef);
          if (!wrapperEl) return;

          const parentEl = wrapperEl.parentElement;
          if (!parentEl) return;

          const parentRect = parentEl.getBoundingClientRect();
          const computedStyle = window.getComputedStyle(parentEl);
          const paddingTop = parseInt(computedStyle.paddingTop) || 0;
          const paddingBottom = parseInt(computedStyle.paddingBottom) || 0;
          const borderTop = parseInt(computedStyle.borderTopWidth) || 0;
          const borderBottom = parseInt(computedStyle.borderBottomWidth) || 0;

          let availableHeight = parentRect.height - paddingTop - paddingBottom - borderTop - borderBottom;

          if (props.heightOffset) {
            availableHeight -= props.heightOffset;
          }

          if (props.minHeight && availableHeight < props.minHeight) {
            availableHeight = props.minHeight;
          }

          parentHeightRef.value = availableHeight;

          nextTick(() => {
            const parentEl2 = wrapperEl.parentElement;
            if (!parentEl2) return;
            const pRect = parentEl2.getBoundingClientRect();
            const pStyle = window.getComputedStyle(parentEl2);
            const pb = parseFloat(pStyle.paddingBottom) || 0;
            const bb = parseFloat(pStyle.borderBottomWidth) || 0;

            const wStyle = window.getComputedStyle(wrapperEl);
            const wpb = parseFloat(wStyle.paddingBottom) || 0;

            const viewportBottom = window.document.documentElement.clientHeight;
            const parentContentBottom = pRect.bottom - bb - pb;
            let delta = viewportBottom - parentContentBottom + wpb + (props.heightOffset || 0);
            if (delta < 0) delta = 0;

            if (tableReadyRef.value && tableAction?.setProps) {
              try {
                tableAction.setProps({ canResize: true, resizeHeightOffset: delta, scroll: undefined });
                tableAction.redoHeight?.();
              } catch {}
            }
          });
        });
      }

      // 处理表格变化
      const handleChange = (...args: any[]) => {
        emit('change', ...args);
        if (tableReadyRef.value)
          nextTick(() => {
            try {
              tableAction.setShowPagination?.(true);
            } catch {}
            calcParentHeight();
          });
      };

      // 监听窗口大小变化
      useWindowSizeFn(() => {
        if (tableReadyRef.value) calcParentHeight();
      }, 280);

      // 监听fullToParent属性变化
      watch(
        () => props.fullToParent,
        (newVal) => {
          if (newVal) {
            calcParentHeight();
          } else {
            parentHeightRef.value = null;
          }
        },
        { immediate: true }
      );

      onMounted(() => {
        if (props.fullToParent) {
          calcParentHeight();
          const wrapperEl = unref(wrapRef);
          const parentEl = wrapperEl?.parentElement || null;
          if (parentEl && typeof ResizeObserver !== 'undefined') {
            const debounce = (fn: () => void, delay = 120) => {
              let t: any;
              return () => {
                clearTimeout(t);
                t = setTimeout(fn, delay);
              };
            };
            const onResize = debounce(() => {
              if (tableReadyRef.value) calcParentHeight();
            });
            parentResizeObserver = new ResizeObserver(onResize);
            parentResizeObserver.observe(parentEl);
          }
          // 监听搜索表单区尺寸变化（展开/收起高级条件）
          const formEl = wrapperEl?.querySelector('.ant-form') as HTMLElement | null;
          if (formEl && typeof ResizeObserver !== 'undefined') {
            const debounceForm = (fn: () => void, delay = 200) => {
              let t: any;
              return () => {
                clearTimeout(t);
                t = setTimeout(fn, delay);
              };
            };
            const onFormResize = debounceForm(() => {
              if (tableReadyRef.value) calcParentHeight();
            });
            formResizeObserver = new ResizeObserver(onFormResize);
            formResizeObserver.observe(formEl);
          }
        }

        // 暴露增强的表格操作方法
        const enhancedTableAction: TableActionType = {
          ...tableAction,
          redoHeight: () => {
            calcParentHeight();
            tableAction.redoHeight();
          },
        };

        emit('register', enhancedTableAction);
      });

      onUnmounted(() => {
        parentHeightRef.value = null;
        if (parentResizeObserver) {
          try {
            parentResizeObserver.disconnect();
          } catch {}
          parentResizeObserver = null;
        }
        if (formResizeObserver) {
          try {
            formResizeObserver.disconnect();
          } catch {}
          formResizeObserver = null;
        }
      });

      // 暴露方法
      expose({
        ...tableAction,
        redoHeight: () => {
          calcParentHeight();
          tableAction.redoHeight?.();
        },
      });

      function handleRegister(...args: any[]) {
        registerTable.apply(undefined, args as any);
        tableReadyRef.value = true;
        nextTick(() => {
          try {
            tableAction.setShowPagination?.(true);
          } catch {}
          calcParentHeight();
        });
      }

      function handleFetchSuccess() {
        if (tableReadyRef.value)
          nextTick(() => {
            try {
              tableAction.setShowPagination?.(true);
            } catch {}
            calcParentHeight();
          });
      }

      return {
        wrapRef,
        tableRef,
        handleRegister,
        getWrapperClass,
        getWrapperStyle,
        handleChange,
        handleFetchSuccess,
      };
    },
  });
</script>

<style lang="less">
  @prefix-cls: ~'@{namespace}-enhanced-table';

  .@{prefix-cls} {
    max-width: 100%;

    &-full-parent {
      height: 100%;
      display: flex;
      flex-direction: column;
      box-sizing: border-box;

      .ant-table-wrapper {
        flex: 1;
        display: flex;
        flex-direction: column;
        min-height: 0;
      }

      .ant-spin-nested-loading,
      .ant-spin-container,
      .ant-table,
      .ant-table-container,
      .ant-table-content {
        flex: 1;
        display: flex;
        flex-direction: column;
        min-height: 0;
      }

      .ant-table-body {
        flex: 1;
        min-height: 0;
        overflow: auto;
      }

      .ant-table-footer,
      .ant-pagination {
        flex-shrink: 0;
      }
      .ant-pagination {
        margin-top: 8px;
        margin-bottom: 0;
        min-height: 32px;
      }
    }
  }
</style>
