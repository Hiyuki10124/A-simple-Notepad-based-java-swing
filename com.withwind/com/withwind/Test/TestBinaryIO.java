package com.withwind.Test;

import java.io.FileOutputStream;
import java.io.OutputStream;

import com.withwind.io.BinaryRead;
import com.withwind.io.FileBinaryRead;

public class TestBinaryIO {

	public TestBinaryIO() {}
	
	public static void main(String[] args) throws Exception {
		try (BinaryRead read = new FileBinaryRead("D:\\Stars\\Native\\Stars.c");
				OutputStream in = new FileOutputStream("D:\\Stars\\Native\\Stars.c")) {
			
			for(var b : read.readAllBytes())
				System.out.println(b);
		}
	}

}
