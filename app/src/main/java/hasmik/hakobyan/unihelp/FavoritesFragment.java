package hasmik.hakobyan.unihelp;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldPath;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FavoritesFragment extends Fragment {
    List<University> favUniversityList;
    EducationAdapter adapter;
    FirebaseFirestore db = FirebaseFirestore.getInstance();

    public FavoritesFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favorites, container, false);
        loadFavUnis(view);
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            DocumentReference docRef = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(FirebaseAuth.getInstance().getUid());

            docRef.get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    Log.d("FIREBASE_DEBUG", "Данные получены успешно");

                    // 1. Обработка professionTestResults
                    Map<String, Object> rawProfResults = (Map<String, Object>) documentSnapshot.get("professionTestResults");
                    Map<String, Integer> result1 = new HashMap<>();

                    if (rawProfResults != null) {
                        for (Map.Entry<String, Object> entry : rawProfResults.entrySet()) {
                            Object value = entry.getValue();
                            if (value instanceof Long) {
                                int calculated = (((Long) value).intValue() * 100) / 30;
                                result1.put(entry.getKey(), calculated);
                            }
                        }
                    }

                    // 2. Обработка abroadTestResults (из лога видим: {Social=13, ...})
                    Map<String, Object> rawAbroad = (Map<String, Object>) documentSnapshot.get("abroadTestResults");
                    int percentTotal = 0;
                    if (rawAbroad != null) {
                        int totalPoints = 0;
                        for (Object val : rawAbroad.values()) {
                            if (val instanceof Long) {
                                totalPoints += ((Long) val).intValue();
                            }
                        }
                        // Считаем общий процент (делим на 75, как в твоем коде)
                        percentTotal = (int) Math.ceil((totalPoints / 75) * 100);
                    }

                    // 3. Получаем страну
                    String userCountry = documentSnapshot.getString("userCountry");

                    // 4. Передаем всё в адаптер
                    if (adapter != null) {
                        adapter.setResult1(result1);
                        adapter.setPercentTotal(percentTotal);
                        if (userCountry != null) {
                            adapter.setUserCountry(userCountry);
                        }
                        adapter.notifyDataSetChanged();
                        Log.d("FIREBASE_DEBUG", "Адаптер обновлен. Result1 size: " + result1.size());
                    }
                }
            }).addOnFailureListener(e -> {
                Log.e("FIREBASE_DEBUG", "Ошибка Firestore: " + e.getMessage());
            });
        }
        return view;
    }

    private void loadFavUnis(View view) {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        String myUid = user.getUid();
        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        favUniversityList = new ArrayList<>();
        adapter = new EducationAdapter(favUniversityList, getContext());
        recyclerView.setAdapter(adapter);

        db.collection("users").document(myUid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    List<String> favorites = (List<String>) documentSnapshot.get("favorites");
                    adapter.setFavoriteIds(favorites);
                    if (favorites != null && !favorites.isEmpty()) {
                        db.collection("universities")
                                .whereIn(FieldPath.documentId(), favorites)
                                .get()
                                .addOnSuccessListener(queryDocumentSnapshots -> {
                                    favUniversityList.clear();
                                    for (DocumentSnapshot doc : queryDocumentSnapshots) {
                                        University uni = doc.toObject(University.class);
                                        if (uni != null) {
                                            favUniversityList.add(uni);
                                        }
                                    }
                                    adapter.notifyDataSetChanged();
                                });
                    }
                })
                .addOnFailureListener(e -> Log.e("Firestore", "Error loading favorites", e));
    }
}