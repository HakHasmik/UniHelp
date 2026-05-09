package hasmik.hakobyan.unihelp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {
    private List<Message> messageList;

    // Константы для типов сообщений
    private static final int VIEW_TYPE_USER = 1;
    private static final int VIEW_TYPE_BOT = 2;

    public ChatAdapter(List<Message> messageList) {
        this.messageList = messageList;
    }

    // 1. Узнаем, кто отправил сообщение
    @Override
    public int getItemViewType(int position) {
        if (messageList.get(position).isUser()) {
            return VIEW_TYPE_USER;
        } else {
            return VIEW_TYPE_BOT;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == VIEW_TYPE_USER) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_user_message, parent, false);
            return new UserViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_bot_message, parent, false);
            return new BotViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        Message message = messageList.get(position);

        if (holder instanceof UserViewHolder) {
            ((UserViewHolder) holder).userText.setText(message.getText());
        } else {
            ((BotViewHolder) holder).botText.setText(message.getText());
        }
    }

    @Override
    public int getItemCount() {
        return messageList.size();
    }

    // 2. Создаем два разных ViewHolder для разных ID

    // Для синего сообщения пользователя
    static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView userText;
        UserViewHolder(View view) {
            super(view);
            userText = view.findViewById(R.id.userMessageText); // ID из item_user_message.xml
        }
    }

    // Для зеленого сообщения бота
    static class BotViewHolder extends RecyclerView.ViewHolder {
        TextView botText;
        BotViewHolder(View view) {
            super(view);
            botText = view.findViewById(R.id.botMessageText); // ID из item_bot_message.xml
        }
    }
    public void addMessage(Message message) {
        messageList.add(message);
        notifyItemInserted(messageList.size() - 1);
    }
}