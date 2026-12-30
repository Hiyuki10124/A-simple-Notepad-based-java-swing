package com.withwind.utils;

import java.io.File;
import java.io.IOException;
import java.io.FileInputStream;
import java.io.BufferedInputStream;

/**
 * My ClassLoader.In the Class Client will check :
 * If the class isn't loaded by it.
 * It will throw an error.
 * @author YuLiWind
 * */
public class LoadUtil extends ClassLoader {
	
	private final int KEY;
	
	public LoadUtil(int key) { KEY = key; }
	
	@Override
	public Class<?> findClass(String name) throws ClassNotFoundException {
		try {
			byte[] classdata = getClassBytes(name);
			Class<?> class_$ = defineClass(name,classdata,0,classdata.length);
			if(class_$ == null) throw new ClassNotFoundException(name);
			return class_$;
		} catch(IOException e) { e.printStackTrace(); throw new ClassNotFoundException(); }
		
	}
	
	private byte[] getClassBytes(String name) throws IOException {
		name = name.replace('.', File.separatorChar) + ".class";
		File file = new File(name);
		System.out.println(name);
		System.out.println(file.exists());
		System.out.println(file.getAbsolutePath());
		byte[] data;
		try(var in = new BufferedInputStream(new FileInputStream(name))){
			data = in.readAllBytes();
			for(int i = 0;i < data.length;i++)
				data[i] ^= KEY;
		}
		return data;
	}
	
	
	
	/*
	public LoadUtil(URL[] urls) {
		super(urls);
	}
	
	public LoadUtil(URL[] urls,ClassLoader parent) {
		super(urls,parent);
	}
	
	public LoadUtil(URL[] urls,ClassLoader parent,URLStreamHandlerFactory factory) {
		super(urls,parent,factory);
	}
	*/
	
	/*
	private String rootdir;
	
	public LoadUtil(String root) {
		rootdir = root;
	}
	
	
	@Override
	public Class<?> findClass(String name) throws ClassNotFoundException{
		byte[] classdata = getClassData(name);
		if(classdata == null)
			throw new ClassNotFoundException();
		return defineClass(name,classdata,0,classdata.length);
	}

	private byte[] getClassData(String classname) {
		//throw new TooYoungTooSimple();
		try(var in_buffered = new BufferedInputStream(new FileInputStream(ClassNameToPath(classname))))
		{ return in_buffered.readAllBytes(); }
		catch (IOException e) {throw new TooYoungTooSimple(e); }
	}

	private String ClassNameToPath(String classname) {
		return rootdir + File.separatorChar + classname.replace('.', File.separatorChar) + ".class";
	}
	*/
}
