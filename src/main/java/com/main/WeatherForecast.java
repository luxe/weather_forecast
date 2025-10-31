package com.main;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.net.URLEncoder;
import org.json.JSONArray;
import org.json.JSONObject;

public class WeatherForecast {
    private static final Settings settings = new Settings();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame(settings.FRAME_TITLE);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(settings.FRAME_WIDTH, settings.FRAME_HEIGHT);
            frame.setLayout(new BorderLayout(10, 10));

            // Search bar at the top
            JPanel topPanel = new JPanel(new BorderLayout(5, 5));
            JTextField searchField = new JTextField();
            JButton searchButton = new JButton("Search");
            topPanel.add(searchField, BorderLayout.CENTER);
            topPanel.add(searchButton, BorderLayout.EAST);

            // Label to show weather results
            JLabel label = new JLabel(settings.DEFAULT_LABEL_TEXT, SwingConstants.CENTER);
            label.setFont(new Font("SansSerif", Font.BOLD, 16));

            frame.add(topPanel, BorderLayout.NORTH);
            frame.add(label, BorderLayout.CENTER);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);

            searchButton.addActionListener((ActionEvent e) -> {
                String address = searchField.getText().trim();
                if (address.isEmpty()) {
                    label.setText(settings.EMPTY_ADDRESS_MESSAGE);
                    return;
                }

                new Thread(() -> {
                    try {
                        label.setText(settings.PARSING_MESSAGE);
                        String weatherInfo = getWeatherForAddress(address, label);
                        SwingUtilities.invokeLater(() -> label.setText(weatherInfo));
                    } catch (Exception ex) {
                        SwingUtilities.invokeLater(() ->
                            label.setText("Error: " + ex.getMessage())
                        );
                    }
                }).start();
            });
        });
    }

    private static String getWeatherForAddress(String address, JLabel label) throws Exception {
        String encodedAddress = java.net.URLEncoder.encode(address, settings.URL_ENCODING);
        String geoUrl = String.format(settings.GEO_URL_TEMPLATE, encodedAddress);
    
        JSONArray geoResults = Utilities.readJsonArrayFromUrl(geoUrl);
        if (geoResults == null || geoResults.length() == 0)
            throw new Exception(settings.ADDRESS_NOT_FOUND);
    
        JSONObject result = geoResults.getJSONObject(0);
        double lat = result.getDouble("lat");
        double lon = result.getDouble("lon");
        JSONObject addressObj = result.getJSONObject("address");
    
        String displayName = result.getString("display_name");
        String zip = addressObj.optString("postcode", settings.DEFAULT_ZIP);
    
        String statusMessage;
        JSONObject weatherData;
    
        // Try cache first
        JSONObject cachedWeather = Cache.get(zip);
        if (cachedWeather != null) {
            statusMessage = "Using cached data for " + zip;
            weatherData = cachedWeather;
        } else {
            statusMessage = "Fetching new data for " + zip;
            SwingUtilities.invokeLater(() -> label.setText(statusMessage));
    
            String weatherUrl = String.format(settings.WEATHER_URL_TEMPLATE, lat, lon);
            weatherData = Utilities.readJsonFromUrl(weatherUrl);
            if (weatherData == null) throw new Exception(settings.WEATHER_NOT_FOUND);
    
            Cache.put(zip, weatherData);
        }
    
        double currentTemp = weatherData.getJSONObject("current").getDouble("temperature_2m");
        double maxTemp = weatherData.getJSONObject("daily").getJSONArray("temperature_2m_max").getDouble(0);
        double minTemp = weatherData.getJSONObject("daily").getJSONArray("temperature_2m_min").getDouble(0);
    
        // Wrap everything in HTML so it formats correctly
        return "<html>"
                + "<b>" + statusMessage + "</b><br><br>"
                + String.format(
                    settings.WEATHER_HTML_TEMPLATE,
                    displayName, zip, currentTemp, maxTemp, minTemp
                )
                + "</html>";
    }
    
    
    
}
