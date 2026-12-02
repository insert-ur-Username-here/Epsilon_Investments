package FrameworksAndDrivers.DataAccess;

import ApplicationBusinessRules.DataAccessInterface.MarketDataGateway;
import ApplicationBusinessRules.UseCaseInteractor.MarketDataException;
import Entities.Candle;
import Entities.CandleSeries;
import Entities.Quote;
import Entities.TimeFrame;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

/* Class Overview:
Market data from Finnhub's REST API. Blocking: call it off the Swing thread.
Every failure becomes a MarketDataException whose message is written for the user;
technical detail goes in the cause. The API key travels in a header, never in a URL,
and never appears in any message.
 */

public class FinnhubMarketData implements MarketDataGateway {

    private static final String DEFAULT_BASE_URL = "https://finnhub.io/api/v1";
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(15);

    private final String apiKey;
    private final HttpClient client;
    private final String baseUrl;

    public FinnhubMarketData(String apiKey) {
        this(apiKey,
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build(),
                DEFAULT_BASE_URL);
    }

    /** For tests: lets you point it at a local server. */
    public FinnhubMarketData(String apiKey, HttpClient client, String baseUrl) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("API key is required");
        }
        if (client == null || baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("HTTP client and base URL are required");
        }
        this.apiKey = apiKey.trim();
        this.client = client;
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    @Override
    public CandleSeries getCandles(String symbol, TimeFrame timeFrame, long from, long to) {
        String s = normalize(symbol);
        if (timeFrame == null) {
            throw new MarketDataException("Timeframe is required.");
        }
        if (from >= to) {
            throw new MarketDataException("Invalid time range.");
        }

        String query = "symbol=" + encode(s)
                + "&resolution=" + toResolution(timeFrame)
                + "&from=" + from
                + "&to=" + to;
        JSONObject json = get("/stock/candle", query);

        try {
            if (json.has("error")) {
                throw new MarketDataException("Finnhub could not provide price data for " + s + ".");
            }
            String status = json.optString("s", "");
            if ("no_data".equals(status)) {
                return new CandleSeries(s, timeFrame, List.of());
            }
            if (!"ok".equals(status)) {
                throw new MarketDataException("Finnhub has no price data for " + s + ".");
            }

            JSONArray t = json.getJSONArray("t");
            JSONArray o = json.getJSONArray("o");
            JSONArray h = json.getJSONArray("h");
            JSONArray l = json.getJSONArray("l");
            JSONArray c = json.getJSONArray("c");
            JSONArray v = json.optJSONArray("v");
            int n = t.length();
            if (o.length() != n || h.length() != n || l.length() != n || c.length() != n) {
                throw new MarketDataException("Finnhub sent price data in an unexpected format.");
            }

            // A TreeMap sorts by time and drops duplicate timestamps, which CandleSeries requires
            TreeMap<Long, Candle> byTime = new TreeMap<>();
            for (int i = 0; i < n; i++) {
                long volume = (v != null && v.length() == n) ? Math.max(0L, (long) v.optDouble(i, 0)) : 0L;
                try {
                    long time = t.getLong(i);
                    byTime.put(time, new Candle(time, o.getDouble(i), h.getDouble(i),
                            l.getDouble(i), c.getDouble(i), volume));
                } catch (IllegalArgumentException e) {
                    // in the case of one malformed candle
                }
            }
            return new CandleSeries(s, timeFrame, new ArrayList<>(byTime.values()));
        } catch (JSONException e) {
            throw new MarketDataException("Finnhub sent price data in an unexpected format.", e);
        }
    }

    @Override
    public Quote getQuote(String symbol) {
        String s = normalize(symbol);
        JSONObject json = get("/quote", "symbol=" + encode(s));

        // As far as I know, Finnhub answers an unknown symbol with all zeros, not an error
        double price = json.optDouble("c", 0);
        if (!(price > 0)) {
            throw new MarketDataException("Unknown symbol or no price data: " + s + ".");
        }
        long timestamp = json.optLong("t", 0);
        if (timestamp <= 0) {
            timestamp = System.currentTimeMillis() / 1000;
        }
        return new Quote(s, price,
                nonNegative(json.optDouble("pc", 0)),
                nonNegative(json.optDouble("o", 0)),
                nonNegative(json.optDouble("h", 0)),
                nonNegative(json.optDouble("l", 0)),
                timestamp);
    }

    // ---------- HTTP ----------

    private JSONObject get(String path, String query) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path + "?" + query))
                .timeout(REQUEST_TIMEOUT)
                .header("X-Finnhub-Token", apiKey)
                .GET()
                .build();

        HttpResponse<String> response;
        try {
            response = client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (HttpTimeoutException e) {
            throw new MarketDataException("Finnhub took too long to respond. Please try again.", e);
        } catch (IOException e) {
            throw new MarketDataException("Could not reach Finnhub. Check your internet connection.", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // restores the flag
            throw new MarketDataException("The request was interrupted.", e);
        }

        checkStatus(response.statusCode());
        try {
            return new JSONObject(response.body());
        } catch (JSONException e) {
            throw new MarketDataException("Finnhub sent a response that could not be read.", e);
        }
    }

    private static void checkStatus(int status) {
        if (status == 200) {
            return;
        }
        if (status == 401) {
            throw new MarketDataException("Finnhub rejected the API key. Check that it is correct.");
        }
        if (status == 403) {
            throw new MarketDataException("Your Finnhub plan does not include this data.");
        }
        if (status == 429) {
            throw new MarketDataException("Too many requests to Finnhub. Wait a minute and try again.");
        }
        if (status >= 500) {
            throw new MarketDataException("Finnhub is having problems right now. Try again later.");
        }
        throw new MarketDataException("Finnhub returned an unexpected response (HTTP " + status + ").");
    }

    // ---------- helpers ----------

    /** Where TimeFrame becomes Finnhub's vocabulary; entities never see these codes. */
    private static String toResolution(TimeFrame timeFrame) {
        switch (timeFrame) {
            case ONE_MINUTE:      return "1";
            case FIVE_MINUTES:    return "5";
            case FIFTEEN_MINUTES: return "15";
            case ONE_HOUR:        return "60";
            case ONE_DAY:         return "D";
            case ONE_WEEK:        return "W";
            default:
                throw new MarketDataException("Unsupported timeframe: " + timeFrame + ".");
        }
    }

    private static String normalize(String symbol) {
        if (symbol == null || symbol.isBlank()) {
            throw new MarketDataException("Symbol is required.");
        }
        return symbol.trim().toUpperCase();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private static double nonNegative(double value) {
        return value >= 0 ? value : 0.0;
    } // also turns NaN into 0
}
