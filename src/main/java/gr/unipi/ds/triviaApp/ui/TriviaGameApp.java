package gr.unipi.ds.triviaApp.ui;

import gr.unipi.ds.triviaApp.ApiClient;
import gr.unipi.ds.triviaApp.TriviaApi;
import gr.unipi.ds.triviaApp.TriviaResponse;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.application.Platform;
import javafx.geometry.Pos;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import org.apache.commons.text.StringEscapeUtils;
import java.util.ArrayList;

import java.util.List;
import java.util.HashMap;
import java.util.Map;


public class TriviaGameApp extends Application {
    private int currentQuestionIndex = 0;
    private int score = 0;
    private int correctAnswersCount = 0;
    //private int maxScore = 0;
    private Map<String, Integer> maxScoresByParams = new HashMap<>();
    private List<TriviaResponse.Question> questions;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Trivia Game");

        VBox mainLayout = new VBox(10);
        mainLayout.setPadding(new Insets(15));

        // Oi epiloges tou xristi me vasi thn ekfwnisi tis ergasias
        Label lblCategory = new Label("Category:");
        ComboBox<String> cbCategory = new ComboBox<>();
        cbCategory.getItems().addAll("General Knowledge", "Science", "History", "Entertainment");

        Label lblDifficulty = new Label("Difficulty:");
        ComboBox<String> cbDifficulty = new ComboBox<>();
        cbDifficulty.getItems().addAll("easy", "medium", "hard");

        Label lblType = new Label("Question Type:");
        ComboBox<String> cbType = new ComboBox<>();
        cbType.getItems().addAll("multiple", "boolean");

        Label lblAmount = new Label("Number of Questions:");
        Spinner<Integer> spAmount = new Spinner<>(1, 50, 10);

        //To koumpi mesw tou opoiou ksekina to paixnidi 
        Button btnStartGame = new Button("Start Game");
        btnStartGame.setOnAction(e -> {
            String category = cbCategory.getValue();
            String difficulty = cbDifficulty.getValue();
            String type = cbType.getValue();
            int amount = spAmount.getValue();

            if (category == null || difficulty == null || type == null) {
                showAlert("Error", "Please select all game options.", Alert.AlertType.ERROR);
            } else {
            	 //String paramsKey = generateParamsKey(category, difficulty, type, amount);
                 //maxScore = maxScoresByParams.getOrDefault(paramsKey, 0);
                fetchQuestions(category, difficulty, type, amount, primaryStage);
            }
        });

        mainLayout.getChildren().addAll(
            lblCategory, cbCategory,
            lblDifficulty, cbDifficulty,
            lblType, cbType,
            lblAmount, spAmount,
            btnStartGame
        );

        //Setarisma tis skinis 
        Scene scene = new Scene(mainLayout, 400, 300);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
    //Apo auth th methodo stelnontai ta requests sto trivia database kai en sunexeia lambanontai oi apanthseis (swstes kai lathos)
    private void fetchQuestions(String category, String difficulty, String type, int amount, Stage primaryStage) {
        TriviaApi triviaApi = ApiClient.getRetrofitInstance().create(TriviaApi.class);
        Call<TriviaResponse> call = triviaApi.getQuestions(amount, mapCategoryToId(category), difficulty, type);

        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<TriviaResponse> call, Response<TriviaResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    questions = response.body().getResults();

                    //kathsarismos twn dedomenwn apo html entities
                    for (TriviaResponse.Question question : questions) {
                        question.setQuestion(StringEscapeUtils.unescapeHtml4(question.getQuestion()));
                        question.setCorrectAnswer(StringEscapeUtils.unescapeHtml4(question.getCorrectAnswer()));

                        List<String> decodedAnswers = new ArrayList<>();
                        for (String answer : question.getIncorrectAnswers()) {
                            decodedAnswers.add(StringEscapeUtils.unescapeHtml4(answer));
                        }
                        question.setIncorrectAnswers(decodedAnswers);
                    }

                    if (!questions.isEmpty()) {
                        Platform.runLater(() -> startGame(primaryStage, category, difficulty, type, amount));
                    } else {
                        Platform.runLater(() -> showAlert("No Questions", "No questions available for the selected options.", Alert.AlertType.WARNING));
                    }
                } else {
                    Platform.runLater(() -> showAlert("API Error", "Failed to fetch questions.", Alert.AlertType.ERROR));
                }
            }

            @Override
            public void onFailure(Call<TriviaResponse> call, Throwable t) {
                Platform.runLater(() -> showAlert("Network Error", "Failed to connect to the API.", Alert.AlertType.ERROR));
                t.printStackTrace();
            }
        });
    }

    private void startGame(Stage primaryStage, String category, String difficulty, String type,int amount) {
    	if (questions == null || questions.isEmpty()) return;

        currentQuestionIndex = 0;
        score = 0;
        correctAnswersCount = 0;

        //Dimiourgia tou kelidiou gia to maxScore pou perilamvanei katigoria, vathmo diskolias,tupo erwtisis kai arithmo erwtisewn
        //String paramsKey = generateParamsKey(category, difficulty, type, amount);
        //int storedMaxScore = maxScoresByParams.getOrDefault(paramsKey, 0);

        //Emfanisi tou maxScore gia ton xristi
        /*Label lblMaxScore = new Label("Max Score: " + storedMaxScore);
        lblMaxScore.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        VBox gameLayout = new VBox(10);
        gameLayout.setPadding(new Insets(15));
        gameLayout.getChildren().add(lblMaxScore);*/

        //Ypoloipi diadikasia gia tin emfanisi tis erwtisis
        showQuestion(primaryStage, category, difficulty, type);
    }

    private void showQuestion(Stage primaryStage, String category, String difficulty, String type) {
    	 if (currentQuestionIndex >= questions.size()) {
    	        showResults(primaryStage, category, difficulty, type);
    	        return;
    	    }

    	    TriviaResponse.Question question = questions.get(currentQuestionIndex);

    	    VBox questionLayout = new VBox(10);
    	    questionLayout.setPadding(new Insets(15));

    	    Label lblQuestion = new Label(question.getQuestion());

    	    ToggleGroup answersGroup = new ToggleGroup();
    	    VBox answersBox = new VBox(5);

    	    List<String> allAnswers = question.getIncorrectAnswers();
    	    allAnswers.add(question.getCorrectAnswer());
    	    java.util.Collections.shuffle(allAnswers);

    	    for (String answer : allAnswers) {
    	        RadioButton rbAnswer = new RadioButton(answer);
    	        rbAnswer.setToggleGroup(answersGroup);
    	        answersBox.getChildren().add(rbAnswer);
    	    }

    	    Button btnSubmit = new Button("Submit");
    	    btnSubmit.setOnAction(e -> {
    	        RadioButton selectedAnswer = (RadioButton) answersGroup.getSelectedToggle();
    	        if (selectedAnswer == null) {
    	            showAlert("Error", "Please select an answer.", Alert.AlertType.WARNING);
    	        } else {
    	            boolean isCorrect = selectedAnswer.getText().equals(question.getCorrectAnswer());

    	            // Feedback layout
    	            VBox feedbackLayout = new VBox(10);
    	            feedbackLayout.setPadding(new Insets(15));

    	            String feedbackMessage = isCorrect
    	                    ? "Correct! Well done!"
    	                    : "Wrong! The correct answer was: " + question.getCorrectAnswer();
    	            Label lblFeedback = new Label(feedbackMessage);

    	            Button btnNext = new Button("OK");
    	            btnNext.setOnAction(nextEvent -> {
    	                if (isCorrect) {
    	                    score += 10;
    	                    correctAnswersCount++;
    	                } else {
    	                    score -= 5;
    	                }
    	                currentQuestionIndex++;
    	                showQuestion(primaryStage, category, difficulty, type);
    	            });

    	            feedbackLayout.getChildren().addAll(lblFeedback, btnNext);

    	            Scene feedbackScene = new Scene(feedbackLayout, 400, 300);
    	            primaryStage.setScene(feedbackScene);
    	        }
    	    });

    	    questionLayout.getChildren().addAll(lblQuestion, answersBox, btnSubmit);

    	    Scene questionScene = new Scene(questionLayout, 400, 300);
    	    primaryStage.setScene(questionScene);
    }

    private void showResults(Stage primaryStage, String category, String difficulty, String type) {
    	VBox resultsLayout = new VBox(10);
        resultsLayout.setPadding(new Insets(15));

        Label lblScore = new Label("Your Score: " + score);
        double successRate = ((double) correctAnswersCount / questions.size()) * 100;
        Label lblSuccessRate = new Label(String.format("Success Rate: %.2f%% (%d/%d)", successRate, correctAnswersCount, questions.size()));

        //Dimiourgia tou lblMaxScore kai btnNewGame prin apo ti xrisi tous
        Label lblMaxScore = new Label();
        Button btnNewGame = new Button("New Game");

        //Enimerwsi tou maxScore an o xristis kseperasei to proigoumeno 
        String paramsKey = generateParamsKey(category, difficulty, type, questions.size());
        int storedMaxScore = maxScoresByParams.getOrDefault(paramsKey, 0);
        if (!maxScoresByParams.containsKey(paramsKey) || score > storedMaxScore) {
            //Enimerwsi tou maxScore 
            maxScoresByParams.put(paramsKey, score);

            //Emfanisi tou minimatos gia neo rekor
            //if (score > storedMaxScore) {
            showAlert("New Record!", "You've set a new max score!", Alert.AlertType.INFORMATION);
            //}

            // Enimerwsi tou lblMaxScore me to neo maxScore
            lblMaxScore.setText("Max Score: " + score);
        } else {
            //Emfanisi tou paliou maxScore
            lblMaxScore.setText("Max Score: " + storedMaxScore);
        }

        //Prosthiki stoixeiwn sto layout
        resultsLayout.getChildren().addAll(lblScore, lblSuccessRate, lblMaxScore);

        btnNewGame.setOnAction(e -> {
            score = 0;
            correctAnswersCount = 0;
            start(primaryStage);
        });

        resultsLayout.getChildren().add(btnNewGame);

        Scene resultsScene = new Scene(resultsLayout, 400, 300);
        primaryStage.setScene(resultsScene);
    }

    public int mapCategoryToId(String category) {
        switch (category) {
            case "General Knowledge": return 9;
            case "Science": return 17;
            case "History": return 23;
            case "Entertainment": return 11;
            default: return 9;
        }
    }
    
    private String generateParamsKey(String category, String difficulty, String type,int amount) {
        return category + "-" + difficulty + "-" + type + "-" + amount;
    }

    private void showAlert(String title, String message, Alert.AlertType alertType) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

