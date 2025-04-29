/*
 * Created by Osman Balci on 2025.2.7
 * Copyright © 2025 Osman Balci. All rights reserved.
 */
package edu.vt.controllers;

import edu.vt.EntityBeans.Review;
import edu.vt.FacadeBeans.ReviewFacade;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.primefaces.event.ItemSelectEvent;
import software.xdev.chartjs.model.charts.BarChart;
import software.xdev.chartjs.model.color.RGBAColor;
import software.xdev.chartjs.model.data.BarData;
import software.xdev.chartjs.model.dataset.BarDataset;
import software.xdev.chartjs.model.enums.IndexAxis;
import software.xdev.chartjs.model.options.BarOptions;
import software.xdev.chartjs.model.options.Plugins;
import software.xdev.chartjs.model.options.Title;
import software.xdev.chartjs.model.options.scale.Scales;
import software.xdev.chartjs.model.options.scale.cartesian.CartesianScaleOptions;
import software.xdev.chartjs.model.options.scale.cartesian.CartesianTickOptions;

import java.io.Serializable;
import java.util.Arrays;
import java.util.List;

/*
---------------------------------------------------------------------------
The @Named (jakarta.inject.Named) annotation indicates that the objects
instantiated from this class will be managed by the Contexts and Dependency
Injection (CDI) container. The name "chartController" is used
within Expression Language (EL) expressions in Jakarta Faces (XHTML)
facelets pages to access the properties and invoke methods of this class.
---------------------------------------------------------------------------
 */
@Named("chartController")

/*
The @SessionScoped annotation preserves the values of the chartController
object's instance variables across multiple HTTP request-response cycles
as long as the user's established HTTP session is alive.
 */
@SessionScoped

/*
-----------------------------------------------------------------------------
Marking the chartController class as "implements Serializable" implies
that instances of the class can be automatically serialized and deserialized.

Serialization is the process of converting a class instance (object)
from memory into a suitable format for storage in a file or memory buffer,
or for transmission across a network connection link.

Deserialization is the process of recreating a class instance (object)
in memory from the format under which it was stored.
-----------------------------------------------------------------------------
 */
public class ChartController implements Serializable {
    /*
     ***************************************
     *   Instance Variables (Properties)   *
     ***************************************
     */
    private String histoModel;

    /*
    The @Inject annotation directs the CDI Container Manager to inject (store) the
    object reference of the CDI container-managed PickListController bean into the
    instance variable 'pickListController' after it is instantiated at runtime.
     */
    @Inject
    ReviewController reviewController;

    /*
    The @EJB annotation directs the EJB Container Manager to inject (store) the
    object reference of the CountryFacade bean into the instance variable
    'countryFacade' after it is instantiated at runtime.
     */
    @EJB
    private ReviewFacade reviewFacade;

    /*
     *********************************
     *   Getter and Setter Methods   *
     *********************************
     */

    public String getHistoModel() {
        return histoModel;
    }

    public void setHistoModel(String histoModel) {
        this.histoModel = histoModel;
    }

    /*
     ************************
     *   Instance Methods   *
     ************************
     */

    //---------------------------------------------------------------------------------
    //  This method is required to provide user interactivity with the displayed chart.
    //  The user can mouse over or click a chart item to obtain information about it.
    //---------------------------------------------------------------------------------
    public void itemSelect(ItemSelectEvent event) {
        FacesMessage msg = new FacesMessage(FacesMessage.SEVERITY_INFO, "Item selected",
                "Value: " + event.getData()
                        + ", Item Index: " + event.getItemIndex()
                        + ", DataSet Index:" + event.getDataSetIndex());

        FacesContext.getCurrentInstance().addMessage(null, msg);
    }

    //=============================================================================
    // Create a Bar Chart showing Populations and Total Areas of Selected Countries
    //=============================================================================
    public void createReviewsHistogramChart() {

        // Obtain the list of selected country names
        List<Review> listOfReviews = reviewController.getListOfReviews();


        int numOfReviews = listOfReviews.size();

        Integer[] reviewRating = new Integer[5];
        Arrays.fill(reviewRating, 0);
        for (Review review : listOfReviews) {
            reviewRating[review.getRating()-1]++;
        }

        histoModel = new BarChart()
                .setData(new BarData()
                        .addDataset(new BarDataset()
                                .setData(reviewRating)   // Set Y-axis values for Dataset 1
                                .setLabel("Number of Reviews")
                                .setBackgroundColor(new RGBAColor(144, 238, 144))
                                .setBorderColor(new RGBAColor(144, 238, 144))
                                .setBorderWidth(1))
                        .setLabels("1","2","3","4","5")   // Set X-axis values for both dataset 1 and 2
                )
                .setOptions(new BarOptions()
                        .setResponsive(true)        // Enable chart to scale down to fit on a smartphone screen
                        .setMaintainAspectRatio(false)
                        .setIndexAxis(IndexAxis.X)
                        .setScales(new Scales().addScale(Scales.ScaleAxis.Y, new CartesianScaleOptions()
                                .setStacked(false)

                                .setTicks(new CartesianTickOptions()
                                        .setAutoSkip(true)
                                        .setMirror(true)))
                        )
                        .setPlugins(new Plugins()
                                .setTitle(new Title()
                                        .setDisplay(true)
                                        .setText("Seller Reviews Chart")))    // Set Chart Title
                )
                .toJson();
                // Convert the created chart barModel to JSON format so that
                // barModel can be sent to the JSF page as a String
    }

}
