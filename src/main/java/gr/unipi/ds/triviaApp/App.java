package gr.unipi.ds.triviaApp;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.google.gson.Gson;

/**
 * Hello world!
 */
public class App {
    public static void main(String[] args) {
    	  TriviaApi triviaApi = ApiClient.getRetrofitInstance().create(TriviaApi.class);

          Call<TriviaResponse> call = triviaApi.getQuestions(2, 9, "easy", "multiple");
          call.enqueue(new Callback<>() {
              @Override
              public void onResponse(Call<TriviaResponse> call, Response<TriviaResponse> response) {
            	  if (response.isSuccessful() && response.body() != null) {
            	        Gson gson = new Gson();
            	        String json = gson.toJson(response.body());
            	        System.out.println(json);
            	    } else {
            	        System.out.println("API Error: " + response.errorBody());
            	    }
              }

              @Override
              public void onFailure(Call<TriviaResponse> call, Throwable t) {
                  t.printStackTrace();
              }
          });
    }
}
