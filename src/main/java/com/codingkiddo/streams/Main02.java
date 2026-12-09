package com.codingkiddo.streams;

public class Main02 {

	public static void main(String[] args) {

		int[] nums = { 10, 20, 30, 40, 50 };

		MyIntSpliterator spliterator = new IntArraySpliterator(nums);

		try {

			spliterator.forEachRemaining(n -> {
				if (n == 30) {
					throw new RuntimeException("Error");
				}
				System.out.println(n);
			});

		} catch (RuntimeException e) {

			System.out.println("Exception caught");
		}

		spliterator.forEachRemaining(System.out::println);

	}

}
