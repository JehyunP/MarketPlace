/*
 * Created by Osman Balci on 2025.2.7
 * Copyright © 2025 Osman Balci . All rights reserved.
 */
package edu.vt.controllers;


import edu.vt.globals.Constants;
import edu.vt.globals.Methods;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import org.primefaces.model.map.DefaultMapModel;
import org.primefaces.model.map.LatLng;
import org.primefaces.model.map.MapModel;
import org.primefaces.model.map.Marker;

import java.io.Serializable;
import java.io.StringReader;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Named("mapController")
@SessionScoped
public class MapController implements Serializable {

    @Inject
    private UserController userController;

    // Instance variables
    private String googleAPIKey = Constants.GOOGLE_API_KEY;
    private MapModel mapModel = new DefaultMapModel();
    private String addressString;
    private LatLng center;



    // Getter and Setter Methods
    public String getGoogleAPIKey() {
        return googleAPIKey;
    }

    public MapModel getMapModel() {
        return mapModel;
    }

    public String getAddressString() {
        return addressString;
    }
    public LatLng getCenter() {
        return center;
    }

    public void setAddressString(String addressString) {
        this.addressString = addressString;
    }


    // Initial setUp
    @PostConstruct
    public void init() {
        String userAddress = "Blacksburg, VA";
        if (userController.userIsSignedIn())
        {
            userAddress = userController.getFullAddress();
        }

        addressString = userAddress;
        updateMapLocation(addressString);
    }

    // Instance Methods

    public void searchNewLocation() {
        updateMapLocation(addressString);
    }


    public LatLng geocodeAddress(String address) throws Exception {
        String url = "https://maps.googleapis.com/maps/api/geocode/json?address=" +
                URLEncoder.encode(address, StandardCharsets.UTF_8.name()) +
                "&key=" + googleAPIKey;

        String jsonResponse = Methods.readUrlContent(url);

        JsonReader reader = Json.createReader(new StringReader(jsonResponse));
        JsonObject response = reader.readObject();

        if ("OK".equals(response.getString("status"))) {
            JsonObject location = response
                    .getJsonArray("results")
                    .getJsonObject(0)
                    .getJsonObject("geometry")
                    .getJsonObject("location");

            double lat = location.getJsonNumber("lat").doubleValue();
            double lng = location.getJsonNumber("lng").doubleValue();

            return new LatLng(lat, lng);
        }

        return null;
    }



    public void updateMapLocation(String address) {
        try {
            LatLng latLng = geocodeAddress(address);
            if (latLng != null) {
                mapModel = new DefaultMapModel();
                center = latLng;
                mapModel.addOverlay(new Marker(latLng, "Place: " + address));
            } else {
                Methods.showMessage("Error", "Fail to get GeoCoding API", "There is no such Address!");
            }
        } catch (Exception ex) {
            Methods.showMessage("Fatal Error", "Error in GeoCoding API", "See: " + ex.getMessage());
        }
    }

    public List<String> parseAddress(String address) throws Exception {
        String addressLower = address.toLowerCase();
        String apiUrl = "https://maps.googleapis.com/maps/api/place/autocomplete/json?input=" + URLEncoder.encode(addressLower, StandardCharsets.UTF_8) +"&components=country:us&key=" + googleAPIKey;
        List<String> results = new ArrayList<>();
        String jsonResponse = Methods.readUrlContent(apiUrl);

        JsonReader reader = Json.createReader(new StringReader(jsonResponse));
        JsonObject response = reader.readObject();

        if ("OK".equals(response.getString("status"))) {
            JsonArray predictions = response
                    .getJsonArray("predictions");
            for (int i =0; i < 5; i++) {
                JsonObject entry = predictions.getJsonObject(i);
                results.add(entry.getString("description"));
            }

            return results;
        }
        return null;
    }

}
