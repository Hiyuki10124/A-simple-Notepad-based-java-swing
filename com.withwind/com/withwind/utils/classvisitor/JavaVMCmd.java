package com.withwind.utils.classvisitor;

public enum JavaVMCmd {
	
	NOP(0x00),
	ACONST_NULL(0x01),
	
	ICONST_M1(0x02),
	ICONST_0(0x03),
	ICONST_1(0x04),
	ICONST_2(0x05),
	ICONST_3(0x06),
	ICONST_4(0x07),
	ICONST_5(0x08),
	
	LCONST_0(0x09),
	LCONST_1(0x0A),
	
	FCONST_0(0x0B),
	FCONST_1(0x0C),
	FCONST_2(0x0D),
	
	DCONST_0(0x0E),
	DCONST_1(0x0F),
	
	BIPUSH(0x10),
	SIPUSH(0x11),
	
	LDC(0x12),
	LDC_WIDE(0x13),
	LDC2_WIDE(0x14),
	
	ILOAD(0x15),
	LLOAD(0x16),
	FLOAD(0x17),
	DLOAD(0x18),
	ALOAD(0x19),
	
	ILOAD_0(0x1A),
	ILOAD_1(0x1B),
	ILOAD_2(0x1C),
	ILOAD_3(0x1D),
	
	LLOAD_0(0x1E),
	LLOAD_1(0x1F),
	LLOAD_2(0x20),
	LLOAD_3(0x21),
	
	FLOAD_0(0x22),
	FLOAD_1(0x23),
	FLOAD_2(0x24),
	FLOAD_3(0x25),
	
	DLOAD_0(0x26),
	DLOAD_1(0x27),
	DLOAD_2(0x28),
	DLOAD_3(0x29),
	
	ALOAD_0(0x2A),
	
	;
	
	
	
	public final int value;
	
	private JavaVMCmd(int avalue) {
		value = avalue;
	}
	
	
	
}
