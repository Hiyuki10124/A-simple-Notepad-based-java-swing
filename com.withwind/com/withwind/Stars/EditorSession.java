package com.withwind.Stars;

import java.awt.EventQueue;
import java.nio.file.Path;
import java.util.function.Consumer;
import javax.swing.JTextArea;
import javax.swing.undo.CompoundEdit;
import javax.swing.undo.UndoManager;

import com.withwind.Stars.TextFiles.*;

/** All mutable editor state belongs to the Swing event dispatch thread. */
final class EditorSession {
    enum Choice { SAVE, DISCARD, CANCEL }

    interface View {
        Choice confirmChanges();
        Path chooseDestination();
        boolean confirmOverwrite(Path path, boolean externalChange);
        void error(Exception failure);
        void refresh();
    }

    final JTextArea text = new JTextArea();
    private final View view;
    private final UndoManager history = new UndoManager();
    private CompoundEdit group;
    private Snapshot saved;
    private Encoding encoding = Encoding.UTF8;
    private boolean busy;

    EditorSession(View view) {
        this.view = view;
        text.getDocument().addUndoableEditListener(event -> {
            if (group != null) group.addEdit(event.getEdit());
            else history.addEdit(event.getEdit());
            view.refresh();
        });
    }

    boolean busy() { return busy; }
    Path path() { return saved == null ? null : saved.path(); }
    Encoding encoding() { return encoding; }
    int savedBytes() { return saved == null ? 0 : saved.bytes().length; }
    Content baseline() { return saved == null ? Content.blank() : saved.content(); }

    boolean changed() {
        var original = baseline();
        return encoding != original.encoding()
                || text.getDocument().getLength() != original.text().length()
                || !text.getText().equals(original.text());
    }

    void selectEncoding(Encoding value) {
        if (!busy) {
            encoding = value;
            view.refresh();
        }
    }

    boolean canUndo() { return history.canUndo(); }
    boolean canRedo() { return history.canRedo(); }

    void undo() {
        if (!busy && canUndo()) history.undo();
        view.refresh();
    }

    void redo() {
        if (!busy && canRedo()) history.redo();
        view.refresh();
    }

    // A replace operation emits both a removal and an insertion.
    void replace(int start, int end, String value) {
        if (busy) return;
        group = new CompoundEdit();
        try {
            text.replaceRange(value, start, end);
        } finally {
            group.end();
            if (group.isSignificant()) history.addEdit(group);
            group = null;
            view.refresh();
        }
    }

    private void install(Snapshot snapshot) {
        saved = snapshot;
        encoding = baseline().encoding();
        text.setText(baseline().text());
        text.setCaretPosition(0);
        history.discardAllEdits();
        view.refresh();
    }

    void newFile() { beforeLeaving(() -> install(null)); }

    void open(Path path, Encoding requested) {
        beforeLeaving(() -> run(() -> TextFiles.read(path, requested), this::install, view::error));
    }

    void beforeLeaving(Runnable next) {
        if (busy) return;
        if (!changed()) {
            next.run();
            return;
        }
        switch (view.confirmChanges()) {
            case SAVE -> save(false, next);
            case DISCARD -> next.run();
            case CANCEL -> { }
        }
    }

    void save(boolean saveAs) {
        save(saveAs, () -> {});
    }

    private void save(boolean saveAs, Runnable afterSuccess) {
        if (busy) return;
        Path destination = saveAs || path() == null ? view.chooseDestination() : path();
        if (destination == null) return;
        var content = new Content(text.getText(), encoding, baseline().newline());
        write(destination, content, false, afterSuccess);
    }

    private void write(Path target, Content content, boolean overwrite, Runnable afterSuccess) {
        var previous = saved;
        run(() -> TextFiles.save(target, content, previous, overwrite), snapshot -> {
            saved = snapshot;
            view.refresh();
            afterSuccess.run();
        }, failure -> {
            if (failure instanceof Conflict || failure instanceof java.nio.file.FileAlreadyExistsException) {
                if (view.confirmOverwrite(target, failure instanceof Conflict)) {
                    write(target, content, true, afterSuccess);
                }
            } else {
                view.error(failure);
            }
        });
    }

    private void setBusy(boolean value) {
        busy = value;
        text.setEditable(!busy);
        view.refresh();
    }

    private void run(java.util.concurrent.Callable<Snapshot> task, Consumer<Snapshot> success,
                     Consumer<Exception> failure) {
        setBusy(true);
        Thread.startVirtualThread(() -> {
            try {
                var result = task.call();
                EventQueue.invokeLater(() -> {
                    setBusy(false);
                    success.accept(result);
                });
            } catch (Exception e) {
                EventQueue.invokeLater(() -> {
                    setBusy(false);
                    failure.accept(e);
                });
            }
        });
    }
}
