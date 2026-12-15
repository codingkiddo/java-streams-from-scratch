package com.codingkiddo.streams;

import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;

public class DeferredExecutionDemo {

	public static void main(String[] args) {

		IntPredicate predicate = n -> {

			System.out.println("Filter: " + n);

			return n > 20;
		};

		IntUnaryOperator mapper = n -> {

			System.out.println("Map: " + n);

			return n * 2;
		};

		System.out.println("Behavior created");

		System.out.println("Starting execution");

		int[] nums = { 10, 20, 30, 40, 50 };

		for (int num : nums) {

			if (predicate.test(num)) {

				int result = mapper.applyAsInt(num);

				System.out.println("Result: " + result);
			}
		}
	}
}