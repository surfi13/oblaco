package com.example.oblaco;

import android.content.SharedPreferences;

public class Transform {

    public static final String APP_PREFERENCES = "mysettings";

    public static int parseIntOrDefault(String whatParse, int defaultValue) {
        int parse;
        try {
            parse = Integer.parseInt(whatParse);
        } catch (Exception NumberFormatException) {
            parse = defaultValue;
        }
        return parse;
    }

    public static Boolean StringNoNull(String string) {
        if (string == null)
            return false;
        else
            return string.length() != 0;
    }

    public static void SaveUser(SharedPreferences sp, String login, String password) {
        SharedPreferences.Editor e = sp.edit();
        e.putString(UserStaticInfo.LOGIN, login);
        e.putString(UserStaticInfo.PASSWORD, password);
        e.apply();
    }
}