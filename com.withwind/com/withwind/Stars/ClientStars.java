package com.withwind.Stars;

import java.util.logging.Level;
import java.util.logging.Logger;

public class ClientStars {
	
	
	public static void main(String[] args) {
		
		Stars class_$;
		
		
		Logger errlog = Logger.getLogger("com.withwind.Stars.Stars");
		if(args.length == 1)
			class_$ = new Stars(args[0]);
		else class_$ = new Stars();
		
		errlog.log(Level.INFO,class_$.toString());
		
		
		
	}
	
	
}
