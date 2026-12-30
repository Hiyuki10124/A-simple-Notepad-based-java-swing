package com.withwind.utils.classparse;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @author YuLiWind
 * @version 1.3
 */
@SuppressWarnings("unused")
public class Result {

	private final Map<Integer,ConstantPool<String>> ConstantPool$UTF8 = 
			new HashMap<>();
	
	private final Map<Integer,ConstantPool<Integer>> ConstantPool$Integer = 
			new HashMap<>();
	
	private final Map<Integer,ConstantPool<Float>> ConstantPool$Float =
			new HashMap<>();
	
	private final Map<Integer,ConstantPool<Long>> ConstantPool$Long =
			new HashMap<>();
	
	private final Map<Integer,ConstantPool<Double>> ConstantPool$Double =
			new HashMap<>();
	
	private final Map<Integer,ConstantPool<String>> ConstantPool$Class =
			new HashMap<>();
	
	private final Map<Integer,ConstantPool<String>> ConstantPool$String =
			new HashMap<>();
	
	private final Map<Integer,ConstantPool<FieldRef>> ConstantPool$FieldRef =
			new HashMap<>();
	
	private final Map<Integer,ConstantPool<MethodRef>> ConstantPool$MethodRef = 
			new HashMap<>();
	
	private final Map<Integer,ConstantPool<InterfaceMethodRef>> ConstantPool$InterfaceMethodRef =
			new HashMap<>();
	
	private final Map<Integer,ConstantPool<NameAndType>> ConstantPool$NameAndType =
			new HashMap<>();
	
	private final Map<Integer,ConstantPool<MethodHandle>> ConstantPool$MethodHandle =
			new HashMap<>();
	
	private final Map<Integer,ConstantPool<MethodType>> ConstantPool$MethodType =
			new HashMap<>();
	
	private final Map<Integer,ConstantPool<Dynamic>> ConstantPool$Dynamic =
			new HashMap<>();
	
	private final Map<Integer,ConstantPool<InvokeDynamic>> ConstantPool$InvokeDynamic =
			new HashMap<>();
	
	private final Map<Integer,ConstantPool<Module>> ConstantPool$Module =
			new HashMap<>();
	
	private static final ReentrantLock lock = new ReentrantLock();
	
	@SafeVarargs
	public Result(Map<Integer,String> aConstantPool$UTF8,Map<Integer,Integer>... maps) {
		try {
			lock.lock();
			
			if(maps.length != 15)
				throw new IllegalArgumentException();
			
			
			
			
			
			
			
			
			
			
			
			
			
			
			
			
			
			
			
			
		} finally { lock.unlock(); }
		
		
		
		
	}
	
	
	
	
	
}
