package com.hmdp;

public class temp {
    public static void main(String[] args) {
        String s = "/home/documents/";
// 1. trim("/") 会去除字符串开头和结尾所有的 '/'
// 2. split("/+", -1) 按一个或多个 '/' 分割，并保留中间及末尾可能存在的空字符串
        int start = 0, end = s.length();
        while(start < end && s.charAt(start) == '/') {
            start++;
        }
        while(start < end && s.charAt(end - 1) == '/') {
            end--;
        }
        s = s.substring(start, end);
        String[] result = s.split("/+");

        System.out.println(result.length);
        System.out.println(result[0]);
        System.out.println(result[1]);
    }
}
