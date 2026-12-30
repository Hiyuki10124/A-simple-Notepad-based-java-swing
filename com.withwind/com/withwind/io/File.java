package com.withwind.io;

public class File {
	
	private final String path;
	
	public File(String apath) {
		if(apath == null)
			throw new NullPointerException();
		path = apath;
	}
	
	public native long size();
	
	public native boolean exist();
	
	public native String getAbsPath();
	
}
