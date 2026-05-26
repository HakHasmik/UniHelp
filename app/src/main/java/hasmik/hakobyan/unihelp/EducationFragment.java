package hasmik.hakobyan.unihelp;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EducationFragment extends Fragment {
    Spinner spinner_country, spinner_category, spinner_match_sort;
    List<University> universityList;
    EducationAdapter adapter;
    String selectedSort;
    private String selectedCountry = "Choose country";
    private String selectedCategory = "Choose category";
    FirebaseFirestore db = FirebaseFirestore.getInstance();

    private Map<String, Integer> userResult1 = new HashMap<>();
    private int userPercentTotal = 0;
    private boolean userDataLoaded = false;
    private boolean universitiesLoaded = false;

    public EducationFragment() {
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_education, container, false);

        spinner_country = view.findViewById(R.id.spinner_country);
        spinner_category = view.findViewById(R.id.spinner_category);
        spinner_match_sort = view.findViewById(R.id.spinner_match_sort);
        RecyclerView recyclerView = view.findViewById(R.id.rv_universities);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        universityList = new ArrayList<>();
        adapter = new EducationAdapter(universityList, getContext());
        recyclerView.setAdapter(adapter);

        loadAll();
        loadUserFavorites();

        spinner_country.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCountry = parent.getItemAtPosition(position).toString();
                loadUniversities();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        spinner_category.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCategory = parent.getItemAtPosition(position).toString();
                loadUniversities();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            DocumentReference docRef = FirebaseFirestore.getInstance()
                    .collection("users")
                    .document(FirebaseAuth.getInstance().getUid());
            docRef.get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {

                    Map<String, Integer> result1 = new HashMap<>();
                    if (documentSnapshot.contains("professionTestResults")) {
                        Map<String, Object> rawProfResults = (Map<String, Object>) documentSnapshot.get("professionTestResults");
                        if (rawProfResults != null) {
                            for (Map.Entry<String, Object> entry : rawProfResults.entrySet()) {
                                Object value = entry.getValue();
                                if (value instanceof Long) {
                                    int calculated = (((Long) value).intValue() * 100) / 30;
                                    result1.put(entry.getKey(), calculated);
                                }
                            }
                        }
                    }

                    int percentTotal = 0;
                    if (documentSnapshot.contains("abroadTestResults")) {
                        Map<String, Object> rawAbroad = (Map<String, Object>) documentSnapshot.get("abroadTestResults");
                        if (rawAbroad != null) {
                            int totalPoints = 0;
                            for (Object val : rawAbroad.values()) {
                                if (val instanceof Long) {
                                    totalPoints += ((Long) val).intValue();
                                }
                            }
                            percentTotal = (int) Math.ceil((totalPoints / 75.0) * 100);
                        }
                    }

                    String userCountry = documentSnapshot.getString("userCountry");

                    this.userResult1 = result1;
                    this.userPercentTotal = percentTotal;

                    if (adapter != null) {
                        adapter.setResult1(result1);
                        adapter.setPercentTotal(percentTotal);
                        adapter.setUserCountry(userCountry);
                    }

                    userDataLoaded = true;
                    calculateMatchesAndSort();
                }
            });
        }

        spinner_match_sort.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedSort = parent.getItemAtPosition(position).toString();
                calculateMatchesAndSort();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        return view;
    }

    private void calculateMatchesAndSort() {
        if (!userDataLoaded || !universitiesLoaded) return;
        if (universityList == null || universityList.isEmpty()) return;

        for (University university : universityList) {
            if (university == null) continue;

            int maxScore = -1;
            if (university.getCategory() != null && userResult1 != null && !userResult1.isEmpty()) {
                for (String category : university.getCategory()) {
                    Integer score = userResult1.get(category);
                    if (score != null && score > maxScore) {
                        maxScore = score;
                    }
                }
            }

            double calculatedMatch;
            if (userPercentTotal == 0) {
                calculatedMatch = maxScore;
            } else if (userPercentTotal < 50 && !university.getCountry().equals(adapter.userCountry)) {
                calculatedMatch = maxScore * 0.7;
            } else if (userPercentTotal > 50 && !university.getCountry().equals(adapter.userCountry)) {
                calculatedMatch = maxScore * 1.2;
            } else {
                calculatedMatch = maxScore;
            }

            int finalMatch = (int) Math.max(0, Math.min(calculatedMatch, 100));
            university.setMatch(finalMatch);

            Log.d("MATCH_POINTS", university.getName() + " -> " + finalMatch + "%");
        }

        applyCurrentSort(universityList);

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private void loadAll() {
        db.collection("universities")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        universityList.clear();
                        for (DocumentSnapshot document : queryDocumentSnapshots) {
                            University university = document.toObject(University.class);
                            if (university != null) universityList.add(university);
                        }
                        universitiesLoaded = true;
                        calculateMatchesAndSort();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void loadUniversities() {
        if (!isAdded() || getContext() == null) return;
        boolean isCountryValid = selectedCountry != null &&
                !selectedCountry.trim().equalsIgnoreCase("Choose country") &&
                !selectedCountry.isEmpty();

        boolean isCategoryValid = selectedCategory != null &&
                !selectedCategory.trim().equalsIgnoreCase("Choose category") &&
                !selectedCategory.isEmpty();

        Query query = db.collection("universities");

        if (isCountryValid && isCategoryValid) {
            query = query.whereEqualTo("country", selectedCountry)
                    .whereArrayContains("category", selectedCategory);
        } else if (isCountryValid) {
            query = query.whereEqualTo("country", selectedCountry);
        } else if (isCategoryValid) {
            query = query.whereArrayContains("category", selectedCategory);
        }

        query.get().addOnSuccessListener(snapshots -> {
            universityList.clear();
            if (snapshots != null) {
                for (DocumentSnapshot doc : snapshots) {
                    University university = doc.toObject(University.class);
                    if (university != null) universityList.add(university);
                }
            }
            universitiesLoaded = true;
            calculateMatchesAndSort();
        }).addOnFailureListener(e -> {
            Log.e("DB_ERROR", "Error: " + e.getMessage());
            Toast.makeText(getContext(), "Error", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadUserFavorites() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        String myUid = user.getUid();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        db.collection("users").document(myUid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        List<String> favorites = (List<String>) documentSnapshot.get("favorites");
                        if (favorites != null) {
                            adapter.setFavoriteIds(favorites);
                            calculateMatchesAndSort();
                        }
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("Firestore", "Error", e);
                });
    }

    private void applyCurrentSort(List<University> universities) {
        if (universities == null || universities.isEmpty() || selectedSort == null) return;

        if ("Highest Match First".equals(selectedSort) || "Choose match".equals(selectedSort)) {
            Collections.sort(universities, new SortByMatch());
        } else if ("Lowest Match First".equals(selectedSort)) {
            Collections.sort(universities, Collections.reverseOrder(new SortByMatch()));
        }
    }
}