package org.fxstudy.oraclefx.launcher;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.fxstudy.oraclefx.audio.AudioClipSfxEngine;
import org.fxstudy.oraclefx.audio.JavaFxMusicEngine;
import org.fxstudy.oraclefx.controller.TarotController;
import org.fxstudy.oraclefx.logic.service.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.logic.service.MusicEngine;
import org.fxstudy.oraclefx.logic.service.SoundEffects;
import org.fxstudy.oraclefx.logic.service.SoundSettingsPreferences;
import org.fxstudy.oraclefx.ui.AppIcon;

public class TarotApplication extends Application {
    private static final String VIEW_RESOURCE = "/org/fxstudy/oraclefx/hello-view.fxml";
    private static final String STYLES_RESOURCE = "/org/fxstudy/oraclefx/styles/Styles.css";
    private static final String THEME_RESOURCE = "/org/fxstudy/oraclefx/styles/Theme.css";
    private static final int INITIAL_WIDTH = 1400;
    private static final int INITIAL_HEIGHT = 800;
    public static final int MIN_WIDTH = 1180;
    public static final int MIN_HEIGHT = 720;
    private MusicEngine musicEngine;

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(TarotApplication.class.getResource(VIEW_RESOURCE));
        HostServicesLinkOpener linkOpener = new HostServicesLinkOpener(getHostServices());
        SoundEffects soundEffects = new AudioClipSfxEngine();
        musicEngine = new JavaFxMusicEngine();
        fxmlLoader.setControllerFactory(controllerType -> {
            if (controllerType == TarotController.class) {
                return new TarotController(
                        InterfaceLanguagePreferences.applicationDefaults(),
                        SoundSettingsPreferences.applicationDefaults(),
                        linkOpener,
                        soundEffects,
                        musicEngine
                );
            }
            throw new IllegalStateException("Unexpected FXML controller: " + controllerType.getName());
        });
        Scene scene = new Scene(fxmlLoader.load(), INITIAL_WIDTH, INITIAL_HEIGHT);
        scene.getStylesheets().add(getClass().getResource(STYLES_RESOURCE).toExternalForm());
        scene.getStylesheets().add(getClass().getResource(THEME_RESOURCE).toExternalForm());
        System.setProperty("prism.allowhidpi", "false");
        // Иконка рисуется кодом в палитре колоды (AppIcon), без внешнего файла
        stage.getIcons().addAll(AppIcon.createIcons());
        stage.setTitle("OracleFX");
        stage.setMinWidth(MIN_WIDTH);
        stage.setMinHeight(MIN_HEIGHT);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.setOnCloseRequest(event -> stopMusic());
        stage.show();
    }

    @Override
    public void stop() {
        stopMusic();
    }

    private void stopMusic() {
        if (musicEngine != null) {
            musicEngine.stop();
        }
    }
}
