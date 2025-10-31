package com.main;

// Settings object for all constants and configuration
public class Settings {
    // Frame settings
    public final String FRAME_TITLE = "Weather Forecast";
    public final int FRAME_WIDTH = 450;
    public final int FRAME_HEIGHT = 250;

    // Fonts and UI text
    public final String DEFAULT_LABEL_TEXT = "Enter a full address...";
    public final String EMPTY_ADDRESS_MESSAGE = "Please enter an address.";
    public final String PARSING_MESSAGE = "Parsing address...";
    public final String ADDRESS_NOT_FOUND = "Address not found";
    public final String WEATHER_NOT_FOUND = "Weather data not found";

    // API URLs and parameters
    public final String GEO_URL_TEMPLATE =
        "https://nominatim.openstreetmap.org/search?q=%s&format=json&addressdetails=1&limit=1";
    public final String WEATHER_URL_TEMPLATE =
        "https://api.open-meteo.com/v1/forecast?latitude=%f&longitude=%f&current=temperature_2m" +
        "&daily=temperature_2m_max,temperature_2m_min&timezone=auto";

    // Encoding and default values
    public final String URL_ENCODING = "UTF-8";
    public final String DEFAULT_ZIP = "N/A";

    // HTML result format
    public final String WEATHER_HTML_TEMPLATE =
        "<html><div style='text-align:center;'>Weather for:<br>%s<br>ZIP: %s<br>" +
        "Current: %.1f°C<br>High: %.1f°C | Low: %.1f°C</div></html>";

    // Cache settings
    public final String CACHE_DIR = "/tmp/weather_cache/";
    public final long EXPIRATION_MS = (30 * 60 * 1000); // 30 minutes.
}