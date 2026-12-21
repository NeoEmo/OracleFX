package org.fxstudy.oraclefx.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Колода из 78 карт: метаданные (название, масть, ранг) и определение карты
 * по текстовому ASCII-арту из старого ресурса AsciiCards.
 */
public final class TarotDeck {
    static final int COUNT = 78;

    enum Suit {
        PENTACLES("Пентакли"),
        WANDS("Жезлы"),
        CUPS("Кубки"),
        SWORDS("Мечи");

        final String ru;
        Suit(String ru) { this.ru = ru; }
    }

    /** number: 0..21 для старших арканов; 1..10 для числовых младших; 11..14 — Паж, Рыцарь, Королева, Король. */
    record Card(int id, String name, boolean major, Suit suit, int number) {
        boolean court() { return !major && number >= 11; }
        int courtRank() { return number - 11; }
    }

    private static final List<Card> CARDS = new ArrayList<>();
    private static final Map<String, Integer> ART_INDEX = new HashMap<>();

    static {
        load();
    }

    private TarotDeck() {
    }

    private static void load() {
        List<String> names = readLines("/org/fxstudy/oraclefx/Cards");
        List<String> headers = readArtHeaders();
        for (int id = 0; id < COUNT; id++) {
            String name = id < names.size() ? names.get(id).trim() : ("Карта " + id);
            Card card;
            if (id <= 21) {
                card = new Card(id, name, true, null, id);
            } else if (id <= 61) {
                Suit[] pipSuits = {Suit.PENTACLES, Suit.WANDS, Suit.CUPS, Suit.SWORDS};
                Suit suit = pipSuits[(id - 22) / 10];
                int number = (id - 22) % 10 + 1;
                card = new Card(id, name, false, suit, number);
            } else {
                Suit[] courtSuits = {Suit.PENTACLES, Suit.WANDS, Suit.CUPS, Suit.SWORDS};
                int idx = id - 62;
                Suit suit = courtSuits[idx % 4];
                int number = 11 + idx / 4;
                card = new Card(id, name, false, suit, number);
            }
            CARDS.add(card);
        }
        for (int i = 0; i < headers.size() && i < COUNT; i++) {
            ART_INDEX.put(normalizeHeader(headers.get(i)), i);
        }
    }

    private static List<String> readLines(String resource) {
        List<String> lines = new ArrayList<>();
        try (InputStream is = Objects.requireNonNull(TarotDeck.class.getResourceAsStream(resource));
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException | NullPointerException e) {
            // Колода всё равно останется работоспособной с именами по умолчанию
        }
        return lines;
    }

    /** Заголовки всех 78 ASCII-артов (в том же порядке, что и карты в Cards). */
    private static List<String> readArtHeaders() {
        List<String> headers = new ArrayList<>();
        List<String> lines = readLines("/org/fxstudy/oraclefx/AsciiCards");
        boolean inBlock = false;
        String header = null;
        for (String line : lines) {
            boolean blank = line.trim().isEmpty();
            if (blank) {
                if (inBlock && header != null) {
                    headers.add(header);
                }
                inBlock = false;
                header = null;
                continue;
            }
            inBlock = true;
            if (header == null) {
                String stripped = stripBorder(line);
                // Заголовок — первая строка блока с буквами (рамка из '+' и '-' пропускается)
                if (!stripped.isEmpty() && stripped.matches(".*[A-Za-zА-Яа-я].*")) {
                    header = stripped;
                }
            }
        }
        if (inBlock && header != null) {
            headers.add(header);
        }
        return headers;
    }

    private static String stripBorder(String line) {
        String s = line.trim();
        while (s.startsWith("|") || s.startsWith("+")) {
            s = s.substring(1).trim();
        }
        while (s.endsWith("|") || s.endsWith("+")) {
            s = s.substring(0, s.length() - 1).trim();
        }
        return s;
    }

    private static String normalizeHeader(String header) {
        return stripBorder(header).replaceAll("\\s+", " ").trim().toUpperCase();
    }

    /** Ищет карту по ASCII-арту из AsciiCards. Возвращает -1, если арт не распознан. */
    public static int idForArt(String asciiArt) {
        if (asciiArt == null || asciiArt.isBlank()) {
            return -1;
        }
        for (String line : asciiArt.split("\\R")) {
            String header = normalizeHeader(line);
            if (header.isEmpty()) {
                continue;
            }
            Integer id = ART_INDEX.get(header);
            if (id != null) {
                return id;
            }
        }
        return -1;
    }

    static Card card(int id) {
        if (id < 0 || id >= CARDS.size()) {
            return null;
        }
        return CARDS.get(id);
    }
}
