package com.example.duan1.dao;

public interface FirestoreCallback<T> {
    void onSuccess(T result);
    void onFailure(Exception e);
}