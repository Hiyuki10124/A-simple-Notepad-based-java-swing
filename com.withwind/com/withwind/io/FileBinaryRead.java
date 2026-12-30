package com.withwind.io;

/**
 * @author YuLiWind
 *
 */
public class FileBinaryRead extends BinaryRead {
	
	static {
		System.loadLibrary("IOUtil");
	}
	
	private final String path;
	
	private boolean isClosed = false;
	
	private native void open(String path) throws FileIOException;
	
	private native void close0() throws FileIOException;
	
	private native int read0() throws FileIOException;
	
	/**
	 * @param apath The will open file's path.
	 * @throws FileIOException If file isn't exist or Can' open a stream.
	 */
	public FileBinaryRead(String apath) throws FileIOException {
		super(apath);
		if(apath == null)
			throw new IllegalArgumentException();
		path = apath;
		open(path);
	}
	
	@Override
	public int read() throws FileIOException {	
		return read0();
	}

	@Override
	public synchronized void close() throws Exception {
		if(!isClosed) {
			close0();
			isClosed = true;
			return;
		}
		throw new IllegalStateException();
	}
	
}
