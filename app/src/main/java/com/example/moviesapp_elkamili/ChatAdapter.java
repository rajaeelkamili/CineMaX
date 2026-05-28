package com.example.moviesapp_elkamili;

import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {

    private final List<ChatMessage> messages;

    public ChatAdapter(List<ChatMessage> messages) {
        this.messages = messages;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_chat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChatMessage msg = messages.get(position);
        boolean isUser = !msg.getSender().equals("CineBot AI");

        holder.senderText.setText(isUser ? "You" : "CineBot AI");
        holder.messageText.setText(msg.getText());

        // Récupérer le container parent (le LinearLayout racine)
        LinearLayout container = (LinearLayout) holder.itemView;

        if (isUser) {
            // Container aligné à droite
            container.setGravity(Gravity.END);

            holder.senderText.setGravity(Gravity.END);
            holder.senderText.setTextColor(0xFFE50914);

            holder.messageText.setBackgroundResource(R.drawable.bubble_user_bg);
            holder.messageText.setTextColor(0xFFFFFFFF);

            LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) holder.messageText.getLayoutParams();
            p.gravity = Gravity.END;
            holder.messageText.setLayoutParams(p);

        } else {
            // Container aligné à gauche
            container.setGravity(Gravity.START);

            holder.senderText.setGravity(Gravity.START);
            holder.senderText.setTextColor(0xFF4CAF50);

            holder.messageText.setBackgroundResource(R.drawable.bubble_ai_bg);
            holder.messageText.setTextColor(0xFFE0E0FF);

            LinearLayout.LayoutParams p = (LinearLayout.LayoutParams) holder.messageText.getLayoutParams();
            p.gravity = Gravity.START;
            holder.messageText.setLayoutParams(p);
        }

        // Animation entrée
        holder.itemView.setAlpha(0f);
        holder.itemView.setTranslationY(20f);
        holder.itemView.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(250)
                .start();
    }

    @Override
    public int getItemCount() { return messages.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView senderText, messageText;
        ViewHolder(View itemView) {
            super(itemView);
            senderText  = itemView.findViewById(R.id.sender);
            messageText = itemView.findViewById(R.id.message);
        }
    }
}
