package org.fxstudy.oraclefx.audio;

import org.fxstudy.oraclefx.audio.internal.FadeableClipHandle;

final class FakeFadeableClip extends FakeClip implements FadeableClipHandle {
    @Override
    public void play(double volume) {
        recordPlay(volume);
    }
}
