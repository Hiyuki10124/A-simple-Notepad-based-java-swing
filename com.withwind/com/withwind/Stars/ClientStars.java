package com.withwind.Stars;

import java.awt.EventQueue;
import java.nio.file.Path;
import javax.swing.UIManager;

public final class ClientStars {
    private ClientStars() {}

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ignored) {
                // Keep Swing's default look and feel.
            }
            new Stars().show(args.length == 0 ? null : Path.of(args[0]));
        });
    }
}
