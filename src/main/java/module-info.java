module org.fxstudy.oraclefx {
    requires com.google.gson;
    requires java.desktop;
    requires javafx.controls;
    requires javafx.fxml;
    exports org.fxstudy.oraclefx.controller;
    exports org.fxstudy.oraclefx.launcher;
    exports org.fxstudy.oraclefx.logic;
    exports org.fxstudy.oraclefx.ui;
    opens org.fxstudy.oraclefx.controller to javafx.fxml;
    opens org.fxstudy.oraclefx.ui to javafx.fxml;
}
