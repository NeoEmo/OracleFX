package org.fxstudy.oraclefx.logic.service.audio;

import org.fxstudy.oraclefx.logic.service.settings.MusicTheme;
import org.fxstudy.oraclefx.resources.ResourcePaths;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class MusicPlaylistTest {
    @Test
    void playsNocturnalRitualTracksInOrderAndLoops() {
        MusicPlaylist playlist = new MusicPlaylist(MusicTheme.NOCTURNAL_RITUAL);

        Assertions.assertEquals(MusicTheme.NOCTURNAL_RITUAL, playlist.theme());
        Assertions.assertEquals(2, playlist.trackCount());
        Assertions.assertEquals(0, playlist.currentTrackIndex());
        Assertions.assertEquals(ResourcePaths.music("Nocturnal-Ritual.mp3"), playlist.currentTrackResourcePath());
        Assertions.assertEquals(ResourcePaths.music("Nocturnal-Ritual-2.mp3"), playlist.advance());
        Assertions.assertEquals(1, playlist.currentTrackIndex());
        Assertions.assertEquals(ResourcePaths.music("Nocturnal-Ritual.mp3"), playlist.advance());
        Assertions.assertEquals(0, playlist.currentTrackIndex());
    }

    @Test
    void playsFortuneTellersChamberTracksInOrderAndLoops() {
        MusicPlaylist playlist = new MusicPlaylist(MusicTheme.FORTUNE_TELLERS_CHAMBER);

        Assertions.assertEquals(MusicTheme.FORTUNE_TELLERS_CHAMBER, playlist.theme());
        Assertions.assertEquals(2, playlist.trackCount());
        Assertions.assertEquals(ResourcePaths.music("Fortune-Tellers-Chamber.mp3"), playlist.currentTrackResourcePath());
        Assertions.assertEquals(ResourcePaths.music("Fortune-Tellers-Chamber-2.mp3"), playlist.advance());
        Assertions.assertEquals(ResourcePaths.music("Fortune-Tellers-Chamber.mp3"), playlist.advance());
    }

    @Test
    void rejectsMissingTheme() {
        Assertions.assertThrows(NullPointerException.class, () -> new MusicPlaylist(null));
    }
}
