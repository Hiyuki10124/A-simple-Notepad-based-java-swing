package com.withwind.utils.classparse;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.Callable;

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

public class ClassParser {
	public static final int MAGIC = 0XCAFEBABE;
	
	private static final int MIN_LENGTH = 24;
	
	private static StringBuilder result = new StringBuilder();
	
	private ClassParser() { throw new TooYoungTooSimple(); }
	
	public static synchronized Set<Map<Integer, ? extends ConstantPool<? extends Object>>> parseBytes(byte[] data) throws ClassFormatError {
		

		data = Objects.requireNonNull(data, "Will Parse bytes isn't null");
		
		return parse0(data);
	}
	
	public static synchronized Set<Map<Integer, ? extends ConstantPool<? extends Object>>> parseInputSteam(InputStream in) throws ClassFormatError, IOException {
		in = Objects.requireNonNull(in, "The InputStream isn't null.");
		
		var data = in.readAllBytes();
		
		in.close();
		
		return parse0(data);
	}
	
	public static synchronized Set<Map<Integer, ? extends ConstantPool<? extends Object>>> parseFromFile(File file) throws ClassFormatError, FileNotFoundException, IOException{
		if(file.exists())
			return parse0(Files.readAllBytes(file.toPath()));
		
		throw new FileNotFoundException();
	}
	
	public static synchronized Set<Map<Integer, ? extends ConstantPool<? extends Object>>> parseFromPath(Path path) throws ClassFormatError, FileNotFoundException, IOException{
		if(path.toFile().exists())
			return parse0(Files.readAllBytes(path));
		
		throw new FileNotFoundException();
	}
	
	public static synchronized Set<Map<Integer, ? extends ConstantPool<? extends Object>>> parseFromURI(URI uri) throws ClassFormatError, FileNotFoundException, IOException{
		if(Path.of(uri).toFile().exists())
			return parse0(Files.readAllBytes(Path.of(uri)));
		
		throw new FileNotFoundException();
	}
	
	public static synchronized Callable<Set<Map<Integer, ? extends ConstantPool<? extends Object>>>> executeParseBytes(byte[] data) {
		return () -> parse0(data);
	}
	

	private static Set<Map<Integer, ? extends ConstantPool<? extends Object>>> parse0(byte[] data) {
		try(var bytesInStream = new ByteArrayInputStream(data);
				var in = new DataInputStream(bytesInStream)){
			
			final Set<Map<Integer,? extends ConstantPool<? extends Object>>> ClassConstantPool = new TreeSet<>();
			
			final Map<Integer,ConstantPool<String>> ConstantPool$UTF8 = 
					new HashMap<>();
			
			final Map<Integer,ConstantPool<Integer>> ConstantPool$Integer = 
					new HashMap<>();
			
			final Map<Integer,ConstantPool<Float>> ConstantPool$Float =
					new HashMap<>();
			
			final Map<Integer,ConstantPool<Long>> ConstantPool$Long =
					new HashMap<>();
			
			final Map<Integer,ConstantPool<Double>> ConstantPool$Double =
					new HashMap<>();
			
			final Map<Integer,ConstantPool<String>> ConstantPool$Class =
					new HashMap<>();
			
			final Map<Integer,ConstantPool<String>> ConstantPool$String =
					new HashMap<>();
			
			final Map<Integer,ConstantPool<FieldRef>> ConstantPool$FieldRef =
					new HashMap<>();
			
			final Map<Integer,ConstantPool<MethodRef>> ConstantPool$MethodRef = 
					new HashMap<>();
			
			final Map<Integer,ConstantPool<InterfaceMethodRef>> ConstantPool$InterfaceMethodRef =
					new HashMap<>();
			
			final Map<Integer,ConstantPool<NameAndType>> ConstantPool$NameAndType =
					new HashMap<>();
			
			final Map<Integer,ConstantPool<MethodHandle>> ConstantPool$MethodHandle =
					new HashMap<>();
			
			final Map<Integer,ConstantPool<MethodType>> ConstantPool$MethodType =
					new HashMap<>();
			
			final Map<Integer,ConstantPool<Dynamic>> ConstantPool$Dynamic =
					new HashMap<>();
			
			final Map<Integer,ConstantPool<InvokeDynamic>> ConstantPool$InvokeDynamic =
					new HashMap<>();
			
			final Map<Integer,ConstantPool<Module>> ConstantPool$Module =
					new HashMap<>();
			
			final Map<Integer,Integer> waitedDoClass = new HashMap<>();
			
			final Map<Integer,Integer> waitedDoMethodRef = new HashMap<>();
			
			
			
			
			if(data.length < MIN_LENGTH)
				throw new IllegalArgumentException();
			

		
			final int magic = in.readInt();
		
			if(magic != MAGIC)
				throw new ClassFormatError();
		
			result.append("Magic: ").append(Integer.toHexString(MAGIC)).append("\n");;
		
			final short minor_version = in.readShort();
			final short major_version = in.readShort();
		
			result.append("MinorVersion: ").append(Integer.toHexString(minor_version)).append("\n");
			result.append("MajorVersion: ").append(Integer.toHexString(major_version)).append("\n");
		
			final short constant_pool_count = in.readShort();
			
			assert(constant_pool_count >= 0);
			result.append("ConstantPoolCount: ").append(constant_pool_count).append("\n");
			
			Integer index;
			for(int i = 1;i <= constant_pool_count - 1;i++) {
				
				
				final int tag = in.read();
				index = Integer.valueOf(i);
				
				System.out.println(ConstantPool$Class);
				
				switch(tag) {
					case 1://CONSTANT_Utf8.TAG:
						int length = in.readShort();
						byte[] utf8 = in.readNBytes(length);
						result.append("UTF-8:\n").append("Length: ").append(length).append("\n");
						result.append("String:\n").append(new String(utf8)).append("\n");
						ConstantPool$UTF8.put(index, ConstantPool.valueOf(tag,new String(utf8)));
						break;
						
					case 3://CONSTANT_Integer.TAG:
						int i2  = in.readInt();
						result.append("Integer:\n").append(i2).append("\n");
						ConstantPool$Integer.put(index, ConstantPool.valueOf(tag, Integer.valueOf(i2)));
						break;
						
					case 4://CONSTANT_Float.TAG:
						int bitsf = in.readInt();
						
						if(bitsf == 0X7F800000)
						{							
							result.append("Float:\n").append(Float.POSITIVE_INFINITY).append("\n");
							ConstantPool$Float.put(index, ConstantPool.valueOf(tag, Float.valueOf(Float.POSITIVE_INFINITY)));
							break;
						}
						
						if(bitsf == 0XFF800000) {
							result.append("Float:\n").append(Float.NEGATIVE_INFINITY).append("\n");
							ConstantPool$Float.put(index, ConstantPool.valueOf(tag, Float.valueOf(Float.NEGATIVE_INFINITY)));
							break;
						}
						
						if((bitsf > 0X7F800001 && bitsf < 0X7FFFFFFF) ||
								(bitsf > 0XFF800001 && bitsf < 0XFFFFFFFF)) {
							result.append("Float:\n").append(Float.NaN).append("\n");
							ConstantPool$Float.put(index, ConstantPool.valueOf(tag, Float.valueOf(Float.NaN)));
							break;
						}
						
						int sf = ((bitsf >> 31) == 0) ? 1 :-1;
						int ef = (bitsf >> 23 & 0XFF);
						int mf = (ef == 0) ?
									(bitsf & 0X7FFFFF) << 1 :
											(bitsf & 0X7FFFFF) | 0X800000;
						float f = (float) (sf * mf * Math.pow(2, ef - 150));
						result.append("Float:\n").append(f).append("\n");
						ConstantPool$Float.put(index, ConstantPool.valueOf(tag, Float.valueOf(f)));
						break;
						
					
					case 5://CONSTANT_Long.TAG:
						int highl = in.readInt();
						int lowl = in.readInt();
						long l = ( (long) highl << 32) + lowl;
						result.append("Long:\n").append(l).append("\n");
						ConstantPool$Long.put(index, ConstantPool.valueOf(tag, Long.valueOf(l)));
						break;
						
					case 6://CONSTANT_Double.TAG:
						int highd = in.readInt();
						int lowd = in.readInt();
						
						long bitsd = ( (long) highd << 32) + lowd;
						
						if(bitsd == 0X7FF0000000000000L) {
							result.append("Long:\n").append(Double.POSITIVE_INFINITY).append("\n");
							ConstantPool$Double.put(index, ConstantPool.valueOf(tag, Double.valueOf(Double.POSITIVE_INFINITY)));
							break;
						}
						
						if(bitsd == 0XFFF0000000000000L) {
							result.append("Long:\n").append(Double.NEGATIVE_INFINITY).append("\n");
							ConstantPool$Double.put(index, ConstantPool.valueOf(tag, Double.valueOf(Double.NEGATIVE_INFINITY)));
							break;
						}
						
						if( (bitsd > 0X7FF0000000000001L && bitsd < 0X7FFFFFFFFFFFFFFFL) ||
								(bitsd > 0XFFF0000000000001L && bitsd < 0XFFFFFFFFFFFFFFL)) {
							result.append("Double:\n").append(Double.NaN).append("\n");
							ConstantPool$Double.put(index,ConstantPool.valueOf(tag, Double.valueOf(Double.NaN)));
							break;
						}
						
						int sd = ( (bitsd >> 63) == 0 ) ? 1 : -1;
						int ed = (int) ( (bitsd >> 52) & 0X7FFL);
						long md = (ed == 0) ?
								(bitsd & 0XFFFFFFFFFFFFFL) :
								(bitsd & 0XFFFFFFFFFFFFFL) | 0X10000000000000L;
						double d = sd * md * Math.pow(2, ed - 1075);
						result.append("Double:\n").append(d).append("\n");
						ConstantPool$Double.put(index, ConstantPool.valueOf(tag, Double.valueOf(d)));
						break;
					
					case 7://CONSTANT_Class.TAG:
						int classnameindex = in.readShort();
						//	if(index.intValue() < classnameindex) {
						//		waitedDoClass.put(index, Integer.valueOf(classnameindex));
						//		break;
						//	}
						result.append("ClassNameIndex:\n").append(index).append("\n");
						//for(var every : waitedDoClass.entrySet()) {
							//var b = null == ConstantPool$UTF8.get(every.getKey());
							//if(b) continue;
							//ConstantPool$Class.put(every.getKey(), 
								//	ConstantPool$UTF8.get(
								//	every.getValue()));
						//	waitedDoClass.remove(every.getKey(), every.getValue());
						//}
						ConstantPool$Class.put(index, 
								ConstantPool$UTF8.get(
								Integer.valueOf(classnameindex)));
						break;
					
					case 8://CONSTANT_String.TAG:
						int stringindex = in.readShort();
						ConstantPool$String.put(index, ConstantPool$UTF8.get(
								Integer.valueOf(stringindex)));
						break;
						
					case 9://CONSTANT_Fieldref.TAG:
						int ClassRefIndex$Field = in.readShort();
						int FieldNameTypeRef = in.readShort();
						String fieldname = ConstantPool$Class.get(
								Integer.valueOf(ClassRefIndex$Field)).get();
						NameAndType fieldnametype = ConstantPool$NameAndType.get(
								Integer.valueOf(FieldNameTypeRef)).get();
						ConstantPool$FieldRef.put(index,
								ConstantPool.valueOf(tag, new FieldRef(fieldname, fieldnametype)));
						break;
					
					case 10://CONSTANT_Methodref.TAG:
						int ClassNameRefIndex$Method = in.readShort();
						int MethodNameAndTypeRef = in.readShort();
						String methodclass = ConstantPool$Class
								.get(Integer.valueOf(ClassNameRefIndex$Method)).get();
						NameAndType methodnat = ConstantPool$NameAndType
								.get(Integer.valueOf(MethodNameAndTypeRef)).get();
						ConstantPool$MethodRef.put(
								index, ConstantPool.valueOf(tag, new MethodRef(methodclass,methodnat)));
						break;
						
					case 11://CONSTANT_InterfaceMethodref.TAG:
						int ClassRef$InterfaceMethod = in.readShort();
						int InterfaceMethodNameAndType = in.readShort();
						String interfaceMethodRefStr = ConstantPool$Class.get(
								Integer.valueOf(ClassRef$InterfaceMethod)).get();
						NameAndType interfaceMethodNameAndType = ConstantPool$NameAndType.get(
								Integer.valueOf(InterfaceMethodNameAndType)).get();
						FieldRef fr = new FieldRef(interfaceMethodRefStr, interfaceMethodNameAndType);
						ConstantPool$InterfaceMethodRef.put(index,
								ConstantPool.valueOf(tag, new InterfaceMethodRef(fr)));
						break;
						
					case 12://CONSTANT_NameAndType.TAG:
						int NameAndTypeIndex$TypeName = in.readShort();
						int DescriptorStringIndex = in.readShort();
						String name = ConstantPool$UTF8.get(
								Integer.valueOf(NameAndTypeIndex$TypeName)).get();
						String description = ConstantPool$UTF8.get(
								Integer.valueOf(DescriptorStringIndex)).get();
						NameAndType nat = new NameAndType(name, description);
						ConstantPool$NameAndType.put(index,
								ConstantPool.valueOf(tag, nat));
						break;
						
					case 15://CONSTANT_MethodHandle.TAG:
						int MethodHandleKind = in.readShort();
						int ReferenceIndex = in.readShort();
						//ClassConstantPool.put(index, 
							//	ClassConstantPool.get(Integer.valueOf(ReferenceIndex)));
						/*
						switch(MethodHandleKind) {
							case 1:
							case 2:
							case 3:
							case 4:
								ClassConstantPool.put(index, 
										ClassConstantPool.get(Integer.valueOf(ReferenceIndex)));
								break;
							case 5:
							case 8:
								ClassConstantPool.put(index,
										ClassConstantPool.get(Integer.valueOf(ReferenceIndex)));
								break;
								
							default:
								throw new ClassFormatError();
						}
						*/
						
						
						
						break;
						
					case 16://CONSTANT_MethodType.TAG:
						int MethodIndex$Description = in.readShort();
						ConstantPool$MethodType.put(index,
									ConstantPool.valueOf(tag, 
										new MethodType(
											ConstantPool$UTF8.get(
											Integer.valueOf(MethodIndex$Description)).get()
										)
									)
								);
						break;
						
					case 17://CONSTANT_Dynamic.TAG:
						in.readShort();
						in.readShort();
						break;
						
					default:
						result.append("Unknown type.\n");
						break;
				}
			}
			
			final int access_flag = in.readShort();
			final int super_class_index = in.readShort();
			final int this_class_index = in.readShort();
			
			
			
			
			ClassConstantPool.add(ConstantPool$UTF8);
			ClassConstantPool.add(ConstantPool$Float);
			ClassConstantPool.add(ConstantPool$Long);
			ClassConstantPool.add(ConstantPool$Double);
			ClassConstantPool.add(ConstantPool$Integer);
			
			ClassConstantPool.add(ConstantPool$Module);
			ClassConstantPool.add(ConstantPool$InvokeDynamic);
			ClassConstantPool.add(ConstantPool$MethodType);
			ClassConstantPool.add(ConstantPool$MethodHandle);
			ClassConstantPool.add(ConstantPool$NameAndType);
			
			ClassConstantPool.add(ConstantPool$InterfaceMethodRef);
			ClassConstantPool.add(ConstantPool$MethodRef);
			ClassConstantPool.add(ConstantPool$FieldRef);
			ClassConstantPool.add(ConstantPool$Class);
			ClassConstantPool.add(ConstantPool$String);
			
			ClassConstantPool.add(ConstantPool$Dynamic);
			
			//return ParsedResult.getOf(data, ConstantPool$UTF8.get(1).get(), ClassConstantPool);
			
			return ClassConstantPool;
			
			
			
		} catch (Throwable e1) {
			//System.out.println(result);
			e1.printStackTrace();
		}
		return null;
	}
}
