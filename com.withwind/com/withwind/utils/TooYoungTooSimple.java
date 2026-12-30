package com.withwind.utils;


/**
 * An Error if you break the rules.
 * Like: Try to use reflect break private, or can't do it.
 * @author YuLiWind
 * */
public class TooYoungTooSimple extends Error{

	private static final long serialVersionUID = 'W';

	public TooYoungTooSimple() {
		super("You are too young too simple.");
		printStackTrace();
		System.exit(1);
	}
	
	public TooYoungTooSimple(Throwable e) {
		super("You are too young too simple.",e);
		printStackTrace();
		System.exit(1);
	}
}
