package com.withwind.utils.classvisitor;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.util.logging.Logger;

import com.withwind.utils.BinaryFileIO;
import com.withwind.utils.classvisitor.ParseResult.Builder;




public class ClassReader extends ClassVisitor{
	
	private static final String thisClass = ClassReader.class.getName();
	
	private static final Logger log = Logger.getLogger(thisClass);
	

	
	private final byte[] data;
	
	public ClassReader(String path) throws IOException {
		super(path);
		log.entering(thisClass, "<init>", path);
		data = getData();
		log.exiting(thisClass, "<init>");
	}
	
	public ClassReader(byte[] adata) {
		super(adata);
		log.entering(thisClass, "<init>", adata);
		data = getData();
		log.exiting(thisClass, "<init>");
	}
	
	
	@Override
	public ParseResult startVisit() {
		log.entering(thisClass, "startVisit");
		try(var buffer = new ByteArrayInputStream(data);
				var in = new DataInputStream(buffer)){
			
			final int magic = in.readInt();
			final int minor_version = in.readShort();
			final int major_version = in.readShort();
			final int ConstantPoolCount = in.readShort();
			
			ParseResult.Builder result = new Builder(magic, ConstantPoolCount);
			
			result.setMinor_version(minor_version);
			result.setMajor_version(major_version);
			
			
			parseConPool(in, ConstantPoolCount);
			
			
			
			
			
			
			log.exiting(thisClass, "startVisit", result.toParseResult());
			return result.toParseResult();
		}
		//This can't happen.
		catch (IOException e) {
			e.printStackTrace();
			throw new AssertionError(e);
		}
	}
	
	
	
	private void parseConPool(DataInputStream in, final int count) throws IOException {
		for( int index = 1 ; index <= count ; index ++ ) {
			final int tag = in.readShort();
			
			switch(tag) {
			default:
				break;
				//case 5 -> 3;
				//
			}
		}
	}
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	
	public static void main(String[] args) throws IOException {
		var path = "C:\\Users\\Administrator\\Desktop\\Test.class";
		@SuppressWarnings("unused")
		var cr = ClassVisitor.newVisitor(BinaryFileIO.readBytes(new File(path)));
	}
	
	
}
