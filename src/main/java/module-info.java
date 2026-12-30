module art.merls.sessiontools {
    requires javafx.controls;
    requires javafx.fxml;


    requires org.jetbrains.annotations;
    requires javafx.graphics;
    requires java.desktop;
    requires com.google.gson;
    requires org.apache.commons.lang3;
    
    
    // Add this line to allow Gson to access your data classes
    opens art.merls.sessiontools.data to com.google.gson;
    opens art.merls.sessiontools.generators.name to com.google.gson;
    
    exports art.merls.sessiontools;
    exports art.merls.sessiontools.data;
    opens art.merls.sessiontools to com.google.gson, javafx.fxml;
    exports art.merls.sessiontools.util;
    opens art.merls.sessiontools.util to com.google.gson, javafx.fxml;
    exports art.merls.sessiontools.ui;
    opens art.merls.sessiontools.ui to com.google.gson, javafx.fxml;
    exports art.merls.sessiontools.generators.powers;
    opens art.merls.sessiontools.generators.powers to com.google.gson, javafx.fxml;
    exports art.merls.sessiontools.storage;
    opens art.merls.sessiontools.storage to com.google.gson, javafx.fxml;
}

