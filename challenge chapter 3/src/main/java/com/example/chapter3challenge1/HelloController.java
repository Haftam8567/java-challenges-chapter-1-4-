package com.example.chapter3challenge1;

import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.shape.SVGPath;
import javafx.util.Duration;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Properties;

public class HelloController {
    @FXML
    private Label cityLabel;
    @FXML
    private TextField cityTextField;
    @FXML
    private Button refreshButton;
    @FXML
    private Label tempLabel;
    @FXML
    private Label conditionLabel;
    @FXML
    private SVGPath ecoIcon;
    @FXML
    private Label gardeningTipLabel;
    @FXML
    private Label airQualityLabel;
    @FXML
    private ChoiceBox<String> apiChoiceBox;

    private Properties apiKeys;
    private static final String OPENWEATHERMAP_API_URL = "https://api.openweathermap.org/data/2.5/weather?q=%s&appid=%s&units=metric";
    private static final String WEATHERAPI_URL = "http://api.weatherapi.com/v1/current.json?key=%s&q=%s";


    @FXML
    public void initialize() {
        loadApiKeys();
        apiChoiceBox.setItems(FXCollections.observableArrayList("OpenWeatherMap", "WeatherAPI"));
        apiChoiceBox.setValue("OpenWeatherMap");
        refreshButton.disableProperty().bind(cityTextField.textProperty().isEmpty());
        animateEcoIcon();

        if (apiKeys.getProperty("api.key.weatherapi", "").equals("YOUR_WEATHERAPI_KEY_HERE")) {
            Platform.runLater(() -> conditionLabel.setText("Add WeatherAPI key to config.properties"));
        }
    }

    private void loadApiKeys() {
        apiKeys = new Properties();
        try (InputStream input = getClass().getResourceAsStream("/config.properties")) {
            if (input == null) {
                System.out.println("Sorry, unable to find config.properties");
                return;
            }
            apiKeys.load(input);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    @FXML
    protected void onRefreshButtonClick() {
        String city = cityTextField.getText();
        if (city != null && !city.isBlank()) {
            cityLabel.setText(city);
            fetchWeatherData(city);
            animateEcoIcon();
        }
    }

    private void fetchWeatherData(String city) {
        String selectedApi = apiChoiceBox.getValue();
        String url;
        String apiKey;

        if (selectedApi.equals("WeatherAPI")) {
            apiKey = apiKeys.getProperty("api.key.weatherapi");
            url = String.format(WEATHERAPI_URL, apiKey, city);
        } else {
            apiKey = apiKeys.getProperty("api.key.openweathermap");
            url = String.format(OPENWEATHERMAP_API_URL, city, apiKey);
        }

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();

        client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(HttpResponse::body)
                .thenAccept(this::parseAndDisplayWeather)
                .exceptionally(e -> {
                    Platform.runLater(() -> {
                        conditionLabel.setText("Connection Error");
                        tempLabel.setText("--");
                        e.printStackTrace();
                    });
                    return null;
                });
    }

    private void parseAndDisplayWeather(String responseBody) {
        Platform.runLater(() -> {
            try {
                String selectedApi = apiChoiceBox.getValue();
                String temp = null;
                String description = null;
                String mainCondition = null;

                if (selectedApi.equals("WeatherAPI")) {
                    temp = getValue(responseBody, "temp_c");
                    String conditionObject = getValue(responseBody, "condition");
                    description = getValue(conditionObject, "text");
                    mainCondition = description; // In WeatherAPI, the description is the main condition
                } else { // OpenWeatherMap
                    String mainObject = getValue(responseBody, "main");
                    temp = getValue(mainObject, "temp");
                    String weatherArray = getValue(responseBody, "weather");
                    // The weather key contains an array, so we get the first object from it
                    String weatherObject = weatherArray != null ? weatherArray.substring(1, weatherArray.indexOf('}')) : null;
                    description = getValue(weatherObject, "description");
                    mainCondition = getValue(weatherObject, "main");
                }


                if (temp != null && description != null) {
                    tempLabel.setText(String.format("%.1f°C", Double.parseDouble(temp)));
                    conditionLabel.setText(description.substring(0, 1).toUpperCase() + description.substring(1));
                    updateEcoSuggestions(Double.parseDouble(temp), mainCondition);
                } else {
                    conditionLabel.setText("City not found");
                    tempLabel.setText("--");
                }
            } catch (Exception e) {
                conditionLabel.setText("Error parsing data");
                e.printStackTrace();
            }
        });
    }

    private String getValue(String json, String key) {
        if (json == null || key == null) return null;
        String search = "\"" + key + "\":";
        int index = json.indexOf(search);
        if (index == -1) return null;

        int startIndex = index + search.length();
        char firstChar = json.charAt(startIndex);

        if (firstChar == '\"') { // It's a string
            startIndex++;
            int endIndex = json.indexOf('\"', startIndex);
            return json.substring(startIndex, endIndex);
        } else if (firstChar == '{') { // It's an object
            int braceCount = 1;
            int endIndex = startIndex + 1;
            while (endIndex < json.length() && braceCount > 0) {
                char c = json.charAt(endIndex);
                if (c == '{') braceCount++;
                if (c == '}') braceCount--;
                endIndex++;
            }
            return json.substring(startIndex, endIndex);
        } else if (firstChar == '[') { // It's an array
             int bracketCount = 1;
            int endIndex = startIndex + 1;
            while (endIndex < json.length() && bracketCount > 0) {
                char c = json.charAt(endIndex);
                if (c == '[') bracketCount++;
                if (c == ']') bracketCount--;
                endIndex++;
            }
            return json.substring(startIndex, endIndex);
        }else { // It's a number or boolean
            int endIndex = json.indexOf(',', startIndex);
            if(endIndex == -1) endIndex = json.indexOf('}', startIndex);
            if(endIndex == -1) endIndex = json.length();
            return json.substring(startIndex, endIndex).trim();
        }
    }

    private void updateEcoSuggestions(double temp, String condition) {
        if (condition == null) return;
        if (condition.equalsIgnoreCase("Rain") || condition.equalsIgnoreCase("Drizzle") || condition.equalsIgnoreCase("Thunderstorm")) {
            gardeningTipLabel.setText("Nature is watering your plants! Collect rainwater if you can.");
            airQualityLabel.setText("AQI: Good (Rain clears the air)");
            ecoIcon.setFill(javafx.scene.paint.Color.web("#4682B4")); // SteelBlue
        } else if (temp > 25) {
            gardeningTipLabel.setText("Water plants early morning or late evening to save water.");
            airQualityLabel.setText("AQI: Check local reports (Heat may increase ozone)");
            ecoIcon.setFill(javafx.scene.paint.Color.web("#FFD700")); // Gold
        } else if (temp < 10) {
            gardeningTipLabel.setText("Protect sensitive plants from the cold.");
            airQualityLabel.setText("AQI: Good");
            ecoIcon.setFill(javafx.scene.paint.Color.web("#87CEEB")); // SkyBlue
        } else {
            gardeningTipLabel.setText("Great conditions for planting or weeding.");
            airQualityLabel.setText("AQI: Good");
            ecoIcon.setFill(javafx.scene.paint.Color.web("#2E8B57")); // ForestGreen
        }
    }

    private void animateEcoIcon() {
        ScaleTransition st = new ScaleTransition(Duration.millis(1000), ecoIcon);
        st.setByX(0.2f);
        st.setByY(0.2f);
        st.setCycleCount(2);
        st.setAutoReverse(true);
        st.play();
    }
}