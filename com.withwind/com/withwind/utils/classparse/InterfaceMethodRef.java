package com.withwind.utils.classparse;

import java.util.Objects;

public final class InterfaceMethodRef extends MethodRef {
	private final FieldRef fref;
	private final NameAndType imnat;
	
	public NameAndType getInterfaceNameAndType() {
		return imnat;
	}

	public InterfaceMethodRef(FieldRef ref) {
		super(ref.getType$Class(),ref.getDescription());
		fref = Objects.requireNonNull(ref);
		imnat = ref.getDescription();
	}

	public FieldRef getFieldRef() {
		return fref;
	}
}
