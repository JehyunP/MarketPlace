/*
 * Created by Walter Pereira Cruz on 2025.4.21
 * Copyright © 2025 Walter Pereira Cruz. All rights reserved.
 */
package edu.vt.FacadeBeans;


import edu.vt.EntityBeans.Review;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.io.Serializable;
import java.util.List;

@Stateless
public class ReviewFacade extends AbstractFacade<Review> {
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
    public ReviewFacade() {
        super(Review.class);
    }
    // returns a list of Review objects based on the Users id
    public List<Review> findReviewByReviewer(Integer reviewerId) {

        return entityManager.createNamedQuery("Review.findReviewsByUserId")
                .setParameter("userId", reviewerId)
                .getResultList();
    }
    // returns a list of Review objects based on the sellerId input
    public List<Review> findReviewBySeller(Integer sellerId) {

        return entityManager.createNamedQuery("Review.findReviewsBySellerId")
                .setParameter("sellerId", sellerId)
                .getResultList();
    }
}

