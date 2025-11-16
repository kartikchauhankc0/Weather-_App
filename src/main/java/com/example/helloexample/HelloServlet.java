package com.example.helloexample;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.Date;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

/**
 * Servlet implementation class HelloServlet
 */
@WebServlet(name = "helloServlet", value = "/hello")
public class HelloServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    public HelloServlet() {
        super();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // same behaviour as your original: redirect to index.html
        response.sendRedirect("index.html");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        // Put your real OpenWeatherMap API key here (or read from env/context-param)
        final String apiKey = "622d2b8976c03fd41ac8497816a8323e";

        // Get the city from the form input
        String city = request.getParameter("city");

        if (city == null || city.trim().isEmpty()) {
            request.setAttribute("errorMessage", "Please enter a city name.");
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            return;
        }

        // Build the API URL (URL-encode city, request metric units for °C)
        String apiUrl = "https://api.openweathermap.org/data/2.5/weather?q="
                + URLEncoder.encode(city, "UTF-8")
                + "&appid=" + apiKey
                + "&units=metric";

        String responseBody = null;
        int status = -1;
        HttpURLConnection connection = null;

        try {
            URL url = new URL(apiUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(8000);

            status = connection.getResponseCode();

            InputStream stream = (status >= 200 && status < 300)
                    ? connection.getInputStream()
                    : connection.getErrorStream();

            if (stream == null) {
                throw new IOException("No response body (HTTP " + status + ")");
            }

            try (InputStreamReader isr = new InputStreamReader(stream, "UTF-8");
                 BufferedReader br = new BufferedReader(isr)) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line);
                }
                responseBody = sb.toString();
            }
        } catch (Exception e) {
            // log and forward friendly error
            e.printStackTrace();
            request.setAttribute("errorMessage", "Network error contacting OpenWeatherMap: " + e.getMessage());
            request.setAttribute("weatherData", null);
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            return;
        } finally {
            if (connection != null) connection.disconnect();
        }

        // debug output for server console
        System.out.println("DEBUG: OpenWeather HTTP status = " + status);
        System.out.println("DEBUG: OpenWeather body = " + responseBody);

        // If API returned non-2xx, forward the API's error message (compatible with Gson 2.8.5)
        if (status < 200 || status >= 300) {
            try {
                com.google.gson.JsonParser parser = new com.google.gson.JsonParser(); // old API (Gson 2.8.5)
                JsonObject err = parser.parse(responseBody).getAsJsonObject();
                String apiMsg = err.has("message") ? err.get("message").getAsString() : "Unknown API error";
                request.setAttribute("errorMessage", "Weather API error: " + apiMsg + " (HTTP " + status + ")");
                request.setAttribute("weatherData", responseBody);
            } catch (Exception ex) {
                request.setAttribute("errorMessage", "Weather API returned HTTP " + status);
                request.setAttribute("weatherData", responseBody);
            }
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            return;
        }

        // Parse successful JSON and set request attributes for JSP
        try {
            Gson gson = new Gson();
            JsonObject jsonObject = gson.fromJson(responseBody, JsonObject.class);

            long dateTimestamp = jsonObject.has("dt") ? jsonObject.get("dt").getAsLong() * 1000L : System.currentTimeMillis();
            String date = new Date(dateTimestamp).toString();

            // Because we requested units=metric, temp is in °C
            int temperatureCelsius = jsonObject.getAsJsonObject("main").get("temp").getAsInt();
            int humidity = jsonObject.getAsJsonObject("main").get("humidity").getAsInt();
            double windSpeed = jsonObject.getAsJsonObject("wind").get("speed").getAsDouble();
            String weatherCondition = jsonObject.getAsJsonArray("weather").get(0).getAsJsonObject().get("main").getAsString();

            // Set the data as request attributes (for sending to the jsp page)
            request.setAttribute("date", date);
            request.setAttribute("city", city);
            request.setAttribute("temperature", temperatureCelsius);
            request.setAttribute("weatherCondition", weatherCondition);
            request.setAttribute("humidity", humidity);
            request.setAttribute("windSpeed", windSpeed);
            request.setAttribute("weatherData", responseBody);

        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Failed to parse weather response: " + e.getMessage());
            request.setAttribute("weatherData", responseBody);
        }

        // Forward the request to index.jsp for rendering
        request.getRequestDispatcher("/index.jsp").forward(request, response);

    }

    @Override
    public void destroy() {
        // no special cleanup required
    }
}
