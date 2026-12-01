package Controller;

import Domain.User;
import Exceptions.RepoException;
import Exceptions.ValidationException;
import Service.Service;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.stage.*;
public class UserFormController {
    Service service;
    User user;
    @FXML
    private TextField usernameField;

    /**
     * setter for the service
     * @param service
     * @param user
     */
    public void setService(Service service,User user){
        this.service = service;
        this.user = user;
        if(user != null){
            usernameField.setText(user.getUserName());
        }
    }

    /**
     * Handles the saving process
      */
    @FXML
    private void onSave(){
        User result;
        try{
            result = user == null
                    ? service.AddUser(usernameField.getText().trim())
                    : service.updateUser(user.getId(), usernameField.getText().trim());
        }catch(ValidationException | RepoException | IllegalArgumentException e){
            Alerts.error(usernameField,"Save failed","Error while saving the user: " + e.getMessage());
            return;
        }
        Alerts.info(usernameField,user == null ? "User saved" : "User updated","With id: " + result.getId());
        close();
    }

    /**
     * Handles the cancel process
     */
    @FXML
    private void onCancel(){
        close();
    }

    /**
     * Closes the form
     */
    private void close(){
        ((Stage) usernameField.getScene().getWindow()).close();
    }
}
