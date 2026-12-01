package Controller;

import Domain.User;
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
    private boolean saved;
    public void setService(Service service,User user){
        this.service = service;
        this.user = user;
        if(user != null){
            usernameField.setText(user.getUserName());
        }
    }

    public boolean isSaved() {
        return saved;
    }
    @FXML
    private void onSave(){
        User result;
        try{
            result = user == null
                    ? service.AddUser(usernameField.getText().trim())
                    : service.updateUser(user.getId(), usernameField.getText().trim());
        }catch(ValidationException e){
            Alerts.error(usernameField,"Save failed","Error while saving the user: " + e.getMessage());
            return;
        }catch(RuntimeException e) {
            Alerts.error(usernameField, "Save failed", "Error while saving the user: " + e.getMessage());
            return;
        }
        saved = true;
        Alerts.info(usernameField,user == null ? "User saved" : "User updated","With id: " + result.getId());
        close();
    }
    @FXML
    private void onCancel(){
        close();
    }
    private void close(){
        ((Stage) usernameField.getScene().getWindow()).close();
    }
}
