package com.codingkiddo.streams;

import java.util.Objects;
import java.util.function.IntPredicate;

final class FilterOperation {

	private final IntPredicate predicate;
	
	FilterOperation(IntPredicate predicate) {
		this.predicate = Objects.requireNonNull(predicate);
	}
	
	boolean test(int value) {
		return this.predicate.test(value);
	}
}
