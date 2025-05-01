/*
 * Created by Osman Balci and Chris Winfield on 2025.4.16
 * Copyright © 2025 Osman Balci and Chris Winfield. All rights reserved.
 */
package edu.vt.EntityBeans;

import edu.vt.globals.Constants;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

// The @Entity annotation designates this class as a Jakarta Persistence Entity POJO class representing the database table Listing.
@Entity

// Name of the database table represented
@Table(name = "Listing")

@NamedQueries({
    /*
    private User userId;    --> userId is the object reference of the User object.
    userId.id               --> User object's database primary key
     */
    @NamedQuery(name = "Listing.findAll", query = "SELECT u FROM Listing u")
        , @NamedQuery(name = "Listing.findUserFilesByUserId", query = "SELECT u FROM Listing u WHERE u.userId.id = :userId")
        , @NamedQuery(name = "Listing.findPublicListings", query = "SELECT u FROM Listing u WHERE u.isPublic")
        , @NamedQuery(name = "Listing.findListByCategory", query = "SELECT u from Listing u where u.isPublic and u.category in :category")
        , @NamedQuery(name = "Listing.findAllBrand", query = "SELECT DISTINCT u.brand FROM Listing u WHERE u.isPublic and u.brand IS NOT NULL ORDER BY u.brand ")
        , @NamedQuery(name = "Listing.findListsByBrand", query = "SELECT u from Listing u where u.isPublic and u.brand in :brand")
        , @NamedQuery(name = "Listing.findListsByPrice", query = "select u from Listing u where u.isPublic and u.price >= :minPrice and u.price < :maxPrice")
        , @NamedQuery(name = "Listing.findListsByDate", query = "Select u from Listing u where u.dateListed >= :minDate and u.dateListed <= :maxDate and u.isPublic")
        , @NamedQuery(name = "Listing.findSearchStringAll", query = "select u from Listing u where u.isPublic and (u.keywords like :keywords or u.itemName like :keywords or u.description like :keywords or u.brand like :keywords )")
        , @NamedQuery(name = "Listing.findSearchStringCategory", query = "select u from Listing u where u.isPublic and u.keywords in :keywords and u.category in :category")

})

public class Listing implements Serializable {
    /*
    ========================================================
    Instance variables representing the attributes (columns)
    of the database table Listing.

    CREATE TABLE Listing
    (
        id NOT NULL,
        FOREIGN KEY (user_id) REFERENCES User(id) ON DELETE CASCADE
    );
    ========================================================
     */
    @Serial
    private static final long serialVersionUID = 1L;

    // id INT UNSIGNED PRIMARY KEY AUTO_INCREMENT NOT NULL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;

    // name varchar(128) NOT NULL
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 128)
    @Column(name = "item_name")
    private String itemName;

    // description VARCHAR(3000) NOT NULL
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 3000)
    @Column(name = "description")
    private String description;

    // price DECIMAL(9,2) NOT NULL
    @Basic(optional = false)
    @NotNull
    @Column(name = "price", precision = 9, scale = 2)
    private BigDecimal price;


    // address1 VARCHAR(128) NOT NULL
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 128)
    @Column(name = "address1")
    private String address1;

    // address2 VARCHAR(128)
    @Size(max = 128)
    @Column(name = "address2")
    private String address2;

    // city VARCHAR(64) NOT NULL
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 64)
    @Column(name = "city")
    private String city;

    // state_name VARCHAR(32) NOT NULL
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 32)
    @Column(name = "state_name")
    private String stateName;

    // zipcode VARCHAR(10) NOT NULL
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 10)
    @Column(name = "zipcode")
    private String zipcode;

    // keywords VARCHAR(255) NOT NULL
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 255)
    @Column(name = "keywords")
    private String keywords;

    // brand VARCHAR(128) NOT NULL
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 128)
    @Column(name = "brand")
    private String brand;

    // brand VARCHAR(128) NOT NULL
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 32)
    @Column(name = "category")
    private String category;

    // date_listed DATE NOT NULL
    // date_listed is of SQL date type and is always recorded
    // in the database as YYYY-MM-DD so that it is sortable
    @Basic(optional = false)
    @NotNull
    @Column(name = "date_listed")
    private Date dateListed;

    // user_id INT UNSIGNED NOT NULL,
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @ManyToOne
    private User userId;

    // id INT UNSIGNED PRIMARY KEY AUTO_INCREMENT NOT NULL
    @Basic(optional = false)
    @NotNull
    @Column(name = "public")
    private Boolean isPublic;



    //====================
    // Constructor Methods
    //====================
    public Listing() {
    }

    public Listing(String description, User id) {
        this.description = description;
        userId = id;
    }

    /*
     *********************************
     *   Getter and Setter Methods   *
     *********************************
     */
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public User getUserId() {
        return userId;
    }

    public void setUserId(User userId) {
        this.userId = userId;
    }

    public String getAddress1() {
        return address1;
    }

    public void setAddress1(String address1) {
        this.address1 = address1;
    }

    public String getAddress2() {
        return address2;
    }

    public void setAddress2(String address2) {
        this.address2 = address2;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getStateName() {
        return stateName;
    }

    public void setStateName(String stateName) {
        this.stateName = stateName;
    }

    public String getZipcode() {
        return zipcode;
    }

    public void setZipcode(String zipcode) {
        this.zipcode = zipcode;
    }

    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public Date getDateListed() {
        return dateListed;
    }

    public void setDateListed(Date dateListed) {
        this.dateListed = dateListed;
    }


    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Boolean getPublic() {
        return isPublic;
    }

    public void setPublic(Boolean aPublic) {
        this.isPublic = aPublic;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }



    /*
     ****************************************
     *   Instance Methods Used Internally   *
     ****************************************
     */

    // Generate and return a hash code value for the object with database primary key id
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    /*
     Checks if the Listing object identified by 'object' is the same as the Listing object identified by 'id'
     Parameter object = Listing object identified by 'object'
     Returns True if the Listing 'object' and 'id' are the same; otherwise, return False
     */
    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Listing other)) {
            return false;
        }
        return (this.id != null || other.id == null) && (this.id == null || this.id.equals(other.id));
    }

    // Return String representation of database primary key id
    @Override
    public String toString() {
        return id.toString();
    }

}
