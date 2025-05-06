/*
 * Created by Osman Balci and Team 11 on 2025.2.7
 * Copyright © 2025 Osman Balci and Team 11. All rights reserved.
 */

package edu.vt.controllers;

import edu.vt.globals.Constants;
import edu.vt.pojo.EbayApi;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import org.primefaces.shaded.json.JSONArray;
import org.primefaces.shaded.json.JSONObject;

import java.io.IOException;

import java.io.Serializable;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Named("ebayApiSearchController")
@SessionScoped
public class EbayApiSearchController implements Serializable {
    private String searchQuery;
    private final String autoApiUrl = "https://api.ebay.com/oauth/api_scope";
    private final String searchApiUrl = "https://api.ebay.com/buy/browse/v1/item_summary/search?q=";
    private List<EbayApi> listOfItemsFound = null;

    public void fetchListOfItems(String searchQuerys, Integer price) {
        listOfItemsFound = new ArrayList<>();
        String extra = "15";
        searchQuerys = URLEncoder.encode(searchQuerys, StandardCharsets.UTF_8);
        if(price > 0) {
            // if calling from view listing
            String filter = "price:[" + 0 + ".." + price + "],priceCurrency:USD,conditions:{NEW}";
            filter = URLEncoder.encode(filter, StandardCharsets.UTF_8);
            extra = "3&filter=" + filter;
        }
        // otherwise do basic search
        try {
            HttpClient client = HttpClient.newHttpClient();

            HttpRequest tokenRequest = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.ebay.com/identity/v1/oauth2/token"))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .header("Authorization", "Basic " + Constants.EBAY_CREDENTIALS)
                    .POST(HttpRequest.BodyPublishers.ofString("grant_type=client_credentials&scope=https://api.ebay.com/oauth/api_scope"))
                    .build();
            HttpResponse<String> tokenResponse = client.send(tokenRequest, HttpResponse.BodyHandlers.ofString());
            JSONObject tokenJson = new JSONObject(tokenResponse.body());
            String accessToken = tokenJson.getString("access_token");
            String apiUrl = searchApiUrl + searchQuerys + "&limit=" + extra;

            HttpRequest browseRequest = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("Authorization", "Bearer " + accessToken)
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();
            HttpResponse<String> browseResponse = client.send(browseRequest, HttpResponse.BodyHandlers.ofString());
            JSONObject root = new JSONObject(browseResponse.body());

            if (!root.has("itemSummaries")) {
                return;
            }
            JSONArray items = root.getJSONArray("itemSummaries");
            EbayApi tempItem = null;
            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.getJSONObject(i);

                String title = item.optString("title");
                String imageUrl = item.optJSONObject("image") != null ? item.getJSONObject("image").optString("imageUrl") : "N/A";
                Double tempPrice = item.optJSONObject("price") != null ? item.getJSONObject("price").optDouble("value", -1.0) : -1.0;
                Double feedbackPercentage = item.optJSONObject("seller") != null ? item.getJSONObject("seller").optDouble("feedbackPercentage", -1.0) : -1.0;
                String itemWebUrl = item.optString("itemWebUrl");
                tempItem = new EbayApi(title, itemWebUrl, imageUrl, tempPrice, Math.round((feedbackPercentage / 100.0) * 5.0 * 10.0) / 10.0);
                listOfItemsFound.add(tempItem);
            }
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }
    }

    public List<EbayApi> getListOfItemsFound() {
        return listOfItemsFound;
    }

    public String getSearchApiUrl() {
        return searchApiUrl;
    }

    public String getSearchQuery() {
        return searchQuery;
    }

    public void setSearchQuery(String searchQuery) {
        this.searchQuery = searchQuery;
    }
}
