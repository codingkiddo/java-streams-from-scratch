package com.codingkiddo.streams;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class IntermediateOperationTest {

	@Test
	void shouldNotExecutePredicateDuringConstruction() {

		AtomicInteger calls = new AtomicInteger();

		FilterOperation filter = new FilterOperation(n -> {

			calls.incrementAndGet();

			return n > 20;
		});

		assertEquals(0, calls.get());

		assertTrue(filter.test(30));

		assertEquals(1, calls.get());
	}

	@Test
	void shouldNotExecuteMapperDuringConstruction() {

		AtomicInteger calls = new AtomicInteger();

		MapOperation map = new MapOperation(n -> {

			calls.incrementAndGet();

			return n * 2;
		});

		assertEquals(0, calls.get());

		assertEquals(60, map.apply(30));

		assertEquals(1, calls.get());
	}

	@Test
	void shouldRejectNullPredicate() {
		assertThrows(NullPointerException.class, () -> new FilterOperation(null));
	}

	@Test
	void shouldRejectNullMapper() {
		assertThrows(NullPointerException.class, () -> new MapOperation(null));
	}

	@Test
	void shouldRejectNonMatchingValue() {

		FilterOperation filter = new FilterOperation(n -> n > 20);

		assertFalse(filter.test(10));
		assertFalse(filter.test(20));
		assertTrue(filter.test(30));
	}

	@Test
	void shouldTransformValue() {

		MapOperation map = new MapOperation(n -> n * 2);

		assertEquals(20, map.apply(10));
		assertEquals(0, map.apply(0));
		assertEquals(-20, map.apply(-10));
	}
}