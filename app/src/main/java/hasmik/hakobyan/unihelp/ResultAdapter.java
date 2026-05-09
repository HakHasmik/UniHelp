package hasmik.hakobyan.unihelp;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class ResultAdapter extends RecyclerView.Adapter<ResultAdapter.ViewHolder> {

    private List<String> keys;
    private Map<String, Integer> map;
    private HashMap<String, CategoryData> hash;

    public ResultAdapter(List<String> keys, Map<String, Integer> map, HashMap<String, CategoryData> hash) {
        this.keys = keys;
        this.map = map;
        this.hash = hash;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String key = keys.get(position);
        CategoryData data = hash.get(key);
        Integer score = map.get(key);

        if (data != null && score != null && score > 0) {
            int realColor = androidx.core.content.ContextCompat.getColor(holder.itemView.getContext(), data.color);

            holder.title.setTextColor(realColor);
            holder.title.setText(data.title);
            holder.icon.setImageResource(data.imageResId);
            holder.subtitle.setText(data.description);
            holder.subtitle.setTextColor(realColor);
            double percent = (score / 30.0) * 100;
            holder.percentText.setTextColor(realColor);
            holder.percentText.setText(String.format("%.0f%%", percent));
            holder.progressBar.setProgressTintList(android.content.res.ColorStateList.valueOf(realColor));
            holder.progressBar.setProgress(score);
        }
    }

    @Override
    public int getItemCount() {
        return keys.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView title, subtitle, percentText;
        ProgressBar progressBar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            icon = itemView.findViewById(R.id.result_icon);
            title = itemView.findViewById(R.id.result_title);
            subtitle = itemView.findViewById(R.id.result_subtitle);
            percentText = itemView.findViewById(R.id.result_percent);
            progressBar = itemView.findViewById(R.id.result_progress);
        }
    }
}