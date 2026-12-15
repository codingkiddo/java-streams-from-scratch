package com.codingkiddo.streams;

import java.util.OptionalInt;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;

public interface MyIntStream {
	
	static MyIntStream of(int... nums) {
		return new IntPipeline.Head(new IntArraySpliterator(nums));
	}

	MyIntStream filter(IntPredicate predicate);
	
	MyIntStream map(IntUnaryOperator mapper);
	
	void forEach(IntConsumer action);
	
	OptionalInt findFirst();
	
}
