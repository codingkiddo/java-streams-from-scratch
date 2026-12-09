package com.codingkiddo.streams;

public class Main03 {
	public static void main(String[] args) {

		int[] nums = { 10, 20, 30, 40, 50 };

		MyIntSpliterator spliterator = new IntArraySpliterator(nums);

		System.out.println("Initial size: " + spliterator.estimateSize());

		spliterator.tryAdvance(System.out::println);

		System.out.println("Remaining size: " + spliterator.estimateSize());

		spliterator.tryAdvance(System.out::println);

		System.out.println("Remaining size: " + spliterator.estimateSize());

		spliterator.forEachRemaining(System.out::println);

		System.out.println("Final size: " + spliterator.estimateSize());
	}

}
