package Controller;

import Domain.User;
import Service.Service;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import paging.Page;
import utils.observer.Observer;

import java.io.IOException;

public class UserController implements Observer {
    @FXML private Label pageLabel;
    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User,Long> idColumn;
    @FXML private TableColumn<User,String> usernameColumn;
    @FXML private TableView<User> friendshipTable;
    @FXML private TableColumn<User,Long> friendidColumn;
    @FXML private TableColumn<User,String> friendusernameColumn;
    @FXML private Label friendPageLabel;
    @FXML private Button friendPrev;
    @FXML private Button friendNext;
    @FXML private Button previousButton;
    @FXML private Button nextButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;

    Service service;

    int pageNumber;
    int friendPageNumber;
    Long selectedId;
    Page<User> page,pagef;
    private boolean reloading;

    @Override
    public void update() {
        loadPage();
    }
    @FXML
    private void initialize(){
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("userName"));

        friendidColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        friendusernameColumn.setCellValueFactory(new PropertyValueFactory<>("userName"));

        userTable.getSelectionModel().selectedItemProperty().addListener((obs,oldUser,newUser)->{
            if(reloading)
                return;
            if(newUser == null){
                selectedId = null;
                clearFriends();
                return;
            }
            if(!newUser.getId().equals(selectedId)) {
                friendPageNumber = 0;
                selectedId = newUser.getId();
            }
            loadFriends();
        });
        updateButton.disableProperty().bind(userTable.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.disableProperty().bind(userTable.getSelectionModel().selectedItemProperty().isNull());
    }
    public void setService(Service service){
        this.service = service;
        service.addObserver(this);
        update();
    }

    @FXML
    private void onFriendPrev(ActionEvent actionEvent){
        if(selectedId == null)
            return;
        if(friendPageNumber>0)
            friendPageNumber--;
        loadFriends();
    }
    @FXML
    private void onFriendNext(ActionEvent actionEvent){
        if(selectedId == null)
            return;
        if(friendPageNumber<pagef.totalPages()-1)
            friendPageNumber++;
        loadFriends();
    }
    @FXML
    private void onPrevious(ActionEvent actionEvent) {
        if(pageNumber>0)
            pageNumber--;
        loadPage();
    }
    @FXML
    private void onNext(ActionEvent actionEvent) {
        if(pageNumber < page.totalPages()-1)
            pageNumber++;
        loadPage();
    }
    @FXML
    private void onAdd(){
        openForm(null,"Add user");
    }
    @FXML
    private void onEdit(){
        User user = userTable.getSelectionModel().getSelectedItem();
        openForm(user,"Edit user");
    }
    @FXML
    private void onDelete(){
         User selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null)
            return;
        if (!Alerts.confirm(userTable, "Delete user",
                "Delete \"" + selected.getUserName() + "\" (id " + selected.getId() + ")?"))
            return;
        try {
            service.RemoveUser(selected.getId());
        } catch (RuntimeException e) {
            Alerts.error(userTable, "Delete failed", "Error while deleting: " + e.getMessage());
            return;
        }
        Alerts.info(userTable, "User deleted", "\"" + selected.getUserName() + "\" was deleted.");
    }
    private void loadPage(){
        try{
            page = service.getUsersPage(pageNumber);
            if(pageNumber > page.totalPages() - 1){
                pageNumber = page.totalPages() -1;
                page = service.getUsersPage(pageNumber);
            }
        reloading = true;
        try {
            userTable.setItems(FXCollections.observableArrayList(page.items()));
            boolean found = false;
            if(selectedId != null)
                for(User u: page.items())
                    if(u.getId().equals(selectedId)){
                        userTable.getSelectionModel().select(u);
                        found = true;
                        break;
                    }
            if(!found)
                selectedId = null;
        }finally {
            reloading = false;
        }
            pageLabel.setText("Page " + (pageNumber + 1) + "/" + page.totalPages());

            previousButton.setDisable(pageNumber <= 0);
            nextButton.setDisable(pageNumber >= page.totalPages() - 1);
        }catch(RuntimeException e){
            Alerts.error(userTable,"Database error", "Error while loading users: " + e.getMessage());
        }
        loadFriends();
    }
    private void loadFriends(){
        if(selectedId == null){
            clearFriends();
            return;
        }
        try{
            pagef = service.getFriendsPage(selectedId,friendPageNumber);
            if(friendPageNumber > pagef.totalPages() - 1){
                friendPageNumber = pagef.totalPages() - 1;
                pagef = service.getFriendsPage(selectedId,friendPageNumber);
            }
            friendshipTable.setItems(FXCollections.observableArrayList(pagef.items()));
            friendPageLabel.setText("Page " + (friendPageNumber +1) + "/" + pagef.totalPages());

            friendPrev.setDisable(friendPageNumber <= 0);
            friendNext.setDisable(friendPageNumber >= pagef.totalPages() - 1);
        }catch(RuntimeException e){
            Alerts.error(userTable,"Database error", "Error while loading users: " + e.getMessage());
        }
    }
    private void clearFriends(){
    pagef = null;
    friendPageNumber = 0;
    friendshipTable.setItems(FXCollections.observableArrayList());
    friendPageLabel.setText("");
    friendPrev.setDisable(true);
    friendNext.setDisable(true);
    }
    private void openForm(User user,String title){
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/user-form.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            UserFormController controller = loader.getController();
            controller.setService(service,user);
            Stage owner = (Stage) userTable.getScene().getWindow();
            dialog.initOwner(owner);
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.setTitle(title);
            dialog.setResizable(false);
            dialog.showAndWait();
        } catch (IOException e) {
           Alerts.error(userTable,"Error","Cannot open the form: " + e.getMessage());
        }
    }
}
