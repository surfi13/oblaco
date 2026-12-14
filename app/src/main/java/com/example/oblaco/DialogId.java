package com.example.oblaco;

public class DialogId {

    public static String forPair(String userA, String userB) {
        if (userA == null || userB == null) return "dm_unknown";
        if (userA.compareTo(userB) <= 0)
            return "dm_" + userA + "_" + userB;
        else
            return "dm_" + userB + "_" + userA;
    }
}