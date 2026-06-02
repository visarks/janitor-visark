module com.podigua.janitor {
    requires javafx.base;
    requires javafx.controls;
    requires javafx.fxml;
    requires java.prefs;
    requires java.xml;
    requires java.desktop;
    requires atlantafx.base;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.feather;
    requires org.kordamp.ikonli.evaicons;
    requires org.kordamp.ikonli.fluentui;
    requires com.podigua.path;
    requires tools.jackson.databind;
    requires java.logging;
    requires org.slf4j;

    opens com.podigua.janitor.lang to javafx.base;
    opens com.podigua.janitor to javafx.fxml;
    opens com.podigua.janitor.controller to javafx.fxml;
    opens com.podigua.janitor.sync to javafx.fxml;
    opens com.podigua.janitor.property to tools.jackson.databind;
    exports com.podigua.janitor;
    exports com.podigua.janitor.sync;
}