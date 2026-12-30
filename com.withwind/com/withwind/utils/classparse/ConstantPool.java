package com.withwind.utils.classparse;


/**
 * When parsing bytes from class format.
 * Can Use the predefining final.
 * @param <T> The ConstantPool Type.
 * @author YuLiWind
 * @version 1.2
 * */
public class ConstantPool<T> implements ConstantPoolItem<T> {
	
	public static final ConstantPool<String> CONSTANT_Utf8 =
			new ConstantPool<>(1);
	
	public static final ConstantPool<Integer> CONSTANT_Integer =
			new ConstantPool<>(3);
	
	public static final ConstantPool<Float> CONSTANT_Float =
			new ConstantPool<>(4);
	
	public static final ConstantPool<Long> CONSTANT_Long =
			new ConstantPool<>(5);
	
	public static final ConstantPool<Double> CONSTANT_Double =
			new ConstantPool<>(6);
	
	public static final ConstantPool<Class<?>> CONSTANT_Class =
			new ConstantPool<>(7);
	
	public static final ConstantPool<String> CONSTANT_String =
			new ConstantPool<>(8);
	
	public static final ConstantPool<FieldRef> CONSTANT_Fieldref =
			new ConstantPool<>(9);
	
	public static final ConstantPool<MethodRef> CONSTANT_Methodref =
			new ConstantPool<>(10);
	
	public static final ConstantPool<InterfaceMethodRef> CONSTANT_InterfaceMethodref =
			new ConstantPool<>(11);
	
	public static final ConstantPool<NameAndType> CONSTANT_NameAndType =
			new ConstantPool<>(12);
	
	public static final ConstantPool<MethodHandle> CONSTANT_MethodHandle =
			new ConstantPool<>(15);
	
	public static final ConstantPool<MethodType> CONSTANT_MethodType =
			new ConstantPool<>(16);
	
	public static final ConstantPool<Dynamic> CONSTANT_Dynamic =
			new ConstantPool<>(17);
	
	public static final ConstantPool<DynamicInvoke> CONSTANT_InvokeDynamic =
			new ConstantPool<>(18);
	
	public static final ConstantPool<Module> CONSTANT_Module =
			new ConstantPool<>(19);
	
	
	
	
	
	public final int TAG;
	
	private T result;
	
	private ConstantPool(int tag) { TAG = tag; }
	
	private ConstantPool(int tag,T result) { TAG = tag; this.result = result; }
	
	
	/**
	 * The static factory will return a new Instance.
	 * Its type is correct.
	 * @param <T> The ConstantPoolItem's type.
	 * @param tag The ConstantPool's tag.
	 * @param result Can get result from this param.
	 * @throws IllegalArgumentException If tag isn't in [1,17],Or result is null.
	 * */
	public static final <T> ConstantPool<T> valueOf(int tag,T result){
		if( (!(tag >= 1 && tag <= 17)) || result == null)
			throw new IllegalArgumentException();
		return new ConstantPool<>(tag,result);
	}
	
	/**
	 * Can get the result save in the construction.
	 * */
	@Override
	public T get() {
		return result;
	}
	
	@Override
	public ConstantPool<T> clone() {
		return new ConstantPool<>(this.TAG);
	}
	
	@Override
	public boolean equals(Object other) {
		if(other == null)
			return false;
		if(!(other instanceof ConstantPool<?>))
			return false;
		ConstantPool<?> cp = (ConstantPool<?>) other;
		return cp.TAG == this.TAG && cp.get() == this.result ? true : false;
	}
	
	@Override
	public int hashCode() {
		return TAG + result.hashCode();
	}
	
	@Override
	public String toString() {
		return this.getClass().getName() + "[" + result + "]";
	}
	
}
