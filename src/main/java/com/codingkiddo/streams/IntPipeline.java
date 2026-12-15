package com.codingkiddo.streams;

import java.util.Objects;
import java.util.OptionalInt;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;

abstract class IntPipeline implements MyIntStream {

	static final class Head extends IntPipeline {

		private final MyIntSpliterator source;

		Head(MyIntSpliterator source) {
			this.source = Objects.requireNonNull(source);
		}

		@Override
		public MyIntStream filter(IntPredicate predicate) {
			throw new UnsupportedOperationException("filter() not implemented yet");
		}

		@Override
		public MyIntStream map(IntUnaryOperator mapper) {
			throw new UnsupportedOperationException("filter() not implemented yet");
		}

		@Override
		public void forEach(IntConsumer action) {
			throw new UnsupportedOperationException("filter() not implemented yet");

		}

		@Override
		public OptionalInt findFirst() {
			throw new UnsupportedOperationException("filter() not implemented yet");
		}

	}

}
