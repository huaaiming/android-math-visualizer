# Android Math Visualizer Prototype

这是一个面向初中生的安卓数学知识可视化原型，目标是在 4-8 周内验证“动态可视化讲概念”是否能显著提升理解体验。

## 当前原型包含
- `一次函数图像`：用滑杆观察 `k` 与 `b` 对图像的影响。
- `几何变换观察`：对比原图形与平移、旋转后的图形。
- `频率接近概率`：通过抛硬币实验观察频率向理论概率收敛。

## 目录说明
- `app/`：安卓 Compose 原型代码
- `docs/topics.md`：首版 3 个专题与教学目标
- `docs/wireframes.md`：首页、专题页、练习页低保真结构
- `docs/tech-stack.md`：技术栈与架构约束
- `docs/interaction-model.md`：统一交互模型定义
- `docs/prototype-sprint.md`：4-8 周迭代节奏与验收节点

## 说明
- 当前仓库原本不是安卓工程，因此原型被放在独立目录 `tools/android-math-visualizer/` 中。
- 由于本机缺少 `gradle`/Android SDK 完整构建链，本次未实际执行构建；代码与工程结构已按 Android Studio/Gradle 项目方式组织。
