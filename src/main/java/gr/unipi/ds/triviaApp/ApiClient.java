package gr.unipi.ds.triviaApp;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
	 private static final String BASE_URL = "https://opentdb.com/";
	    private static Retrofit retrofit;
//H parakatw methodos diasfalizei oti tha dhmiourghthei mono ena retrofit antikeimeno kata th diarkeia ektelesis tou programmatos (den uparxei logos na dimourgeitai kainourgio retrofit se kathe request)
	    public static Retrofit getRetrofitInstance() {
	        if (retrofit == null) {
	            retrofit = new Retrofit.Builder()
	                .baseUrl(BASE_URL)
	                .addConverterFactory(GsonConverterFactory.create())
	                .build();
	        }
	        return retrofit;
	    }
}
