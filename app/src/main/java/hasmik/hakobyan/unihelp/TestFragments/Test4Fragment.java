package hasmik.hakobyan.unihelp.TestFragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import hasmik.hakobyan.unihelp.AccountActivity;
import hasmik.hakobyan.unihelp.R;
import hasmik.hakobyan.unihelp.TestManager;
import hasmik.hakobyan.unihelp.TestQuestionAdapter;
import hasmik.hakobyan.unihelp.TestQuestionItem;

public class Test4Fragment extends Fragment {

    List<TestQuestionItem> testQuestionItemList2;
    private RecyclerView recyclerView2;
    private RecyclerView.Adapter testQuestionAdapter2;

    Button submit;

    ImageView retake;
    private static final String PREF_NAME = "test_prefs_2";
    private static final String KEY_LIKES = "liked_options_2";

    public Test4Fragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_test4, container, false);
        submit = view.findViewById(R.id.submit);
        retake = view.findViewById(R.id.retake);
        retake.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.retake_white));

        testQuestionItemList2 = new ArrayList<>();
        fillTestList2();


        SharedPreferences prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_LIKES, null);
        if (json != null) {
            Gson gson = new Gson();
            java.lang.reflect.Type type = new com.google.gson.reflect.TypeToken<ArrayList<String>>() {
            }.getType();
            ArrayList<String> savedAnswers = gson.fromJson(json, type);

            for (int i = 0; i < savedAnswers.size(); i++) {
                if (i < testQuestionItemList2.size()) {
                    int savedOption = Integer.parseInt(savedAnswers.get(i));
                    testQuestionItemList2.get(i).setSelectedOption(savedOption);
                }
            }
        }

        recyclerView2 = view.findViewById(R.id.test_question2);
        recyclerView2.setLayoutManager(new LinearLayoutManager(requireContext()));


        testQuestionAdapter2 = new TestQuestionAdapter(requireContext(), testQuestionItemList2);
        recyclerView2.setAdapter(testQuestionAdapter2);



        retake.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                v.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.retake_green));
                TestManager.clearResults(getContext());
                SharedPreferences prefs = requireContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
                prefs.edit().remove(KEY_LIKES).apply();
                for (TestQuestionItem item : testQuestionItemList2) {
                    item.setSelectedOption(-1);
                }

                testQuestionAdapter2.notifyDataSetChanged();

                recyclerView2.scrollToPosition(0);
            }
        });
        retake.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.retake_white));

        submit.setOnClickListener(new View.OnClickListener() {

            @Override

            public void onClick(View v) {

                submit.setBackgroundResource(R.drawable.button_green);

                submit.setTextColor(Color.WHITE);
                TestManager.saveResults(requireContext(), testQuestionItemList2);
                Intent i = new Intent(getContext(), AccountActivity.class);
                startActivity(i);

            }

        });
        return view;
    }

    private void fillTestList2() {
        testQuestionItemList2.clear();

        // 2. Получаем доступ к Firestore
        com.google.firebase.firestore.FirebaseFirestore db =
                com.google.firebase.firestore.FirebaseFirestore.getInstance();

        // 3. Запрашиваем коллекцию способностей
        db.collection("abilitiesQuestions")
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

                                        testQuestionItemList2.add(dynamicQuestion);
                                    }
                                }
                            }
                        }
                        if (testQuestionAdapter2 != null) {
                            testQuestionAdapter2.notifyDataSetChanged();
                        }

                        android.util.Log.d("FirestoreData", "Успешно загружено вопросов по способностям: " + testQuestionItemList2.size());

                    } else {
                        if (task.getException() != null) {
                            android.util.Log.e("FirestoreData", "Ошибка сети в abilitiesQuestions: " + task.getException().getMessage());
                        }
                    }
                });
//        TestQuestionItem t1 = new TestQuestionItem("Technology & IT","I find it easy to break down a messy task into a series of small, logical steps.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t2 = new TestQuestionItem("Technology & IT","I can quickly figure out why a website or an app is glitching.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t3 = new TestQuestionItem("Technology & IT","I am good at finding information on the Internet.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//        TestQuestionItem t4 = new TestQuestionItem("Healthcare & Medicine","I can stay calm and act effectively when I see blood, injuries, or someone in pain.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t5 = new TestQuestionItem("Healthcare & Medicine","My friends say I am a great listener and I truly understand how others are feeling.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t6 = new TestQuestionItem("Healthcare & Medicine","I consistently get high grades in Biology, especially when studying the human body, anatomy, and how diseases are treated.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//        TestQuestionItem t7 = new TestQuestionItem("Science & Research","I find it easy to use complex equipment, mathematical formulas, or specialized software.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t8 = new TestQuestionItem("Science & Research","I can maintain extreme focus on tiny details for several hours without getting bored.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t9 = new TestQuestionItem("Science & Research","I excel in Chemistry or Physics, and I enjoy solving problems through formulas.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//        TestQuestionItem t10 = new TestQuestionItem("Business & Finance","I find it easy to notice small mistakes in documents, prices, or numbers that others miss.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t11 = new TestQuestionItem("Business & Finance","I can easily keep track of my expenses and always know exactly how much money I have left.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t12 = new TestQuestionItem("Business & Finance","I am  strong in Mathematics and Social Studies.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//        TestQuestionItem t13 = new TestQuestionItem("Education & Training","I can simplify very complex information so that even a young child could understand it.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t14 = new TestQuestionItem("Education & Training","I am able to notice when someone is confused just by looking at their body language.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t15 = new TestQuestionItem("Education & Training","I find it easy to explain school topics to my classmates when they are confused.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//        TestQuestionItem t16 = new TestQuestionItem("Engineering","I am able to fix broken household items or assemble complex furniture easily.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t17 = new TestQuestionItem("Engineering","I can easily assemble complex objects (like LEGO, furniture, or a PC) just by looking at the pictures in the manual.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t18 = new TestQuestionItem("Engineering","I have a natural talent for Geometry.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//        TestQuestionItem t19 = new TestQuestionItem("Design & Arts","I have a natural sense of composition, color theory, and what looks \"right\" in a design.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t20 = new TestQuestionItem("Design & Arts","I find it easy to learn how to use professional creative software (like CapCut or Figma).", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t21 = new TestQuestionItem("Design & Arts","I am highly skilled in Art, Music and I often get praised for the original style of my projects or essays.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//        TestQuestionItem t22 = new TestQuestionItem("Sales & Marketing","I can analyze trends on social media to predict what will be popular next month.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t23 = new TestQuestionItem("Sales & Marketing","I am able to notice what a person really needs, even if they don't say it directly.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t24 = new TestQuestionItem("Sales & Marketing","I know how to present information to make it interesting for an audience.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//
//        TestQuestionItem t25 = new TestQuestionItem("Law & Gov","My friends say I am the best \"judge\" because I always stay fair and neutral in an argument.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t26 = new TestQuestionItem("Law & Gov","I am a very disciplined person who always follows the law and protocols.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//        TestQuestionItem t27 = new TestQuestionItem("Law & Gov","I am very good at History and I can easily remember dates.", R.drawable.selector_circle_red, R.drawable.selector_circle_orange, R.drawable.selector_circle_grey, R.drawable.selector_circle_light_green, R.drawable.selector_circle_green, "Strongly\nDisagree", "Disagree", "Neutral", "Agree", "Strongly\nAgree");
//
//
//        testQuestionItemList2.addAll(List.of(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10, t11, t12, t13, t14, t15, t16, t17, t18, t19, t20, t21, t22, t23, t24, t25, t26, t27));
    }
}