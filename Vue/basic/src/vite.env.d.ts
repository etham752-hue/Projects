declare module '*.vue' {
  import type { DefineComponent } from 'vue';
  // 定义.vue文件的类型（兼容所有Vue组件）
  const component: DefineComponent<{}, {}, any>;
  export default component;
}