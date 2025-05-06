/*
 * Created by Osman Balci and Team 11 on 2025.2.7
 * Copyright © 2025 Osman Balci and Team 11. All rights reserved.
 */

package edu.vt.controllers;

import edu.vt.EntityBeans.Listing;
import edu.vt.EntityBeans.ListingImage;
import edu.vt.FacadeBeans.ListingImageFacade;
import edu.vt.globals.Constants;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;
import org.primefaces.event.FileUploadEvent;
import org.primefaces.model.file.UploadedFile;

import java.io.*;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;

@Named("photoUploadController")
@SessionScoped
public class PhotoUploadController implements Serializable {
    private List<UploadedFile> files = Collections.synchronizedList(new ArrayList<>());;

    @EJB
    private ListingImageFacade listingImageFacade;


    public void handleFileUpload(FileUploadEvent event) {
        UploadedFile file = event.getFile();
        if (file != null && file.getContent() != null && file.getContent().length > 0 && file.getFileName() != null) {
            files.add(file);
        }
    }

    public void clearFiles() {
        files.clear();
    }

    public List<UploadedFile> getFiles() {
        return files;
    }

    public void removeFile(int index) {
        if (index >= 0 && index < files.size()) {
            files.remove(index);
        }
    }

    public String getBase64Image(UploadedFile file) {
        if (file != null && file.getContent() != null) {
            String contentType = file.getContentType(); // e.g. "image/png"
            String base64 = Base64.getEncoder().encodeToString(file.getContent());
            return "data:" + contentType + ";base64," + base64;
        }
        return "";
    }

    public void storeImages(Listing listing) {
        FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);
        try {
            for (UploadedFile file : files) {
                String listingImage_filename = listing.getId() + "_" + file.getFileName();
                String originalFilename = file.getFileName();
                System.out.println("input stream: " + file.getContent().length);
                String extension = "";
                int lastDotIndex = originalFilename.lastIndexOf('.');
                if (lastDotIndex != -1 && lastDotIndex < originalFilename.length() - 1) {
                    extension = originalFilename.substring(lastDotIndex + 1).toLowerCase(); // "jpg", "png", etc.
                }

                /*
                "The try-with-resources statement is a try statement that declares one or more resources.
                A resource is an object that must be closed after the program is finished with it.
                The try-with-resources statement ensures that each resource is closed at the end of the
                statement." [Oracle]
                 */
                File targetFile = new File(Constants.FILES_ABSOLUTE_PATH, listingImage_filename);
                try (OutputStream outputStream = new FileOutputStream(targetFile)) {
                    outputStream.write(file.getContent());
                }

                ListingImage newListingImage = new ListingImage(listingImage_filename, extension, listing);
                /*
                ----------------------------------------------------------------
                If the userId_filename was used before, delete the earlier file.
                ----------------------------------------------------------------
                 */
                List<ListingImage> filesFound = listingImageFacade.findByFilename(listingImage_filename);

                // If the userId_filename already exists in the database, the filesFound List will not be empty.
                if (!filesFound.isEmpty()) {
                    // Remove the file with the same name from the database
                    listingImageFacade.remove(filesFound.getFirst());
                }

                listingImageFacade.create(newListingImage);
                FacesMessage infoMessage = new FacesMessage(FacesMessage.SEVERITY_INFO,
                        "Success!", "File(s) Uploaded Successfully!");
                FacesContext.getCurrentInstance().addMessage(null, infoMessage);
            }
        } catch (IOException e) {
            System.out.println(e.getMessage());
            FacesMessage fatalErrorMessage = new FacesMessage(FacesMessage.SEVERITY_FATAL,
                    "Something went wrong during file upload!", "See: " + e.getMessage());
            FacesContext.getCurrentInstance().addMessage(null, fatalErrorMessage);
        }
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
