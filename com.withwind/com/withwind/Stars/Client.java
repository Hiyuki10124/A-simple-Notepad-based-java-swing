package com.withwind.Stars;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

import com.withwind.utils.LoadUtil;
import com.withwind.utils.TooYoungTooSimple;

@Deprecated
public class Client {
	private static int key;
	
	private static LoadUtil load;
	
	private static Class<?> class_$;
	
	private Client() { super(); throw new TooYoungTooSimple(); }


	public static void main(String[] args) {
		
		//System.setProperty("user.dir", "D:\\Stars\\com.withwind");
		
		//System.out.println(System.getProperty("user.dir"));
		
		//Encrypt.encrypt(0x99, "D:\\Stars\\com.withwind\\com\\withwind\\Stars\\Test.class", "D:\\Stars\\com.withwind\\com\\withwind\\Stars\\Test.class");
		
		//LoadUtil lu = new LoadUtil(0x99);
		
		//Class<?> class_$ = lu.findClass("com.withwind.Stars.Test");
		//System.out.println(
		//		class_$.getClassLoader().toString());
		
		//System.out.println(class_$.getName());
		
		//System.out.println(class_$.getName());
		
		if(args.length != 2) {
			System.out.println("Unknown params.Please use as:");
			System.out.println("java Costomer [Key] [FilePath]");
			System.out.println("Tips: please at com.withwind/");
			System.out.println("The FilePath will be opened if you get a correct key.");
			System.exit(1);
		}
		
		try {
			//If don't get a correct key.Throw a NumberFormatException.
			key = Integer.parseInt(args[0]);
			load = new LoadUtil(key);
			class_$ = load.findClass("com.withwind.Stars.Stars");
			
			for(Constructor<?> con : class_$.getConstructors()) {
				con.newInstance(args[1]);
			}
		} catch(NumberFormatException e) {
			System.out.println(args[0] + "isn't a correct value.");
			e.printStackTrace();
			System.exit(1);
		} catch (ClassNotFoundException e) {
			System.out.println("Can't find class: " + class_$);
			e.printStackTrace();
			System.exit(1);
		} catch (InstantiationException e) {
			e.printStackTrace();
		} catch (IllegalAccessException e) {
			e.printStackTrace();
		} catch (IllegalArgumentException e) {
			e.printStackTrace();
		} catch (InvocationTargetException e) {
			e.printStackTrace();
		}
		
		/*
		if(args.length == 0)
			try {
				now = Stars.newInstance();
			} catch (IOError e) {
				e.printStackTrace();
				System.out.println(now);
			}
		else
			try {
				now = Stars.newInstance(args[0]);
			} catch (Exception e) {
				e.printStackTrace();
				System.out.println(now);
			}
		*/
		
		
	}
}
