package org.fxstudy.oraclefx.audio;

final class FakeFadeableClip extends FakeClip implements FadeableClipHandle {
    @Override
    public void play(double volume) {
        recordPlay(volume);
    }
}
