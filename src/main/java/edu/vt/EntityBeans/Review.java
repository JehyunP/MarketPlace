/*
 * Created by Walter Pereira Cruz on 2025.4.21
 * Copyright © 2025 Walter Pereira Cruz. All rights reserved.
 */
package edu.vt.EntityBeans;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Entity

// Name of the database table represented
@Table(name = "Review")

@NamedQueries({
    /*
    private User userId;    --> userId is the object reference of the User object.
    userId.id               --> User object's database primary key
     */
        @NamedQuery(name = "Review.findAll", query = "SELECT u FROM Review u")
        , @NamedQuery(name = "Review.findReviewsBySellerId", query = "SELECT u FROM Review u WHERE u.sellerId.id = :sellerId")
        , @NamedQuery(name = "Review.findReviewsByUserId", query = "SELECT u FROM Review u WHERE u.userId.id = :userId")
})

public class Review implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    // id INT UNSIGNED PRIMARY KEY AUTO_INCREMENT NOT NULL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;

    // description VARCHAR(3000) NOT NULL
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 3000)
    @Column(name = "description")
    private String description;

    // price DECIMAL(9,2) NOT NULL
    @Basic(optional = false)
    @NotNull
    @Column(name = "rating")
    private Integer rating;


    // user_id INT UNSIGNED NOT NULL,
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @ManyToOne
    private User userId;

    // user_id INT UNSIGNED NOT NULL,
    @JoinColumn(name = "seller_id", referencedColumnName = "id")
    @ManyToOne
    private User sellerId;

    public Review() {}
    public Review(Integer rating, String description,User userid, User sellerId) {
        this.rating = rating;
        this.description = description;
        this.userId = userid;
        this.sellerId = sellerId;
    }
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
    public Integer getRating() {
        return rating;
    }
    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public User getUserId() {
        return userId;
    }
    public void setUserId(User userId) {
        this.userId = userId;
    }
    public User getSellerId() {
        return sellerId;
    }
    public void setSellerId(User sellerId) {
        this.sellerId = sellerId;
    }
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    /*
     Checks if the Review object identified by 'object' is the same as the Listing object identified by 'id'
     Parameter object = Review object identified by 'object'
     Returns True if the Review 'object' and 'id' are the same; otherwise, return False
     */
    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Review other)) {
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
