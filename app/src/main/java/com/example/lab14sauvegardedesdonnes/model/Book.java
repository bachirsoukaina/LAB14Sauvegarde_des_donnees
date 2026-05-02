package com.example.lab14sauvegardedesdonnes.model;

public class Book {
    public final int bookId;
    public final String title;
    public final String author;
    public final int publishYear;

    public Book(int bookId, String title, String author, int publishYear) {
        this.bookId      = bookId;
        this.title       = title;
        this.author      = author;
        this.publishYear = publishYear;
    }

    @Override
    public String toString() {
        return "[" + bookId + "] " + title + " par " + author + " (" + publishYear + ")";
    }
}