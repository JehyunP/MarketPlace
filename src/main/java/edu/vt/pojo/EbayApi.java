/*
 * Created by Osman Balci and Team 11 on 2025.2.7
 * Copyright © 2025 Osman Balci and Team 11. All rights reserved.
 */

package edu.vt.pojo;

public class EbayApi {
    /*
     ***************************************
     *   Instance Variables (Properties)   *
     ***************************************
     */

    private String name;
    private String url;
    private String imgUrl;
    private Double price;
    private Double sellerRating;
    /*
     *********************************
     *   Getter and Setter Methods   *
     *********************************
     */
    public EbayApi(String name, String url, String imgUrl, Double price, Double sellerRating) {
        this.name = name;
        this.url = url;
        this.imgUrl = imgUrl;
        this.price = price;
        this.sellerRating = sellerRating;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getUrl() {
        return url;
    }
    public void setUrl(String url) {
        this.url = url;
    }
    public String getImgUrl() {
        return imgUrl;
    }
    public void setImgUrl(String imgUrl) {
        this.imgUrl = imgUrl;
    }
    public Double getPrice() {
        return price;
    }
    public void setPrice(Double price) {
        this.price = price;
    }
    public Double getSellerRating() {
        return sellerRating;
    }
    public void setSellerRating(Double sellerRating) {
        this.sellerRating = sellerRating;
    }

}
