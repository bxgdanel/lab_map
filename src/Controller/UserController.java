package Controller;

import Domain.User;
import Service.Service;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import paging.Page;
import utils.observer.Observer;

public class UserController implements Observer {
    @FXML private Label pageLabel;
    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User,Long> idColumn;
    @FXML private TableColumn<User,String> usernameColumn;
    @FXML private Button previousButton;
    @FXML private Button nextButton;

    Service service;

    int pageNumber;
    Page<User> page;
    @Override
    public void update() {

    }
    @FXML
    private void initialize(){
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("userName"));
    }
    public void setService(Service service){
        this.service = service;
        loadPage();
    }
    @FXML
    private void onPrevious(ActionEvent actionEvent) {
        if(pageNumber>0)
            pageNumber--;
        loadPage();
    }

    public void onNext(ActionEvent actionEvent) {
        if(pageNumber < page.totalPages(service.pageSize)-1)
            pageNumber++;
        loadPage();
    }
    private void loadPage(){

        try{
            page = service.getUsersPage(pageNumber);
            userTable.setItems(FXCollections.observableArrayList(page.items()));
        }catch(RuntimeException e){
            Alerts.error(userTable,"Database error", "Error while loading movies: " + e.getMessage());
        }
        pageLabel.setText("Page " + (pageNumber + 1) + "/" + page.totalPages(service.pageSize));
    }
}
