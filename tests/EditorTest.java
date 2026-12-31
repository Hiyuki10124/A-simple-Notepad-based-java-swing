package com.withwind.Stars;

import java.awt.EventQueue;
import java.nio.charset.CharacterCodingException;
import java.nio.file.*;
import java.util.Arrays;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

import com.withwind.Stars.TextFiles.*;
import static com.withwind.Stars.EditorSession.Choice.*;
import static com.withwind.Stars.TextFiles.Encoding.*;

public final class EditorTest implements EditorSession.View {
    private final EditorSession editor = new EditorSession(this);
    private EditorSession.Choice choice = CANCEL;
    private Path destination;
    private boolean overwrite;
    private Exception error;
    private int conflicts;

    public EditorSession.Choice confirmChanges() { return choice; }
    public Path chooseDestination() { return destination; }
    public boolean confirmOverwrite(Path path, boolean external) {
        conflicts++;
        return overwrite;
    }
    public void error(Exception e) { error = e; }
    public void refresh() { check(EventQueue.isDispatchThread(), "refresh outside EDT"); }

    static void check(boolean value, String context) {
        if (!value) throw new AssertionError(context);
    }

    public static void main(String[] args) throws Exception {
        var dir = Files.createTempDirectory("stars-test-");
        try {
            testFiles(dir);
            testSearch();
            var init = new FutureTask<>(EditorTest::new);
            EventQueue.invokeAndWait(init);
            init.get().testSession(dir);
            System.out.println("PASS: encoding, file integrity, search, undo, save/open/close flows");
        } finally {
            try (var children = Files.list(dir)) {
                for (var child : children.toList()) Files.delete(child);
            }
            Files.delete(dir);
        }
    }

    private static void testFiles(Path dir) throws Exception {
        for (var encoding : Encoding.values()) {
            for (String newline : new String[]{"\r\n", "\n", "\r"}) {
                var file = dir.resolve(encoding.name() + newline.hashCode());
                String text = encoding == ASCII ? "Stars\n42" : "星星\n测试";
                var content = new Content(text, encoding, newline);
                var saved = TextFiles.save(file, content, null, false);
                var loaded = TextFiles.read(file, encoding == ASCII ? ASCII : null);
                check(loaded.content().equals(content), "round trip: " + encoding);
                check(Arrays.equals(saved.bytes(), Files.readAllBytes(file)), "exact bytes");
                check(!loaded.content().text().endsWith("\n"), "extra newline");
            }
        }
        var path = dir.resolve("mixed.txt");
        Files.writeString(path, "a\r\nb\nc");
        var original = TextFiles.read(path, null);
        TextFiles.save(path, original.content(), original, false);
        check(Files.readString(path).equals("a\r\nb\nc"), "unchanged mixed endings");
        try {
            TextFiles.save(path, new Content("🐈", GBK, "\n"), original, false);
            throw new AssertionError("unrepresentable character silently lost");
        } catch (CharacterCodingException expected) {
            check(Files.readString(path).equals("a\r\nb\nc"), "failed write changed file");
        }
        Files.write(path, new byte[]{(byte) 0xff});
        try {
            TextFiles.read(path, UTF8);
            throw new AssertionError("invalid UTF-8 accepted");
        } catch (CharacterCodingException expected) { }
    }

    private static void testSearch() {
        var s = new Search("a.", false);
        check(s.find("A. ab a.", 0, false).start() == 0, "forward literal");
        check(s.find("A. ab a.", 8, true).start() == 6, "backward literal");
        check(!new Search("a", true).matches("A"), "case sensitive");
        check(s.replaceAll("A.a.", "$1\\").equals(new Search.Result("$1\\$1\\", 2)), "literal replacement");
        check(new Search("a", false).replaceAll("aa", "aa").text().equals("aaaa"), "finite replacement");
        check(s.replaceAll("a.", "").text().isEmpty(), "delete matches");
    }

    private void step(Runnable operation) throws Exception {
        EventQueue.invokeAndWait(operation);
        long timeout = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (true) {
            var busy = new FutureTask<>(editor::busy);
            EventQueue.invokeAndWait(busy);
            if (!busy.get()) return;
            if (System.nanoTime() > timeout) throw new AssertionError("I/O timeout");
            Thread.sleep(10);
        }
    }

    private void testSession(Path dir) throws Exception {
        var file = dir.resolve("新建.txt");
        var closed = new AtomicBoolean();
        Runnable close = () -> editor.beforeLeaving(() -> closed.set(true));
        step(() -> {
            editor.text.append(" \n");
            check(editor.changed(), "whitespace dirty");
            editor.newFile();
            check(editor.changed(), "cancel new");
            close.run();
            check(!closed.get(), "cancel close");
            choice = SAVE;
            close.run();
            check(!closed.get(), "cancel chooser");
            destination = file;
            editor.save(false);
            check(editor.busy() && !editor.text.isEditable(), "lock editing");
            editor.newFile();
        });
        check(Files.readString(file).equals(" " + System.lineSeparator()), "first save");
        step(() -> {
            check(!editor.changed() && editor.path().equals(file), "saved state");
            editor.replace(0, 2, "你好");
            editor.undo();
            check(!editor.changed(), "undo to saved");
            editor.redo();
            editor.save(false);
        });
        check(Files.readString(file).equals("你好"), "Ctrl+S");
        Files.writeString(file, "external");
        step(() -> {
            editor.text.append("!");
            close.run();
        });
        check(!closed.get() && conflicts == 1 && Files.readString(file).equals("external"), "conflict");
        step(() -> {
            overwrite = true;
            close.run();
            check(!closed.get(), "premature exit");
        });
        check(closed.get() && Files.readString(file).equals("你好!"), "save then close");
        closed.set(false);
        step(() -> {
            editor.selectEncoding(ASCII);
            close.run();
        });
        check(!closed.get() && error instanceof CharacterCodingException, "blocked failed save");
        step(() -> {
            check(editor.changed() && editor.text.isEditable(), "retain on error");
            choice = DISCARD;
            editor.open(dir.resolve("absent"), null);
        });
        step(() -> {
            check(error instanceof NoSuchFileException && editor.changed(), "failed open");
            editor.newFile();
            check(editor.path() == null && !editor.canUndo() && !editor.changed(), "reset history");
            editor.open(file, null);
        });
        step(() -> {
            check(editor.text.getText().equals("你好!") && !editor.changed(), "open");
            destination = dir.resolve("copy.txt");
            editor.save(true);
        });
        check(Files.readString(destination).equals("你好!"), "save as");
        step(() -> {
            overwrite = false;
            destination = file;
            editor.text.append("2");
            editor.save(true);
        });
        check(conflicts == 3 && Files.readString(file).equals("你好!"), "decline overwrite");
        step(() -> {
            check(editor.changed() && !editor.path().equals(file), "save as did not switch target");
            choice = SAVE;
            editor.open(file, null);
        });
        step(() -> {
            check(editor.path().equals(file) && editor.text.getText().equals("你好!"), "save before open");
            check(!editor.changed() && !editor.canUndo(), "history across files");
        });
        check(Files.readString(dir.resolve("copy.txt")).equals("你好!2"), "previous document saved");
    }
}
