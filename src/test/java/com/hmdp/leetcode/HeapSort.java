package com.hmdp.leetcode;

import java.util.Arrays;

public class HeapSort {
    public static void main(String[] args) {
        int[] arr = { 1, 5, 2, 15, 11, 23, 8};
        heapSort(arr);
        System.out.println(Arrays.toString(arr));
    }

    public static void heapSort(int[] arr) {
        int len = arr.length;
        for(int i = len / 2 - 1; i >= 0; i--) {
            adjustHeap(arr, i, len);
        }
        for(int i = len - 1; i > 0; i--) {
            swap(arr, 0, i);
            adjustHeap(arr, 0, i);
        }
    }

    public static void adjustHeap(int[] arr, int i, int len) {
        int temp = arr[i];
        for(int j = i * 2 + 1; j < len; j = j * 2 + 1) {
            if(j + 1 < len && arr[j] < arr[j+1]) {
                j++;
            }
            if(temp < arr[j]) {
                arr[i] = arr[j];
                i = j;
            }
            else {
                break;
            }
        }
        arr[i] = temp;
    }

    public static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
}
