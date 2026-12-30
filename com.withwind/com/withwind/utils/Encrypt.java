package com.withwind.utils;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

public class Encrypt {

	public static void main(String[] args) throws FileNotFoundException, IOException {
		if(args.length != 3) {
			System.out.println("Unknown params.Please use as:");
			System.out.println("java Costomer [EncryptFilePath] [Key] [DecryptFilePath]");
			System.exit(1);
		}

		encrypt(Integer.parseInt(args[1]),args[0],args[2]);
		
	}
	
	public static void encrypt(int key,String... filepaths) throws FileNotFoundException, IOException {
		try(var in = new BufferedInputStream(new FileInputStream(filepaths[0]));
				var out = new BufferedOutputStream(new FileOutputStream(filepaths[1],true)))
		{
			int data;
			while((data = in.read()) != -1)
				out.write(data ^ key);
		}
	}
	public static void decrypt(int key,String... filepaths) throws FileNotFoundException, IOException {
		try(var in = new BufferedInputStream(new FileInputStream(filepaths[0]));
				var out = new BufferedOutputStream(new FileOutputStream(filepaths[1])))
		{
			int data;
			while((data = in.read()) != -1)
				out.write(data ^ key);
		}
	}

}
