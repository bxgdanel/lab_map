package main;

import Controller.UserController;
import Domain.Friendship;
import Domain.Tuple;
import Domain.User;
import Repo.Repo;
import Repo.Repositoryfactory;
import Service.Service;
import Validari.Validator;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;


public class StartApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        Repositoryfactory factory = new Repositoryfactory();
        Repo<Long, User> userRepo = factory.createUserRepository(new Validator<User>() {
            @Override
            public void valid(User obj) {
                if( obj.getUserName() == null)
                    throw new IllegalArgumentException();
            }
        });
        Repo<Tuple<Long,Long>, Friendship> friendRepo = factory.createFriendshipRepository(new Validator<Friendship>() {
            @Override
            public void valid(Friendship obj) {
                userRepo.getById(obj.getUid1());
                userRepo.getById(obj.getUid2());
            }
        });

        Service service = new Service(userRepo,friendRepo, factory.getPageSize());
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/Users-view.fxml"));
        Scene scene = new Scene(loader.load());

        UserController uController = loader.getController();
        uController.setService(service);
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args){
        launch(args);
    }
}
