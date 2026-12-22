module com.example.tetris {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;

    exports com.oop.tetris;
    exports com.oop.javafx;

    opens com.oop.tetris to javafx.fxml;
    opens com.oop.javafx to javafx.fxml;


}