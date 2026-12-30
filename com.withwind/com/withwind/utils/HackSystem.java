package com.withwind.utils;

import java.io.ByteArrayOutputStream;
import java.io.Console;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.Map;
import java.util.Properties;


public final class HackSystem {
	
	private HackSystem() {}
	
	private static final ByteArrayOutputStream buffer = new ByteArrayOutputStream();
	
	public static final PrintStream out = new PrintStream(buffer);
	
	public static final PrintStream err = out;
	
	public static final InputStream in = System.in;
	
	public static Properties getProperties() {
		return System.getProperties();
	}
	
	public static Map<String, String> getenv(){
		return System.getenv();
	}
	
	public static Console console() {
		return System.console();
	}
	
	public static void arraycopy(Object src, int srcPos,
            Object dest, int destPos,
            int length) {
		System.arraycopy(src, srcPos, dest, destPos, length);
	}
	
	public static long currentTimeMillis() {
		return System.currentTimeMillis();
	}
	
	@SuppressWarnings("removal")
	public static SecurityManager getSecurityManager() {
        return System.getSecurityManager();
    }
	
	@SuppressWarnings("removal")
	public static void setSecurityManager(SecurityManager s) {
        System.setSecurityManager(s);
    }
}
