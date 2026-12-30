package com.withwind.utils.classparse;

public class FieldRef {
	
	private final String type$Class;
	
	private final NameAndType description;
	
	public FieldRef(String type$Class,NameAndType nat) {
		if(type$Class == null || nat == null)
			throw new IllegalArgumentException();
		this.type$Class = type$Class;
		description = nat;
	}

	public final String getType$Class() {
		return type$Class;
	}

	public final NameAndType getDescription() {
		return description;
	}
	
}
