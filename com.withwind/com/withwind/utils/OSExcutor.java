package com.withwind.utils;

import java.io.IOException;
import java.util.Objects;

public class OSExcutor {
	private OSExcutor() { throw new TooYoungTooSimple(); }
	
	public static Process command(String command) throws IOException {
		command = Objects.requireNonNull(command);
		command = command.trim();
		if(!command.startsWith("CMD /C"))
			command.concat("CMD /C");
		String[] token = command.split(" ");
		for(String every : token)
			every = every.trim();
		return new ProcessBuilder(token).start();
	}
}
