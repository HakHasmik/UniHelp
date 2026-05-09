package hasmik.hakobyan.unihelp;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EducationAdapter extends RecyclerView.Adapter<EducationAdapter.ViewHolder> {
    List<University> universityList;
    private Context context;
    private List<String> favoriteIds = new ArrayList<>();
    FirebaseFirestore db = FirebaseFirestore.getInstance();
    String userCountry;

    String percent = "";


    Map<String, Integer> result1;
    int percentTotal;

    public void setUserCountry(String userCountry) {
        this.userCountry = userCountry;
        notifyDataSetChanged();
    }

    public void setPercentTotal(int percentTotal) {
        this.percentTotal = percentTotal;
        notifyDataSetChanged();
    }

    public void setResult1(Map<String, Integer> result1) {
        this.result1 = result1;
        notifyDataSetChanged();
    }

    public void setFavoriteIds(List<String> ids) {
        if (ids != null) {
            this.favoriteIds = ids;
            notifyDataSetChanged();
        }
    }


    @NonNull
    @Override
    public EducationAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_university, parent, false);
        return new EducationAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EducationAdapter.ViewHolder holder, int position) {
        University university = universityList.get(position);
        holder.name.setText(university.getName());
        String categoriesString = android.text.TextUtils.join(", ", university.getCategory());
        holder.category.setText(categoriesString);
        holder.country.setText(university.getCountry());
        holder.description.setText(university.getDescription());
        Glide.with(holder.itemView.getContext())
                .load(university.getImage_url())
                .placeholder(android.R.drawable.progress_horizontal)
                .error(android.R.drawable.stat_notify_error)
                .centerCrop()
                .into(holder.image);
        String uniId = university.getId();

        boolean hasLiked = favoriteIds.contains(uniId);
        if (hasLiked) {
            holder.liked.setImageResource(R.drawable.liked_filled);

        } else holder.liked.setImageResource(R.drawable.liked);

        holder.liked.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                com.google.firebase.auth.FirebaseUser user = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser();
                if (user == null) return;

                String myUid = user.getUid();

                if (favoriteIds.contains(uniId)) {
                    db.collection("users").document(myUid)
                            .update("favorites", FieldValue.arrayRemove(uniId))
                            .addOnSuccessListener(aVoid -> {
                                favoriteIds.remove(uniId);
                                holder.liked.setImageResource(R.drawable.liked);
                            });
                } else {
                    Map<String, Object> data = new HashMap<>();
                    data.put("favorites", FieldValue.arrayUnion(uniId));

                    db.collection("users").document(myUid)
                            .set(data, SetOptions.merge())
                            .addOnSuccessListener(aVoid -> {
                                favoriteIds.add(uniId);
                                holder.liked.setImageResource(R.drawable.liked_filled);
                            });
                }
            }
        });
        if (result1 != null && university.getCategory() != null&&!result1.isEmpty()) {
            int maxScore = -1;
            for (String uniCategory : university.getCategory())
                if (result1.get(uniCategory) > maxScore) {
                    maxScore = result1.get(uniCategory);

                }
            int matchPercent = maxScore;
            double calculatedMatch;

            if (percentTotal == 0) {
                calculatedMatch = matchPercent;
            } else if (percentTotal < 50 && !university.getCountry().equals(userCountry)) {
                calculatedMatch = matchPercent * 0.7;
            } else if (percentTotal > 50 && !university.getCountry().equals(userCountry)) {
                calculatedMatch = matchPercent * 1.2;
            } else {
                calculatedMatch = matchPercent;
            }

            int finalMatch = (int) Math.max(0, Math.min(calculatedMatch, 100));
            percent = finalMatch + "% match";

            holder.percent.setText(percent);
            final String finalPercent = percent;
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(context, UniversityDetailActivity.class);
                intent.putExtra("university_id", university.getId());
                intent.putExtra("match_percent", finalPercent);
                context.startActivity(intent);
            });
        }
        else {
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(context, UniversityDetailActivity.class);
                intent.putExtra("university_id", university.getId());

                context.startActivity(intent);
            });
        }


    }

    @Override
    public int getItemCount() {
        return universityList.size();
    }

    public EducationAdapter(List<University> universityList, Context context) {
        this.universityList = universityList;
        this.context = context;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, country, category, description, percent;
        ImageButton liked;
        ShapeableImageView image;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            percent = itemView.findViewById(R.id.tv_recommendation_percentage);
            name = itemView.findViewById(R.id.tv_uni_name);
            country = itemView.findViewById(R.id.tv_uni_country);
            category = itemView.findViewById(R.id.tv_uni_category);
            description = itemView.findViewById(R.id.tv_uni_description);
            image = itemView.findViewById(R.id.iv_uni_logo);
            liked = itemView.findViewById(R.id.btn_like);
        }
    }
}
