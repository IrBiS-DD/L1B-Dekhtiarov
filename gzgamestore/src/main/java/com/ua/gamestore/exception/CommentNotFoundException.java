package com.ua.gamestore.exception;

public class CommentNotFoundException extends RuntimeException {

    public CommentNotFoundException(String id) {
        super("Коментар з id=" + id + " не знайдено");
    }
}
