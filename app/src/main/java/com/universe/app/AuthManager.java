package com.universe.app;

import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseUser;

public final class AuthManager {
    private final FirebaseAuth auth;

    public interface AuthListener {
        void onSuccess();
        void onError(String message);
    }

    public AuthManager() {
        auth = FirebaseAuth.getInstance();
    }

    public String getCurrentUid() {
        FirebaseUser user = auth.getCurrentUser();
        return user == null ? null : user.getUid();
    }

    public boolean isSignedIn() {
        return auth.getCurrentUser() != null;
    }

    public void signIn(String email, String password, final AuthListener listener) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener(result -> listener.onSuccess())
            .addOnFailureListener(e -> {
                if (e instanceof FirebaseAuthInvalidCredentialsException || e instanceof FirebaseAuthInvalidUserException) {
                    listener.onError("Email or password is incorrect");
                } else {
                    listener.onError("Could not log in. Check your internet connection and try again.");
                }
            });
    }

    public void signOut() {
        auth.signOut();
    }

    public void reauthenticate(String password, final AuthListener listener) {
        FirebaseUser user = auth.getCurrentUser();
        String email = user == null ? null : user.getEmail();
        if (user == null || email == null) {
            listener.onError("Please log in again");
            return;
        }
        user.reauthenticate(EmailAuthProvider.getCredential(email, password))
            .addOnSuccessListener(result -> listener.onSuccess())
            .addOnFailureListener(e -> {
                if (e instanceof FirebaseAuthInvalidCredentialsException) {
                    listener.onError("Current password is incorrect");
                } else {
                    listener.onError("Could not check your password. Check your internet connection and try again.");
                }
            });
    }

    public void changePassword(String currentPassword, final String newPassword, final AuthListener listener) {
        reauthenticate(currentPassword, new AuthListener() {
            @Override
            public void onSuccess() {
                FirebaseUser user = auth.getCurrentUser();
                if (user == null) {
                    listener.onError("Please log in again");
                    return;
                }
                user.updatePassword(newPassword)
                    .addOnSuccessListener(result -> listener.onSuccess())
                    .addOnFailureListener(e -> listener.onError("Could not update password. Check your connection and try again."));
            }

            @Override
            public void onError(String message) {
                listener.onError(message);
            }
        });
    }
}
