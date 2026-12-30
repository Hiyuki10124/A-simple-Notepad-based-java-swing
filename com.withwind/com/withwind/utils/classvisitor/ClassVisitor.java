package com.withwind.utils.classvisitor;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;

import com.withwind.utils.BinaryFileIO;

public abstract class ClassVisitor {
	
	public static final int MAGIC = 0xCAFEBABE;
	
	private final Path path;
	
	private final byte[] data;
	
	public ClassVisitor(String path) throws IOException {
		path = Objects.requireNonNull(path);
		this.path = Path.of(System.getProperty("user.dir"), path);
		data = BinaryFileIO.readBytes(this.path);
	}
	
	public ClassVisitor(byte[] adata) {
		data = Objects.requireNonNull(adata);
		path = null;
	}
	
	public static ClassVisitor newVisitor(String classname) throws IOException {
		return new ClassReader(classname);
	}
	
	public static ClassVisitor newVisitor(File path) throws IOException {
		return new ClassReader(path.getAbsolutePath());
	}
	
	public static ClassVisitor newVisitor(Path path) throws IOException {
		return new ClassReader(path.toString());
	}
	
	public static ClassVisitor newVisitor(byte[] data) {
		return new ClassReader(data);
	}

	public abstract ParseResult startVisit();

	public byte[] getData() {
		return data;
	}
	
	
	
}
