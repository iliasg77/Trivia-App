package gr.unipi.ds.triviaApp;
import java.util.List;

//pojo
public class TriviaResponse {
	  //private int response_code;
	    private List<Question> results;

	    /*public int getResponseCode() {
	        //return response_code;
	    }*/

	    public List<Question> getResults() {
	        return results;
	    }

	    public static class Question {
	        private String category;
	        private String type;
	        private String difficulty;
	        private String question;
	        private String correct_answer;
	        private List<String> incorrect_answers;

	        // Getters
	        public String getCategory() { return category; }
	        public String getType() { return type; }
	        public String getDifficulty() { return difficulty; }
	        public String getQuestion() { return question; }
	        public String getCorrectAnswer() { return correct_answer; }
	        public List<String> getIncorrectAnswers() { return incorrect_answers; }
	        // Setters
	        public void setQuestion(String question) {
	            this.question = question;
	        }

	        public void setCorrectAnswer(String correctAnswer) {
	            this.correct_answer = correctAnswer;
	        }

	        public void setIncorrectAnswers(List<String> incorrectAnswers) {
	            this.incorrect_answers = incorrectAnswers;
	        }
	        
	    }
}
