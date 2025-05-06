/*
 * Created by Osman Balci and Team 11 on 2025.2.7
 * Copyright © 2025 Osman Balci and Team 11. All rights reserved.
 */
package edu.vt.EntityBeans;

import edu.vt.globals.Constants;

import java.io.Serial;
import java.io.Serializable;
import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQueries;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// The @Entity annotation designates this class as a Jakarta Persistence Entity POJO class representing the database table ParkVisitPhoto.
@Entity

// Name of the database table represented
@Table(name = "ListingImage")

@NamedQueries({
    /*
    private User userId;    --> userId is the object reference of the User object.
    userId.id               --> User object's database primary key
     */
        @NamedQuery(name = "ListingImage.findPhotosByListingDatabasePrimaryKey", query = "SELECT p FROM ListingImage p WHERE p.listingId.id = :primaryKey")
        , @NamedQuery(name = "ListingImage.findAll", query = "SELECT u FROM ListingImage u")
        , @NamedQuery(name = "ListingImage.findByFilename", query = "SELECT u FROM ListingImage u WHERE u.photoFilename = :filename")
        , @NamedQuery(name = "ListingImage.findById", query = "SELECT u FROM ListingImage u WHERE u.id = :id")
})

public class ListingImage implements Serializable {
    /*
    ========================================================
    Instance variables representing the attributes (columns)
    of the database table ParkVisitPhoto.

    CREATE TABLE ListingImage
(
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    extension ENUM('jpeg', 'jpg', 'png', 'gif') NOT NULL,
    photo_filename VARCHAR(255) NOT NULL,
    listing_id INT UNSIGNED NOT NULL,
    FOREIGN KEY (listing_id) REFERENCES Listing(id) ON DELETE CASCADE,
    PRIMARY KEY (id)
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

    // user_id INT UNSIGNED NOT NULL,
    @JoinColumn(name = "listing_id", referencedColumnName = "id")
    @ManyToOne
    private Listing listingId;

    //====================
    // Constructor Methods
    //====================
    public ListingImage() {
    }

    public ListingImage(String filename, String extension, Listing id) {
        this.photoFilename = filename;
        this.extension = extension;
        this.listingId = id;
    }
    // Called from ParkVisitPhotoController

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

    public Listing getListingId() {
        return listingId;
    }

    public void setListingId(Listing listingId) {
        this.listingId = listingId;
    }
    /*
     ************************
     *   Instance Methods   *
     ************************
     */

    /*
    User's profile photo image file is named as "userId.fileExtension", e.g., 5.jpeg for user with id 5.
    Since the user can have only one profile photo, this makes sense.
     */


    /*
    --------------------------------------------------------------------------------
    The thumbnail photo image size is set to 200x200px in Constants.java as follows:
    public static final Integer THUMBNAIL_SIZE = 200;

    If the user uploads a large photo file, we will scale it down to THUMBNAIL_SIZE
    and use it so that the size is reasonable for performance reasons.

    The photo image scaling is properly done by using the imgscalr-lib-4.2.jar file.

    The thumbnail file is named as "userId_thumbnail.fileExtension",
    e.g., 5_thumbnail.jpeg for user with id 5.
    --------------------------------------------------------------------------------
     */

    public String getPhotoFilePath() {
        return Constants.FILES_ABSOLUTE_PATH + getPhotoFilename();
    }

    public String getFileUri() {
        return Constants.FILES_URI + getPhotoFilename();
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
     Checks if the ParkVisitPhoto object identified by 'object' is the same as the ParkVisitPhoto object identified by 'id'
     Parameter object = ParkVisitPhoto object identified by 'object'
     Returns True if the ParkVisitPhoto 'object' and 'id' are the same; otherwise, return False
     */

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
