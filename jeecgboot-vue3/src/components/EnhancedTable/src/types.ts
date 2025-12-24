import type { BasicTableProps } from '/@/components/Table';

export interface EnhancedTableProps extends BasicTableProps {
  /**
   * 是否铺满父容器
   * @default false
   */
  fullToParent?: boolean;
  
  /**
   * 最小高度（当fullToParent为true时有效）
   * @default 200
   */
  minHeight?: number;
  
  /**
   * 高度偏移量（当fullToParent为true时有效）
   * @default 0
   */
  heightOffset?: number;
}