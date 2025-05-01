/*
 * Created by Andreas Paraskevopoulos on 2025.4.30
 * Copyright © 2025 Osman Balci. All rights reserved.
 * Created by Tejas Navada on 2025.4.23
 * Copyright © 2025 Tejas Navada. All rights reserved.
 */

package edu.vt.FacadeBeans;


import edu.vt.EntityBeans.Listing;

import edu.vt.EntityBeans.ListingImage;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

// @Stateless annotation implies that the conversational state with the client shall NOT be maintained.
@Stateless
public class ListingImageFacade extends AbstractFacade<ListingImage> {

    /*
    ---------------------------------------------------------------------------------------------
    The EntityManager is an API that enables database CRUD (Create Read Update Delete) operations
    and complex database searches. An EntityManager instance is created to manage entities
    that are defined by a persistence unit. The @PersistenceContext annotation below associates
    the entityManager instance with the persistence unitName identified below.
    ---------------------------------------------------------------------------------------------
     */
    @PersistenceContext(unitName = "MarketPlace-Team11PU")
    private EntityManager entityManager;

    // Obtain the object reference of the EntityManager instance in charge of
    // managing the entities in the persistence context identified above.
    @Override
    protected EntityManager getEntityManager() {
        return entityManager;
    }

    //====================================================================================
    // This constructor method invokes its parent AbstractFacade's constructor method,
    // which in turn initializes its entity class type T and entityClass instance variable.
    //=====================================================================================
    public ListingImageFacade() {
        super(ListingImage.class);
    }

    /*
     ************************
     *   Instance Methods   *
     ************************
     */

    //===========================================================================
    // Return the object reference of the ParkVisit object whose primary key is id
    //===========================================================================
    public ListingImage getParkVisit(int id) {
        return entityManager.find(ListingImage.class, id);
    }

    //======================================================================
    // Return a list of object references of ParkVisit objects that belong to
    // the User object whose database Primary Key = primaryKey
    //======================================================================
    public List<ListingImage> findListingPhotosByListingPrimaryKey(Integer primaryKey) {
        /*
        The following @NamedQuery definition is given in ListingImage entity class file:
        @NamedQuery(name = "ListingImage.findPhotosByListingDatabasePrimaryKey", query = "SELECT p FROM ListingImage p WHERE p.listingId    .id = :primaryKey")

        The following statement obtains the results from the named database query.
         */
        return entityManager.createNamedQuery("ListingImage.findPhotosByListingDatabasePrimaryKey")
                .setParameter("primaryKey", primaryKey)
                .getResultList();
    }


    //===================================================================================
    // Return a list of object references of UserFile objects whose name is file_name
    // It is assumed that file names are not unique and many files can have the same name
    //===================================================================================
    public List<ListingImage> findByFilename(String file_name) {
        /*
        The following @NamedQuery definition is given in UserFile entity class file:
        @NamedQuery(name = "UserFile.findByFilename", query = "SELECT u FROM UserFile u WHERE u.filename = :filename")

        The following statement obtains the results from the named database query.
         */
        return entityManager.createNamedQuery("ListingImage.findByFilename")
                .setParameter("filename", file_name)
                .getResultList();
    }

}
