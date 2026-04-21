package com.udemy.util;

public class CommonUtil {

    public static int generateOtp() {
        return (int)(Math.random() * 900000) + 100000;
    }
}