package com.codingkiddo.streams;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;

public class IntArraySpliteratorTest {

	@Test
	void shouldAdvanceExactlyOneElement() {
		// Arrange
		int[] nums = { 10, 20, 30 };
		MyIntSpliterator spliterator = new IntArraySpliterator(nums);
		List<Integer> result = new ArrayList<>();

		// Act
		boolean advanced = spliterator.tryAdvance(result::add);
		
		// Assert
		assertTrue(advanced);
		assertEquals(List.of(10), result);
	    assertEquals(2L, spliterator.estimateSize());
	}
	
	@Test
	void shouldNotInvokeConsumerForEmptyArray() {

	    MyIntSpliterator spliterator =
	            new IntArraySpliterator(new int[0]);

	    boolean advanced = spliterator.tryAdvance(n -> {
	        fail("Consumer must not be invoked");
	    });

//	    Consumer<Integer> c = n -> {
//	        fail("Consumer must not be invoked");
//	    };
//	    c.accept(1);
	    
	    assertFalse(advanced);

	    assertEquals(0L, spliterator.estimateSize());
	}
}
