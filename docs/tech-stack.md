# 技术栈与架构说明

## 技术选型
- 语言：`Kotlin`
- UI：`Jetpack Compose`
- 可视化渲染：`Compose Canvas`
- 运行方式：本地离线，不依赖后端

## 为什么这样选
- `Kotlin + Compose` 适合快速搭原型，页面、状态和动画成本低。
- `Compose Canvas` 足够覆盖首版的二维图形需求：坐标系、函数线、几何图形、柱状图。
- 离线数据模型可以先把产品价值验证清楚，再决定是否接入课程系统或云端配置。

## 原型架构

```mermaid
flowchart TD
    HomeScreen --> TopicScreen
    TopicScreen --> VisualizationLayer
    TopicScreen --> QuizScreen
    VisualizationLayer --> FunctionCanvas
    VisualizationLayer --> GeometryCanvas
    VisualizationLayer --> ProbabilityCanvas
    TopicScreen --> TopicSpec
    QuizScreen --> TopicSpec
```

## 模块划分
- `MainActivity.kt`：安卓入口。
- `MathVisualizerApp.kt`：
  - 首页、专题页、练习页 UI
  - 专题数据模型 `TopicSpec`
  - 3 个 Canvas 可视化实现
  - 本地实验逻辑和反馈逻辑

## 当前约束
- 当前未接入持久化、账号、题库或后端接口。
- 当前未引入第三方数学绘图库，控制实现复杂度。
- 当前仓库环境缺少完整 Android 构建链，因此本次只交付工程代码与结构，不包含已验证的 APK 产物。
