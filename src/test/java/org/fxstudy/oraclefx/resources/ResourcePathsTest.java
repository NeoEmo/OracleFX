package org.fxstudy.oraclefx.resources;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ResourcePathsTest {
    private static final String ROOT = "/org/fxstudy/oraclefx/";

    @Test
    void exposesViewAndStyleResources() {
        Assertions.assertEquals(ROOT + "hello-view.fxml", ResourcePaths.FXML_VIEW);
        Assertions.assertEquals(ROOT + "styles/Styles.css", ResourcePaths.STYLES_CSS);
        Assertions.assertEquals(ROOT + "styles/Theme.css", ResourcePaths.THEME_CSS);

        assertResourceExists(ResourcePaths.FXML_VIEW);
        assertResourceExists(ResourcePaths.STYLES_CSS);
        assertResourceExists(ResourcePaths.THEME_CSS);
    }

    @Test
    void exposesResourceDirectories() {
        Assertions.assertEquals(ROOT + "fixtures/", ResourcePaths.FIXTURES_DIRECTORY);
        Assertions.assertEquals(ROOT + "fonts/", ResourcePaths.FONTS_DIRECTORY);
        Assertions.assertEquals(ROOT + "music/", ResourcePaths.MUSIC_DIRECTORY);
        Assertions.assertEquals(ROOT + "sfx/", ResourcePaths.SFX_DIRECTORY);
        Assertions.assertEquals(ROOT + "cursors/", ResourcePaths.CURSORS_DIRECTORY);
    }

    @Test
    void buildsFixturePaths() {
        Assertions.assertEquals(ROOT + "fixtures/cards.json", ResourcePaths.fixture("cards.json"));
        assertResourceExists(ResourcePaths.fixture("cards.json"));
        assertResourceExists(ResourcePaths.fixture("predictions/question.json"));
        assertResourceExists(ResourcePaths.fixture("predictions/full-one.json"));
        assertResourceExists(ResourcePaths.fixture("predictions/major-one.json"));
        assertResourceExists(ResourcePaths.fixture("predictions/three-card.json"));
        assertResourceExists(ResourcePaths.fixture("text/oracle.json"));
    }

    @Test
    void buildsFontPaths() {
        Assertions.assertEquals(ROOT + "fonts/PT_Serif-Web-Regular.ttf", ResourcePaths.font("PT_Serif-Web-Regular.ttf"));
        assertResourceExists(ResourcePaths.font("PT_Serif-Web-Regular.ttf"));
        assertResourceExists(ResourcePaths.font("PT_Serif-Web-Bold.ttf"));
        assertResourceExists(ResourcePaths.font("PT_Serif-Web-Italic.ttf"));
        assertResourceExists(ResourcePaths.font("PT_Serif-Web-BoldItalic.ttf"));
        assertResourceExists(ResourcePaths.font("OFL.txt"));
    }

    @Test
    void buildsMusicPaths() {
        Assertions.assertEquals(ROOT + "music/Nocturnal-Ritual.mp3", ResourcePaths.music("Nocturnal-Ritual.mp3"));
        assertResourceExists(ResourcePaths.music("Nocturnal-Ritual.mp3"));
        assertResourceExists(ResourcePaths.music("Nocturnal-Ritual-2.mp3"));
        assertResourceExists(ResourcePaths.music("Fortune-Tellers-Chamber.mp3"));
        assertResourceExists(ResourcePaths.music("Fortune-Tellers-Chamber-2.mp3"));
        assertResourceExists(ResourcePaths.music("AUTHORS.md"));
    }

    @Test
    void buildsSfxPaths() {
        Assertions.assertEquals(ROOT + "sfx/ui/ui-click.wav", ResourcePaths.sfx("ui/ui-click.wav"));
        assertResourceExists(ResourcePaths.sfx("ui/ui-click.wav"));
        assertResourceExists(ResourcePaths.sfx("ui/reset.wav"));
        assertResourceExists(ResourcePaths.sfx("cardSound/card-drop.wav"));
        assertResourceExists(ResourcePaths.sfx("cardSound/card-pick.wav"));
        assertResourceExists(ResourcePaths.sfx("cardSound/card-flip.wav"));
        assertResourceExists(ResourcePaths.sfx("cardSound/card-flip-2.wav"));
        assertResourceExists(ResourcePaths.sfx("cardSound/card-shuffle.wav"));
        assertResourceExists(ResourcePaths.sfx("prediction/prediction-reveal.wav"));
        assertResourceExists(ResourcePaths.sfx("oracle/oracle-blip.wav"));
        assertResourceExists(ResourcePaths.sfx("oracle/oracle-voice.wav"));
        assertResourceExists(ResourcePaths.sfx("AUTHORS.md"));
    }

    @Test
    void buildsCursorPaths() {
        Assertions.assertEquals("default.png", ResourcePaths.DEFAULT_CURSOR_FILE);
        Assertions.assertEquals("interactive.png", ResourcePaths.INTERACTIVE_CURSOR_FILE);
        Assertions.assertEquals(ROOT + "cursors/default.png", ResourcePaths.DEFAULT_CURSOR);
        Assertions.assertEquals(ROOT + "cursors/interactive.png", ResourcePaths.INTERACTIVE_CURSOR);
        Assertions.assertEquals(ResourcePaths.DEFAULT_CURSOR, ResourcePaths.cursor(ResourcePaths.DEFAULT_CURSOR_FILE));
        Assertions.assertEquals(
                ResourcePaths.INTERACTIVE_CURSOR,
                ResourcePaths.cursor(ResourcePaths.INTERACTIVE_CURSOR_FILE)
        );
        assertResourceExists(ResourcePaths.DEFAULT_CURSOR);
        assertResourceExists(ResourcePaths.INTERACTIVE_CURSOR);
        assertResourceExists(ResourcePaths.cursor("default.png"));
        assertResourceExists(ResourcePaths.cursor("interactive.png"));
    }

    @Test
    void exposesMessagesBundleNameAndResources() {
        Assertions.assertEquals("org.fxstudy.oraclefx.messages", ResourcePaths.MESSAGES_BUNDLE);
        String bundlePath = "/" + ResourcePaths.MESSAGES_BUNDLE.replace('.', '/');
        assertResourceExists(bundlePath + ".properties");
        assertResourceExists(bundlePath + "_en.properties");
    }

    private static void assertResourceExists(String resourcePath) {
        Assertions.assertNotNull(ResourcePathsTest.class.getResource(resourcePath), resourcePath);
    }
}
