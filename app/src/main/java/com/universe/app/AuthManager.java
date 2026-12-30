package com.universe.app;

import android.content.Context;

import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;

public final class AuthManager {
    private static final String ID_EMAIL_DOMAIN = "@universe.app";
    private static final String SECONDARY_APP_NAME = "accountCreator";
    private final FirebaseAuth auth;

    public interface AuthListener {
        void onSuccess();
        void onError(String message);
    }

    public interface AccountListener {
        void onSuccess(String uid);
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
                    listener.onError("User ID or password is incorrect");
                } else {
                    listener.onError("Could not log in. Check your internet connection and try again.");
                }
            });
    }

    public void signInWithId(String userId, String password, final AuthListener listener) {
        signIn(emailForId(userId), password, listener);
    }

    private String emailForId(String userId) {
        String trimmed = userId.trim();
        if (trimmed.contains("@")) {
            return trimmed;
        }
        return trimmed + ID_EMAIL_DOMAIN;
    }

    private FirebaseApp getSecondaryApp(Context context) {
        try {
            return FirebaseApp.getInstance(SECONDARY_APP_NAME);
        } catch (IllegalStateException e) {
            FirebaseOptions options = FirebaseApp.getInstance().getOptions();
            return FirebaseApp.initializeApp(context.getApplicationContext(), options, SECONDARY_APP_NAME);
        }
    }

    public void createAccount(Context context, String userId, String password, final AccountListener listener) {
        String email = emailForId(userId);
        FirebaseAuth creatorAuth = FirebaseAuth.getInstance(getSecondaryApp(context));
        creatorAuth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener(result -> {
                FirebaseUser user = result.getUser();
                String uid = user == null ? null : user.getUid();
                creatorAuth.signOut();
                if (uid == null) {
                    listener.onError("Could not create account. Try again.");
                } else {
                    listener.onSuccess(uid);
                }
            })
            .addOnFailureListener(e -> {
                if (e instanceof FirebaseAuthUserCollisionException) {
                    listener.onError("This user ID already exists");
                } else if (e instanceof FirebaseAuthWeakPasswordException) {
                    listener.onError("Password is too weak. Use at least 8 characters.");
                } else {
                    listener.onError("Could not create account. Check your internet connection.");
                }
            });
    }

    public void deleteCreatedAccount(Context context, String userId, String password, final AuthListener listener) {
        String email = emailForId(userId);
        FirebaseAuth creatorAuth = FirebaseAuth.getInstance(getSecondaryApp(context));
        creatorAuth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener(result -> {
                FirebaseUser user = result.getUser();
                if (user == null) {
                    listener.onError("Could not remove account");
                    return;
                }
                user.delete()
                    .addOnSuccessListener(r -> {
                        creatorAuth.signOut();
                        listener.onSuccess();
                    })
                    .addOnFailureListener(e -> {
                        creatorAuth.signOut();
                        listener.onError("Could not remove account");
                    });
            })
            .addOnFailureListener(e -> listener.onError("Could not remove account"));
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
