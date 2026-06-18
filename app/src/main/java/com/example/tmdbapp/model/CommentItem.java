package com.example.tmdbapp.model;

public class CommentItem {
    public String uid;
    public String userName;
    public String message;
    public long createdAt;

    public CommentItem() {
    }

    public CommentItem(String uid, String userName, String message, long createdAt) {
        this.uid = uid;
        this.userName = userName;
        this.message = message;
        this.createdAt = createdAt;
    }
}