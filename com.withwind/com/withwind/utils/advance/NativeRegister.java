package com.withwind.utils.advance;

import com.withwind.utils.TooYoungTooSimple;




/**
 * 
 * */
public class NativeRegister {
	
	static {
		registerNative();
	}
	
	
	private NativeRegister() { throw new TooYoungTooSimple(); }
	
	private static native void registerNative();
	
	public static void registerNativeMethod(final Class<?> class$,final String description,final RegistedMethod<?> rm)
			throws NoSuchMethodError{
		register0(class$, description,rm);
	}
	
	private static native void register0(final Class<?> class$,final String description,final RegistedMethod<?> rm) throws NoSuchMethodError;



}