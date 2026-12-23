package com.example.passwordmanager;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

// Where things live in Firestore:
//   users / {uid}                 -> vault info (salt, iterations, verifier)
//   users / {uid} / passwords / * -> the saved items
public class FirebaseHelper {

    public static String uid() {
        return FirebaseAuth.getInstance().getCurrentUser().getUid();
    }

    public static DocumentReference userDoc() {
        return FirebaseFirestore.getInstance().collection("users").document(uid());
    }

    public static CollectionReference passwordsRef() {
        return userDoc().collection("passwords");
    }
}
