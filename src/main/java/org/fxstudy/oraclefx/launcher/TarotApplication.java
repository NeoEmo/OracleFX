package org.fxstudy.oraclefx.launcher;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.fxstudy.oraclefx.ui.AppIcon;

public class TarotApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader =
                new FXMLLoader(TarotApplication.class.getResource("/org/fxstudy/oraclefx/hello-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1400, 800);
        scene.getStylesheets().add(getClass().getResource("/org/fxstudy/oraclefx/styles/Styles.css").toExternalForm());
        scene.getStylesheets().add(getClass().getResource("/org/fxstudy/oraclefx/styles/Theme.css").toExternalForm());
        System.setProperty("prism.allowhidpi", "false");
        // Иконка рисуется кодом в палитре колоды (AppIcon), без внешнего файла
        stage.getIcons().addAll(AppIcon.create());
        stage.setTitle("OracleFX");
        stage.setMinWidth(1180);
        stage.setMinHeight(720);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();
    }
}
