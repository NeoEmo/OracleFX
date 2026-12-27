module org.fxstudy.oraclefx {
    requires com.google.gson;
    requires com.h2database;
    requires java.sql;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires java.prefs;
    exports org.fxstudy.oraclefx.audio;
    exports org.fxstudy.oraclefx.controller;
    exports org.fxstudy.oraclefx.engine.sdk;
    exports org.fxstudy.oraclefx.engine.scene;
    exports org.fxstudy.oraclefx.launcher;
    exports org.fxstudy.oraclefx.logic.model.card;
    exports org.fxstudy.oraclefx.logic.model.deck;
    exports org.fxstudy.oraclefx.logic.model.prediction;
    exports org.fxstudy.oraclefx.logic.model.spread;
    exports org.fxstudy.oraclefx.logic.service.audio;
    exports org.fxstudy.oraclefx.logic.service.content;
    exports org.fxstudy.oraclefx.logic.service.game;
    exports org.fxstudy.oraclefx.logic.service.i18n;
    exports org.fxstudy.oraclefx.logic.service.link;
    exports org.fxstudy.oraclefx.logic.service.settings;
    exports org.fxstudy.oraclefx.ui;
    opens org.fxstudy.oraclefx.controller to javafx.fxml;
    opens org.fxstudy.oraclefx.ui to javafx.fxml;
}
