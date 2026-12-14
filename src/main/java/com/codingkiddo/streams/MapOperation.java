package com.codingkiddo.streams;

import java.util.Objects;
import java.util.function.IntUnaryOperator;

final class MapOperation {

	private final IntUnaryOperator mapper;
	
	MapOperation(IntUnaryOperator mapper) {
		this.mapper = Objects.requireNonNull(mapper);
	}
	
	int apply(int value) {
		return this.mapper.applyAsInt(value);
	}
}
