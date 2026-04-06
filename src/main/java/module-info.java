module art.merls.sessiontoolmaven {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.web;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.bootstrapfx.core;
    requires eu.hansolo.tilesfx;
    requires org.jetbrains.annotations;
    requires javafx.graphics;
    requires java.desktop;
    requires com.google.gson;
    requires org.apache.commons.lang3;
    
    
    // Add this line to allow Gson to access your data classes
    opens art.merls.sessiontoolmaven.data to com.google.gson;

    exports art.merls.sessiontoolmaven;
    exports art.merls.sessiontoolmaven.data;
    opens art.merls.sessiontoolmaven to com.google.gson, javafx.fxml;
    exports art.merls.sessiontoolmaven.util;
    opens art.merls.sessiontoolmaven.util to com.google.gson, javafx.fxml;
    exports art.merls.sessiontoolmaven.ui;
    opens art.merls.sessiontoolmaven.ui to com.google.gson, javafx.fxml;
    exports art.merls.sessiontoolmaven.generators.powers;
    opens art.merls.sessiontoolmaven.generators.powers to com.google.gson, javafx.fxml;
}

