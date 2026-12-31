package com.withwind.Stars;

import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.nio.charset.CharacterCodingException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.prefs.Preferences;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import com.withwind.Stars.TextFiles.Encoding;

final class Stars implements EditorSession.View {
    private final JFrame frame = new JFrame();
    private final EditorSession editor = new EditorSession(this);
    private final JTextArea text = editor.text;
    private final JLabel status = new JLabel();
    private final JFileChooser chooser = new JFileChooser();
    private final JMenuBar bar = new JMenuBar();
    private final EnumMap<Encoding, JRadioButtonMenuItem> encodings = new EnumMap<>(Encoding.class);
    private final Preferences prefs = Preferences.userNodeForPackage(Stars.class).node("jdk21");
    private final Action undo = action("撤销", "ctrl Z", editor::undo);
    private final Action redo = action("重做", "ctrl Y", editor::redo);
    private FindDialog find;

    Stars() {
        frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { close(); }
        });
        var icon = Stars.class.getResource("YYDS.jpg");
        if (icon != null) frame.setIconImage(new ImageIcon(icon).getImage());
        text.setFont(new Font(prefs.get("font", Font.MONOSPACED), prefs.getInt("style", Font.PLAIN),
                prefs.getInt("size", 16)));
        text.setMargin(new Insets(10, 12, 10, 12));
        text.setTabSize(4);
        text.setLineWrap(prefs.getBoolean("wrap", false));
        text.setWrapStyleWord(true);
        status.setBorder(new EmptyBorder(5, 10, 5, 10));
        status.setVisible(prefs.getBoolean("status", true));
        frame.add(new JScrollPane(text), BorderLayout.CENTER);
        frame.add(status, BorderLayout.SOUTH);
        buildMenus();
        frame.setJMenuBar(bar);
        frame.setMinimumSize(new Dimension(480, 300));
        frame.setBounds(prefs.getInt("x", 100), prefs.getInt("y", 100),
                prefs.getInt("width", 840), prefs.getInt("height", 560));
        var screens = GraphicsEnvironment.getLocalGraphicsEnvironment().getScreenDevices();
        if (java.util.Arrays.stream(screens).noneMatch(s ->
                s.getDefaultConfiguration().getBounds().contains(frame.getLocation()))) {
            frame.setLocationRelativeTo(null);
        }
        text.addCaretListener(e -> updateStatus());
        refresh();
    }

    void show(Path initial) {
        frame.setVisible(true);
        text.requestFocusInWindow();
        if (initial != null) editor.open(initial.toAbsolutePath(), null);
    }

    private void close() {
        editor.beforeLeaving(() -> {
            if (frame.getExtendedState() == Frame.NORMAL) {
                prefs.putInt("x", frame.getX());
                prefs.putInt("y", frame.getY());
                prefs.putInt("width", frame.getWidth());
                prefs.putInt("height", frame.getHeight());
            }
            prefs.put("font", text.getFont().getFamily());
            prefs.putInt("style", text.getFont().getStyle());
            prefs.putInt("size", text.getFont().getSize());
            prefs.putBoolean("wrap", text.getLineWrap());
            prefs.putBoolean("status", status.isVisible());
            frame.dispose();
        });
    }

    private Action action(String title, String keys, Runnable task) {
        var action = new AbstractAction(title) {
            @Override public void actionPerformed(ActionEvent e) {
                if (!editor.busy()) task.run();
            }
        };
        if (keys != null) action.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(keys));
        return action;
    }

    private JMenu menu(String name, int mnemonic) {
        var menu = new JMenu(name);
        menu.setMnemonic(mnemonic);
        return bar.add(menu);
    }

    private void buildMenus() {
        var file = menu("文件", KeyEvent.VK_F);
        file.add(action("新建", "ctrl N", editor::newFile));
        file.add(action("打开…", "ctrl O", this::open));
        file.add(action("保存", "ctrl S", () -> editor.save(false)));
        file.add(action("另存为…", "ctrl shift S", () -> editor.save(true)));
        file.addSeparator();
        file.add(action("退出", "ctrl Q", this::close));

        var edit = menu("编辑", KeyEvent.VK_E);
        var popup = new JPopupMenu();
        Action[] actions = {
                undo, redo, null,
                action("剪切", "ctrl X", text::cut),
                action("复制", "ctrl C", text::copy),
                action("粘贴", "ctrl V", text::paste),
                action("全选", "ctrl A", text::selectAll), null,
                action("查找…", "ctrl F", () -> find(false)),
                action("替换…", "ctrl H", () -> find(true)),
                action("插入时间", "F5", () -> text.replaceSelection(
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))))
        };
        for (Action a : actions) {
            if (a == null) {
                edit.addSeparator();
                popup.addSeparator();
            } else {
                edit.add(a);
                popup.add(a);
            }
        }
        text.setComponentPopupMenu(popup);
        // Swing text components can bind Ctrl+H to backspace before the menu sees it.
        var replaceKey = KeyStroke.getKeyStroke("ctrl H");
        text.getInputMap().put(replaceKey, "stars.replace");
        text.getActionMap().put("stars.replace", action("替换…", null, () -> find(true)));

        var encoding = menu("保存编码", KeyEvent.VK_C);
        var group = new ButtonGroup();
        for (var value : Encoding.values()) {
            var item = new JRadioButtonMenuItem(value.toString());
            item.addActionListener(e -> editor.selectEncoding(value));
            encodings.put(value, item);
            group.add(item);
            encoding.add(item);
        }

        var format = menu("格式", KeyEvent.VK_O);
        var wrap = new JCheckBoxMenuItem("自动换行", text.getLineWrap());
        wrap.addActionListener(e -> text.setLineWrap(wrap.isSelected()));
        format.add(wrap);
        format.add(action("字体…", null, () -> MQFontChooser.choose(frame, text)));
        var view = menu("查看", KeyEvent.VK_V);
        var toggle = new JCheckBoxMenuItem("状态栏", status.isVisible());
        toggle.addActionListener(e -> status.setVisible(toggle.isSelected()));
        view.add(toggle);
        var help = menu("帮助", KeyEvent.VK_H);
        help.add(action("关于 Stars", null, () -> JOptionPane.showMessageDialog(frame,
                "Stars · JDK 21\n原作 YuLiWind，2022\n因误删源码一怒之下重写的版本。",
                "关于 Stars", JOptionPane.INFORMATION_MESSAGE)));
    }

    private void find(boolean replace) {
        if (find == null) find = new FindDialog(frame, editor);
        find.showDialog(replace);
    }

    private void open() {
        var choices = new JComboBox<Object>();
        choices.addItem("自动识别");
        for (var enc : Encoding.values()) {
            if (enc != Encoding.UTF8_BOM) choices.addItem(enc);
        }
        var options = new JPanel(new BorderLayout(0, 6));
        options.add(new JLabel("打开编码"), BorderLayout.NORTH);
        options.add(choices, BorderLayout.CENTER);
        var accessory = new JPanel(new BorderLayout());
        accessory.add(options, BorderLayout.NORTH);
        chooser.setAccessory(accessory);
        chooser.setSelectedFile(null);
        int result = chooser.showOpenDialog(frame);
        chooser.setAccessory(null);
        if (result == JFileChooser.APPROVE_OPTION) {
            Path path = chooser.getSelectedFile().toPath();
            editor.open(path, choices.getSelectedItem() instanceof Encoding enc ? enc : null);
        }
    }

    @Override public Path chooseDestination() {
        chooser.setSelectedFile(editor.path() == null ? new File("未命名.txt") : editor.path().toFile());
        return chooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION
                ? chooser.getSelectedFile().toPath() : null;
    }

    private String name() {
        return editor.path() == null ? "未命名" : editor.path().toString();
    }

    @Override public EditorSession.Choice confirmChanges() {
        int answer = JOptionPane.showOptionDialog(frame, "是否保存对「" + name() + "」的修改？",
                "Stars", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, new String[]{"保存", "不保存", "取消"}, "保存");
        return switch (answer) {
            case 0 -> EditorSession.Choice.SAVE;
            case 1 -> EditorSession.Choice.DISCARD;
            default -> EditorSession.Choice.CANCEL;
        };
    }

    @Override public boolean confirmOverwrite(Path path, boolean externalChange) {
        String prompt = externalChange ? "文件已在外部更改或删除，仍要覆盖吗？" : "文件已存在，是否覆盖？";
        return JOptionPane.showConfirmDialog(frame, path + "\n" + prompt, "确认覆盖",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION;
    }

    @Override public void error(Exception failure) {
        String reason = failure instanceof CharacterCodingException
                ? "无法用当前编码转换文本。请检查打开编码，或选择 UTF-8 保存。"
                : failure.toString();
        JOptionPane.showMessageDialog(frame, reason, "操作失败", JOptionPane.ERROR_MESSAGE);
    }

    @Override public void refresh() {
        boolean busy = editor.busy();
        if (busy && find != null) find.setVisible(false);
        for (int i = 0; i < bar.getMenuCount(); i++) bar.getMenu(i).setEnabled(!busy);
        undo.setEnabled(!busy && editor.canUndo());
        redo.setEnabled(!busy && editor.canRedo());
        encodings.get(editor.encoding()).setSelected(true);
        frame.setTitle((editor.changed() ? "* " : "") + name() + " — Stars");
        updateStatus();
    }

    private void updateStatus() {
        var root = text.getDocument().getDefaultRootElement();
        int offset = text.getCaretPosition();
        int line = root.getElementIndex(offset);
        int column = offset - root.getElement(line).getStartOffset();
        status.setText(editor.busy() ? "正在读写文件…" : "第 %d 行，第 %d 列    |    %s    |    %s    |    已保存 %,d 字节"
                .formatted(line + 1, column + 1, editor.encoding(), editor.baseline().lineEnding(), editor.savedBytes()));
    }
}
