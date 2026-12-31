package com.withwind.Stars;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.WindowEvent;
import java.nio.file.*;
import java.util.concurrent.*;
import javax.swing.*;

import static com.withwind.Stars.EditorTest.check;

public final class WindowTest {
    private static JFrame frame;
    private static JTextArea text;

    private static JMenuItem item(String title) {
        var bar = frame.getJMenuBar();
        for (int i = 0; i < bar.getMenuCount(); i++) {
            for (Component c : bar.getMenu(i).getMenuComponents()) {
                if (c instanceof JMenuItem item && item.getText().equals(title)) return item;
            }
        }
        throw new AssertionError(title);
    }

    private static void click(String title) { item(title).doClick(0); }

    private static void shortcut(int code) {
        var event = new KeyEvent(text, KeyEvent.KEY_PRESSED, System.currentTimeMillis(),
                KeyEvent.CTRL_DOWN_MASK, code, KeyEvent.CHAR_UNDEFINED);
        check(SwingUtilities.processKeyBindings(event), "unhandled shortcut " + code);
    }

    private static void awaitIdle() throws Exception {
        for (int i = 0; i < 250; i++) {
            var ready = new FutureTask<>(text::isEditable);
            EventQueue.invokeAndWait(ready);
            if (ready.get()) return;
            Thread.sleep(20);
        }
        throw new AssertionError("Window did not become editable");
    }

    public static void main(String[] args) throws Exception {
        Path input = Files.createTempFile("stars-window-", ".txt");
        Files.writeString(input, "Stars 星星");
        try {
            ClientStars.main(new String[]{input.toString()});
            EventQueue.invokeAndWait(() -> {
                for (Frame f : Frame.getFrames()) {
                    if (f instanceof JFrame window && f.isShowing()) frame = window;
                }
                check(frame != null && frame.getIconImage() != null, "window and icon");
                var layout = (BorderLayout) frame.getContentPane().getLayout();
                var scroll = (JScrollPane) layout.getLayoutComponent(BorderLayout.CENTER);
                text = (JTextArea) scroll.getViewport().getView();
            });
            awaitIdle();
            EventQueue.invokeAndWait(() -> {
                check(text.getText().equals("Stars 星星"), "command-line open");
                boolean wrap = text.getLineWrap();
                click("自动换行");
                check(text.getLineWrap() != wrap, "wrap on");
                click("自动换行");
                check(text.getLineWrap() == wrap, "wrap off");
                text.append("!");
                check(frame.getTitle().startsWith("*"), "dirty title");
                click("撤销");
                check(!frame.getTitle().startsWith("*"), "undo title");
                click("重做");
                shortcut(KeyEvent.VK_H);
                check(text.getText().equals("Stars 星星!"), "Ctrl+H must not remove content");
                check(java.util.Arrays.stream(frame.getOwnedWindows()).anyMatch(
                        w -> w instanceof FindDialog && w.isShowing()), "find dialog");
                var key = KeyStroke.getKeyStroke("ctrl S");
                check(key.equals(item("保存").getAccelerator()), "save shortcut");
                shortcut(KeyEvent.VK_S);
            });
            awaitIdle();
            check(Files.readString(input).equals("Stars 星星!"), "menu save");
            EventQueue.invokeAndWait(() -> {
                check(!frame.getTitle().startsWith("*"), "clean title");
                frame.dispatchEvent(new WindowEvent(frame, WindowEvent.WINDOW_CLOSING));
                check(!frame.isDisplayable(), "window closed");
            });
            System.out.println("PASS: Swing launch, command-line open, menus, undo/redo, save and close");
        } finally {
            EventQueue.invokeAndWait(() -> {
                for (Window w : Window.getWindows()) w.dispose();
            });
            Files.deleteIfExists(input);
        }
    }
}
