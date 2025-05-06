/*
 * Created by Osman Balci and Chris Winfield on 2025.4.7
 * Copyright © 2025 Osman Balci and Chris Winfield. All rights reserved.
 */
package edu.vt.controllers;

import edu.vt.EntityBeans.Listing;
import edu.vt.EntityBeans.ListingImage;
import edu.vt.EntityBeans.User;
import edu.vt.EntityBeans.UserPhoto;
import edu.vt.FacadeBeans.ListingFacade;
import edu.vt.FacadeBeans.ListingImageFacade;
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
import org.primefaces.model.map.LatLng;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("publicListingController")
@SessionScoped
public class PublicListingController implements Serializable {
    /*
    ===============================
    Instance Variables (Properties)
    ===============================
     */
    private List<Listing> listOfListings = null;
    private Listing selected;
    private List<Listing> myCart = new ArrayList<>();
    private String[] categories = Constants.CATEGORIES;

    private String filterCategory = "all";
    private String filterBrand;
    private double filterPriceMin = Double.MIN_VALUE;
    private double filterPriceMax = Double.MAX_VALUE;
    private double maxDistance  = Double.MAX_VALUE;
    private Date filterDateFirst;
    private Date filterDateLast;



    // searchItems = List of object references of video objects found in the search
    private List<Listing> searchItems = null;

     private String searchCategory;

    // searchString contains the character string the user entered for searching under the selected searchCategory
    private String searchString;


    /*
    The @EJB annotation directs the EJB Container Manager to inject (store) the object reference of the
    ListingFacade bean into the instance variable 'publicVideoFacade' after it is instantiated at runtime.
     */
    @EJB
    private ListingFacade listingFacade;
    @EJB
    private ListingImageFacade listingPhotoFacade;


    @Inject 
    EmailController emailController;

    @Inject
    private MapController mapController;

    /*
    =========================
    Getter and Setter Methods
    =========================
     */
    public List<Listing> getListOfListings() {
        listOfListings = listingFacade.findPublicListings();

        // Sort the listOfListings objects with respect to video title property in alphabetical order
        listOfListings.sort(Comparator.comparing(Listing::getKeywords));
        return listOfListings;
    }

    public Listing getSelected() {
        return selected;
    }

    public void setSelected(Listing selected) {
        this.selected = selected;
    }


    public List<Listing> getSearchItems()
    {
        getListOfListings();
        if (searchItems == null) {
            searchItems = listingFacade.findPublicListings();

            // Sort the listOfListings objects with respect to video title property in alphabetical order
            searchItems.sort(Comparator.comparing(Listing::getKeywords));
        }

        return searchItems;
    }

    public void setSearchItems(List<Listing> searchItems) {
        this.searchItems = searchItems;
    }

    public String getSearchCategory() {
        return searchCategory;
    }

    public void setSearchCategory(String searchCategory) {
        this.searchCategory = searchCategory;
    }

    public String getSearchString() {
        return searchString;
    }

    public void setSearchString(String searchString) {
        this.searchString = searchString;
    }


    public String[] getCategories() {
        return categories;
    }

    public void setFilterCategory(String filterCategory) {
        this.filterCategory = filterCategory;
    }
    public String getFilterCategory() {
        return filterCategory;
    }

    public void setFilterBrand(String filterBrand) {
        this.filterBrand = filterBrand;
    }
    public String getFilterBrand() {
        return filterBrand;
    }

    public void setFilterPriceMin(double filterPriceMin) {
        this.filterPriceMin = filterPriceMin;
    }
    public void setFilterPriceMax(double filterPriceMax) {
        this.filterPriceMax = filterPriceMax;
    }

    public double getFilterPriceMin() {
        return filterPriceMin;
    }

    public double getFilterPriceMax() {
        return filterPriceMax;
    }

    public double getMaxDistance() {
        return maxDistance;
    }

    public void setMaxDistance(double maxDistance) {
        this.maxDistance = maxDistance;
    }

    public Date getFilterDateFirst() {
        return filterDateFirst;
    }
    public void setFilterDateFirst(Date filterDateFirst) {
        this.filterDateFirst = filterDateFirst;
    }

    public Date getFilterDateLast() {
        return filterDateLast;
    }
    public void setFilterDateLast(Date filterDateLast) {
        this.filterDateLast = filterDateLast;
    }




    /*
    ================
    Instance Methods
    ================
    */

    /*
     **************************************
     *   Unselect Selected Listing Object   *
     **************************************
     */
    public void unselect() {
        selected = null;
    }

    /*
     *************************************
     *   Cancel and Display List.xhtml   *
     *************************************
     */
    public String cancel() {
        // Unselect previously selected video object if any
        selected = null;
        return "/publicList/DataView?faces-redirect=true";
    }




    /*
    *****************************
    Prepare to Create a New Listing
    *****************************
    */
    public Listing prepareCreate() {
        /*
        Instantiate a new Listing object and store its object reference into
        instance variable 'selected'. The Listing class is defined in Listing.java
         */
        selected = new Listing();
        return selected;
    }

    /*
    An enum is a special Java type used to define a group of constants.
    The constants CREATE, DELETE and UPDATE are defined as follows in JsfUtil.java

            public enum PersistAction {
                CREATE,
                DELETE,
                UPDATE
            }
     */

    /*
    **********************************
    CREATE a New Listing in the Database
    **********************************
     */
    public void create() {
        Methods.preserveMessages();

        persist(PersistAction.CREATE,"Listing was Successfully Created!");

        if (!JsfUtil.isValidationFailed()) {
            // No JSF validation error. The CREATE operation is successfully performed.
            selected = null;        // Remove selection
            listOfListings = null;    // Invalidate listOfListings to trigger re-query.
        }
    }

    /*
    *************************************
    UPDATE Selected Listing in the Database
    *************************************
     */
    public void update() {
        Methods.preserveMessages();

        persist(PersistAction.UPDATE,"Listing was Successfully Updated!");

        if (!JsfUtil.isValidationFailed()) {
            // No JSF validation error. The UPDATE operation is successfully performed.
            selected = null;        // Remove selection
            listOfListings = null;    // Invalidate listOfListings to trigger re-query.
        }
    }

    /*
    ***************************************
    DELETE Selected Listing from the Database
    ***************************************
     */
    public void destroy() {
        Methods.preserveMessages();

        persist(PersistAction.DELETE,"Listing was Successfully Deleted!");

        if (!JsfUtil.isValidationFailed()) {
            // No JSF validation error. The DELETE operation is successfully performed.
            selected = null;        // Remove selection
            listOfListings = null;    // Invalidate listOfListings to trigger re-query.
        }
    }

    /*
     **********************************************************************************************
     *   Perform CREATE, UPDATE (EDIT), and DELETE (DESTROY, REMOVE) Operations in the Database   *
     **********************************************************************************************
     */
    /**
     * @param persistAction refers to CREATE, UPDATE (Edit) or DELETE action
     * @param successMessage displayed to inform the user about the result
     */
    private void persist(PersistAction persistAction, String successMessage) {
        if (selected != null) {
            try {
                if (persistAction != PersistAction.DELETE) {
                    /*
                     -------------------------------------------------
                     Perform CREATE or EDIT operation in the database.
                     -------------------------------------------------
                     The edit(selected) method performs the SAVE (STORE) operation of the "selected"
                     object in the database regardless of whether the object is a newly
                     created object (CREATE) or an edited (updated) object (EDIT or UPDATE).
                    
                     ListingFacade inherits the edit(selected) method from the AbstractFacade class.
                     */
                    listingFacade.edit(selected);
                } else {
                    /*
                     -----------------------------------------
                     Perform DELETE operation in the database.
                     -----------------------------------------
                     The remove(selected) method performs the DELETE operation of the "selected"
                     object in the database.
                    
                     ListingFacade inherits the remove(selected) method from the AbstractFacade class.
                     */
                    listingFacade.remove(selected);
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
                    JsfUtil.addErrorMessage(ex,"A persistence error occurred.");
                }
            } catch (Exception ex) {
                Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, null, ex);
                JsfUtil.addErrorMessage(ex,"A persistence error occurred.");
            }
        }
    }





    public String[] listingPhotos(Integer listingId) {
        /*
        "user", the object reference of the signed-in user, was put into the SessionMap
        in the initializeSessionMap() method of LoginManager upon user's sign in.
         */


        // Obtain only those files from the database that belong to the signed-in user
        String [] listOfListingPhotos = listingPhotoFacade.findListingPhotosByListingPrimaryKey(listingId).stream().map(ListingImage::getFileUri).toArray(String[]::new);

        if(listOfListingPhotos.length <= 0){
            return new String[]{Constants.FILES_URI + "defaultListingPhoto.jpg"};
        }


        return listOfListingPhotos;
    }

    public double getTotal(){
        return myCart.stream().map(Listing::getPrice).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add).doubleValue();
    }

    public void addToCart(Listing listing) {

        Methods.preserveMessages();

        myCart.add(listing);

        JsfUtil.addSuccessMessage("Listing was successfully Added to Cart!");


    }

    public List<Listing> getMyCart() {

        return myCart;
    }

    public String getListImage(Listing listing) {
        List<ListingImage> photos = listingPhotoFacade.findListingPhotosByListingPrimaryKey(listing.getId());

        if (photos == null || photos.isEmpty()) {
            return Constants.FILES_URI + "defaultListingPhoto.jpg";
        }

        return photos.get(0).getFileUri();
    }


    public void resetFilter() {
        filterCategory = "all";
        filterBrand = null;
        filterPriceMin = Double.MIN_VALUE;
        filterPriceMax = Double.MAX_VALUE;
        maxDistance = Double.MAX_VALUE;
        filterDateFirst = null;
        filterDateLast = null;

        listOfListings = listingFacade.findPublicListings();
        searchItems = listOfListings;
    }

    public void refreshFilter() {
        System.out.print(filterCategory);
        System.out.println("inside refreshFilter");
        List<Listing> allListings = listingFacade.findPublicListings();

        if (filterCategory != null && !filterCategory.isEmpty() && !filterCategory.equals("all")) {
            allListings.removeIf(l -> !filterCategory.equals(l.getCategory()));
        }

        if (filterBrand != null && !filterBrand.isEmpty()) {
            allListings.removeIf(l -> !filterBrand.equals(l.getBrand()));
        }


        allListings.removeIf(l -> {
            BigDecimal price = l.getPrice();
            return price == null ||
                    price.compareTo(BigDecimal.valueOf(filterPriceMin)) < 0 ||
                    price.compareTo(BigDecimal.valueOf(filterPriceMax)) > 0;
        });

        searchItems = allListings;
    }

    public List<String> getBrands() {
        return listingFacade.findAllBrand();
    }

    // Made function from ChatGPT: Calculating two place
    public double calculateDistanceKm(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat/2) * Math.sin(dLat/2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon/2) * Math.sin(dLon/2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
        return R * c;
    }

    public void filterByDistance() throws Exception {
        List<Listing> allListings = listingFacade.findPublicListings();
        List<Listing> filtered = new ArrayList<>();
        double userLng = mapController.getCenter().getLng();
        double userLat = mapController.getCenter().getLat();

        for (Listing listing : allListings) {
            String fullAddress = getFullAddress(listing);
            LatLng latLng = mapController.geocodeAddress(fullAddress);

            if (latLng != null) {
                double distance = calculateDistanceKm(userLat, userLng, latLng.getLat(), latLng.getLng());
                if (distance <= maxDistance) {
                    filtered.add(listing);
                }
            }
        }

        searchItems = filtered;
    }

    public String getFullAddress(Listing listing) {
        StringBuilder adress = new StringBuilder();
        if (listing.getAddress1() != null && !listing.getAddress1().isEmpty()) {
            adress.append(listing.getAddress1()).append(", ");
        }
        if (listing.getAddress2() != null && !listing.getAddress2().isEmpty()) {
            adress.append(listing.getAddress2()).append(", ");
        }
        if (listing.getCity() != null && !listing.getCity().isEmpty()) {
            adress.append(listing.getCity()).append(", ");
        }
        if (listing.getStateName() != null && !listing.getStateName().isEmpty()) {
            adress.append(listing.getStateName()).append(" ");
        }
        if (listing.getZipcode() != null && !listing.getZipcode().isEmpty()) {
            adress.append(listing.getZipcode());
        }

        return adress.toString().trim();
    }

    public void filterDate(){
        if(filterDateFirst == null || filterDateLast == null){
            listOfListings = listingFacade.findPublicListings();
        }
        searchItems = listingFacade.findListingsByDate(filterDateFirst, filterDateLast);
    }

    public String goToSendOffer() {
        Map<String, Object> sessionMap = FacesContext.getCurrentInstance().getExternalContext().getSessionMap();
        User signedInUser = (User) sessionMap.get("user");

        emailController.setEmailTo(selected.getUserId().getEmail());
        emailController.setEmailSubject("New MarketPlace offer from " + signedInUser.getFirstName() + " " + signedInUser.getLastName() + " for " + selected.getItemName());
        emailController.setEmailCc(signedInUser.getEmail());
        emailController.setEmailBody("Hello I am interested in buying your " + selected.getItemName() + " please contact me at " + signedInUser.getEmail());

        return "/publicList/SendOfferEmail?faces-redirect=true";
    }


}
