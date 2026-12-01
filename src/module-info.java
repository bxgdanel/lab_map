module SocialMedia {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires org.postgresql.jdbc;

    exports main to javafx.graphics;
    opens main to javafx.fxml;

    opens Controller to javafx.fxml;

    opens Domain to javafx.base;

    exports Domain;
    exports Exceptions;
    exports Repo;
    exports Service;
    exports Validari;
    exports paging;
    exports Ui;
    exports utils.observer;
}