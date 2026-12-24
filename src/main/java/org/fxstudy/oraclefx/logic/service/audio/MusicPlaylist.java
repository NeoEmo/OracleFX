package org.fxstudy.oraclefx.logic.service.audio;

import java.util.List;
import java.util.Objects;
import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.resources.ResourcePaths;

/**
 * Плейлист одной музыкальной темы: два трека, которые играют по кругу.
 * Чистая логика порядка треков без JavaFX и аудиоустройства.
 */
public final class MusicPlaylist {
    private static final List<String> NOCTURNAL_RITUAL_TRACKS =
            List.of(ResourcePaths.music("Nocturnal-Ritual.mp3"), ResourcePaths.music("Nocturnal-Ritual-2.mp3"));
    private static final List<String> FORTUNE_TELLERS_CHAMBER_TRACKS = List.of(
            ResourcePaths.music("Fortune-Tellers-Chamber.mp3"),
            ResourcePaths.music("Fortune-Tellers-Chamber-2.mp3")
    );
    private final MusicTheme theme;
    private final List<String> tracks;
    private int currentTrackIndex;

    public MusicPlaylist(MusicTheme theme) {
        this.theme = Objects.requireNonNull(theme, "theme");
        this.tracks = tracksFor(theme);
    }

    public MusicTheme theme() {
        return theme;
    }

    public int trackCount() {
        return tracks.size();
    }

    public int currentTrackIndex() {
        return currentTrackIndex;
    }

    public String currentTrackResourcePath() {
        return tracks.get(currentTrackIndex);
    }

    /**
     * Переводит плейлист на следующий трек, зацикливаясь на первый после последнего.
     */
    public String advance() {
        currentTrackIndex = (currentTrackIndex + 1) % tracks.size();
        return currentTrackResourcePath();
    }

    private static List<String> tracksFor(MusicTheme theme) {
        return switch (theme) {
            case NOCTURNAL_RITUAL -> NOCTURNAL_RITUAL_TRACKS;
            case FORTUNE_TELLERS_CHAMBER -> FORTUNE_TELLERS_CHAMBER_TRACKS;
        };
    }
}
