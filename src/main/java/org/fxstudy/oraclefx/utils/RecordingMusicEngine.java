package org.fxstudy.oraclefx.utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.fxstudy.oraclefx.logic.service.audio.MusicEngine;
import org.fxstudy.oraclefx.logic.service.settings.SoundSettings;

/**
 * No-op музыкальный движок для UI-smoke: не обращается к аудиоустройству и
 * только записывает жизненный цикл и применённые настройки.
 */
public final class RecordingMusicEngine implements MusicEngine {
    public static final String START_EVENT = "music-start";
    public static final String APPLY_EVENT = "music-apply";
    public static final String STOP_EVENT = "music-stop";
    private final List<String> events = Collections.synchronizedList(new ArrayList<>());
    private final List<SoundSettings> appliedSettings = Collections.synchronizedList(new ArrayList<>());

    public List<String> events() {
        synchronized (events) {
            return List.copyOf(events);
        }
    }

    public List<SoundSettings> appliedSettings() {
        synchronized (appliedSettings) {
            return List.copyOf(appliedSettings);
        }
    }

    @Override
    public void start(SoundSettings settings) {
        events.add(START_EVENT);
        appliedSettings.add(settings);
    }

    @Override
    public void applySettings(SoundSettings settings) {
        events.add(APPLY_EVENT);
        appliedSettings.add(settings);
    }

    @Override
    public void stop() {
        events.add(STOP_EVENT);
    }
}
