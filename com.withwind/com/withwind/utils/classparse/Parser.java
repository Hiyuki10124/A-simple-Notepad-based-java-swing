/*package com.withwind.utils.classparse;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.stream.Stream;

import com.withwind.utils.BinaryFileIO;
import com.withwind.utils.TooYoungTooSimple;

/**
 * A class can parse bytes from right format class file.
 * It's super is ClassParser.The super class is description
 * You shouldn't use constructor to create a new instance
 * But use the static method to parse bytes.
 * For an instance :
 * <pre> {@code 
 * 	Result result = Parser.parseFromFile(file);
 * 	Set<ConstantPool<String>> stringConstantPool = result.getConstantString();
 * 	for(String each : stringConstantPool)
 * 	..........(Use the for each to get every.)
 * }</pre>
 * Also can get an instance of Callable to execute it.Like :
 * <pre> {@code 
 * Callable<Result> call = Parser.executeParseFromFile(file);
 * Future<Result> future = executor.sumbit(call);
 * while(!future.isDone())
 * 		continue;
 * Result result = future.get();
 * ..........(Use the result.)
 * }</pre>
 * All The method require the arguments is not null.
 * Or it will throw NullPointerException(IllegalArgumentException)
 * @author YuLiWind
 * @version 1.0
 */
/*
public class Parser {
	
	
	/**
	 * If you use setAccessable to create an new instance.
	 * It will throw an error and exit.
	 * The Constructor is private not to use it by accident.
	 * */
/*
	private Parser() { throw new TooYoungTooSimple(); }
	
	
	
	
	/**
	 * @param data The bytes want to be parsed.
	 * @return A result you can get all info from it.
	 */
/*
	public static Result parseFromBytes(byte[] data) {
		
		data = Objects.requireNonNull(data);
		
		return parse0(data);
	}
	
	public static Result parseFromFile(File data) throws IOException {
		
		data = Objects.requireNonNull(data);
		
		return parse0(BinaryFileIO.readBytes(data));
	}
	
	public static Result parseFromPath(Path data) throws IOException {
		
		data = Objects.requireNonNull(data);
		
		return parse0(BinaryFileIO.readBytes(data));
	}
	
	public static Result parseFromStream(Stream<Byte> data) {
		
		data = Objects.requireNonNull(data);
		
		Byte[] b = data.toArray(Byte[]::new);
		
		byte[] bt = new byte[b.length];
		
		for(int i = 0;i <= b.length - 1;i++)
			bt[i] = b[i].byteValue();
		
		return parse0(bt);
	}
	
	
	private static Result parse0(byte[] data){
		
		try (var buffer = new ByteArrayInputStream(data);
				var in = new DataInputStream(buffer)){
			
			final int magic = in.readInt();
			
			
			
			
			
			
			
			
			
			
			
			
		} catch(Exception e) {
			e.printStackTrace();
		}
		return null;
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
		
	}
	
	
}
*/