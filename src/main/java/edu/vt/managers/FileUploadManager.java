/*
 * Created by Osman Balci and Team 11 on 2025.2.7
 * Copyright © 2025 Osman Balci and Team 11. All rights reserved.
 */
package edu.vt.managers;

import edu.vt.EntityBeans.Listing;
import edu.vt.EntityBeans.ListingImage;
import edu.vt.FacadeBeans.ListingFacade;
import edu.vt.FacadeBeans.ListingImageFacade;
import edu.vt.controllers.ListingPhotoController;
import edu.vt.controllers.PrivateListingController;
import edu.vt.globals.Constants;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;

import java.io.*;
import java.util.List;

@Named("fileUploadManager")
@SessionScoped
public class FileUploadManager implements Serializable {
    /*
     ***************************************
     *   Instance Variables (Properties)   *
     ***************************************
     */

    // Used by PrimeFaces fileUpload
    private UploadedFile uploadedFile;

    /*
    The @EJB annotation directs the EJB Container Manager to inject (store) the
    object reference of the ParkVisitFacade bean into the instance variable
    'parkVisitFacade' after it is instantiated at runtime.
     */
    @EJB
    private ListingImageFacade listingImageFacade;

    /*
    The @Inject annotation directs the CDI Container Manager to inject (store) the
    object reference of the CDI container-managed ParkVisitController bean into the
    instance variable 'parkVisitController' after it is instantiated at runtime.
     */
    @Inject
    private ListingPhotoController listingPhotoController;

    @Inject
    private PrivateListingController privateListingController;

    /*
     *********************************
     *   Getter and Setter Methods   *
     *********************************
     */

    public UploadedFile getUploadedFile() {
        return uploadedFile;
    }

    public void setUploadedFile(UploadedFile uploadedFile) {
        this.uploadedFile = uploadedFile;
    }



    /*
     ************************
     *   Instance Methods   *
     ************************
     */

    //===================
    // Handle File Upload
    //===================
    public String handleFileUpload(FileUploadEvent event) throws IOException {

        // This sets the necessary flag to ensure the messages are preserved.
        FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);

        try {
            /*
            "user", the object reference of the signed-in user, was put into the SessionMap
            in the initializeSessionMap() method of LoginManager upon user's sign in.
             */

            Listing selected = privateListingController.getSelected();
            /*
            To associate the file to the user, record "userId_filename" in the database.
            Since each file has its own primary key (unique id), the user can upload
            multiple files with the same name.
             */
            String listingId_filename = selected.getId() + "_" + event.getFile().getFileName();

            /*
            "The try-with-resources statement is a try statement that declares one or more resources. 
            A resource is an object that must be closed after the program is finished with it. 
            The try-with-resources statement ensures that each resource is closed at the end of the
            statement." [Oracle] 
             */
            try (InputStream inputStream = event.getFile().getInputStream();) {
                /*
                 The method inputStreamToFile given below stores the uploaded file into a file
                 with filename userId_filename
                 */
                inputStreamToFile(inputStream, listingId_filename);
            }

            // Instantiate a new UserFile entity object using the constructor method
            ListingImage newListingPhoto = new ListingImage(listingId_filename, listingId_filename.substring(listingId_filename.lastIndexOf('.') + 1), selected);

            /*
            ----------------------------------------------------------------
            If the userId_filename was used before, delete the earlier file.
            ----------------------------------------------------------------
             */
            List<ListingImage> filesFound = listingImageFacade.findByFilename(listingId_filename);

            // If the userId_filename already exists in the database, the filesFound List will not be empty.
            if (!filesFound.isEmpty()) {
                // Remove the file with the same name from the database
                listingImageFacade.remove(filesFound.getFirst());
            }

            // Create the new UserFile entity (row) in the database
            listingImageFacade.create(newListingPhoto);

            // Ask the ParkVisitController bean to refresh the files list
           listingPhotoController.refreshFileList();

            FacesMessage infoMessage = new FacesMessage(FacesMessage.SEVERITY_INFO,
                    "Success!", "File(s) Uploaded Successfully!");
            FacesContext.getCurrentInstance().addMessage(null, infoMessage);

        } catch (IOException e) {
            System.out.print(e.getMessage());
            FacesMessage fatalErrorMessage = new FacesMessage(FacesMessage.SEVERITY_FATAL,
                    "Something went wrong during file upload!", "See: " + e.getMessage());
            FacesContext.getCurrentInstance().addMessage(null, fatalErrorMessage);
        }
        
        return "/userListPhoto/List?faces-redirect=true";
    }

    //=========================================================================
    // Write the uploaded file into the Constants.FILES_ABSOLUTE_PATH directory
    //=========================================================================
    private File inputStreamToFile(InputStream inputStream, String file_name) throws IOException {

        // Read the series of bytes from the input stream into the buffer
        byte[] buffer = new byte[inputStream.available()];
        inputStream.read(buffer);

        // Set target file to be located in Constants.FILES_ABSOLUTE_PATH directory with given name file_name
        File targetFile = new File(Constants.FILES_ABSOLUTE_PATH, file_name);

        // Declare local variable
        OutputStream outStream;

        // Set output stream to be the target file
        outStream = new FileOutputStream(targetFile);

        // Write the series of bytes from the buffer into the output stream which is the target file
        outStream.write(buffer);
        outStream.close();

        return targetFile;
    }

}
