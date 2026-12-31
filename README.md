# Stars · JDK 21

<img src="com.withwind/com/withwind/Stars/YYDS.jpg" align="right" width="88" alt="Stars 图标">

Stars 是 YuLiWind 在 2022 年写的中文 Swing 记事本。这个分支保留了原来的图标、字体预览和「关于」里的那句故事，重新实现了文件读写和编辑流程。

> 因误删源码一怒之下重写的版本。

[原版 Stars 1.6](https://github.com/Hiyuki10124/A-simple-Notepad-based-java-swing/tree/main) 保留在 `main`。本页对应 `refactor/jdk21`。

## 快速开始

使用 JDK 21，确保 `java`、`javac`、`jar` 都在 PATH 中。无需安装第三方依赖或 JNI 动态库。

在 Windows PowerShell 中运行

~~~powershell
git clone --branch refactor/jdk21 https://github.com/Hiyuki10124/A-simple-Notepad-based-java-swing.git
Set-Location A-simple-Notepad-based-java-swing
.\build.ps1 -Run
~~~

已有本地仓库时，切换到 `refactor/jdk21` 后直接执行最后一行即可。构建产物是 `dist/Stars.jar`。下次可直接运行，也可以指定一个已存在的文件。

~~~powershell
java -jar dist/Stars.jar
java -jar dist/Stars.jar "C:\Notes\日记.txt"
~~~

在 Eclipse 中导入现有工程，选用 JDK 21，运行 [ClientStars](com.withwind/com/withwind/Stars/ClientStars.java)。旧入口 `Client` 和仓库中的字节码、JNI 实验不参与编辑器启动。

## 使用

| 操作 | 快捷键 |
| --- | --- |
| 新建、打开、保存、另存为 | Ctrl+N、Ctrl+O、Ctrl+S、Ctrl+Shift+S |
| 撤销、重做 | Ctrl+Z、Ctrl+Y |
| 查找、替换 | Ctrl+F、Ctrl+H |
| 插入当前时间 | F5 |
| 退出 | Ctrl+Q |

- 标题前的星号表示有未保存的修改。新建、打开和退出都会检查修改。选择保存时，程序会等待写入成功，取消或写入失败则保留当前文档。
- 文件在外部被修改或删除后，再次保存需要确认。写入时先在目标目录生成临时文件，文件系统支持时采用原子替换。因此需要目标目录的写入权限。
- 打开时优先识别 UTF-8 和 UTF-16 的 BOM，无 BOM 时先尝试 UTF-8，再尝试 GBK。自动判断可能有歧义，出现乱码时请在打开对话框中指定编码重新打开。
- 新文档默认 UTF-8。「保存编码」控制下次写入的编码。若文字无法用所选编码表示，程序会中止保存并提示更换编码。
- 保留 LF、CRLF 或 CR 换行习惯，不自动补末尾换行。混合换行的文件编辑后会统一采用第一处换行的格式。
- 查找和替换按字面匹配，支持区分大小写、向上查找和整篇替换。一次「全部替换」可以一次撤销。
- 「格式」可切换自动换行或选择字体。状态栏显示行列、编码、换行格式和上次保存的字节数。窗口位置、字体及显示选项保存在当前用户的偏好设置中。

## 构建与测试

~~~powershell
.\build.ps1           # 编译并生成 JAR
.\build.ps1 -Test     # 无界面测试
.\build.ps1 -GuiTest  # 同时运行 Swing 窗口测试，需要桌面环境
~~~

[编辑器测试](tests/EditorTest.java) 使用临时文件检查编码往返、换行、查找替换、撤销、覆盖冲突及保存失败后的行为。[窗口测试](tests/WindowTest.java) 验证启动参数、图标、菜单、快捷键、保存与关闭。

## 源码导览

| 代码 | 职责 |
| --- | --- |
| [Stars](com.withwind/com/withwind/Stars/Stars.java) | 中文菜单、窗口、状态栏、文件选择和确认对话框 |
| [EditorSession](com.withwind/com/withwind/Stars/EditorSession.java) | 管理文档、撤销历史和保存流程，用 Java 21 虚拟线程执行文件任务，回到 Swing 事件线程更新界面 |
| [TextFiles](com.withwind/com/withwind/Stars/TextFiles.java) | 编解码、换行、磁盘版本检查和文件替换 |
| [Search](com.withwind/com/withwind/Stars/Search.java) 与 [FindDialog](com.withwind/com/withwind/Stars/FindDialog.java) | 文本匹配和查找替换窗口 |
| [MQFontChooser](com.withwind/com/withwind/Stars/MQFontChooser.java) | 字体、字形、中文字号和实时预览 |

编辑器将整个文件读入内存，并保留上一次的磁盘内容用于冲突检查，适合普通文本文件。
