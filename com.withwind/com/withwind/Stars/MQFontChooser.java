package com.withwind.Stars;

import java.awt.*;
import javax.swing.*;

final class MQFontChooser {
    private MQFontChooser() {}

    static void choose(JFrame owner, JTextArea text) {
        var current = text.getFont();
        var families = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        var family = new JComboBox<>(families);
        family.setSelectedItem(current.getFamily());
        var style = new JComboBox<>(new String[]{"常规", "粗体", "斜体", "粗斜体"});
        style.setSelectedIndex(current.getStyle());
        var size = new JSpinner(new SpinnerNumberModel(current.getSize(), 1, 999, 1));
        var preset = new JComboBox<>(new String[]{"自定义", "初号", "小初", "一号", "小一", "二号",
                "小二", "三号", "小三", "四号", "小四", "五号", "小五", "六号", "小六", "七号", "八号"});
        int[] points = {0, 42, 36, 26, 24, 22, 18, 16, 15, 14, 12, 10, 9, 8, 7, 6, 5};
        var preview = new JLabel("神马都是浮云！ Stars 0123456789", SwingConstants.CENTER);
        preview.setPreferredSize(new Dimension(380, 90));
        Runnable update = () -> preview.setFont(new Font((String) family.getSelectedItem(),
                style.getSelectedIndex(), (int) size.getValue()));
        family.addActionListener(e -> update.run());
        style.addActionListener(e -> update.run());
        preset.addActionListener(e -> {
            int index = preset.getSelectedIndex();
            if (index > 0) size.setValue(points[index]);
        });
        size.addChangeListener(e -> {
            if (points[preset.getSelectedIndex()] != (int) size.getValue()) preset.setSelectedIndex(0);
            update.run();
        });
        update.run();
        var fields = new JPanel(new GridLayout(0, 2, 8, 6));
        fields.add(new JLabel("字体"));
        fields.add(family);
        fields.add(new JLabel("字形"));
        fields.add(style);
        fields.add(new JLabel("字号"));
        fields.add(preset);
        fields.add(new JLabel("大小（磅）"));
        fields.add(size);
        int answer = JOptionPane.showConfirmDialog(owner, new Object[]{fields, preview},
                "字体", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (answer == JOptionPane.OK_OPTION) text.setFont(preview.getFont());
    }
}
