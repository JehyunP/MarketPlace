/*
 * Created by Osman Balci and Chris Winfield on 2025.4.16
 * Copyright © 2025 Osman Balci and Chris Winfield. All rights reserved.
 */
package edu.vt.FacadeBeans;

import edu.vt.EntityBeans.Listing;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;

// @Stateless annotation implies that the conversational state with the client shall NOT be maintained.
@Stateless
public class ListingFacade extends AbstractFacade<Listing> {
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
    public ListingFacade() {
        super(Listing.class);
    }

    //======================================================================
    // Return a list of object references of Listing objects that belong to
    // the User object whose database Primary Key = primaryKey
    //======================================================================
    public List<Listing> findUserFilesByUserPrimaryKey(Integer primaryKey) {
        /*
        The following @NamedQuery definition is given in Listing entity class file:
        @NamedQuery(name = "Listing.findUserFilesByUserId", query = "SELECT u FROM Listing u WHERE u.userId.id = :userId")

        The following statement obtains the results from the named database query.
         */
        return entityManager.createNamedQuery("Listing.findUserFilesByUserId")
                .setParameter("userId", primaryKey)
                .getResultList();
    }

    //======================================================================
    // Return a list of object references of Listing objects that are
    // Public
    //======================================================================
    public List<Listing> findPublicListings() {
        /*
        The following @NamedQuery definition is given in Listing entity class file:
        @NamedQuery(name = "Listing.findPublicListings", query = "SELECT u FROM Listing u WHERE u.isPublic")

        The following statement obtains the results from the named database query.
         */
        return entityManager.createNamedQuery("Listing.findPublicListings")
                .getResultList();
    }

}
