package com.withwind.utils.classparse;

import java.util.Objects;

public class NameAndType {
	
	private final String name;
	
	private final String description;
	
	public NameAndType(String aname,String adescription) {
		name = Objects.requireNonNull(aname);
		description = Objects.requireNonNull(adescription);
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}
	
}
