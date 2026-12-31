package com.withwind.Stars;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.file.*;
import java.nio.file.attribute.PosixFileAttributeView;
import java.util.Arrays;

import static java.nio.charset.StandardCharsets.*;
import static java.nio.file.StandardCopyOption.*;

final class TextFiles {
    private TextFiles() {}

    enum Encoding {
        UTF8(UTF_8), UTF8_BOM(UTF_8, 0xef, 0xbb, 0xbf),
        LE(UTF_16LE, 0xff, 0xfe), BE(UTF_16BE, 0xfe, 0xff),
        GBK(Charset.forName("GBK")), ASCII(US_ASCII);

        final Charset charset;
        final byte[] bom;

        Encoding(Charset charset, int... prefix) {
            this.charset = charset;
            bom = new byte[prefix.length];
            for (int i = 0; i < prefix.length; i++) bom[i] = (byte) prefix[i];
        }

        @Override public String toString() {
            return charset.name() + (bom.length == 0 ? "" : " (BOM)");
        }

        boolean matches(byte[] bytes) {
            return bom.length > 0 && bytes.length >= bom.length
                    && Arrays.equals(bytes, 0, bom.length, bom, 0, bom.length);
        }

        String decode(byte[] bytes) throws CharacterCodingException {
            int offset = matches(bytes) ? bom.length : 0;
            return charset.newDecoder().decode(ByteBuffer.wrap(bytes, offset, bytes.length - offset)).toString();
        }

        byte[] encode(String text) throws CharacterCodingException {
            var data = charset.newEncoder().encode(CharBuffer.wrap(text));
            var bytes = Arrays.copyOf(bom, bom.length + data.remaining());
            data.get(bytes, bom.length, data.remaining());
            return bytes;
        }
    }

    record Content(String text, Encoding encoding, String newline) {
        static Content blank() {
            return new Content("", Encoding.UTF8, System.lineSeparator());
        }

        String lineEnding() {
            return switch (newline) {
                case "\r\n" -> "CRLF";
                case "\r" -> "CR";
                default -> "LF";
            };
        }
    }

    // Keep the exact on-disk version to detect changes by another editor.
    record Snapshot(Path path, Content content, byte[] bytes) {}

    static Snapshot read(Path path, Encoding requested) throws IOException {
        var bytes = Files.readAllBytes(path);
        var encoding = requested;
        if (encoding == null) {
            encoding = Arrays.stream(Encoding.values()).filter(e -> e.matches(bytes))
                    .findFirst().orElse(Encoding.UTF8);
        }
        String raw;
        try {
            raw = encoding.decode(bytes);
        } catch (CharacterCodingException e) {
            if (requested != null || encoding != Encoding.UTF8) throw e;
            encoding = Encoding.GBK;
            raw = encoding.decode(bytes);
        }
        int firstLF = raw.indexOf('\n');
        int firstCR = raw.indexOf('\r');
        String newline = System.lineSeparator();
        if (firstCR >= 0 && (firstLF < 0 || firstCR < firstLF)) {
            newline = firstLF == firstCR + 1 ? "\r\n" : "\r";
        } else if (firstLF >= 0) {
            newline = "\n";
        }
        String text = raw.replace("\r\n", "\n").replace('\r', '\n');
        return new Snapshot(path, new Content(text, encoding, newline), bytes);
    }

    static final class Conflict extends IOException {
        Conflict() { super("文件已被外部修改或删除，是否仍要覆盖？"); }
    }

    static Snapshot save(Path path, Content content, Snapshot previous, boolean overwrite) throws IOException {
        var target = Files.isSymbolicLink(path) ? path.toRealPath() : path.toAbsolutePath();
        var bytes = content.encoding().encode(content.text().replace("\n", content.newline()));
        boolean existing = Files.exists(target);
        if (!overwrite) {
            if (previous != null && previous.path().equals(path)) {
                if (!existing || !Arrays.equals(previous.bytes(), Files.readAllBytes(target))) throw new Conflict();
                if (previous.content().equals(content)) return previous;
            } else if (existing) {
                throw new FileAlreadyExistsException(path.toString());
            }
        }
        if (existing && (!Files.isRegularFile(target) || !Files.isWritable(target))) {
            throw new AccessDeniedException(path.toString());
        }

        // Finish encoding and writing before replacing the user's original.
        Path temp = Files.createTempFile(target.getParent(), ".stars-", ".tmp");
        try {
            Files.write(temp, bytes);
            if (existing && Files.getFileAttributeView(target, PosixFileAttributeView.class) != null) {
                Files.setPosixFilePermissions(temp, Files.getPosixFilePermissions(target));
            }
            if (!existing) {
                Files.move(temp, target);
            } else {
                try {
                    Files.move(temp, target, ATOMIC_MOVE, REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(temp, target, REPLACE_EXISTING);
                }
            }
        } finally {
            Files.deleteIfExists(temp);
        }
        return new Snapshot(path, content, bytes);
    }
}
