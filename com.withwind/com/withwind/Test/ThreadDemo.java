package com.withwind.Test;

import java.util.Random;

public class ThreadDemo {
	private static final Random die = new Random();
	
	private static final Bank bank = new Bank();
	
	public static void main(String[] args) {
		for(int counts = 0;counts <= 10;counts++)
			new Thread(() ->tranfer()).start();
	}
	
	private static void tranfer() {
		int from = die.nextInt(200);
		int to = die.nextInt(200);
		while(from == to)
			to = die.nextInt(200);
		int gold = die.nextInt(1000);
		System.out.println(gold);
		bank.tranferTo(from, to, gold);
	}
}
