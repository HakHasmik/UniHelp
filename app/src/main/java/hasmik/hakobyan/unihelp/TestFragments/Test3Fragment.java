package hasmik.hakobyan.unihelp.TestFragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;

import hasmik.hakobyan.unihelp.AccountActivity;
import hasmik.hakobyan.unihelp.R;
import hasmik.hakobyan.unihelp.TestManager;
import hasmik.hakobyan.unihelp.TestQuestionAdapter;
import hasmik.hakobyan.unihelp.TestQuestionItem;

public class Test3Fragment extends Fragment {
    List<TestQuestionItem> testQuestionItemList1;
    private RecyclerView recyclerView1;
    private RecyclerView.Adapter testQuestionAdapter1;
    Button submit;


    ImageView  retake;
    private static final String PREF_NAME = "test_prefs_1";
    private static final String KEY_LIKES = "liked_options_1";

    public Test3Fragment() {
        // Required empty public constructor
    }


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_test3, container, false);
        retake = view.findViewById(R.id.retake);
        submit = view.findViewById(R.id.submit);
        retake.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.retake_white));

        testQuestionItemList1 = new ArrayList<>();
        fillTestList1();

        recyclerView1 = view.findViewById(R.id.test_question1);
        recyclerView1.setLayoutManager(new LinearLayoutManager(requireContext()));

        testQuestionAdapter1 = new TestQuestionAdapter(requireContext(), testQuestionItemList1);
        recyclerView1.setAdapter(testQuestionAdapter1);
        SharedPreferences prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_LIKES, null);
        if (json != null) {
            Gson gson = new Gson();
            java.lang.reflect.Type type = new com.google.gson.reflect.TypeToken<ArrayList<String>>() {
            }.getType();
            ArrayList<String> savedAnswers = gson.fromJson(json, type);

            for (int i = 0; i < savedAnswers.size(); i++) {
                if (i < testQuestionItemList1.size()) {
                    int savedOption = Integer.parseInt(savedAnswers.get(i));
                    testQuestionItemList1.get(i).setSelectedOption(savedOption);
                }
            }
        }



        retake.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.retake_green));// Используй apply() для фонового сохранения
                TestManager.clearResults(getContext());
                SharedPreferences prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
                prefs.edit().remove(KEY_LIKES).apply();
                for (TestQuestionItem item : testQuestionItemList1) {
                    item.setSelectedOption(-1);
                }

                testQuestionAdapter1.notifyDataSetChanged();

                recyclerView1.scrollToPosition(0);
            }
        });
        retake.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.retake_white));

        submit.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                submit.setBackgroundResource(R.drawable.button_green);
                submit.setTextColor(Color.WHITE);
                TestManager.saveResults(requireContext(), testQuestionItemList1);
                Intent i = new Intent(getContext(), AccountActivity.class);
                startActivity(i);
            }

        });
        return view;
    }

    private void fillTestList1() {
        testQuestionItemList1.clear();

        com.google.firebase.firestore.FirebaseFirestore db =
                com.google.firebase.firestore.FirebaseFirestore.getInstance();

        db.collection("interestQuestions")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {

                        for (com.google.firebase.firestore.QueryDocumentSnapshot document : task.getResult()) {
                            String categoryName = document.getId();

                            Object listObject = document.get("list");

                            if (listObject instanceof java.util.List) {
                                java.util.List<?> questionsList = (java.util.List<?>) listObject;

                                for (Object item : questionsList) {
                                    if (item instanceof String) {
                                        String questionText = (String) item;

                                        TestQuestionItem dynamicQuestion = new TestQuestionItem(
                                                categoryName,
                                                questionText,
                                                R.drawable.selector_circle_red,
                                                R.drawable.selector_circle_orange,
                                                R.drawable.selector_circle_grey,
                                                R.drawable.selector_circle_light_green,
                                                R.drawable.selector_circle_green,
                                                "Strongly\nDisagree",
                                                "Disagree",
                                                "Neutral",
                                                "Agree",
                                                "Strongly\nAgree"
                                        );
                                        testQuestionItemList1.add(dynamicQuestion);
                                    }
                                }
                            }
                        }

                        if (testQuestionAdapter1 != null) {
                            testQuestionAdapter1.notifyDataSetChanged();
                        }

                        android.util.Log.d("FirestoreData", "Успешно загружено вопросов по интересам: " + testQuestionItemList1.size());

                    } else {
                        if (task.getException() != null) {
                            android.util.Log.e("FirestoreData", "Ошибка сети: " + task.getException().getMessage());
                        }
                    }
                });
//        1. Technology & IT
//        2. Healthcare & Medicine
//        3. Science & Research
//        4. Business, Finance & Admin
//        5. Education & Training
//        6. Engineering & Construction
//        7. Arts, Design & Media
//        8. Sales & Marketing
//        9. Law, Govt & Public Safety
//        TestQuestionItem t1 = new TestQuestionItem("Healthcare & Medicine", "I would like to be the person people turn to for expert advice during a health crisis.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t2 = new TestQuestionItem("Healthcare & Medicine", "I find it fulfilling to take care of people and help them feel better.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t3 = new TestQuestionItem("Healthcare & Medicine", "I am fascinated by how the human body works and how different treatments heal it.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//        TestQuestionItem t4 = new TestQuestionItem("Technology & IT", "I enjoy exploring all the hidden settings and features whenever I get a new gadget or app.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t5 = new TestQuestionItem("Technology & IT", "I am curious about how websites, apps, and AI models are actually built \"under the hood.\"", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t6 = new TestQuestionItem("Technology & IT", "I am fascinated by how AI models and neural networks learn to mimic human tasks.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//        TestQuestionItem t7 = new TestQuestionItem("Science & Research", "I would like to discover something new that has never been proven before.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t8 = new TestQuestionItem("Science & Research", "I would love to spend my days conducting experiments in a controlled laboratory setting.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t9 = new TestQuestionItem("Science & Research", "I enjoy reading deep research papers or watching documentaries about how the universe works.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//        TestQuestionItem t10 = new TestQuestionItem("Business & Finance", "I am interested in studying the success strategies of great leaders and large corporations.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t11 = new TestQuestionItem("Business & Finance", "I enjoy organizing group events (like trips or parties).", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t12 = new TestQuestionItem("Business & Finance", "I feel satisfied when I find a way to save time or money.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//        TestQuestionItem t13 = new TestQuestionItem("Education & Training", "I find it exciting to stand in front of a group and share interesting facts or stories.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t14 = new TestQuestionItem("Education & Training", "I love the feeling of seeing the \"lightbulb moment\" when someone finally understands a hard topic.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t15 = new TestQuestionItem("Education & Training", "I would like to be a mentor or a coach for someone starting their journey in a field I know well.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//        TestQuestionItem t16 = new TestQuestionItem("Engineering", "I am fascinated by how massive machines or \"smart\" buildings are made.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t17 = new TestQuestionItem("Engineering", "I enjoy taking things apart (like old electronics or toys) just to see how the internal mechanisms work.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t18 = new TestQuestionItem("Engineering", "I would find it exciting to be part of a team that physically builds something that will last for decades.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//        TestQuestionItem t19 = new TestQuestionItem("Design & Arts", "I would like to make videos or digital art that go viral on social media.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t20 = new TestQuestionItem("Design & Arts", "I would love to be the person who creates a visual style that defines a famous brand or a movie.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t21 = new TestQuestionItem("Design & Arts", "I would like to express my ideas through creative media like drawing, filming, or writing stories.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//        TestQuestionItem t22 = new TestQuestionItem("Sales & Marketing", "I am fascinated by how big brands use ads and social media to influence what people buy.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t23 = new TestQuestionItem("Sales & Marketing", "I would love to create a TikTok or Reel that goes viral and reaches millions of people.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t24 = new TestQuestionItem("Sales & Marketing", "I find it exciting to think of creative ways to promote a product without making it look like a boring ad.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//
//        TestQuestionItem t25 = new TestQuestionItem("Law & Gov", "I always read the full terms and conditions before signing up for a new service.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t26 = new TestQuestionItem("Law & Gov", "I am fascinated by how laws and rules are created to keep a whole city or country organized.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t27 = new TestQuestionItem("Law & Gov", "I enjoy debating and finding logical \"loopholes\" or flaws in someone else's argument.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//
//        testQuestionItemList1.addAll(List.of(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11, t12, t13, t14, t15, t16, t17, t18, t19, t20, t21, t22, t23, t24, t25, t26, t27));
    }

}