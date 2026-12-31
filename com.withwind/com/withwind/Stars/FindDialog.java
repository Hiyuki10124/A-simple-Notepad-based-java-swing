package com.withwind.Stars;

import java.awt.*;
import javax.swing.*;

final class FindDialog extends JDialog {
    private final EditorSession editor;
    private final JTextField query = new JTextField(22);
    private final JTextField replacement = new JTextField(22);
    private final JCheckBox exact = new JCheckBox("区分大小写");
    private final JCheckBox backwards = new JCheckBox("向上查找");
    private final JLabel message = new JLabel(" ");

    FindDialog(JFrame owner, EditorSession editor) {
        super(owner, "查找与替换", false);
        this.editor = editor;
        JPanel body = new JPanel(new BorderLayout(8, 8));
        body.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setContentPane(body);
        var labels = new JPanel(new GridLayout(2, 1, 0, 8));
        labels.add(new JLabel("查找"));
        labels.add(new JLabel("替换为"));
        body.add(labels, BorderLayout.WEST);
        var inputs = new JPanel(new GridLayout(2, 1, 0, 8));
        inputs.add(query);
        inputs.add(replacement);
        body.add(inputs, BorderLayout.CENTER);

        var buttons = new JPanel(new GridLayout(3, 1, 0, 4));
        var next = new JButton("查找下一个");
        var replace = new JButton("替换");
        var all = new JButton("全部替换");
        buttons.add(next);
        buttons.add(replace);
        buttons.add(all);
        body.add(buttons, BorderLayout.EAST);
        var footer = new JPanel(new BorderLayout());
        var options = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        options.add(exact);
        options.add(backwards);
        footer.add(options, BorderLayout.WEST);
        footer.add(message, BorderLayout.EAST);
        body.add(footer, BorderLayout.SOUTH);

        next.addActionListener(e -> find(false));
        replace.addActionListener(e -> find(true));
        all.addActionListener(e -> replaceAll());
        getRootPane().setDefaultButton(next);
        getRootPane().registerKeyboardAction(e -> setVisible(false),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setLocationRelativeTo(owner);
    }

    void showDialog(boolean editing) {
        var selected = editor.text.getSelectedText();
        if (selected != null && !selected.contains("\n")) query.setText(selected);
        message.setText(" ");
        setVisible(true);
        var field = editing ? replacement : query;
        field.requestFocusInWindow();
        field.selectAll();
    }

    private Search search() {
        if (query.getText().isEmpty()) {
            message.setText("请输入查找内容");
            query.requestFocusInWindow();
            return null;
        }
        return new Search(query.getText(), exact.isSelected());
    }

    private void find(boolean replace) {
        var search = search();
        if (search == null || editor.busy()) return;
        var text = editor.text;
        boolean up = backwards.isSelected();
        if (replace && search.matches(text.getSelectedText())) {
            int start = text.getSelectionStart();
            editor.replace(start, text.getSelectionEnd(), replacement.getText());
            text.setCaretPosition(up ? start : start + replacement.getText().length());
        }
        var hit = search.find(text.getText(), up ? text.getSelectionStart() : text.getSelectionEnd(), up);
        if (hit == null) {
            message.setText("没有更多匹配项");
        } else {
            message.setText(" ");
            text.select(hit.start(), hit.end());
            text.getCaret().setSelectionVisible(true);
        }
    }

    private void replaceAll() {
        var search = search();
        if (search == null || editor.busy()) return;
        String original = editor.text.getText();
        var result = search.replaceAll(original, replacement.getText());
        if (!result.text().equals(original)) editor.replace(0, original.length(), result.text());
        message.setText("已替换 " + result.count() + " 处");
    }
}
