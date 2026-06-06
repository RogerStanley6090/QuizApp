package com.student.quizapp.models;

import com.google.firebase.Timestamp;
import java.util.List;

public class Tournament {
    private String id;
    private String name;
    private String category;
    private int categoryId;
    private String difficulty;
    private Timestamp startDate;
    private Timestamp endDate;
    private float rating;
    private int ratingCount;
    private String createdBy;
    private List<Question> questions;

    public Tournament() { }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public Timestamp getStartDate() { return startDate; }
    public void setStartDate(Timestamp startDate) { this.startDate = startDate; }

    public Timestamp getEndDate() { return endDate; }
    public void setEndDate(Timestamp endDate) { this.endDate = endDate; }

    public float getRating() { return rating; }
    public void setRating(float rating) { this.rating = rating; }

    public int getRatingCount() { return ratingCount; }
    public void setRatingCount(int ratingCount) { this.ratingCount = ratingCount; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) { this.questions = questions; }

    public boolean isOngoing() {
        if (startDate == null || endDate == null) return false;
        long now = System.currentTimeMillis();
        return startDate.toDate().getTime() <= now && endDate.toDate().getTime() >= now;
    }

    public boolean isUpcoming() {
        if (startDate == null) return false;
        return startDate.toDate().getTime() > System.currentTimeMillis();
    }

    public boolean isPast() {
        if (endDate == null) return false;
        return endDate.toDate().getTime() < System.currentTimeMillis();
    }
}