package gr.unipi.ds.triviaApp;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

//endpoints tou request
public interface TriviaApi {
	@GET("api.php")
    Call<TriviaResponse> getQuestions(
        @Query("amount") int amount,
        @Query("category") int category,
        @Query("difficulty") String difficulty,
        @Query("type") String type
    );
}
