/*
 * Created by Andreas Paraskevopoulos on 2025.4.30
 * Copyright © 2025 Osman Balci. All rights reserved.
 */

package edu.vt.EntityBeans;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.io.Serializable;

@Entity
@Table(name = "ListingImage")
@NamedQueries({
        @NamedQuery(name = "ListingImage.findPhotosByListingPrimaryKey", query = "SELECT p FROM ListingImage p WHERE p.listing.id = :primaryKey"),
        @NamedQuery(name = "ListingImage.findByFilename", query = "SELECT p FROM ListingImage p WHERE p.photoFilename = :filename")
})
public class ListingImage implements Serializable {

    // id INT UNSIGNED AUTO_INCREMENT NOT NULL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Basic(optional = false)
    @Column(name = "id")
    private Integer id;

    // extension ENUM('jpeg', 'jpg', 'png', 'gif') NOT NULL
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 5)
    @Column(name = "extension")
    private String extension;

    // photo_filename VARCHAR(255) NOT NULL
    @Basic(optional = false)
    @NotNull
    @Size(min = 1, max = 255)
    @Column(name = "photo_filename")
    private String photoFilename;

    // listing_id (FK to Listing)
    @JoinColumn(name = "listing_id", referencedColumnName = "id")
    @ManyToOne
    private Listing listing;

    public ListingImage(String photoFilename, String extension, Listing listing) {
        this.photoFilename = photoFilename;
        this.extension = extension;
        this.listing = listing;
    }

    public ListingImage() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getExtension() {
        return extension;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public String getPhotoFilename() {
        return photoFilename;
    }

    public void setPhotoFilename(String photoFilename) {
        this.photoFilename = photoFilename;
    }

    public Listing getListing() {
        return listing;
    }

    public void setListing(Listing listing) {
        this.listing = listing;
    }

    // Generate and return a hash code value for the object with database primary key id
    @Override
    public int hashCode() {
        int hash = 0;
        hash += (id != null ? id.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof ListingImage other)) {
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
