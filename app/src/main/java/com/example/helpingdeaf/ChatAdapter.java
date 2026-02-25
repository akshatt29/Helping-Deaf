package com.example.helpingdeaf;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.MessageViewHolder> {

    private final List<ChatMessage> chatList;
    private final SimpleDateFormat timeFormat =
            new SimpleDateFormat("hh:mm a", Locale.getDefault());

    public ChatAdapter(List<ChatMessage> chatList) {
        this.chatList = chatList;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        ChatMessage message = chatList.get(position);

        holder.tvMessage.setText(message.getMessage());
        holder.tvTimestamp.setText(timeFormat.format(new Date()));

        if (message.getType() == ChatMessage.TYPE_USER) {
            // ── USER bubble ──────────────────────────────────────
            holder.container.setGravity(Gravity.END);
            holder.botAvatarCard.setVisibility(View.GONE);

            LinearLayout.LayoutParams params =
                    (LinearLayout.LayoutParams) holder.bubbleWrapper.getLayoutParams();
            params.gravity = Gravity.END;
            holder.bubbleWrapper.setLayoutParams(params);
            holder.bubbleWrapper.setGravity(Gravity.END);

            holder.tvMessage.setBackgroundResource(R.drawable.bg_user_bubble);
            holder.tvMessage.setTextColor(Color.WHITE);
            holder.tvTimestamp.setGravity(Gravity.END);
            holder.tvTimestamp.setTextColor(Color.parseColor("#CCFFFFFF"));

            // Users never get images
            holder.imageCard.setVisibility(View.GONE);
            holder.tvImageLink.setVisibility(View.GONE);

        } else {
            // ── BOT bubble ───────────────────────────────────────
            holder.container.setGravity(Gravity.START);
            holder.botAvatarCard.setVisibility(View.VISIBLE);

            LinearLayout.LayoutParams params =
                    (LinearLayout.LayoutParams) holder.bubbleWrapper.getLayoutParams();
            params.gravity = Gravity.START;
            holder.bubbleWrapper.setLayoutParams(params);
            holder.bubbleWrapper.setGravity(Gravity.START);

            holder.tvMessage.setBackgroundResource(R.drawable.bg_bot_bubble);
            holder.tvMessage.setTextColor(Color.parseColor("#1A1A2E"));
            holder.tvTimestamp.setGravity(Gravity.START);
            holder.tvTimestamp.setTextColor(Color.parseColor("#661A1A2E"));

            // ── Show image + clickable link below text ────────────
            if (message.hasImage()) {
                // 1. Show the image card
                holder.imageCard.setVisibility(View.VISIBLE);
                Glide.with(holder.ivMedicine.getContext())
                        .load(message.getImageUrl())
                        .transition(DrawableTransitionOptions.withCrossFade())
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .error(android.R.drawable.ic_menu_report_image)
                        .into(holder.ivMedicine);

                // 2. Tapping the image opens the link in browser
                holder.imageCard.setOnClickListener(v -> openLink(v, message.getImageLink()));

                // 3. Show the "View full image" text link below
                holder.tvImageLink.setVisibility(View.VISIBLE);
                holder.tvImageLink.setOnClickListener(v -> openLink(v, message.getImageLink()));

            } else {
                holder.imageCard.setVisibility(View.GONE);
                holder.tvImageLink.setVisibility(View.GONE);
            }
        }
    }

    /** Opens a URL in the device browser */
    private void openLink(View view, String url) {
        if (url == null || url.isEmpty()) return;
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        view.getContext().startActivity(intent);
    }

    @Override
    public int getItemCount() {
        return chatList.size();
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        LinearLayout container;
        LinearLayout bubbleWrapper;
        CardView     botAvatarCard;
        CardView     imageCard;
        ImageView    ivMedicine;
        TextView     tvImageLink;
        TextView     tvMessage;
        TextView     tvTimestamp;

        MessageViewHolder(View itemView) {
            super(itemView);
            container     = itemView.findViewById(R.id.messageContainer);
            bubbleWrapper = itemView.findViewById(R.id.bubbleWrapper);
            botAvatarCard = itemView.findViewById(R.id.botAvatarCard);
            imageCard     = itemView.findViewById(R.id.imageCard);
            ivMedicine    = itemView.findViewById(R.id.ivMedicine);
            tvImageLink   = itemView.findViewById(R.id.tvImageLink);
            tvMessage     = itemView.findViewById(R.id.tvMessage);
            tvTimestamp   = itemView.findViewById(R.id.tvTimestamp);
        }
    }
}