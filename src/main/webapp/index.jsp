<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Weather App - Result</title>
    <link rel="stylesheet" href="style.css" />
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" />
</head>
<body>
<div class="mainContainer">
    <!-- Submit form (use context path for correctness) -->
    <form action="${pageContext.request.contextPath}/hello" method="post" class="searchInput">
        <input type="text" placeholder="Enter City Name" id="searchInput" name="city" value="<%= request.getAttribute("city") == null ? "New Delhi" : request.getAttribute("city") %>" />
        <button id="searchButton" type="submit"><i class="fa-solid fa-magnifying-glass"></i></button>
    </form>

    <!-- Show error if present -->
    <% if (request.getAttribute("errorMessage") != null) { %>
    <p style="color:red;"><%= request.getAttribute("errorMessage") %></p>
    <% } %>

    <div class="weatherDetails">
        <div class="weatherIcon">
            <img src="" alt="Weather" id="weather-icon">
            <h2><%= request.getAttribute("temperature") == null ? "" : request.getAttribute("temperature") %> °C</h2>
            <!-- hidden field for JS -->
            <input type="hidden" id="wc" value="<%= request.getAttribute("weatherCondition") == null ? "" : request.getAttribute("weatherCondition") %>" />
        </div>

        <div class="cityDetails">
            <div class="desc"><strong><%= request.getAttribute("city") == null ? "" : request.getAttribute("city") %></strong></div>
            <div class="date"><%= request.getAttribute("date") == null ? "" : request.getAttribute("date") %></div>
        </div>

        <div class="windDetails">
            <div class="humidityBox">
                <img src="https://blogger.googleusercontent.com/img/b/R29vZ2xl/AVvXsEhgr7XehXJkOPXbZr8xL42sZEFYlS-1fQcvUMsS2HrrV8pcj3GDFaYmYmeb3vXfMrjGXpViEDVfvLcqI7pJ03pKb_9ldQm-Cj9SlGW2Op8rxArgIhlD6oSLGQQKH9IqH1urPpQ4EAMCs3KOwbzLu57FDKv01PioBJBdR6pqlaxZTJr3HwxOUlFhC9EFyw/s320/thermometer.png" alt="Humidity">
                <div class="humidity">
                    <span>Humidity </span>
                    <h2><%= request.getAttribute("humidity") == null ? "" : request.getAttribute("humidity") %>%</h2>
                </div>
            </div>

            <div class="windSpeed">
                <img src="https://blogger.googleusercontent.com/img/b/R29vZ2xl/AVvXsEiyaIguDPkbBMnUDQkGp3wLRj_kvd_GIQ4RHQar7a32mUGtwg3wHLIe0ejKqryX8dnJu-gqU6CBnDo47O7BlzCMCwRbB7u0Pj0CbtGwtyhd8Y8cgEMaSuZKrw5-62etXwo7UoY509umLmndsRmEqqO0FKocqTqjzHvJFC2AEEYjUax9tc1JMWxIWAQR4g/s320/wind.png" alt="Wind">
                <div class="wind">
                    <span>Wind Speed</span>
                    <h2><%= request.getAttribute("windSpeed") == null ? "" : request.getAttribute("windSpeed") %> km/h</h2>
                </div>
            </div>
        </div>


    <p><a href="<%= request.getContextPath() %>/index.html">Back to landing</a></p>
</div>

<script src="myScript.js"></script>
</body>
</html>
