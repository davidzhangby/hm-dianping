package com.hmdp.leetcode;

import java.util.Arrays;

public class DutchNationalFlag {
    public static void main(String[] args) {
        int[] arr = {0, 1, 2, 1, 2, 0, 0, 1, 2, 0};
        System.out.println(Arrays.toString(sort(arr)));
    }

    public static int[] sort(int[] arr) {
        int p0 = 0, p1 = 0, p2 = arr.length - 1;
        while (p1 <= p2) {
            if(arr[p1] == 0) {
                swap(arr, p0++, p1++);
            }
            else if(arr[p1] == 1) {
                p1++;
            }
            else if(arr[p1] == 2) {
                swap(arr, p1, p2--);
            }
        }
        return arr;
    }

    private static void swap(int[] arr, int i, int j) {
        int temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }


}
