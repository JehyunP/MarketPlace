/*
 * Created by Osman Balci and Team 11 on 2025.2.7
 * Copyright © 2025 Osman Balci and Team 11. All rights reserved.
 */
package edu.vt.controllers;


import edu.vt.globals.Constants;
import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;

import java.io.Serializable;

@Named("dataController")
@SessionScoped

/*
 -----------------------------------------
 This class is for controlling data of seller's items
 */
public class DataController implements Serializable {
    private String[] categories = Constants.CATEGORIES;
    private String selctedCategory;
    private String searchString;

    // Location information -> default: User info



    // Getter and Setter Methods
    public String[] getCategories() {
        return categories;
    }

    public void setCategories(String[] categories) {
        this.categories = categories;
    }

    public String getSelctedCategory() {
        return selctedCategory;
    }

    public void setSelctedCategory(String selctedCategory) {
        this.selctedCategory = selctedCategory;
    }

    public String getSearchString() {
        return searchString;
    }

    public void setSearchString(String searchString) {
        this.searchString = searchString;
    }


    // Instance Methods
    public String performSearch() {
        return "";
    }
}
