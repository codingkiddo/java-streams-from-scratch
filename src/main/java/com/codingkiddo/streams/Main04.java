package com.codingkiddo.streams;

import java.util.Arrays;

public class Main04 {

	public static void main(String[] args) {

		int[] nums = { 10, 20, 30, 40, 50 };
		long count = Arrays.stream(nums).peek(System.out::println).count();
		System.out.println(count);
		
		Arrays.spliterator(nums);
		
	}
	
}
