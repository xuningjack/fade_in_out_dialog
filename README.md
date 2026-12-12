# 淡入淡出对话框

用 Kotlin 和 Jetpack Compose 重写的 Android 对话框示例。点击按钮后，一块圆角面板以淡入出现；点击空白处或使用系统返回时，先播放淡出，动画结束后再关闭窗口。

## 运行界面

截图来自 Android 17（API 37）模拟器。窄屏把宽度压到约 240dp，用来确认面板会缩小并留在屏幕内。

| 竖屏主界面 | 淡入完成后的对话框 | 横屏 | 窄屏 | 深色模式 |
| --- | --- | --- | --- | --- |
| ![竖屏主界面](images/portrait-home.png) | ![淡入完成后的对话框](images/portrait-dialog.png) | ![横屏](images/landscape-dialog.png) | ![窄屏](images/narrow-dialog.png) | ![深色模式](images/dark-home.png) |

## 兼容范围

版本份额取自 2026 年 10 月 1 日 Google Play 七天活跃设备分布（经 Android Studio 分布数据公开转载）。Android 7.0 到 Android 17 合计约 99.4%。Android 6 及更早合计约 0.5%，且多年没有安全更新，不纳入主流范围。

| 配置 | 取值 | 原因 |
| --- | --- | --- |
| minSdk | 24（Android 7.0） | 覆盖仍有活跃设备的主流版本 |
| compileSdk | 37.2 | 按当前 Compose 稳定版编译 Android 17 |
| targetSdk | 37（Android 17） | 按最新系统行为运行，而不是靠兼容开关绕开 |

因此界面按这些行为实现：

- 全屏绘制，并用安全区 insets 把面板留在状态栏、导航栏和刘海之内
- Android 13 及以上走预测性返回，手指滑动时面板跟着变透明，松手则淡出，取消则回到完全显示
- Android 12 及以上使用系统动态取色，更早版本使用固定的浅色和深色方案
- 面板最大 300dp，左右至少留 30dp；更窄的屏幕会缩小面板，而不是画出屏幕

## 架构

应用只有一个界面，所以没有拆成多个 Gradle 模块。职责按包分开：界面状态在 `ui/home`，对话框的阶段和动画在 `ui/dialog`，颜色在 `ui/theme`。

```mermaid
flowchart TD
    activity[MainActivity]
    screen[HomeScreen]
    model[HomeViewModel]
    dialog[FadeAnimDialog]
    phase[FadeDialogController]
    panel[OperatePanel]

    activity --> screen
    screen --> model
    screen --> dialog
    dialog --> phase
    dialog --> panel
    model -->|打开或关闭请求| dialog
    dialog -->|淡入淡出事件| model
```

`FadeDialogController` 只有四个阶段：隐藏、淡入中、已显示、淡出中。淡出开始后，进入动画的结束回调不会再把阶段改成已显示。窗口会一直留到淡出结束，然后才通知界面关闭。旋转或切换深色模式后，如果对话框已经完全显示，会直接恢复，不再重播淡入。

动画时长 500ms，和系统 `fade_in` / `fade_out` 使用的 `config_longAnimTime` 一致。淡入用减速曲线，淡出用加速曲线。面板是圆角 30dp、描边 2dp 的深色方块，边长不超过 300dp。

主界面上的状态文案对应四个回调：淡入开始、淡入结束、淡出开始、淡出结束。

## 构建

需要 JDK 17 和已安装的 Android SDK Platform 37.2。

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleRelease
```

`assembleDebug` 和打开 R8 的 `assembleRelease` 都已通过。单元测试覆盖对话框阶段机。界面在 Android 17 模拟器上验证了竖屏打开、空白处关闭、横屏、约 240dp 窄屏和深色模式。
