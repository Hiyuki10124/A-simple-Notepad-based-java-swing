package com.withwind.utils.classvisitor;

public class ParseResult {
	
	private static final int MAGIC = 0XCAFEBABE;
	private final int magic;
	private final int minor_version;
	private final int major_version;
	private final int conPoolCount;
	
	
	public static class Builder{
		private int minor_version;
		private int major_version;
		private final int conPoolCount;
		private final int magic;
		
		public Builder(int magic ,final int aconPoolCount) {
			conPoolCount = aconPoolCount;
			this.magic = magic;
		}


		public int getMajor_version() {
			return major_version;
		}


		public void setMajor_version(int major_version) {
			this.major_version = major_version;
		}
		
		public int getMinor_version() {
			return minor_version;
		}


		public void setMinor_version(int minor_version) {
			this.minor_version = minor_version;
		}
		

		public int getConPoolCount() {
			return conPoolCount;
		}
		
		public int getMagic() {
			return magic;
		}


		public ParseResult toParseResult() {
			return new ParseResult(this);
		}

	}
	
	
	
	
	private ParseResult(Builder builder) {
		minor_version = builder.getMinor_version();
		major_version = builder.getMajor_version();
		magic = builder.getMagic();
		conPoolCount = builder.getConPoolCount();
		
		
		if(minor_version < 0 ||
			major_version < 0 ||
			magic != MAGIC ||
			conPoolCount < 0)
			throw new VisitException(
				"MinorVersion: " + minor_version
				+ "MajorVersion: " +major_version
				+ "Magic: " + magic
				+ "ConstantPoolCount: "
				+ conPoolCount);
		
	}




	public int getMinor_version() {
		return minor_version;
	}




	public int getMajor_version() {
		return major_version;
	}
	
	
	
	
}
