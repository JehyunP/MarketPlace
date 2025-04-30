/*
 * Created by Osman Balci and Chris Winfield on 2025.4.16
 * Copyright © 2025 Osman Balci and Chris Winfield. All rights reserved.
 */
package edu.vt.controllers;

import edu.vt.EntityBeans.Listing;
import edu.vt.EntityBeans.User;
import edu.vt.FacadeBeans.ListingFacade;
import edu.vt.controllers.util.JsfUtil;
import edu.vt.controllers.util.JsfUtil.PersistAction;
import edu.vt.globals.Constants;
import edu.vt.globals.Methods;
import jakarta.ejb.EJB;
import jakarta.ejb.EJBException;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.primefaces.model.map.DefaultMapModel;
import org.primefaces.model.map.LatLng;
import org.primefaces.model.map.MapModel;
import org.primefaces.model.map.Marker;
import org.primefaces.shaded.json.JSONArray;
import org.primefaces.shaded.json.JSONObject;

import java.io.Serializable;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("privateListingController")
@SessionScoped
public class PrivateListingController implements Serializable {
    /*
     ***************************************
     *   Instance Variables (Properties)   *
     ***************************************
     */

    /*
    The @EJB annotation directs the EJB Container Manager to inject (store) the object reference of the
    ListingFacade bean into the instance variable 'ListingFacade' after it is instantiated at runtime.
     */
    @EJB
    private ListingFacade ListingFacade;

    @Inject
    private PhotoUploadController photoUploadController;

    // 'selected' contains the object reference of the selected Listing object
    private Listing selected;

    // 'listOfVisits' is a List containing the object references of Listing objects
    private List<Listing> listOfListings = null;
    private Date listDate;



    private String locationLatString;
    private String locationLngString;
    private double locationLatDouble;
    private double locationLngDouble;

    private String selectedRowNumber = "0";


    /*
     *********************************
     *   Getter and Setter Methods   *
     *********************************
     */
    public Listing getSelected() {
        return selected;
    }

    public void setSelected(Listing selected) {
        this.selected = selected;
    }

    public String getLocationLatString() {
        return locationLatString;
    }

    public void setLocationLatString(String locationLatString) {
        this.locationLatString = locationLatString;
    }

    public String getLocationLngString() {
        return locationLngString;
    }

    public void setLocationLngString(String locationLngString) {
        this.locationLngString = locationLngString;
    }

    public double getLocationLatDouble() {
        return locationLatDouble;
    }

    public void setLocationLatDouble(double locationLatDouble) {
        this.locationLatDouble = locationLatDouble;
    }

    public double getLocationLngDouble() {
        return locationLngDouble;
    }

    public void setLocationLngDouble(double locationLngDouble) {
        this.locationLngDouble = locationLngDouble;
    }

    public String getSelectedRowNumber() {
        return selectedRowNumber;
    }

    public void setSelectedRowNumber(String selectedRowNumber) {
        this.selectedRowNumber = selectedRowNumber;
    }


    //============================================================
    // Return List of Visits that Belong to the Signed-In User
    //============================================================
    public List<Listing> getListOfListings() {
        if (listOfListings == null) {
            /*
            "user", the object reference of the signed-in user, was put into the SessionMap
            in the initializeSessionMap() method of LoginManager upon user's sign in.
             */
            Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
            User signedInUser = (User) sessionMap.get("user");

            // Obtain the database primary key of the signedInUser object
            Integer primaryKey = signedInUser.getId();

            // Obtain only those files from the database that belong to the signed-in user
            listOfListings = ListingFacade.findUserFilesByUserPrimaryKey(primaryKey);

            // Sort the List of Park Visit objects with respect to park full name property in alphabetical order
            listOfListings.sort(Comparator.comparing(Listing::getKeywords));
        }
        return listOfListings;
    }

    // This Getter method is called in Create.xhtml and Edit.xhtml
    public Date getListDate() {
        if (selected != null) {
            if (selected.getDateListed() != null) {
                // Convert date from SQL type to Java type to display in XHTML file
                listDate = new Date(selected.getDateListed().getTime());
                return listDate;
            }
        }
        // Return today's date
        return new Date();
    }

    // This Setter method is called in Create.xhtml and Edit.xhtml
    public void setListDate(Date listedDate) {
        this.listDate = listedDate;
        if (selected != null) {
            // Convert Date from Java type to SQL type for database storage
            java.sql.Date dateSqlType = new java.sql.Date(listedDate.getTime());

            // Set selected PublicVideo's release date in SQL type
            selected.setDateListed(dateSqlType);
        }
    }


    /*
     ************************
     *   Instance Methods   *
     ************************
     */


    //=================================
    // Unselect Selected Country Object
    //=================================
    public void unselect() {
        selected = null;
    }

    //===========================================
    // Cancel and Display /userList/ListUserVisits.xhtml
    //===========================================
    public String cancel() {
        // Unselect previously selected Listing object if any
        selected = null;
        return "/userList/ListUserVisits?faces-redirect=true";
    }

    /*
     ================================================================
     INPUT: query
        Park Name

     OUTPUT: Computed values of the following instance variables:
        private String locationLatString;
        private String locationLngString;
        private double locationLatDouble;
        private double locationLngDouble;
     ================================================================
     */
    public void geocode(String query) {

        String cleanedQuery = query.replaceAll(" ", "+");

        String geocodingUrl = "https://maps.googleapis.com/maps/api/geocode/json?address=" +
                cleanedQuery + "&key=" + Constants.GOOGLE_API_KEY;

        Methods.preserveMessages();

        try {
            // Obtain the JSON file for geocodingUrl from Google Geocoding API
            String searchResultsJsonData = Methods.readUrlContent(geocodingUrl);

            /*
             {
             ✅"results" :
               [
                  {
                     "address_components" : [...],
                     "formatted_address" : "2001 Carroll Dr, Blacksburg, VA 24060, USA",
                   ✅"geometry" : {
                        "bounds" : {...},
                      ✅"location" : {
                         ✅"lat" : 37.25518630000001,
                         ✅"lng" : -80.4183295
                        },
                        "location_type" : "ROOFTOP",
                        "viewport" : {...}
                     },
                     "place_id" : "ChIJMfS-09a_TYgR_cWtDLRormY",
                     "types" : [ "premise" ]
                  }
               ],
               "status" : "OK"
             }
             */

            // Create a new JSON object from the returned file
            JSONObject searchResultsJsonObject = new JSONObject(searchResultsJsonData);
            JSONArray resultsJsonArray = searchResultsJsonObject.getJSONArray("results");
            JSONObject aJsonObject = resultsJsonArray.getJSONObject(0);
            JSONObject geometryJsonObject = aJsonObject.getJSONObject("geometry");
            JSONObject locationJsonObject = geometryJsonObject.getJSONObject("location");

            locationLatDouble = locationJsonObject.optDouble("lat", 0.0);
            locationLngDouble = locationJsonObject.optDouble("lng", 0.0);

            locationLatString = String.valueOf(locationLatDouble);
            locationLngString = String.valueOf(locationLngDouble);

        } catch (Exception ex) {
            Methods.showMessage("Information", "Unable to Geocode!",
                    "Google Geocoding API was unable to geocode the given query!");
        }
    }

    public MapModel getGoogleMap(String name) {
        // Instantiate a new DefaultMapModel and put its object reference into local variable googleMap
        MapModel googleMap = new DefaultMapModel();

        // Dress up the newly created MapModel with a Marker (map pin)
        googleMap.addOverlay(new Marker(new LatLng(locationLatDouble,
                locationLngDouble), name));

        // More markers (map pins) can be added to the map as overlays here

        return googleMap;
    }




    public String prepareCreate() {
        // Instantiate a new Listing object and store its object reference into instance variable 'selected'.
        selected = new Listing();
        photoUploadController.clearFiles();

        // "user", the object reference of the signed-in user, was put into the SessionMap
        // in the initializeSessionMap() method of LoginManager upon user's sign in.
        Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
        User signedInUser = (User) sessionMap.get("user");

        // Set selected Listing to belong to the signed-in user
        selected.setUserId(signedInUser);
        return "/userList/CreateListing?faces-redirect=true";
    }

    public String createListing() {
        Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
        User signedInUser = (User) sessionMap.get("user");

        selected.setDateListed(new Date());
        selected.setAddress1(signedInUser.getAddress1());
        selected.setAddress2(signedInUser.getAddress2());
        selected.setCity(signedInUser.getCity());
        selected.setStateName(signedInUser.getStateName());
        selected.setZipcode(signedInUser.getZipcode());

        ListingFacade.create(selected);


        photoUploadController.storeImages(selected);

        if (!JsfUtil.isValidationFailed()) {
            selected = null;            // Remove selection
            listOfListings = null;     // Invalidate listOfVisits to trigger re-query.
        }

        return "/userList/UserListings?faces-redirect=true";
    }

    //=======================
    // Create a New User Visit
    //=======================
    public void create() {
        persist(PersistAction.CREATE,"User Visit was Successfully Created!");
        /*
        If JsfUtil.isValidationFailed() returns FALSE, it means that the
        create operation was successful and that we can reset listOfVisits to null
        so that it will be recreated with the newly created user visit.
         */
        if (!JsfUtil.isValidationFailed()) {
            selected = null;            // Remove selection
            listOfListings = null;     // Invalidate listOfVisits to trigger re-query.
        }
    }

    //==========================
    // Update Selected User Visit
    //==========================
    // We don't update() user visits. The method is given for the sake of completeness.
    public void update() {
        persist(PersistAction.UPDATE,"User Visit was Successfully Updated!");
    }

    //==========================================
    // DELETE Selected visit from the Database
    //==========================================
    public void destroy() {
        /*
         The object reference of the visit to be deleted is stored in the instance variable 'selected'
         See the persist method below.
         */
        persist(PersistAction.DELETE, "Visit was Successfully Deleted!");

        if (!JsfUtil.isValidationFailed()) {
            // No Jakarta Faces validation error. The DELETE operation is successfully performed.
            selected = null;            // Remove selection
            listOfListings = null;     // Invalidate list of visits to trigger re-query.
        }
    }

    /*
     An enum (short for enumeration) is a special data type that represents a group of named constants.
     It is used to define a set of predefined values, making code more readable and maintainable.
     CREATE, UPDATE, and DELETE are enum values defined in JsfUtil.java
     */

    //=====================================================================
    // Perform CREATE, UPDATE (Edit), and DELETE Operations in the Database
    // <> persistAction defines CREATE, UPDATE (Edit) or DELETE operation
    // <> successMessage is displayed to inform the user about the result
    //=====================================================================
    private void persist(PersistAction persistAction, String successMessage) {

        if (selected != null) {
            try {
                if (persistAction != PersistAction.DELETE) {
                    /*
                     ---------------------------------------------------------
                     Perform CREATE or UPDATE (Edit) operation in the database
                     ---------------------------------------------------------
                     The edit(selected) method performs the SAVE (STORE) operation of the "selected"
                     object in the database regardless of whether the object is a newly
                     created object (CREATE) or an edited (updated) object (EDIT or UPDATE).
                    
                     ListingFacade inherits the edit(selected) method from the AbstractFacade class.
                     */
                    ListingFacade.edit(selected);
                } else {
                    /*
                     ----------------------------------------
                     Perform DELETE operation in the database
                     ----------------------------------------
                     The remove method performs the DELETE operation in the database.
                    
                     ListingFacade inherits the remove(selected) method from the AbstractFacade class.
                     */
                    ListingFacade.remove(selected);
                }
                JsfUtil.addSuccessMessage(successMessage);

            } catch (EJBException ex) {

                String msg = "";
                Throwable cause = ex.getCause();
                if (cause != null) {
                    msg = cause.getLocalizedMessage();
                }
                if (!msg.isEmpty()) {
                    JsfUtil.addErrorMessage(msg);
                } else {
                    JsfUtil.addErrorMessage(ex,"A Persistence Error Occurred!");
                }
            } catch (Exception ex) {
                Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, null, ex);
                JsfUtil.addErrorMessage(ex,"A Persistence Error Occurred!");
            }
        }
    }

}
