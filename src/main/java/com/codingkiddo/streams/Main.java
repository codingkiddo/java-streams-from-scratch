package com.codingkiddo.streams;

public class Main {
    public static void main(String[] args) {
        int[] nums = {10, 20, 30, 40, 50};
        MyIntSpliterator spliterator = new IntArraySpliterator(nums);
        while (spliterator.tryAdvance(System.out::println)) {
            // Continue until exhausted.
        }
    }
}
