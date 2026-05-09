package hasmik.hakobyan.unihelp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;


import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;


public class TopProfsAdapter extends RecyclerView.Adapter<TopProfsAdapter.ViewHolder> {
    private List<Profession> professionList;
    public TopProfsAdapter(List<Profession> professionList) {
        this.professionList = professionList;
    }


    @NonNull
    @Override
    public TopProfsAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.profs_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TopProfsAdapter.ViewHolder holder, int position) {
        Profession profession = professionList.get(position);
        holder.tvName.setText(profession.getName());
        holder.tvDescription.setText(profession.getDesc());
    }

    @Override
    public int getItemCount() {
        return professionList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDescription;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvProfName);
            tvDescription = itemView.findViewById(R.id.tvProfDescription);
        }
    }

}
