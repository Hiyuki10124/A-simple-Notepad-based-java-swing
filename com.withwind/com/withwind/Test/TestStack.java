package com.withwind.Test;

import java.util.logging.Logger;

import com.withwind.utils.Stack;

public class TestStack {
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static void main(String... args) {
		var s1 = Stack.newStack(String.class);
		s1.push("1");
		s1.push("2");
		var s2 = Stack.newStack(String.class);
		s2.push("1");
		Stack s3 = Stack.emptyStack(int.class);
		s3.push("3");
		var logger = Logger.getGlobal();
		logger.info(s1.toString());
		logger.info(s2.toString());
		logger.info(s3.toString());
		logger.info(String.valueOf(s1.equals(s2)));
		logger.info(String.valueOf(s1.equals(s3)));
	}
}
