package com.withwind.utils.classparse;

import java.util.Objects;

public class MethodRef {
	
	private final String classname;
	
	private final NameAndType methodnat;
	
	public MethodRef(String str,NameAndType nat) {
		classname = Objects.requireNonNull(str);
		methodnat = Objects.requireNonNull(nat);
	}

	public String getClassname() {
		return classname;
	}

	public NameAndType getMethodNameAndType() {
		return methodnat;
	}

}
