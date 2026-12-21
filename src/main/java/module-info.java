module org.fxstudy.oraclefx {
    requires javafx.controls;
    requires javafx.fxml;
    exports org.fxstudy.oraclefx.controller;
    opens org.fxstudy.oraclefx.controller to javafx.fxml;
    exports org.fxstudy.oraclefx.launcher;
    opens org.fxstudy.oraclefx.launcher to javafx.fxml;
    exports org.fxstudy.oraclefx.logic;
    opens org.fxstudy.oraclefx.logic to javafx.fxml;
    exports org.fxstudy.oraclefx.ui;
    opens org.fxstudy.oraclefx.ui to javafx.fxml;
}