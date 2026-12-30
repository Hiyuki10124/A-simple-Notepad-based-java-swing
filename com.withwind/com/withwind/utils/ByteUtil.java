package com.withwind.utils;

import java.util.Objects;

/**
 * An Util Can Turn Bytes into integer.
 * Also can turn integer into bytes.
 * And Other Bytes do.
 * All Method Can't use a null or negative value.
 * Or its will throw an IllegalArgumentException or NullPointerException.
 * Like(Hex):
 * <pre>
 * 0D 0E 2F 4A 5C
 * 1A 1B 2D 5F 6D
 * 5A 2C 5B 2E 6E
 * </pre>
 * Will turn into like:
 * <pre>
 * -156742193794626
 * </pre>
 * @author YuLiWind
 * @version 1.6
 * @see com.withwind.utils
 * */
public class ByteUtil {
	
	private static final int MAGIC = 0XFF;
	private ByteUtil() { throw new TooYoungTooSimple(); }
	
	
	/**
	 * Turn 2 bytes into integer.
	 * @author YuLiWind
	 * @param b1 Will be turned into integer.
	 * @param b2 Will be turned into integer.
	 * */
	public static int bytes2int(byte b1,byte b2) {
		int n1 = b1 & MAGIC;
		int n2 = b2 & MAGIC;
		int len = 2;
		n1 <<= (--len) * 8;
		n2 <<= (--len) * 8;
		return n1 + n2;
	}
	
	/**
	 * Can turn bytes into integer.
	 * @author YuLiWind
	 * @param b The bytes want to turn into integer.
	 * @param len The bytes's length.
	 * @throws NullPointerException If the bytes b is null.
	 * @throws IllegalArgumentException If the length is negative.
	 * */
	public static int bytes2int(int len,byte... b) {
		b = Objects.requireNonNull(b);
		if(len < 0)
			throw new IllegalArgumentException();
		int start = 0;
		int end = start + len;
		int sum = 0;
		for(int index = start ; index < end ; index++) {
			int n = b[index] & MAGIC;
			n <<= (--len) * 8;
			sum += n;
		}
		return sum;
	}
	
	
	/**
	 * Can turn bytes into integer.
	 * @author YuLiWind
	 * @param value The integer total value.
	 * @param len The bytes's length.
	 * @throws IllegalArgumentException If length is negative.
	 * */
	public static byte[] int2bytes(int value,int len) {
		if(len < 0)
			throw new IllegalArgumentException("Length can't be negative.\nLen:" + len);
		byte[] b = new byte[len];
		for(int i = 0 ; i < len ; i++)
			b[len - i - 1] = (byte) ((value >> 8 * i) & MAGIC);
		return b;
	}
	
	
	/**
	 * A Test Method.Will delete it in future possiblely.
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
	public static String bytestoHex(byte[] data){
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
}
