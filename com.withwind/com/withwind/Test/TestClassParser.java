package com.withwind.Test;

import java.io.File;
import java.io.IOError;
import java.io.IOException;
import java.nio.file.Files;

import com.withwind.utils.classparse.ClassParser;

public class TestClassParser {
	public static void main(String[] args) throws IOError, ClassFormatError, IOException {
		var result = ClassParser.parseBytes(Files.readAllBytes(
				new File("D:\\Stars\\bin\\com\\withwind\\Test\\TestClass.class").toPath()));
		for(var m : result) {
			m.forEach((key,value) -> System.out.println("" + value));
		}
	}
}
