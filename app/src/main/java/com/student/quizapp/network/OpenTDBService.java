package com.student.quizapp.network;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface OpenTDBService {

    @GET("api.php")
    Call<OpenTDBResponse> getQuestions(
            @Query("amount") int amount,
            @Query("category") int categoryId,
            @Query("difficulty") String difficulty
    );

    class OpenTDBResponse {
        @SerializedName("response_code")
        public int responseCode;

        @SerializedName("results")
        public List<OpenTDBQuestion> results;
    }

    class OpenTDBQuestion {
        @SerializedName("type")
        public String type;

        @SerializedName("difficulty")
        public String difficulty;

        @SerializedName("category")
        public String category;

        @SerializedName("question")
        public String question;

        @SerializedName("correct_answer")
        public String correctAnswer;

        @SerializedName("incorrect_answers")
        public List<String> incorrectAnswers;
    }
}