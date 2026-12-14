package com.codingkiddo.streams;

public class DeferredExecutionDemo2 {

	public static void main(String[] args) {

		MyIntSpliterator source = new IntArraySpliterator(new int[] {10, 20, 30, 40, 50});
		
		FilterOperation filter = new FilterOperation(n -> {
			System.out.println("Filer: " + n);
			return n>20;
		});
		
		MapOperation map = new MapOperation(n -> {
			System.out.println("Map: "  + n);
			return n * 2;
		});
		
		source.forEachRemaining(n -> {
			if (filter.test(n)) {
				map.apply(n);
				System.out.println("Result: "  + n);
			}
		});
	}
}
