package com.withwind.utils;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Path;


/**
 * This is a Tool,can read file with binary. 
 * You can use read() and write() without create instance.
 * The constructor is not visible so that make sure to can't create instance.
 * If you try to use reflect to create instance,it will throws an Error and exit.
 * You can use it like :
 * <pre> {@code 
 * File file = ......;
 * byte[] data = BinaryFileIO.readBytes(file);
 * .........(Do with the data.)
 * }
 * </pre>
 * 
 * 
 * @author YuLiWind
 * @version 1.0
 * @see java.io
 * @see java.nio
 * */
public class BinaryFileIO {
	
	
	private BinaryFileIO() { throw new TooYoungTooSimple(); }
	
	
	/**
	 * @param file Need read file.
	 * @param encoding You can set the Encoding will use.
	 * 
	 * @throws FileNotFoundException If file.exists() return false.
	 * @throws IOException If can't read to file.
	 * */
	public static String read(File file,Charset encoding) throws IOException {
		try(var in = new BufferedInputStream(new FileInputStream(file))){
			return new String(in.readAllBytes(),encoding);
		}
	}
	
	/**
	 * @param file Need read file.
	 * @throws FileNotFoundException If file.exists() return false.
	 * @throws IOException If can't read to file.
	 * */
	public static byte[] readBytes(File file) throws IOException {
		try(var in = new BufferedInputStream(new FileInputStream(file))){
			return in.readAllBytes();
		}
	}
	
	/**
	 * @param file Need write file.
	 * @param encoding You can set the Encoding will use.
	 * @throws FileNotFoundException If file.exists() return false.
	 * @throws IOException If can't write to file.
	 * */
	public static void write(File file,Charset encoding,String data) throws IOException {
		try(var out = new BufferedOutputStream(new FileOutputStream(file))){
			out.write(data.getBytes(encoding));
		}
	}
	
	/**
	 * @param file Need write file.
	 * @throws FileNotFoundException If file.exists() return false.
	 * @throws IOException If can't write to file.
	 * */
	public static void writeBytes(File file,byte[] data) throws IOException {
		try(var out = new BufferedOutputStream(new FileOutputStream(file))){
			out.write(data);
		}
	}
	
	
	/**
	 * A Test Method.Will delete it in future possibliliy.
	 * It will format bytes[] to Hex.
	 * Like this:
	 * <pre>
	 * 00000: 44 3A 5C 53 74 61 72 73 5C
	 * 00001: 6A 6C 54 87 24 4D 8A 2D 59
	 * </pre>
	 * @param data The bytes will be turned into Hex String.
	 * @author YuLiWind
	 * */
	@YuLiWindTest(message = "A Method can turn bytes to Hex String.")
	public static String filetoHex(byte[] data) {
		StringBuilder result = new StringBuilder();
		int n = 0;
		for(byte b : data) {
			if(n % 16 == 0)
				result.append(String.format("%05X: ", Integer.valueOf(n)));
			result.append(String.format("%02x ", Byte.valueOf(b)));
			n++;
			if(n % 16 == 0) result.append("\n");
		}
		result.append("\n");
		return result.toString();
	}

	/**
	 * Turn the refer file into bytes.
	 * @param path Need read file's path.
	 * @throws IOException If can't read to file.
	 * */
	public static byte[] readBytes(Path path) throws IOException {
		try(var in = new BufferedInputStream(new FileInputStream(path.toFile()))){
			return in.readAllBytes();
		}
	}
	
	
	
}
