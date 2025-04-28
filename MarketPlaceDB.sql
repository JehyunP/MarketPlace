# /*
# * Created by Andreas Paraskevopoulos on 2025.4.26
# * Copyright © 2025 Osman Balci. All rights reserved.
# */ ------------------------------------------------
# SQL script to create the tables in the 
# MarketPlace Database (MarketPlaceDB)
# Created by Andreas Paraskevopoulos for the MarketPlace app
# ------------------------------------------------

/*
Tables to be dropped must be listed in a logical order based on dependency.
Therefore, they must be dropped before User.
*/
DROP TABLE IF EXISTS ListingImage, Review, Listing, UserPhoto, User;

/* Attributes of interest of a user */
CREATE TABLE User
(
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    username VARCHAR(32) NOT NULL,
    password VARCHAR(255) NOT NULL,              /* To store Salted and Hashed Password Parts */
    first_name VARCHAR(32) NOT NULL,
    middle_name VARCHAR(32),
    last_name VARCHAR(32) NOT NULL,
    address1 VARCHAR(128) NOT NULL,
    address2 VARCHAR(128),
    city VARCHAR(64) NOT NULL,
    state_name VARCHAR(32) NOT NULL,
    zipcode VARCHAR(10) NOT NULL,                /* example: 24060-1804 */
    security_question VARCHAR(255) NOT NULL,
    security_answer VARCHAR(128) NOT NULL,
    email VARCHAR(128) NOT NULL,
    two_fa_status INT NOT NULL,
    cell_phone_number VARCHAR(24),
    cell_phone_carrier VARCHAR(32),
    PRIMARY KEY (id)
);

/* Uploaded profile photo that belongs to a user. Only one profile photo is allowed per user. */
CREATE TABLE UserPhoto
(
    id INT UNSIGNED PRIMARY KEY AUTO_INCREMENT NOT NULL,
    extension ENUM('jpeg', 'jpg', 'png', 'gif') NOT NULL,
    user_id INT UNSIGNED NOT NULL,
    FOREIGN KEY (user_id) REFERENCES User(id) ON DELETE CASCADE
);

CREATE TABLE Listing
(
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id INT UNSIGNED NOT NULL,
    item_name varchar(128) NOT NULL,
    description VARCHAR(3000) NOT NULL,
    price DECIMAL(9, 2) NOT NULL,
    address1 VARCHAR(128) NOT NULL,
    address2 VARCHAR(128),
    city VARCHAR(64) NOT NULL,
    state_name VARCHAR(32) NOT NULL,
    zipcode VARCHAR(10) NOT NULL,
    public BOOLEAN NOT NULL,
    keywords VARCHAR(255) NOT NULL,
    brand varchar(128) NOT NULL,
    date_listed date NOT NULL,
    FOREIGN KEY (user_id) REFERENCES User(id) ON DELETE CASCADE,
    PRIMARY KEY (id)
);

CREATE TABLE Review
(
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id INT UNSIGNED NOT NULL,
    seller_id INT UNSIGNED NOT NULL,
    description VARCHAR(3000) NOT NULL,
    rating SMALLINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES User(id) ON DELETE CASCADE,
    FOREIGN KEY (seller_id) REFERENCES User(id) ON DELETE CASCADE,
    PRIMARY KEY (id)
);

CREATE TABLE ListingImage
(
    id INT UNSIGNED NOT NULL AUTO_INCREMENT,
    extension ENUM('jpeg', 'jpg', 'png', 'gif') NOT NULL,
    photo_filename VARCHAR(255) NOT NULL,
    listing_id INT UNSIGNED NOT NULL,
    FOREIGN KEY (listing_id) REFERENCES Listing(id) ON DELETE CASCADE,
    PRIMARY KEY (id)
);
