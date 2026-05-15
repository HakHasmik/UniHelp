package hasmik.hakobyan.unihelp;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.util.ArrayList;

public class AccountFragment extends Fragment {
    TextView account_name, account_email, tvInitial;
    AccountAdapter accountAdapter1, accountAdapter2, accountAdapter3;
    ArrayList<ListData> dataArrayList1, dataArrayList2, dataArrayList3;
    ListData listData;
    ListView listView1, listView2, listView3;
    FirebaseUser user;
    FrameLayout avatar;

    public AccountFragment() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_account, container, false);
        account_name = view.findViewById(R.id.name);
        account_email = view.findViewById(R.id.email);
        final int[] avatarColors = {Color.parseColor("#F44336"), Color.parseColor("#E91E63"), Color.parseColor("#9C27B0"), Color.parseColor("#673AB7"), Color.parseColor("#3F51B5"), Color.parseColor("#2196F3"), Color.parseColor("#009688"), Color.parseColor("#4CAF50"), Color.parseColor("#FF9800"), Color.parseColor("#795548")};

        user = FirebaseAuth.getInstance().getCurrentUser();
        tvInitial = view.findViewById(R.id.tvInitial);
        avatar = view.findViewById(R.id.avatar);
        if (user != null) {
            String name = user.getDisplayName();
            String email = user.getEmail();
            account_name.setText(name);
            account_email.setText(email);
            char initial = name.charAt(0);
            int colorIndex = initial % avatarColors.length;
            tvInitial.setText(String.valueOf(initial));
            Drawable background = avatar.getBackground();
            if (background != null) background.setTint(avatarColors[colorIndex]);

        } else {
            account_name.setText("Guest");
            account_email.setText("");
        }
        listView1 = view.findViewById(R.id.first_list);
        listView2 = view.findViewById(R.id.second_list);
        listView3 = view.findViewById(R.id.third_list);
        String[] firstTextList = {"Profile ", "Choose Your Country ", "Account"};
        int[] firstImageList = {R.drawable.user_black, R.drawable.location, R.drawable.account};
        String[] secondTextList = {"About app", "Version - 1.0"};
        int[] secondImageList = {R.drawable.info, R.drawable.version};
        String[] thirdTextList = {"Log out", "Delete Account"};
        int[] thirdImageList = {R.drawable.log_out, R.drawable.delete_account};
        dataArrayList1 = new ArrayList<>();
        dataArrayList2 = new ArrayList<>();
        dataArrayList3 = new ArrayList<>();
        for (int i = 0; i < firstImageList.length; i++) {
            listData = new ListData(firstImageList[i], firstTextList[i]);
            dataArrayList1.add(listData);
        }
        for (int i = 0; i < secondImageList.length; i++) {
            listData = new ListData(secondImageList[i], secondTextList[i]);
            dataArrayList2.add(listData);
        }
        for (int i = 0; i < thirdImageList.length; i++) {
            listData = new ListData(thirdImageList[i], thirdTextList[i]);
            dataArrayList3.add(listData);
        }
        accountAdapter1 = new AccountAdapter(getContext(), dataArrayList1);
        listView1.setAdapter(accountAdapter1);

        accountAdapter2 = new AccountAdapter(getContext(), dataArrayList2);
        listView2.setAdapter(accountAdapter2);
        accountAdapter3 = new AccountAdapter(getContext(), dataArrayList3);
        listView3.setAdapter(accountAdapter3);
        listView1.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 0: // Profile
                        Intent i0 = new Intent(getContext(), ProfileActivity.class);
                        startActivity(i0);
                        break;
                    case 1: // Choose Your Country
                        Intent i1 = new Intent(getContext(), ChooseCountryActivity.class);
                        startActivity(i1);
                        break;
                    case 2: // Account
                        Intent i = new Intent(getContext(), AccountActivity.class);
                        startActivity(i);
                        break;

                }
            }
        });
        listView2.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 0:
                        Intent i2 = new Intent(getContext(), AboutAppActivity.class);
                        startActivity(i2);
                        break;
                }
            }
        });
        listView3.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 0:
                        // 1. Выход из системы через Firebase
                        FirebaseAuth.getInstance().signOut();
                        Intent intent = new Intent(getContext(), LoginActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                        startActivity(intent);
                        if (getActivity() != null) {
                            getActivity().finish();
                            TestManager.clearResults(getContext());
                        }
                        break;
                    case 1:

                        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

                        // 1. Создаем объект диалога через Builder, но НЕ вызываем .show() сразу
                        androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                                .setTitle("Delete Account")
                                .setMessage("Are you sure you want to delete your account? This action cannot be undone.")
                                .setPositiveButton("Delete", (d, which) -> {
                                    if (user != null) {
                                        user.delete().addOnCompleteListener(task -> {
                                            if (task.isSuccessful()) {
                                                // Исправлена опечатка в Intent
                                                Intent intent1 = new Intent(requireContext(), LoginActivity.class);
                                                intent1.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                                startActivity(intent1);
                                                requireActivity().finish();
                                            }
                                        }).addOnFailureListener(e -> {
                                            android.widget.Toast.makeText(requireContext(), e.getMessage(), android.widget.Toast.LENGTH_LONG).show();
                                        });
                                    }
                                })
                                .setNegativeButton("Cancel", (d, which) -> d.dismiss())
                                .create();
                        dialog.show();

                        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
                                .setTextColor(getResources().getColor(R.color.green));

                        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_NEGATIVE)
                                .setTextColor(android.graphics.Color.GRAY);
                        break;
                }
            }
        });
        return view;
    }
}
