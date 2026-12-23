package org.fxstudy.oraclefx.audio;

import java.util.ArrayList;
import java.util.List;
import org.fxstudy.oraclefx.audio.internal.AudioClipHandle;

final class FakeAudioClip extends FakeClip implements AudioClipHandle {
    private final List<Double> playedRates = new ArrayList<>();

    @Override
    public void play(double volume, double rate) {
        recordPlay(volume);
        playedRates.add(rate);
    }

    List<Double> playedRates() {
        return playedRates;
    }
}
