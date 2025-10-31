package com.main;

import org.json.JSONObject;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

public class Cache {
    private static final Settings settings = new Settings();

    static {
        File dir = new File(settings.CACHE_DIR);
        if (!dir.exists()) dir.mkdirs();
    }

    // Save JSON to cache
    public static void put(String key, JSONObject data) {
        try (FileWriter writer = new FileWriter(getFilePath(key))) {
            JSONObject wrapper = new JSONObject();
            wrapper.put("timestamp", System.currentTimeMillis());
            wrapper.put("data", data);
            writer.write(wrapper.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Retrieve JSON from cache; returns null if expired or missing
    public static JSONObject get(String key) {
        String path = getFilePath(key);
        if (!Files.exists(Paths.get(path))) return null;

        try {
            String content = new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
            JSONObject wrapper = new JSONObject(content);
            long timestamp = wrapper.getLong("timestamp");
            if (System.currentTimeMillis() - timestamp > settings.EXPIRATION_MS) {
                Files.delete(Paths.get(path));
                return null;
            }
            return wrapper.getJSONObject("data");
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static String getFilePath(String key) {
        return settings.CACHE_DIR + key.replaceAll("[^a-zA-Z0-9]", "_") + ".json";
    }
}
