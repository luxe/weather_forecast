package com.main;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class Utilities {

    public static JSONObject readJsonFromUrl(String urlString) throws Exception {
        String response = fetchResponse(urlString);
        if (response == null) return null;
        return new JSONObject(response);
    }

    public static JSONArray readJsonArrayFromUrl(String urlString) throws Exception {
        String response = fetchResponse(urlString);
        if (response == null) return null;
        return new JSONArray(response);
    }

    private static String fetchResponse(String urlString) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();

        if (conn.getResponseCode() != 200) return null;

        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) response.append(line);
        reader.close();
        return response.toString();
    }
}
