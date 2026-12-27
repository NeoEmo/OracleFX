package org.fxstudy.oraclefx.ui.internal;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ThemeCssPaletteTest {
    private static final List<String> BRAND_TOKENS = List.of(
            "-app-gold: #e6c36a;",
            "-app-teal: #59e0d2;",
            "-app-cream: #fff3c4;",
            "-app-text-gold: #f6dfa0;",
            "-app-violet: #9b7bff;"
    );
    private static final List<String> RAW_BRAND_HEX_COLORS =
            List.of("#e6c36a", "#59e0d2", "#fff3c4", "#ffe6a6", "#9b7bff", "#f6dfa0");
    private static final List<String> RAW_REPEATED_THEME_LITERALS = List.of(
            "#50308f",
            "#321865",
            "rgba(80, 48, 143, 0.94)",
            "rgba(50, 24, 101, 0.96)",
            "#efe6ff",
            "rgba(12, 8, 30, 0.92)",
            "rgba(12, 8, 30, 0.42)",
            "#dcd0ff",
            "rgba(20, 11, 46, 0.78)",
            "rgba(38, 20, 78, 0.98)",
            "rgba(16, 9, 36, 0.98)",
            "rgba(4, 2, 14, 0.5)",
            "rgba(4, 2, 14, 0.65)"
    );
    private static final Pattern APP_TOKEN_PATTERN = Pattern.compile("-app-[a-z0-9-]+");

    @Test
    void declaresBrandLookedUpColorsInRootBlock() throws IOException {
        String rootBlock = rootPaletteBlock(readThemeCss()).toLowerCase(Locale.ROOT);

        for (String token : BRAND_TOKENS) {
            Assertions.assertTrue(rootBlock.contains(token), "В .root нет токена " + token);
        }
    }

    @Test
    void usesBrandTokensInsteadOfRawBrandHexOutsideRootBlock() throws IOException {
        String cssWithoutRootBlock = removeRootBlock(readThemeCss()).toLowerCase(Locale.ROOT);

        for (String rawHexColor : RAW_BRAND_HEX_COLORS) {
            Assertions.assertFalse(
                    cssWithoutRootBlock.contains(rawHexColor),
                    "Вне .root остался raw-цвет " + rawHexColor
            );
        }
    }

    @Test
    void usesRootTokensInsteadOfRepeatedThemeLiteralsOutsideRootBlock() throws IOException {
        String cssWithoutRootBlock = removeRootBlock(readThemeCss()).toLowerCase(Locale.ROOT);

        for (String rawLiteral : RAW_REPEATED_THEME_LITERALS) {
            Assertions.assertFalse(
                    cssWithoutRootBlock.contains(rawLiteral),
                    "Вне .root остался повторяемый литерал " + rawLiteral
            );
        }
    }

    @Test
    void declaresEveryUsedAppTokenInRootBlock() throws IOException {
        String css = readThemeCss();
        Set<String> declaredTokens = findAppTokens(rootPaletteBlock(css));
        Set<String> usedTokens = findAppTokens(css);
        Set<String> undeclaredTokens = new LinkedHashSet<>(usedTokens);
        undeclaredTokens.removeAll(declaredTokens);

        Assertions.assertTrue(undeclaredTokens.isEmpty(), "Не объявлены в .root токены " + undeclaredTokens);
    }

    private static Set<String> findAppTokens(String cssFragment) {
        Set<String> tokens = new LinkedHashSet<>();
        APP_TOKEN_PATTERN.matcher(cssFragment).results().map(MatchResult::group).forEach(tokens::add);
        return tokens;
    }

    private static String rootPaletteBlock(String css) {
        int rootStart = css.indexOf(".root");
        Assertions.assertTrue(rootStart >= 0, "Theme.css должен содержать .root");
        int openBrace = css.indexOf('{', rootStart);
        int closeBrace = css.indexOf('}', openBrace);
        Assertions.assertTrue(openBrace >= 0 && closeBrace > openBrace, "Блок .root должен быть закрыт");
        return css.substring(openBrace + 1, closeBrace);
    }

    private static String removeRootBlock(String css) {
        return css.replace(rootPaletteBlock(css), "");
    }

    private static String readThemeCss() throws IOException {
        try (InputStream stream = ThemeCssPaletteTest.class.getResourceAsStream(ResourcePaths.THEME_CSS)) {
            Assertions.assertNotNull(stream, "Не найден ресурс " + ResourcePaths.THEME_CSS);
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
