package org.fxstudy.oraclefx.resources;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import org.fxstudy.oraclefx.logic.model.deck.DeckKind;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ResourcePathsTest {
    private static final String ROOT = "/org/fxstudy/oraclefx/";
    private static final byte[] PNG_SIGNATURE = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    private static final int PNG_HEADER_LENGTH = 24;
    private static final int CARD_FACE_WIDTH = 900;
    private static final int CARD_FACE_HEIGHT = 1560;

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
        Assertions.assertEquals(ROOT + "fixtures/ru/cards.json", ResourcePaths.fixture("ru", "cards.json"));
        Assertions.assertEquals(ROOT + "fixtures/en/cards.json", ResourcePaths.fixture("en", "cards.json"));
        String[] fixtureFiles = {
                "cards.json",
                "predictions/daily.json",
                "predictions/question.json",
                "predictions/three-card.json",
                "text/oracle.json",
        };
        for (String languageCode : new String[] {"ru", "en"}) {
            for (String fixtureFile : fixtureFiles) {
                assertResourceExists(ResourcePaths.fixture(languageCode, fixtureFile));
            }
            Assertions.assertNull(ResourcePathsTest.class
                .getResource(ResourcePaths.fixture(languageCode, "predictions/full-one.json"))
            );
            Assertions.assertNull(ResourcePathsTest.class
                .getResource(ResourcePaths.fixture(languageCode, "predictions/major-one.json"))
            );
        }
        Assertions.assertThrows(NullPointerException.class, () -> ResourcePaths.fixture(null, "cards.json"));
        Assertions.assertThrows(NullPointerException.class, () -> ResourcePaths.fixture("ru", null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> ResourcePaths.fixture(" ", "cards.json"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> ResourcePaths.fixture("ru", " "));
        Assertions.assertThrows(IllegalArgumentException.class, () -> ResourcePaths.fixture("ru", ""));
        Assertions.assertThrows(IllegalArgumentException.class, () -> ResourcePaths.fixture("ru/..", "cards.json"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> ResourcePaths.fixture("../en", "cards.json"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> ResourcePaths.fixture("ru\\en", "cards.json"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> ResourcePaths.fixture("ru", "..\\cards.json"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> ResourcePaths.fixture(
                "ru",
                "predictions/../cards.json"
        ));
        Assertions.assertThrows(IllegalArgumentException.class, () -> ResourcePaths.fixture("ru", "/cards.json"));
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
    void exposesCardAssets() {
        int cardCount = DeckKind.FULL.size();
        int lastCardId = cardCount - 1;
        Assertions.assertEquals(ROOT + "cards/", ResourcePaths.CARDS_DIRECTORY);
        Assertions.assertEquals(ROOT + "cards/card-00.png", ResourcePaths.cardFace(0));
        Assertions.assertEquals(ROOT + "cards/card-77.png", ResourcePaths.cardFace(lastCardId));
        assertResourceExists(ResourcePaths.cardFace(0));
        assertResourceExists(ResourcePaths.cardFace(lastCardId));
        for (int cardId = 0; cardId < cardCount; cardId++) {
            assertResourceExists(ResourcePaths.cardFace(cardId));
        }
        assertResourceExists(ResourcePaths.CARDS_DIRECTORY + "README.md");
    }

    @Test
    void cardFaceAssetsArePngWithExpectedDimensions() throws IOException {
        for (int cardId = 0; cardId < DeckKind.FULL.size(); cardId++) {
            String resourcePath = ResourcePaths.cardFace(cardId);
            byte[] header = readHeader(resourcePath);
            Assertions.assertArrayEquals(PNG_SIGNATURE, Arrays.copyOf(header, PNG_SIGNATURE.length), resourcePath);
            Assertions.assertEquals('I', header[12], resourcePath);
            Assertions.assertEquals('H', header[13], resourcePath);
            Assertions.assertEquals('D', header[14], resourcePath);
            Assertions.assertEquals('R', header[15], resourcePath);
            Assertions.assertEquals(CARD_FACE_WIDTH, readBigEndianInt(header, 16), resourcePath + " width");
            Assertions.assertEquals(CARD_FACE_HEIGHT, readBigEndianInt(header, 20), resourcePath + " height");
        }
    }

    private static byte[] readHeader(String resourcePath) throws IOException {
        try (InputStream stream = ResourcePathsTest.class.getResourceAsStream(resourcePath)) {
            Assertions.assertNotNull(stream, resourcePath);
            byte[] header = stream.readNBytes(PNG_HEADER_LENGTH);
            Assertions.assertEquals(PNG_HEADER_LENGTH, header.length, resourcePath);
            return header;
        }
    }

    private static int readBigEndianInt(byte[] bytes, int offset) {
        return ((bytes[offset] & 0xFF) << 24)
                | ((bytes[offset + 1] & 0xFF) << 16)
                | ((bytes[offset + 2] & 0xFF) << 8)
                | (bytes[offset + 3] & 0xFF);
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
