package com.withwind.Test;

import java.util.Arrays;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

import com.withwind.utils.YuLiWindTest;

public class Bank {
	
	private int usercounts = 0;
	private ReentrantLock banklock = new ReentrantLock();
	private int total = 0;
	private int[] user;
	
	private final static int DEFAULTGOLD = 1000;
	private final static int DEFAULTCOUNTS = 200;
	
	public Bank() {
		user = new int[DEFAULTCOUNTS];
		for(int i = 0;i < user.length;i++)
			user[i] = DEFAULTGOLD;
	}
	
	
	
	public Bank(int counts) {
		if(counts < 0)
			throw new IllegalArgumentException("Can't be :" + counts);
		usercounts = counts;
		user = new int[usercounts];
		for(int i = 0;i < user.length;i++)
			user[i] = DEFAULTGOLD;
	}
	
	
	public Bank(int counts,int init) {
		if(counts < 0 || init < 0)
			throw new IllegalArgumentException("Can't be :" + (counts < 0 ? counts :init));
		usercounts = counts;
		user = new int[usercounts];
		for(int i = 0;i < user.length;i++)
			user[i] = init;
	}
	
	
	
	public void tranferTo(int from,int to,int gold) {
		try {
			banklock.lock();
			Condition isGoldEnough = banklock.newCondition();
			while(user[from] < gold)
				isGoldEnough.await();
			user[from] -= gold;
			user[to] += gold;
			System.out.println("User[" + from + "] give User[" + to + "] " + gold);
			System.out.println("ToTal:" + total());
		} catch (InterruptedException e) {
			e.printStackTrace();
			System.out.println(total());
		}
		finally {
			banklock.unlock();
		}
	}
	
	
	public long total() {
		total = 0;
		for(int i : user)
			total += i;
		return total;
	}
	
	@YuLiWindTest
	public void print() {
		System.out.println(Arrays.toString(user));
	}
}
