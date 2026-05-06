module com.listasligadas {
    requires javafx.controls;
    exports com.listasligadas;
    opens com.listasligadas to javafx.graphics, javafx.controls;
}
