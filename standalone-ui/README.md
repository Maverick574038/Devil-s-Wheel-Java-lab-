# 独立 Swing 界面（恢复版）

按分工，朱俊豪负责 Swing 界面。这里的 Main 和 ui 源码从仓库 e94e93c 的 demon-roulette.jar 用 JetBrains 反编译器恢复，并修正集合泛型。原始注释、部分变量名和排版无法还原。ExportAssets 和 Smoke 是本次新增的辅助程序。

该版本通过 demonroulette.engine 调用根目录 JAR 的引擎。与主项目 com.team.buckshot 的接口不同，单独构建，不参与主项目 Maven 打包。运行时请将新编译目录放在 JAR 前面，确保加载恢复版界面。

## 在仓库根目录运行（macOS，JDK 21）

```sh
mkdir -p target/standalone-ui
find standalone-ui -name '*.java' > target/ui-sources.txt
javac -encoding UTF-8 -Xlint:unchecked -Werror -cp demon-roulette.jar -d target/standalone-ui @target/ui-sources.txt
java -Djava.awt.headless=true -cp target/standalone-ui:demon-roulette.jar Smoke
java -cp target/standalone-ui:demon-roulette.jar demonroulette.Main
```

Smoke 检查菜单、规则、对战、结算面板的创建与绘制。完整交互仍需在窗口中测试。

## 图片

UiAssets 用 Java2D 动态绘制背景、生命值、弹药及四种道具。images 中的 9 张 PNG 供查看和复用，程序无需加载它们。改动绘图后可在仓库根目录重新导出。

```sh
(cd standalone-ui && java -Djava.awt.headless=true -cp ../target/standalone-ui:../demon-roulette.jar ExportAssets)
```
