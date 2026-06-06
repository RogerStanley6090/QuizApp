package com.student.quizapp.models;

import java.util.List;

public class Question {
    private String question;
    private String correctAnswer;
    private List<String> allAnswers;
    private String type;

    public Question() { }

    public Question(String question, String correctAnswer, List<String> allAnswers, String type) {
        this.question = question;
        this.correctAnswer = correctAnswer;
        this.allAnswers = allAnswers;
        this.type = type;
    }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }

    public List<String> getAllAnswers() { return allAnswers; }
    public void setAllAnswers(List<String> allAnswers) { this.allAnswers = allAnswers; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}