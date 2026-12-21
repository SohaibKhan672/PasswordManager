package com.example.passwordmanager;


import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class VaultRepository {

    // Used to get the answer back from the internet
    public interface LoadCallback {
        void onLoaded(ArrayList<Entry> all);
        void onError(String message);
    }

    private static final long THIRTY_DAYS = 30L * 24 * 60 * 60 * 1000;

    private static CollectionReference ref() {
        return FirebaseHelper.passwordsRef();
    }

    // READ everything (also deleted items)
    public static void load(LoadCallback callback) {
        ref().get()
                .addOnSuccessListener(snapshot -> {
                    ArrayList<Entry> all = new ArrayList<>();
                    long now = System.currentTimeMillis();

                    for (QueryDocumentSnapshot doc : snapshot) {
                        boolean deleted = Boolean.TRUE.equals(doc.getBoolean("deleted"));
                        Long deletedAtValue = doc.getLong("deletedAt");
                        long deletedAt = (deletedAtValue == null) ? 0 : deletedAtValue;

                        // Recently Deleted keeps items 30 days, then removes them for good
                        if (deleted && deletedAt > 0 && now - deletedAt > THIRTY_DAYS) {
                            ref().document(doc.getId()).delete();
                            continue;
                        }

                        String type = doc.getString("type");
                        if (type == null) {
                            type = Entry.TYPE_ACCOUNT;   // older entries have no type
                        }

                        all.add(new Entry(
                                doc.getId(),
                                type,
                                nonNull(doc.getString("site")),
                                reveal(nonNull(doc.getString("username"))),
                                reveal(nonNull(doc.getString("password"))),
                                deleted,
                                deletedAt));
                    }

                    // sort A to Z by name
                    Collections.sort(all, (a, b) -> a.getSite().compareToIgnoreCase(b.getSite()));

                    checkSecurity(all);
                    callback.onLoaded(all);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    // CREATE (id == null) or UPDATE (id exists)
    public static Task<Void> save(Entry e) {
        Map<String, Object> data = new HashMap<>();
        data.put("type", e.getType());
        data.put("site", e.getSite());
        data.put("username", protect(e.getUsername()));
        data.put("password", protect(e.getPassword()));
        data.put("deleted", false);
        data.put("deletedAt", 0L);

        DocumentReference doc = (e.getId() == null) ? ref().document() : ref().document(e.getId());
        return doc.set(data);
    }

    // "Delete" = move to Recently Deleted
    public static Task<Void> moveToDeleted(String id) {
        return ref().document(id).update("deleted", true, "deletedAt", System.currentTimeMillis());
    }

    public static Task<Void> restore(String id) {
        return ref().document(id).update("deleted", false, "deletedAt", 0L);
    }

    public static Task<Void> deleteForever(String id) {
        return ref().document(id).delete();
    }

    private static String nonNull(String s) {
        return (s == null) ? "" : s;
    }

    // ---------- HOOKS (filled in by later commits) ----------

    // COMMIT 7 fills this in (find reused and weak passwords)
    private static void checkSecurity(ArrayList<Entry> all) {
    }

    // COMMIT 8 fills these in (encrypt before upload, decrypt after download)
    private static String protect(String plain) {
        return plain;
    }

    private static String reveal(String stored) {
        return stored;
    }
}
