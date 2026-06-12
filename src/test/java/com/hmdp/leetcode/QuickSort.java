package com.hmdp.leetcode;

import java.util.Arrays;

public class QuickSort {
    public static void main(String[] args) {
        int[] arr = { 1, 5, 2, 15, 11, 23, 8};
        quickSort(arr, 0, arr.length - 1);
        System.out.println(Arrays.toString(arr));
    }

    public static void quickSort(int[] arr, int left, int right) {
        if(left >= right) return;

        int mid = partition(arr, left, right);
        quickSort(arr, left, mid - 1);
        quickSort(arr, mid + 1, right);
    }

    public static int partition(int[] arr, int left, int right) {
        int pivot = arr[right];
        int slow = left, fast = left;
        while(fast < right) {
            if(arr[fast] < pivot) {
                swap(arr, slow++, fast);
            }
            fast++;
        }
        swap(arr, slow, right);
        return slow;
    }

    private static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
}

