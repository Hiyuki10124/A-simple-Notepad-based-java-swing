# Stars 1.6

<img src="com.withwind/com/withwind/Stars/YYDS.jpg" align="right" width="96" alt="Stars 窗口图标">

Stars 是一个用 Java Swing 写的中文记事本，保留了 2022 年的学习项目原貌。除了文本编辑器，仓库里还有用 C/C++ 读写文件的 JNI 实验，以及自定义类加载器和 Java 字节码解析工具。

项目的来历写在「关于 Stars」里。

> 因误删源码一怒之下重写的版本。

> [!WARNING]
> **请用文件副本体验。** 打开已有文件后，按 Ctrl+S 不会写回修改。关闭窗口时，即使选择「取消」，程序也会退出。请先把需要保留的内容复制到其他编辑器中保存。

## 可以试试

- 在「编码」菜单中选择 GBK、UTF-8 或 Unicode，再打开对应编码的文本文件。默认使用 GBK，切换编码不会重新读取已打开的文件。
- 在「编辑」菜单中打开查找与替换，选择向上或向下查找，也可以区分大小写。
- 右键打开编辑菜单，剪切、复制、粘贴或在文末追加当前时间。
- 在「格式」菜单中调整字体、字形和字号，或开启自动换行。
- 打开文件后，在「查看」菜单中显示状态栏，查看系统名称、文件大小、路径和编码。

## 运行

在有图形桌面的环境中安装 JDK 21。以下命令使用 Windows PowerShell，已在 JDK 21.0.7 下验证编译。

~~~powershell
git clone https://github.com/Hiyuki10124/A-simple-Notepad-based-java-swing.git
Set-Location A-simple-Notepad-based-java-swing

$src = "com.withwind/com/withwind/Stars"
javac -encoding UTF-8 -sourcepath com.withwind -d bin "$src/ClientStars.java"
Copy-Item "$src/YYDS.jpg" "bin/com/withwind/Stars/"
java -cp bin com.withwind.Stars.ClientStars
~~~

请保留复制图标的步骤。程序启动时会从类路径加载 `YYDS.jpg`，而 `javac` 只会编译 Java 源文件。

- **编译警告**　原版 [module-info.java](com.withwind/module-info.java) 在两条 `opens` 声明中把包名 `com.withwind.utils` 当作模块名，因此会出现两条警告。上面的命令仍可完成编译。
- **本地库提示**　仓库保留了 [JNI 源码](Native/)，未包含预编译的动态库。启动时若提示缺少 Stars 动态链接库，关闭提示后使用默认的 Java 模式即可。
- **使用 Eclipse**　通过 *File → Import → Existing Projects into Workspace* 导入仓库根目录，运行 `ClientStars`。原工程的编译级别为 Java 18。

## 源码导览

| 文件或目录 | 内容 |
| --- | --- |
| [ClientStars.java](com.withwind/com/withwind/Stars/ClientStars.java) | 程序入口，创建编辑器窗口 |
| [Stars.java](com.withwind/com/withwind/Stars/Stars.java) | 菜单、编辑区、查找替换、后台读写和窗口设置 |
| [MQFontChooser.java](com.withwind/com/withwind/Stars/MQFontChooser.java) | 自定义字体选择对话框 |
| [Client.java](com.withwind/com/withwind/Stars/Client.java) | 已弃用的启动器，使用自定义类加载器和反射 |
| [utils/](com.withwind/com/withwind/utils/) | 文件读写工具、类加载器和字节码解析实验 |
| [Native/](Native/) | C、C++ 源文件和 JNI 头文件 |

## 其他已知问题

- 另存为时，程序会检查目标文件是否可写，导致全新的文件名无法通过检查。
- 通过按键判断文档是否修改，可能漏掉空格、换行或右键粘贴。新建或打开文件前也没有保存提醒。
- 撤销菜单尚未绑定操作，自动换行开启后无法关闭。
- ASCII 菜单项误写为 `ACSII`，选择后会触发编码异常。

[查看原始源码提交](https://github.com/Hiyuki10124/A-simple-Notepad-based-java-swing/commit/800ec61c9ae6068d27f5e9650e65ddb682ebec39)
