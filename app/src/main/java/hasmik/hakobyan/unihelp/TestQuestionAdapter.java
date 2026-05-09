package hasmik.hakobyan.unihelp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TestQuestionAdapter extends RecyclerView.Adapter<TestQuestionAdapter.ViewHolder> {
    private final LayoutInflater inflater;

    private List<TestQuestionItem> testQuestionItems;

    Context context;

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.test_quetion_item, parent, false); // Убедись, что имя файла верное
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TestQuestionAdapter.ViewHolder holder, int position) {
        TestQuestionItem currentItem = testQuestionItems.get(position);
        holder.question_text.setText(testQuestionItems.get(position).getQuestion_text());
        holder.option1.setBackgroundResource(testQuestionItems.get(position).getOption1());
        holder.option2.setBackgroundResource(testQuestionItems.get(position).getOption2());
        holder.option3.setBackgroundResource(testQuestionItems.get(position).getOption3());
        holder.option4.setBackgroundResource(testQuestionItems.get(position).getOption4());
        holder.option5.setBackgroundResource(testQuestionItems.get(position).getOption5());
        holder.text1.setText(testQuestionItems.get(position).getText1());
        holder.text2.setText(testQuestionItems.get(position).getText2());
        holder.text3.setText(testQuestionItems.get(position).getText3());
        holder.text4.setText(testQuestionItems.get(position).getText4());
        holder.text5.setText(testQuestionItems.get(position).getText5());

        RadioButton[] buttons = {holder.option1, holder.option2, holder.option3, holder.option4, holder.option5};
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setChecked(currentItem.getSelectedOption() == i);

            final int index = i;
            buttons[i].setOnClickListener(v -> {
                currentItem.setSelectedOption(index);
                for (RadioButton rb : buttons) rb.setChecked(false);
                buttons[index].setChecked(true);
            });
        }

    }

    public TestQuestionAdapter(Context context, List<TestQuestionItem> testQuestionItems) {
        this.context = context;
        this.testQuestionItems = testQuestionItems;
        this.inflater = LayoutInflater.from(context);

    }

    @Override
    public int getItemCount() {
        return testQuestionItems.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        TextView question_text, text1, text2, text3, text4, text5;
        RadioButton option1, option2, option3, option4, option5;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            question_text = itemView.findViewById(R.id.question_text);
            option1 = itemView.findViewById(R.id.rb_option1);
            option2 = itemView.findViewById(R.id.rb_option2);
            option3 = itemView.findViewById(R.id.rb_option3);
            option4 = itemView.findViewById(R.id.rb_option4);
            option5 = itemView.findViewById(R.id.rb_option5);
            text1 = itemView.findViewById(R.id.text1);
            text2 = itemView.findViewById(R.id.text2);
            text3 = itemView.findViewById(R.id.text3);
            text4 = itemView.findViewById(R.id.text4);
            text5 = itemView.findViewById(R.id.text5);
        }

        @Override
        public void onClick(View v) {

        }
    }
}
