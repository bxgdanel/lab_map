package Controller;

import Domain.Friendship;
import Domain.FriendshipRequest;
import Domain.RequestState;
import Domain.User;
import Exceptions.RepoException;
import Exceptions.ValidationException;
import Repo.RepositoryType;
import Service.Service;
import javafx.beans.property.SimpleStringProperty;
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
import java.time.LocalDateTime;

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

    @FXML private TableView<FriendshipRequest> friendrequestTable;
    @FXML private TableColumn<FriendshipRequest,String> requestnameColumn;
    @FXML private TableColumn<FriendshipRequest, String> stateColumn;
    @FXML private TableColumn<FriendshipRequest, String> dateColumn;
    @FXML private Button acceptRequest;
    @FXML private Button rejectRequest;
    @FXML private TextField addFriendId;
    @FXML private Button addFriend;
    Service service;

    int pageNumber;
    int friendPageNumber;
    Long selectedId;
    Long selectedReqId;
    Page<User> page,pagef;
    private boolean reloading;

    @Override
    public void update() {
        loadPage();
    }

    /**
     * Initializes the controller
     */
    @FXML
    private void initialize(){
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("userName"));

        friendidColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        friendusernameColumn.setCellValueFactory(new PropertyValueFactory<>("userName"));

        requestnameColumn.setCellValueFactory(cd ->
                new SimpleStringProperty(service.findById(cd.getValue().getFrom()).getUserName()));
        stateColumn.setCellValueFactory(cd ->
            new SimpleStringProperty(cd.getValue().getState().name()));
	    dateColumn.setCellValueFactory(cd ->
        new SimpleStringProperty(cd.getValue().getDate().format(Friendship.FORMATTER)));
        userTable.getSelectionModel().selectedItemProperty().addListener((obs,oldUser,newUser)->{
            if(reloading)
                return;
            if(newUser == null){
                selectedId = null;
                clearFriends();
                friendrequestTable.setItems(FXCollections.observableArrayList());
                return;
            }
            if(!newUser.getId().equals(selectedId)) {
                friendPageNumber = 0;
                selectedId = newUser.getId();
            }
            loadFriends();
            loadRequests();
        });
        friendrequestTable.getSelectionModel().selectedItemProperty().addListener((obs,oldReq,newReq) ->{
            selectedReqId = (newReq == null) ? null : newReq.getId();
        });

        updateButton.disableProperty().bind(userTable.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.disableProperty().bind(userTable.getSelectionModel().selectedItemProperty().isNull());
        acceptRequest.disableProperty().bind(friendrequestTable.getSelectionModel().selectedItemProperty().isNull());
        rejectRequest.disableProperty().bind(friendrequestTable.getSelectionModel().selectedItemProperty().isNull());
        addFriend.disableProperty().bind(userTable.getSelectionModel().selectedItemProperty().isNull());
    }

    /**
     * Adds a friend
     */
    @FXML
    private void onAddFriend(){
        try {
            Long id = Long.parseLong(addFriendId.getText().trim());
            service.sendRequest(selectedId,id );
            addFriendId.clear();
            Alerts.info(friendrequestTable,"Succes","Request sent succesfully");
        } catch (NumberFormatException e) {
          Alerts.error(userTable, "Invalid ID", "Id should only contain numbers");
        } catch (ValidationException | RepoException | IllegalArgumentException e) {
        Alerts.error(userTable, "Friend request error", e.getMessage());
        }
    }

    /**
     * loads the table with the pending requests for the selectedId
     */
    private void loadRequests(){
        if(selectedId == null) {
            friendrequestTable.setItems(FXCollections.observableArrayList());
            return;
        }
        try {
            friendrequestTable.setItems(FXCollections.observableArrayList(service.getPendingRequestsFor(selectedId)));
        }catch(RepoException e){
            Alerts.error(friendrequestTable,"Error",e.getMessage());
        }
    }

    /**
     * Setter for the service
     * @param service
     */
    public void setService(Service service){
        this.service = service;
        service.addObserver(this);
        update();
    }

    /**
     * Handles the friendship accept
     */
    @FXML
    private void onAccept(){
        try{
            service.respond(selectedReqId,selectedId,true);
        }catch (ValidationException | RepoException | IllegalArgumentException e)
        {
            Alerts.error(friendrequestTable,"Eroare",e.getMessage());
        }
    }

    /**
     * Handles the friendship reject
     */
    @FXML
    private void onReject(){
        try{
            service.respond(selectedReqId,selectedId,false);
        }catch (ValidationException | RepoException | IllegalArgumentException e)
        {
            Alerts.error(friendrequestTable,"Eroare",e.getMessage());
        }
    }

    /**
     * Handles the page navigation for friend table
     * @param actionEvent
     */
    @FXML
    private void onFriendPrev(ActionEvent actionEvent){
        if(selectedId == null)
            return;
        if(friendPageNumber>0)
            friendPageNumber--;
        loadFriends();
    }
    /**
     * Handles the page navigation for friend table
     * @param actionEvent
     */
    @FXML
    private void onFriendNext(ActionEvent actionEvent){
        if(selectedId == null)
            return;
        if(friendPageNumber<pagef.totalPages()-1)
            friendPageNumber++;
        loadFriends();
    }
    /**
     * Handles the page navigation for user table
     * @param actionEvent
     */
    @FXML
    private void onPrevious(ActionEvent actionEvent) {
        if(pageNumber>0)
            pageNumber--;
        loadPage();
    }
    /**
     * Handles the page navigation for user table
     * @param actionEvent
     */
    @FXML
    private void onNext(ActionEvent actionEvent) {
        if(pageNumber < page.totalPages()-1)
            pageNumber++;
        loadPage();
    }

    /**
     * Handles the add user
     */
    @FXML
    private void onAdd(){
        openForm(null,"Add user");
    }

    /**
     * Handles the edit user
     */
    @FXML
    private void onEdit(){
        User user = userTable.getSelectionModel().getSelectedItem();
        openForm(user,"Edit user");
    }

    /**
     * Handles the delete user
     */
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
        } catch (ValidationException | RepoException | IllegalArgumentException e) {
            Alerts.error(userTable, "Delete failed", "Error while deleting: " + e.getMessage());
            return;
        }
        Alerts.info(userTable, "User deleted", "\"" + selected.getUserName() + "\" was deleted.");
    }

    /**
     * loads a page in the user table
     */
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
        }catch(ValidationException | RepoException | IllegalArgumentException e){
            Alerts.error(userTable,"Database error", "Error while loading users: " + e.getMessage());
        }
        loadFriends();
        loadRequests();
    }

    /**
     * loads a page in the friends table
     */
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
        }catch(ValidationException | RepoException | IllegalArgumentException e){
            Alerts.error(userTable,"Database error", "Error while loading friends: " + e.getMessage());
        }
    }

    /**
     * clears the friends table
     */
    private void clearFriends(){
    pagef = null;
    friendPageNumber = 0;
    friendshipTable.setItems(FXCollections.observableArrayList());
    friendPageLabel.setText("");
    friendPrev.setDisable(true);
    friendNext.setDisable(true);
    }

    /**
     * Opens a new form
     * @param user user in the form
     * @param title title of the form
     */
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
