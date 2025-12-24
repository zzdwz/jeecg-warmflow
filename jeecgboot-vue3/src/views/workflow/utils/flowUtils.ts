export function getFlowStatusColor(status: string) {
  if (status === 'draft') {
    return 'default'; // 灰色
  }
  if (status === '8') {
    return 'green'; // 绿色
  }
  if (['1', '2'].includes(status)) {
    return 'orange'; // 桔黄色
  }
  if (['4', '5', '6'].includes(status)) {
    return 'red'; // 红色
  }
  return 'blue'; // 淡蓝色
}
