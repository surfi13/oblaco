package com.example.oblaco;

import java.util.ArrayList;
import java.util.List;

public class UserStaticInfo {

    public static List<User> users = new ArrayList<>();

    public final static String POSITION = "position";
    public final static String LOGIN = "login";
    public final static String PASSWORD = "password";

    public static String profileId;

    public static final String COLLECTION_USERS = "users";
    public static final String FIELD_PASSWORD = "password";
    public static final String FIELD_NAME = "name";
    public static final String FIELD_STATE = "state";
    public static final String FIELD_AGE = "age";
}