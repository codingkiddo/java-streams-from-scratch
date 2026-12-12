package com.codingkiddo.streams;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MyIntStreamTest {

	@Test
	void shouldCreateStreamFromValues() {

		MyIntStream stream = MyIntStream.of(10, 20, 30);

		assertNotNull(stream);
	}

	@Test
	void shouldCreateEmptyStream() {

		assertNotNull(MyIntStream.of());
	}

	@Test
	void shouldCreateStreamFromExistingArray() {

		int[] nums = { 10, 20, 30 };

		assertNotNull(MyIntStream.of(nums));
	}

	@Test
	void shouldCreateIndependentStreamObjects() {

		int[] nums = { 10, 20, 30 };

		MyIntStream first = MyIntStream.of(nums);

		MyIntStream second = MyIntStream.of(nums);

		assertNotSame(first, second);
	}

	@Test
	void shouldRejectNullArray() {

		assertThrows(NullPointerException.class, () -> MyIntStream.of((int[]) null));
	}
}