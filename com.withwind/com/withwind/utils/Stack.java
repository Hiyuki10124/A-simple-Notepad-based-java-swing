package com.withwind.utils;

import java.util.Arrays;
import java.util.EmptyStackException;
import java.util.Iterator;
import java.util.NoSuchElementException;


public class Stack<E> implements Iterable<E>, Iterator<E>{
	
	private static final int DEFAULT_SIZE = 20;
	
	private E[] elements;
	
	private int index = 0;
	
	private int foreach = 0;
	
	private final Class<E> type;
	
	private Stack() { this(DEFAULT_SIZE); }
	
	private Stack(int size) { this(size, void.class); }
	
	@SuppressWarnings("unchecked")
	private Stack(int size,Class<?> type) { 
		elements = (E[]) new Object[size];
		this.type = (Class<E>) type;
	}
	
	public Class<E> getType(){ return type; }
	
	
	public static <E> Stack<E> emptyStack(Class<E> type) {
		return new Stack<>();
	}
	
	public static <E> Stack<E> newStack(Class<E> type){
		return new Stack<>();
	}
	

	public static <E> Stack<E> newStack(Class<E> type, int size){
		return new Stack<>(size);
	}
	
	public E pop() {
		if(index == 0)
			throw new EmptyStackException();
		E result = elements[index--];
		elements[index] = null;
		return result;
	}
	
	public E push(E e) {
		if(e == null)
			throw new IllegalArgumentException();
		makeSureEnough();
		elements[index++] = e;
		return e;
	}
	
	@Override
	public boolean equals(Object other) {
		if(other == null)
			return false;
		if(!(other instanceof Stack))
			return false;
		if(other == this)	
			return false;
		
		@SuppressWarnings("unchecked")
		var stack = (Stack<E>) other;
		
		return Arrays.equals(stack.elements, elements);
		
	}
	
	@Override
	public int hashCode() {
		int result = 0;
		for(int i = 0 ; i <= index ; i ++)
			result = elements[i].hashCode() + result + i;
		return result;
	}
	
	@Override
	public String toString() {
		StringBuilder result = new StringBuilder();
		result.append("{");
		for(int i = 0 ; i <= index ; i++)
			result.append(elements[i]).append(" ,");
		result.append("}");
		return result.toString();
	}
	
	
	private void makeSureEnough() {
		if(index + 1 < elements.length)
			elements = Arrays.copyOf(elements, index + 10);
	}

	@Override
	public Iterator<E> iterator() {
		return this;
	}

	@Override
	public boolean hasNext() {
		return foreach++ <= elements.length;
	}

	@Override
	public E next() {
		if(!hasNext())
			throw new NoSuchElementException();
		return elements[foreach++];
	}
	
}
