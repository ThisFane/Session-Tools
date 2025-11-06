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
    requires com.almasb.fxgl.all;
    requires org.jetbrains.annotations;
    requires org.json;
    requires javafx.graphics;
    requires java.desktop;
    
    opens art.merls.sessiontoolmaven to javafx.fxml;
    exports art.merls.sessiontoolmaven;
    exports art.merls.sessiontoolmaven.data;
    
}