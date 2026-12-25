package org.fxstudy.oraclefx.ui.internal.art.minor;

import java.util.Objects;

/**
 * Параметры внешности придворной карты: цвета, лицо, причёска и детали.
 */
@Deprecated(forRemoval = true)
public final class CourtProfile {
    private final CourtColors colors;
    private final CourtFace face;
    private final CourtHair hair;
    private final CourtDetails details;

    public CourtProfile(CourtColors colors, CourtFace face, CourtHair hair, CourtDetails details) {
        this.colors = Objects.requireNonNull(colors, "colors");
        this.face = Objects.requireNonNull(face, "face");
        this.hair = Objects.requireNonNull(hair, "hair");
        this.details = Objects.requireNonNull(details, "details");
    }

    public CourtColors colors() {
        return colors;
    }

    public CourtFace face() {
        return face;
    }

    public CourtHair hair() {
        return hair;
    }

    public CourtDetails details() {
        return details;
    }
}
