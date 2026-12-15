package com.codingkiddo.streams;

import java.util.Objects;
import java.util.function.IntConsumer;

public final class IntArraySpliterator implements MyIntSpliterator {

	private final int[] array;

	private int index;

	private final int fence;

	public IntArraySpliterator(int[] array) {

		this.array = Objects.requireNonNull(array);
		this.index = 0;
		this.fence = array.length;
	}

	@Override
	public boolean tryAdvance(IntConsumer action) {
		Objects.requireNonNull(action);
		if (index < fence) {
			int value = array[index++];
			action.accept(value);
			return true;
		}
		return false;
	}

	@Override
	public void forEachRemaining(IntConsumer action) {
		Objects.requireNonNull(action);
		while (index < fence) {
			action.accept(array[index]);
			index++;
		}
	}
	
	@Override
	public long estimateSize() {
	    return (long) (fence - index);
	}

	@Override
	public int characteristics() {
		return ORDERED | SIZED | NONNULL;
	}
}