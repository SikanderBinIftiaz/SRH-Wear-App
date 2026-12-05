package com.example.srhwears;

import android.util.Patterns;

public class Validators {

    public static final int MIN_PASSWORD_LENGTH = 6;

    private Validators() { }

    public static boolean isValidEmail(String email) {
        return email != null && Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= MIN_PASSWORD_LENGTH;
    }

    public static boolean isValidName(String name) {
        return name != null && name.trim().length() >= 3;
    }
}