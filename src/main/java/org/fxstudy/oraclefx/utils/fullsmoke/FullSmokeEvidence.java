package org.fxstudy.oraclefx.utils.fullsmoke;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Собирает пользовательские данные, которые сценарий видел в интерфейсе
 * (имя, вопрос, карты, предсказания, буфер обмена), чтобы после прогона
 * проверить их отсутствие в логе.
 */
public final class FullSmokeEvidence {
    private static final int MIN_PREDICTION_FRAGMENT_LENGTH = 16;
    private static final int MAX_FRAGMENT_LENGTH = 48;
    private final List<FullSmokeForbiddenFragment> forbiddenFragments = new ArrayList<>();
    private final Set<String> recordedValues = new LinkedHashSet<>();

    public void addUserName(String userName) {
        add("имя пользователя", userName);
    }

    public void addQuestion(String question) {
        add("текст вопроса", question);
    }

    public void addReading(String cardsText, String predictionText) {
        if (cardsText != null) {
            for (String cardName : cardsText.split("\\n\\s*\\n")) {
                add("название карты", cardName);
            }
        }
        addTextAndLineFragments("текст предсказания", "фрагмент предсказания", predictionText);
    }

    public void addClipboard(String clipboardText) {
        addTextAndLineFragments("содержимое буфера обмена", "фрагмент буфера обмена", clipboardText);
    }

    public List<FullSmokeForbiddenFragment> forbiddenFragments() {
        return List.copyOf(forbiddenFragments);
    }

    private void addTextAndLineFragments(String fullLabel, String fragmentLabel, String text) {
        if (text == null || text.isBlank()) {
            return;
        }
        add(fullLabel, text.strip());
        for (String line : text.split("\\R")) {
            String trimmed = line.strip();
            if (trimmed.length() < MIN_PREDICTION_FRAGMENT_LENGTH) {
                continue;
            }
            add(fragmentLabel, trimmed.substring(0, Math.min(MAX_FRAGMENT_LENGTH, trimmed.length())));
        }
    }

    private void add(String label, String value) {
        if (value == null) {
            return;
        }
        String normalized = value.strip();
        if (normalized.isEmpty()) {
            return;
        }
        if (recordedValues.add(label + "\u0000" + normalized)) {
            forbiddenFragments.add(new FullSmokeForbiddenFragment(label, normalized));
        }
    }
}
