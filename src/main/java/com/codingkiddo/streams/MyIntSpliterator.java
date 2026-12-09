package com.codingkiddo.streams;

import java.util.function.IntConsumer;

public interface MyIntSpliterator {
    boolean tryAdvance(IntConsumer action);
}
