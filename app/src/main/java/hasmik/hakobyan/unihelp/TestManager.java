package hasmik.hakobyan.unihelp;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class TestManager {

    private static TreeMap<String, Integer> professionCache = new TreeMap<>();
    private static TreeMap<String, Integer> abroadCache = new TreeMap<>();
    private static String lastLoadedUid = "";

    /**
     * Checks if user changed or if we need to load data from local storage.
     * Uses a Unique Preference file per UID to prevent data mixing.
     */
    private static void checkUserSession(Context context) {
        String currentUid = FirebaseAuth.getInstance().getUid();
        if (currentUid == null) {
            professionCache.clear();
            abroadCache.clear();
            lastLoadedUid = "";
            return;
        }

        if (!currentUid.equals(lastLoadedUid)) {
            Log.d("UNIHELP_DEBUG", "Loading data for user: " + currentUid);
            lastLoadedUid = currentUid;
            loadFromLocal(context, currentUid);
            // Trigger a background sync from Firestore to keep local data fresh
            fetchLatestFromFirestore(currentUid);
        }
    }

    public static TreeMap<String, Integer> getResults(Context context) {
        checkUserSession(context);
        return professionCache;
    }

    public static Map<String, Integer> getSpecificResults(Context context) {
        checkUserSession(context);
        return abroadCache;
    }

    public static void saveResults(Context context, List<TestQuestionItem> items) {
        checkUserSession(context);
        for (TestQuestionItem item : items) {
            professionCache.merge(item.getCategory(), item.getScore(), Integer::sum);
        }
        saveToLocal(context);
        uploadToFirestore("PROFESSION", professionCache);
    }

    public static void saveSpecificResults(Context context, List<TestQuestionItem> items) {
        checkUserSession(context);
        TreeMap<String, Integer> newResults = new TreeMap<>();
        for (TestQuestionItem item : items) {
            newResults.merge(item.getCategory(), item.getScore(), Integer::sum);
        }
        abroadCache = newResults;
        saveToLocal(context);
        uploadToFirestore("ABROAD", abroadCache);
    }

    private static void loadFromLocal(Context context, String uid) {
        professionCache.clear();
        abroadCache.clear();

        // Key fix: Use UID in the file name so users never share data
        SharedPreferences prefP = context.getSharedPreferences("prof_res_" + uid, Context.MODE_PRIVATE);
        for (Map.Entry<String, ?> entry : prefP.getAll().entrySet()) {
            if (entry.getValue() instanceof Integer) {
                professionCache.put(entry.getKey(), (Integer) entry.getValue());
            }
        }

        SharedPreferences prefA = context.getSharedPreferences("abroad_res_" + uid, Context.MODE_PRIVATE);
        for (Map.Entry<String, ?> entry : prefA.getAll().entrySet()) {
            if (entry.getValue() instanceof Integer) {
                abroadCache.put(entry.getKey(), (Integer) entry.getValue());
            }
        }
    }

    private static void saveToLocal(Context context) {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        SharedPreferences.Editor editP = context.getSharedPreferences("prof_res_" + uid, Context.MODE_PRIVATE).edit();
        editP.clear();
        for (Map.Entry<String, Integer> e : professionCache.entrySet()) editP.putInt(e.getKey(), e.getValue());
        editP.apply();

        SharedPreferences.Editor editA = context.getSharedPreferences("abroad_res_" + uid, Context.MODE_PRIVATE).edit();
        editA.clear();
        for (Map.Entry<String, Integer> e : abroadCache.entrySet()) editA.putInt(e.getKey(), e.getValue());
        editA.apply();
    }

    private static void fetchLatestFromFirestore(String uid) {
        FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        processFirestoreMap("professionTestResults", doc.get("professionTestResults"), professionCache);
                        processFirestoreMap("abroadTestResults", doc.get("abroadTestResults"), abroadCache);
                        Log.d("UNIHELP_DEBUG", "Cloud Sync Complete");
                    }
                });
    }

    private static void processFirestoreMap(String logKey, Object data, TreeMap<String, Integer> target) {
        if (data instanceof Map) {
            Map<String, Object> map = (Map<String, Object>) data;
            target.clear();
            for (Map.Entry<String, Object> entry : map.entrySet()) {
                if (entry.getValue() instanceof Long) {
                    target.put(entry.getKey(), ((Long) entry.getValue()).intValue());
                }
            }
        }
    }

    public static void uploadToFirestore(String testType, Map<String, Integer> results) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        Map<String, Object> data = new HashMap<>();
        data.put(testType.equals("PROFESSION") ? "professionTestResults" : "abroadTestResults", results);

        FirebaseFirestore.getInstance().collection("users").document(user.getUid())
                .set(data, SetOptions.merge());
    }

    public static void clearResults(Context context) {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid != null) {
            context.getSharedPreferences("prof_res_" + uid, Context.MODE_PRIVATE).edit().clear().apply();
            context.getSharedPreferences("abroad_res_" + uid, Context.MODE_PRIVATE).edit().clear().apply();
        }
        professionCache.clear();
        abroadCache.clear();
    }

    public static <K, V extends Comparable<V>> Map<K, V> valueSort(final Map<K, V> map) {
        List<Map.Entry<K, V>> list = new ArrayList<>(map.entrySet());
        list.sort((o1, o2) -> {
            int res = o2.getValue().compareTo(o1.getValue());
            return res != 0 ? res : 1;
        });

        Map<K, V> sorted = new LinkedHashMap<>();
        for (Map.Entry<K, V> entry : list) {
            sorted.put(entry.getKey(), entry.getValue());
        }
        return sorted;
    }

    public static Map<String, Integer> sortedMap(Context context) {
        return valueSort(getResults(context));
    }

    public static Map<String, Integer> sortedSpecificMap(Context context) {
        return valueSort(getSpecificResults(context));
    }
}