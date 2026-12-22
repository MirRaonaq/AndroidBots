package com.example.fatin.foodbasket;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

final class ListingDraft {
    final String title;
    final String category;
    final String description;

    private ListingDraft(JSONObject json) throws JSONException {
        title = readField(json, "title", 80);
        category = readField(json, "category", 40);
        description = readField(json, "description", 240);
    }

    private static String readField(JSONObject json, String name, int maxLength) throws JSONException {
        Object value = json.get(name);
        if (value instanceof String) {
            String text = ((String) value).trim();
            if (!text.isEmpty() && text.codePointCount(0, text.length()) <= maxLength) {
                return text;
            }
        }
        throw new JSONException("Invalid listing draft field: " + name);
    }

    static ListingDraft request(byte[] jpeg) throws IOException, JSONException {
        URL url = new URL("http://127.0.0.1:8765/draft");
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        try {
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(25000);
            connection.setRequestMethod("POST");
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "image/jpeg");
            connection.setFixedLengthStreamingMode(jpeg.length);
            try (OutputStream output = connection.getOutputStream()) {
                output.write(jpeg);
            }
            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("Draft server returned HTTP " + status);
            }
            try (InputStream input = connection.getInputStream()) {
                ByteArrayOutputStream body = new ByteArrayOutputStream();
                byte[] buffer = new byte[1024];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (body.size() + count > 8192) {
                        throw new IOException("Draft response is too large");
                    }
                    body.write(buffer, 0, count);
                }
                return new ListingDraft(new JSONObject(body.toString("UTF-8")));
            }
        } finally {
            connection.disconnect();
        }
    }
}
