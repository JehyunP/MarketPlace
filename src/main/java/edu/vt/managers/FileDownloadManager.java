/*
 * Created by Osman Balci on 2025.2.20
 * Copyright © 2025 Osman Balci. All rights reserved.
 */
package edu.vt.managers;

import edu.vt.EntityBeans.ListingImage;
import edu.vt.controllers.ListingPhotoController;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.primefaces.model.DefaultStreamedContent;
import org.primefaces.model.StreamedContent;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.Serializable;

@Named(value = "fileDownloadManager")
@RequestScoped
public class FileDownloadManager implements Serializable {
    /*
     ***************************************
     *   Instance Variables (Properties)   *
     ***************************************
     */

    /*
    The @Inject annotation directs the CDI Container Manager to inject (store) the
    object reference of the CDI container-managed ParkVisitController bean into the
    instance variable 'parkVisitController' after it is instantiated at runtime.
     */
    @Inject
    private ListingPhotoController listingPhotoController;

    /*
    DefaultStreamedContent and StreamedContent classes are
    imported from the org.primefaces.model packages above.
     */
    private StreamedContent file;

    /*
     *********************************
     *   Getter and Setter Methods   *
     *********************************
     */
    public StreamedContent getFile() throws FileNotFoundException {

        ListingImage fileToDownload = listingPhotoController.getSelected();

        // getFilename() and getFilePath() are given in UserFile.java
        String nameOfFileToDownload = fileToDownload.getPhotoFilename();
        String absolutePathOfFileToDownload = fileToDownload.getPhotoFilePath();

        // Returns the MIME type of the specified file or null if the MIME type is not known
        String contentMimeType = FacesContext.getCurrentInstance().getExternalContext().getMimeType(absolutePathOfFileToDownload);

        // Obtain the filename without the prefix "userId_" inserted to associate the file to a user
        String downloadedFileName = nameOfFileToDownload.substring(nameOfFileToDownload.indexOf("_") + 1);

        // FileInputStream must be used here since the files are stored in a directory external to our application
        FileInputStream streamOfFileToDownload = new FileInputStream(absolutePathOfFileToDownload);

        file = DefaultStreamedContent.builder().contentType(contentMimeType).name(downloadedFileName).stream(() -> streamOfFileToDownload).build();

        return file;
    }

    public void setFile(StreamedContent file) {
        this.file = file;
    }
}
