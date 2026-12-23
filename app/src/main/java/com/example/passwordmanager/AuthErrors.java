package com.example.passwordmanager;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

// Turns scary Firebase errors into friendly sentences
public class AuthErrors {

    public static String message(Exception e) {
        // (the weak-password error is a kind of "invalid credentials", so it goes first)
        if (e instanceof FirebaseAuthWeakPasswordException) {
            return "That password is too weak. Use at least 8 characters.";
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "An account with this email already exists. Try signing in.";
        }
        if (e instanceof FirebaseAuthInvalidUserException) {
            return "No account was found with this email.";
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return "Incorrect email or password.";
        }
        if (e instanceof FirebaseNetworkException) {
            return "No internet connection. Please try again.";
        }
        if (e instanceof FirebaseTooManyRequestsException) {
            return "Too many attempts. Please wait a moment and try again.";
        }
        return "Something went wrong. Please try again.";
    }
}
