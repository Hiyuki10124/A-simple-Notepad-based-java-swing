package com.withwind.utils;

/**
 * @author YuLiWind
 *
 */
public interface List<E> extends Iterable<E> {
	E add();
	E remove(E e);
	
}
