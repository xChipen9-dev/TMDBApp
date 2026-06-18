package com.example.tmdbapp.ui.detalle;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tmdbapp.R;
import com.example.tmdbapp.model.CommentItem;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class CommentsAdapter extends RecyclerView.Adapter<CommentsAdapter.CommentVH> {

    private final List<CommentItem> data = new ArrayList<>();

    public void submit(List<CommentItem> list) {
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CommentVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_comment, parent, false);
        return new CommentVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentVH holder, int position) {
        CommentItem item = data.get(position);

        holder.txtUser.setText(item.userName != null && !item.userName.trim().isEmpty()
                ? item.userName
                : "Usuario");

        holder.txtMessage.setText(item.message != null ? item.message : "");

        if (item.createdAt > 0) {
            String fecha = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
                    .format(new Date(item.createdAt));
            holder.txtDate.setText(fecha);
        } else {
            holder.txtDate.setText("Ahora mismo");
        }
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class CommentVH extends RecyclerView.ViewHolder {
        TextView txtUser, txtMessage, txtDate;

        public CommentVH(@NonNull View itemView) {
            super(itemView);
            txtUser = itemView.findViewById(R.id.txtCommentUser);
            txtMessage = itemView.findViewById(R.id.txtCommentMessage);
            txtDate = itemView.findViewById(R.id.txtCommentDate);
        }
    }
}