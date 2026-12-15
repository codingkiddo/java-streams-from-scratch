package com.codingkiddo.streams;

import java.util.Objects;
import java.util.function.IntConsumer;

public interface MyIntSpliterator {

	int DISTINCT = 0x00000001;
	int SORTED = 0x00000004;
	int ORDERED = 0x00000010;
	int SIZED = 0x00000040;
	int NONNULL = 0x00000100;
	int IMMUTABLE = 0x00000400;
	int CONCURRENT = 0x00001000;
	int SUBSIZED = 0x00004000;

	boolean tryAdvance(IntConsumer action);

	default void forEachRemaining(IntConsumer action) {
		Objects.requireNonNull(action);
		while (tryAdvance(action)) {
		}
	}

	long estimateSize();

	int characteristics();

	default boolean hasCharacteristics(int characteristics) {
		return (characteristics() & characteristics) == characteristics;
	}

	default long getExactSizeIfKnown() {
		return hasCharacteristics(SIZED) ? estimateSize() : -1L;

	}
}
