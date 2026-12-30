package com.withwind.utils.classparse;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;


/**
 * The ClassParser will return a instance.
 * Can get base info from getter or setter.
 * 
 * */
public class ParsedResult {
	
	private final String ClassName;
	private final byte[] ClassBytes;
	private final Class<?> parsedClass;
	
	private final Set<Map<Integer, ? extends ConstantPool<? extends Object>>> ConstantPool;
	
	public final static ParsedResult getOf(byte[] aData,
			String classname,Set<Map<Integer, ? extends ConstantPool<? extends Object>>> classConstantPool)
					throws ClassNotFoundException {
		
		var Builder = new BuilderParsed(aData, classname, classConstantPool);
		return Builder.toParsedResult();
	}
	
	public static final class BuilderParsed {
		
		public String getClassName() {
			return ClassName;
		}

		public byte[] getClassBytes() {
			return ClassBytes;
		}

		public Class<?> getParsedClass() {
			return parsedClass;
		}
		
		public void setConstantPool(Set<Map<Integer, ? extends ConstantPool<? extends Object>>> aConstantPool) {
			if(hasset == true)
				throw new IllegalStateException();
			ConstantPool = aConstantPool;
		}
		
		public Set<Map<Integer, ? extends ConstantPool<? extends Object>>> getConstantPool() {
			if(ConstantPool == null)
				throw new IllegalStateException();
			return ConstantPool;
		}
		
		private static final ReentrantLock lock = new ReentrantLock();
		
		private final String ClassName;
		private final byte[] ClassBytes;
		private final Class<?> parsedClass;
		
		private Set<Map<Integer, ? extends ConstantPool<? extends Object>>> ConstantPool;
		private boolean hasset = false;
		
		
		public BuilderParsed(byte[] classbytes,String classname) 
				throws ClassNotFoundException {
			try {
				lock.lock();
				ClassBytes = Objects.requireNonNull(classbytes);
				ClassName = Objects.requireNonNull(classname);
				parsedClass = this.getClass().getClassLoader().loadClass(classname);
			} finally { lock.unlock(); }
		}
		
		public BuilderParsed(byte[] classbytes,String classname,Set<Map<Integer,
				? extends ConstantPool<? extends Object>>> classConstantPool) throws ClassNotFoundException {
			try {
				lock.lock();
				ClassBytes = Objects.requireNonNull(classbytes);
				ClassName = Objects.requireNonNull(classname);
				parsedClass = this.getClass().getClassLoader().loadClass(classname);
				ConstantPool = Objects.requireNonNull(classConstantPool);
				hasset = true;
			} finally { lock.unlock(); }
		}
		
		public ParsedResult toParsedResult() {
			return new ParsedResult(this);
		}
	}
	
	
	
	
	public Class<?> getParsedClass(){
		return parsedClass;
	}
	
	
	
	
	private ParsedResult(BuilderParsed builder) {
		ClassName = builder.getClassName();
		ClassBytes = builder.getClassBytes();
		parsedClass = builder.getParsedClass();
		ConstantPool = builder.getConstantPool();
	}




	public String getClassName() {
		return ClassName;
	}




	public byte[] getClassBytes() {
		return ClassBytes;
	}




	public Set<Map<Integer, ? extends ConstantPool<? extends Object>>> getConstantPool() {
		return ConstantPool;
	}
}
