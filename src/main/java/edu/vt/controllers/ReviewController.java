/*
 * Created by Walter Pereira Cruz on 2025.4.28
 * Copyright © 2025 Walter Pereira Cruz. All rights reserved.
 */
package edu.vt.controllers;


import edu.vt.EntityBeans.Review;

import edu.vt.FacadeBeans.ReviewFacade;
import edu.vt.controllers.util.JsfUtil;
import edu.vt.globals.Methods;
import jakarta.ejb.EJB;
import jakarta.ejb.EJBException;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Named("reviewController")
@SessionScoped
public class ReviewController implements Serializable {

    private List<Review> listOfReviews;

    private Review selected;

    @Inject
    private ChartController chartController;


    @EJB
    private ReviewFacade reviewFacade;

    @Inject
    private UserController userController;

    public String tabHeader(Review review) {
        String photoUrl = userController.reviewerPhoto(review.getUserId());
        String name = review.getUserId().getFirstName();
        Integer rating = review.getRating();

        //StringBuilder stars = new StringBuilder();
        String sb = "<i class='fa fa-star' aria-hidden='true' style='margin:0 1px;'></i>".repeat(Math.max(0, rating)) +
                "<i class='fa-regular fa-star' aria-hidden='true' style='margin:0 1px;'></i>".repeat(Math.max(0, 5 - rating));

        return
                "<img src='" + photoUrl + "' class='smallProfilePhoto' "
                    + "     style='vertical-align:middle;margin-right:5px;'/>"
                    + name
                    + " "   // non-breaking space
                    + sb;
    }

    public List<Review> getListOfReviews() {
        if (listOfReviews == null) {
            listOfReviews = reviewFacade.findReviewBySeller(userController.getSelectProfile().getId());

            // Sort the listOfListings objects with respect to video title property in alphabetical order
            listOfReviews.sort(Comparator.comparing(Review::getId));
        }

        return listOfReviews;
    }

    public Double getAverageRating() {
        if (listOfReviews == null) {
            listOfReviews = reviewFacade.findReviewBySeller(userController.getSelectProfile().getId());
        }
        if(listOfReviews.isEmpty()){
            return 0.0;
        }
        Double res = 0.0;
        // calculate average rating
        for (Review review : listOfReviews) {
            res += review.getRating();
        }
        res /= listOfReviews.size();
        return res;
    }

    public Review getSelected() {
        return selected;
    }
    public void setSelected(Review selected) {
        this.selected = selected;
    }


    /*
    *****************************
    Prepare to Create a New Review
    *****************************
    */
    public Review prepareCreate() {
        /*
        Instantiate a new Listing object and store its object reference into
        instance variable 'selected'. The Listing class is defined in Listing.java
         */
        selected = new Review();
        return selected;
    }

    public String create() {
        Methods.preserveMessages();
        selected.setSellerId(userController.getSelectProfile());
        selected.setUserId(userController.getSignedInUser());

        persist(JsfUtil.PersistAction.CREATE,"Review was Successfully Created!");


        if (!JsfUtil.isValidationFailed()) {
            // No JSF validation error. The CREATE operation is successfully performed.
            selected = null;        // Remove selection
            listOfReviews = null;    // Invalidate listOfListings to trigger re-query.
        }

        chartController.createReviewsHistogramChart();
        return "/review/sellerPage?faces-redirect=true";
    }

    public String cancel() {
        // Unselect previously selected video object if any
        selected = null;
        return "/review/sellerPage?faces-redirect=true";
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
    private void persist(JsfUtil.PersistAction persistAction, String successMessage) {
        if (selected != null) {
            try {
                if (persistAction != JsfUtil.PersistAction.DELETE) {
                    /*
                     -------------------------------------------------
                     Perform CREATE or EDIT operation in the database.
                     -------------------------------------------------
                     The edit(selected) method performs the SAVE (STORE) operation of the "selected"
                     object in the database regardless of whether the object is a newly
                     created object (CREATE) or an edited (updated) object (EDIT or UPDATE).

                     ListingFacade inherits the edit(selected) method from the AbstractFacade class.
                     */
                    reviewFacade.edit(selected);
                } else {
                    /*
                     -----------------------------------------
                     Perform DELETE operation in the database.
                     -----------------------------------------
                     The remove(selected) method performs the DELETE operation of the "selected"
                     object in the database.

                     ListingFacade inherits the remove(selected) method from the AbstractFacade class.
                     */
                    reviewFacade.remove(selected);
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
}
