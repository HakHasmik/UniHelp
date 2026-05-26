package hasmik.hakobyan.unihelp.TestFragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

import hasmik.hakobyan.unihelp.AccountActivity;
import hasmik.hakobyan.unihelp.OtherTestsActivity;
import hasmik.hakobyan.unihelp.R;
import hasmik.hakobyan.unihelp.TestManager;
import hasmik.hakobyan.unihelp.TestQuestionAdapter;
import hasmik.hakobyan.unihelp.TestQuestionItem;
import hasmik.hakobyan.unihelp.TestSpecificQuestionItem;

public class Test1Fragment extends Fragment {
    List<TestQuestionItem> testQuestionItemList;
    private RecyclerView recyclerView;
    private RecyclerView.Adapter testQuestionAdapter;
    Button submit;
    ImageView  retake;
    private static final String PREF_NAME_SPECIFIC = "test_prefs_spec";
    private static final String KEY_ANSWERS_SPECIFIC = "answers_spec";
    public Test1Fragment() {
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_test1, container, false);
        retake = view.findViewById(R.id.retake);
        submit = view.findViewById(R.id.submit);
        recyclerView = view.findViewById(R.id.test_question);
        retake.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.retake_white));

        SharedPreferences prefs = requireContext().getSharedPreferences(PREF_NAME_SPECIFIC, Context.MODE_PRIVATE);

        testQuestionItemList = new ArrayList<>();
        fillTestList();

        testQuestionAdapter = new TestQuestionAdapter(requireContext(), testQuestionItemList);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(testQuestionAdapter);

        String json = prefs.getString(KEY_ANSWERS_SPECIFIC, null);
        if (json != null) {
            Gson gson = new Gson();
            java.lang.reflect.Type type = new com.google.gson.reflect.TypeToken<ArrayList<String>>() {}.getType();
            ArrayList<String> savedAnswers = gson.fromJson(json, type);

            for (int i = 0; i < savedAnswers.size() && i < testQuestionItemList.size(); i++) {
                int savedOption = Integer.parseInt(savedAnswers.get(i));
                testQuestionItemList.get(i).setSelectedOption(savedOption);
            }
            testQuestionAdapter.notifyDataSetChanged();
        }



        retake.setOnClickListener(v -> {
            TestManager.clearResults(requireContext());
            prefs.edit().remove(KEY_ANSWERS_SPECIFIC).apply();

            for (TestQuestionItem item : testQuestionItemList) {
                item.setSelectedOption(-1);
            }

            testQuestionAdapter.notifyDataSetChanged();
            recyclerView.scrollToPosition(0);

            v.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.retake_green));
        });
        retake.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.retake_white));

        submit.setOnClickListener(v -> {
            TestManager.saveSpecificResults(requireContext(), testQuestionItemList);
            Intent i = new Intent(getContext(), OtherTestsActivity.class);
            startActivity(i);
        });

        return view;
    }

    private void fillTestList() {
        testQuestionItemList.clear();

        com.google.firebase.firestore.FirebaseFirestore db =
                com.google.firebase.firestore.FirebaseFirestore.getInstance();

        db.collection("questions")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {

                        for (com.google.firebase.firestore.QueryDocumentSnapshot document : task.getResult()) {
                            String categoryName = document.getId(); // Например, "Emotional"
                            android.util.Log.d("FirestoreData", "Успешно1 (Документ: " + categoryName + ")");

                            Object listObject = document.get("list");

                            if (listObject instanceof java.util.List) {
                                java.util.List<?> questionsList = (java.util.List<?>) listObject;

                                for (Object item : questionsList) {

                                    if (item instanceof java.util.Map) {
                                        java.util.Map<?, ?> questionMap = (java.util.Map<?, ?>) item;

                                        Object textObject = questionMap.get("text");
                                        if (textObject != null) {
                                            String questionText = String.valueOf(textObject);
                                            android.util.Log.d("FirestoreData", "Успешно3! Текст найден: " + questionText);

                                            TestSpecificQuestionItem dynamicQuestion = new TestSpecificQuestionItem(
                                                    categoryName,
                                                    questionText,
                                                    R.drawable.selector_circle_red,
                                                    R.drawable.selector_circle_orange,
                                                    R.drawable.selector_circle_grey,
                                                    R.drawable.selector_circle_light_green,
                                                    R.drawable.selector_circle_green,
                                                    "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree"
                                            );

                                            // Добавляем в глобальный список
                                            testQuestionItemList.add(dynamicQuestion);
                                        }
                                    }
                                }
                            } else {
                                android.util.Log.e("FirestoreData", "В документе " + categoryName + " поле 'list' не является массивом!");
                            }
                        }

                     if (testQuestionAdapter != null) {
                            testQuestionAdapter.notifyDataSetChanged();
                        }

                        android.util.Log.d("FirestoreData", "ИТОГО успешно добавлено вопросов: " + testQuestionItemList.size());

                    } else {
                        if (task.getException() != null) {
                            android.util.Log.e("FirestoreData", "Ошибка сети Firestore: " + task.getException().getMessage());
                        }
                    }
                });
//        TestSpecificQuestionItem t1 = new TestSpecificQuestionItem("Social", "I feel comfortable starting a conversation with a stranger in a foreign language even if I make mistakes.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestSpecificQuestionItem t2 = new TestSpecificQuestionItem("Social", "I can ask for help from local people (directions, advice, or clarification) without feeling embarrassed.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestSpecificQuestionItem t3 = new TestSpecificQuestionItem("Social", "I am excited about the idea of making friends with people who have completely different life views than mine.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestSpecificQuestionItem t4 = new TestSpecificQuestionItem("Social", "I can easily respect and follow local laws and social customs, even if they seem strange or inconvenient to me.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestSpecificQuestionItem t5 = new TestSpecificQuestionItem("Social", "I enjoy being in environments where I am the only person from my home country.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//        TestSpecificQuestionItem t6 = new TestSpecificQuestionItem("Emotional", "I am open to changing my daily habits and lifestyle to fit into a new culture without feeling like I am losing myself.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestSpecificQuestionItem t7 = new TestSpecificQuestionItem("Emotional", "I can make important life decisions (financial, medical, or legal) without constantly seeking my parents' approval.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestSpecificQuestionItem t8 = new TestSpecificQuestionItem("Emotional", "I am okay with the fact that my personality and values might change significantly while I am living abroad.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestSpecificQuestionItem t9 = new TestSpecificQuestionItem("Emotional", "I can stay calm and find a solution when things don't go according to plan (e.g., getting lost or missing a train).", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestSpecificQuestionItem t10 = new TestSpecificQuestionItem("Emotional", "I view critical feedback on my academic work as an opportunity to grow rather than a personal insult.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//        TestSpecificQuestionItem t11 = new TestSpecificQuestionItem("Life Skills", "I am confident in my ability to cook at least 3–5 basic, healthy meals for myself every day.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestSpecificQuestionItem t12 = new TestSpecificQuestionItem("Life Skills", "I know how to manage a strict weekly budget, including groceries, transport, and unexpected expenses.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestSpecificQuestionItem t13 = new TestSpecificQuestionItem("Life Skills", "I can handle basic household chores (like laundry, cleaning, and grocery shopping) without being reminded.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestSpecificQuestionItem t14 = new TestSpecificQuestionItem("Life Skills", "I ам capable of solving practical problems on my own, such as finding a doctor or fixing a minor issue in my room.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestSpecificQuestionItem t15 = new TestSpecificQuestionItem("Life Skills", "I can manage my study schedule effectively without my parents or teachers reminding me of deadlines.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//        testQuestionItemList.addAll(List.of(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11, t12, t13, t14, t15));

    }
}