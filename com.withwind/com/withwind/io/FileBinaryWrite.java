package com.withwind.io;

public class FileBinaryWrite extends BinaryWrite{
	static {
		System.loadLibrary("IOUtil");
	}
	
	private final String path;
	
	private boolean isClosed = false;

	private native void open(String path) throws FileIOException;
	
	private native void write0(int b) throws FileIOException;
	
	private native void close0() throws FileIOException;
	
	@Override
	public synchronized void close() throws FileIOException {
		if(!isClosed) {
			close0();
			isClosed = true;
			return;
		}
		throw new IllegalStateException();
	}
	
	/**
	 * @param apath The will open file's path.
	 * @throws FileIOException If file isn't exist or Can' open a stream.
	 */
	public FileBinaryWrite(String apath) throws FileIOException {
		super(apath);
		if(apath == null)
			throw new IllegalArgumentException();
		path = apath;
		open(path);
	}
	
	@Override
	public void write(int b) throws FileIOException {	
		write0(b);
	}
	
	
	
	
}
