/*
 * Created by Osman Balci and Tejas Navada on 2025.4.23
 * Copyright © 2025 Osman Balci. All rights reserved.
 */
package edu.vt.controllers;

import edu.vt.EntityBeans.ListingImage;
import edu.vt.FacadeBeans.ListingImageFacade;
import edu.vt.controllers.util.JsfUtil;
import edu.vt.controllers.util.JsfUtil.PersistAction;
import edu.vt.globals.Constants;
import edu.vt.globals.Methods;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.Serializable;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import jakarta.ejb.EJB;
import jakarta.ejb.EJBException;
import jakarta.inject.Named;
import jakarta.enterprise.context.SessionScoped;
import org.primefaces.shaded.json.JSONArray;
import org.primefaces.shaded.json.JSONObject;

import javax.imageio.ImageIO;

@Named("listingPhotoController")
@SessionScoped
public class ListingPhotoController implements Serializable {
    /*
     ***************************************
     *   Instance Variables (Properties)   *
     ***************************************
     */

    /*
    The @EJB annotation directs the EJB Container Manager to inject (store) the object reference of the
    ListingPhotoFacade bean into the instance variable 'listingPhotoFacade' after it is instantiated at runtime.
     */
    @EJB
    private ListingImageFacade listingPhotoFacade;

    // 'selected' contains the object reference of the selected ListingPhoto object
    private ListingImage selected;

    // 'listOfListingPhotos' is a List containing the object references of ListingPhoto objects
    private List<ListingImage> listOfListingPhotos = null;

    /*
    cleanedFileNameHashMap<KEY, VALUE>
        KEY   = Integer fileId
        VALUE = String cleanedFileNameForSelected
     */
    HashMap<Integer, String> cleanedFileNameHashMap = null;

    // Selected row number in p:dataTable in ListListingPhotos.xhtml
    private String selectedRowNumber = "0";

    /*
     *********************************
     *   Getter and Setter Methods   *
     *********************************
     */
    public ListingImage getSelected() {
        return selected;
    }

    public void setSelected(ListingImage selected) {
        this.selected = selected;
    }

    public String getSelectedRowNumber() {
        return selectedRowNumber;
    }

    public void setSelectedRowNumber(String selectedRowNumber) {
        this.selectedRowNumber = selectedRowNumber;
    }

    //============================================================
    // Return List of Park Photos that Belong to the Signed-In User
    //============================================================
    public List<ListingImage> getListOfListingPhotos(Integer listingId) {

        if (listOfListingPhotos == null||listOfListingPhotos.isEmpty()||listOfListingPhotos.getFirst().getListingId().getId()!=listingId) {
            /*
            "user", the object reference of the signed-in user, was put into the SessionMap
            in the initializeSessionMap() method of LoginManager upon user's sign in.
             */


            // Obtain only those files from the database that belong to the signed-in user
            listOfListingPhotos = listingPhotoFacade.findListingPhotosByListingPrimaryKey(listingId);
            // Instantiate a new hash map object
            cleanedFileNameHashMap = new HashMap<>();

            /*
            cleanedFileNameHashMap<KEY, VALUE>
                KEY   = Integer fileId
                VALUE = String cleanedFileNameForSelected
             */
            listOfListingPhotos.forEach(listingPhoto -> {

                // Obtain the filename stored in CloudStorage/FileStorage as 'userId_filename'
                String storedFileName = listingPhoto.getPhotoFilename();
                // e.g., storedFileName = 24_Autumn.jpg

                // Remove the "userId_" (e.g., "24_") prefix in the stored filename
                String cleanedFileName = storedFileName.substring(storedFileName.indexOf("_") + 1);
                // e.g., cleanedFileName = Autumn.jpg

                // Obtain the file database Primary Key id
                Integer fileId = listingPhoto.getId();

                // Create an entry in the hash map as a key-value pair
                cleanedFileNameHashMap.put(fileId, cleanedFileName);
            });

        };

        return listOfListingPhotos;
    }


    /*
     ************************
     *   Instance Methods   *
     ************************
     */

    //=======================
    // Create a New Park Photo
    //=======================
    public void create() {
        persist(PersistAction.CREATE,"Listing Photo was Successfully Created!");
        /*
        If JsfUtil.isValidationFailed() returns FALSE, it means that the
        create operation was successful and that we can reset listOfListingPhotos to null
        so that it will be recreated with the newly created user file.
         */
        if (!JsfUtil.isValidationFailed()) {
            selected = null;            // Remove selection
            listOfListingPhotos = null;     // Invalidate listOfListingPhotos to trigger re-query.
        }
    }

    //==========================
    // Update Selected Park Photo
    //==========================
    // We don't update() user files. The method is given for the sake of completeness.
    public void update() {
        persist(PersistAction.UPDATE,"Park Photo was Successfully Updated!");
    }

    /*
     An enum (short for enumeration) is a special data type that represents a group of named constants.
     It is used to define a set of predefined values, making code more readable and maintainable.
     CREATE, UPDATE, and DELETE are enum values defined in JsfUtil.java
     */

    //=====================================================================
    // Perform CREATE, UPDATE (Edit), and DELETE Operations in the Database
    // <> persistAction defines CREATE, UPDATE (Edit) or DELETE operation
    // <> successMessage is displayed to inform the user about the result
    //=====================================================================
    private void persist(PersistAction persistAction, String successMessage) {

        if (selected != null) {
            try {
                if (persistAction != PersistAction.DELETE) {
                    /*
                     ---------------------------------------------------------
                     Perform CREATE or UPDATE (Edit) operation in the database
                     ---------------------------------------------------------
                     The edit(selected) method performs the SAVE (STORE) operation of the "selected"
                     object in the database regardless of whether the object is a newly
                     created object (CREATE) or an edited (updated) object (EDIT or UPDATE).

                     ListingPhotoFacade inherits the edit(selected) method from the AbstractFacade class.
                     */
                    listingPhotoFacade.edit(selected);
                } else {
                    /*
                     ----------------------------------------
                     Perform DELETE operation in the database
                     ----------------------------------------
                     The remove method performs the DELETE operation in the database.

                     ListingPhotoFacade inherits the remove(selected) method from the AbstractFacade class.
                     */
                    listingPhotoFacade.remove(selected);
                }
                JsfUtil.addSuccessMessage(successMessage);

            } catch (EJBException ex) {

                String msg = "";
                Throwable cause = ex.getCause();
                if (cause != null) {
                    msg = cause.getLocalizedMessage();
                }
                if (!msg.isEmpty()) {
                    JsfUtil.addErrorMessage(msg);
                } else {
                    JsfUtil.addErrorMessage(ex,"A Persistence Error Occurred!");
                }
            } catch (Exception ex) {
                Logger.getLogger(this.getClass().getName()).log(Level.SEVERE, null, ex);
                JsfUtil.addErrorMessage(ex,"A Persistence Error Occurred!");
            }
        }
    }

    //==========================
    // Delete Selected Park Photo
    //==========================
    public String deleteSelectedListingPhoto() {

        ListingImage listingPhotoToDelete = selected;
        /*
        We need to preserve the messages since we will redirect to show a
        different Jakarta Faces page after successful deletion of the user file.
         */
        Methods.preserveMessages();

        if (listingPhotoToDelete == null) {
            Methods.showMessage("Fatal Error", "No File Selected!", "You do not have a file to delete!");
            return "";
        } else {
            try {
                // Delete the file from CloudStorage/FileStorage
                Files.deleteIfExists(Paths.get(listingPhotoToDelete.getPhotoFilePath()));

                // Delete the user file record from the database
                listingPhotoFacade.remove(listingPhotoToDelete);
                // ListingPhotoFacade inherits the remove() method from AbstractFacade

                Methods.showMessage("Information", "Success!", "Selected File is Successfully Deleted!");

                // See method below
                refreshFileList();

                return "/listingPhoto/ListListingPhotos?faces-redirect=true";

            } catch (IOException ex) {
                Methods.showMessage("Fatal Error", "Something went wrong while deleting the user file!",
                        "See: " + ex.getMessage());
                return "";
            }
        }
    }

    //=========================
    // Refresh User's File List
    //=========================
    public void refreshFileList() {
        /*
        By setting the listOfListingPhotos to null, we force the getListOfListingPhotos
        method above to retrieve all user's files again.
         */
        selected = null;            // Remove selection
        listOfListingPhotos = null;     // Invalidate listOfListingPhotos to trigger re-query.
    }


    //=============================================
    // Return Cleaned Filename for File with fileId
    //=============================================
    public String cleanedFilenameForFileId(Integer fileId) {
        // e.g., userId_Autumn.jpg is cleaned to Autumn.jpg
        return cleanedFileNameHashMap.get(fileId);
    }

    //==========================================
    // Return Cleaned Filename for Selected File
    //==========================================
    public String cleanedFileNameForSelected() {
        Integer fileId = selected.getId();
        // e.g., userId_Autumn.jpg is cleaned to Autumn.jpg
        return cleanedFileNameHashMap.get(fileId);
    }

    //===========================
    // Return Selected File's URI
    //===========================
    public String selectedFileURI() {
        return Constants.FILES_URI + selected.getPhotoFilename();
    }


    public boolean isImage() {
        // extensionOfSelectedFileInCaps() method is given below
        return switch (extensionOfSelectedFileInCaps()) {
            case "JPG", "JPEG", "PNG", "GIF" ->
                // Selected file is an acceptable image file type
                    true;
            default -> false;
        };
    }

    //=====================================================
    // Return Extension of Selected File in Capital Letters
    //=====================================================
    public String extensionOfSelectedFileInCaps() {
        // Obtain name of selected file
        String userFileName = selected.getPhotoFilename();

        // Extract file extension (format) from the name of selected file
        String fileExtension = userFileName.substring(userFileName.lastIndexOf(".") + 1);

        // Return file extension in capital letters
        return fileExtension.toUpperCase();
    }

    public void background() throws IOException {
        String url = Constants.FILES_ABSOLUTE_PATH+selected.getPhotoFilename();
        //System.out.println(base64Image);
        //binToFile(base64Image);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://background-removal4.p.rapidapi.com/v1/results?mode=fg-image"))
                .header("x-rapidapi-key", Constants.BACKGROUND_API_KEY)
                .header("x-rapidapi-host", "background-removal4.p.rapidapi.com")
                .header("Content-Type", "application/x-www-form-urlencoded")
                .method("POST", HttpRequest.BodyPublishers.ofString("url=" + url))
                .build();

        HttpResponse<String> response = null;
        try {
            response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            Methods.showMessage("Error", "Photo Background Converter Failed!",
                    "Unable to obtain a converted photo from the API!");
        }
        System.out.println(response.body());
        JSONObject jsonObject = new JSONObject(response.body());
        JSONArray resultsJsonArray = jsonObject.getJSONArray("results");
        jsonObject = resultsJsonArray.getJSONObject(0);
        JSONArray entitiesJsonArray = jsonObject.getJSONArray("entities");
        jsonObject = entitiesJsonArray.getJSONObject(0);
        String imageCode = jsonObject.optString("image");
        //System.out.println(imageCode);
        binToFile(imageCode);
        update();
    }


    public void binToFile(String binary) throws IOException {

        System.out.println(binary);
        String filePath = Constants.FILES_ABSOLUTE_PATH+selected.getPhotoFilename();
        System.out.println(filePath);
        String data = binary.split(",")[binary.split(",").length - 1];
        Files.deleteIfExists(Paths.get(filePath));

        // Decode the Base64 string
        byte[] imageBytes = Base64.getDecoder().decode(data);

        // Create a ByteArrayInputStream from the byte array
        ByteArrayInputStream bis = new ByteArrayInputStream(imageBytes);

        // Read the image from the InputStream
        BufferedImage image = null;
        try {
            image = ImageIO.read(bis);
            bis.close();
            // Write the image to a file
            String new_name = filePath.substring(0, filePath.lastIndexOf("."))+".png";
            System.out.println(new_name);
            File outputfile = new File(new_name);
            //System.out.println();
            //System.out.println(outputfile.getAbsolutePath());
            //System.out.println(extension);
            ImageIO.write(image, "png", outputfile);
            String name = new_name.substring(filePath.lastIndexOf("/")+1);
            selected.setPhotoFilename(name);
            System.out.println(selected.getPhotoFilename());
            selected.setExtension("png");
            System.out.println("Image saved successfully: " + outputfile.getAbsolutePath());
        } catch (IOException e) {
            Methods.showMessage("Error", "Failed to create the image file!",
                    "Unable to create an image file from the binary!");
        }
    }
}
