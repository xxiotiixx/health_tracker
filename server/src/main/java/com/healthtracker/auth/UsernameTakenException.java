package com.healthtracker.auth;

public class UsernameTakenException extends IllegalArgumentException {
    public UsernameTakenException() {
        super("Користувач з таким ім'ям уже існує");
    }
}