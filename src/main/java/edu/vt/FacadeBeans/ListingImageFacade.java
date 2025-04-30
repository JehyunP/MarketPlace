/*
 * Created by Andreas Paraskevopoulos on 2025.4.30
 * Copyright © 2025 Osman Balci. All rights reserved.
 */

package edu.vt.FacadeBeans;

import edu.vt.EntityBeans.Listing;
import edu.vt.EntityBeans.ListingImage;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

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

    //======================================================================
    // Return a list of object references of Listing objects that belong to
    // the User object whose database Primary Key = primaryKey
    //======================================================================
    public List<Listing> findUserFilesByListingPrimaryKey(Integer primaryKey) {
        /*
        The following @NamedQuery definition is given in Listing entity class file:
        @NamedQuery(name = "Listing.findUserFilesByUserId", query = "SELECT u FROM Listing u WHERE u.userId.id = :userId")

        The following statement obtains the results from the named database query.
         */
        return entityManager.createNamedQuery("ListingImage.findPhotosByListingPrimaryKey")
                .setParameter("primaryKey", primaryKey)
                .getResultList();
    }

    public List<ListingImage> findByFilename(String filename) {

        return (List<ListingImage>)entityManager.createNamedQuery("ListingImage.findByFilename")
                .setParameter("filename", filename)
                .getResultList();
    }


}
