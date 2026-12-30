package com.withwind.utils.classparse;

import java.util.Objects;

public class MethodType {
	
	private final String description;
	
	public String getDescription() {
		return description;
	}
	
	public MethodType(String adescription) {
		description = Objects.requireNonNull(adescription);
	}
	
}
