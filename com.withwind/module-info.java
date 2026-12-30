module com.withwind{
	requires java.desktop;
	requires java.logging;
	requires java.prefs;
	requires java.compiler;
	
	opens com.withwind.Stars to com.withwind.utils;
	
	opens com.withwind.utils.classparse to com.withwind.utils;
	
}