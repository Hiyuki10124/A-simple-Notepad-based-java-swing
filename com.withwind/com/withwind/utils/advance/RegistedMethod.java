package com.withwind.utils.advance;

@FunctionalInterface
public interface RegistedMethod<T> {
	@SuppressWarnings("unchecked")
	public abstract T wantToDo(T... ts);
}
