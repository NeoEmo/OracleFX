package org.fxstudy.oraclefx.ui.internal.art.minor;

import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.ui.internal.art.CardRenderUtils;

/**
 * Индивидуальные профили внешности придворных карт.
 */
final class CourtProfiles {
    private CourtProfiles() {
    }

    static CourtProfile page(
            Color skin,
            double fw,
            double fh,
            int eyes,
            Color iris,
            int brows,
            int mouth,
            Color lips,
            int hairStyle,
            Color hair,
            boolean freckles,
            boolean blush
    ) {
        return new CourtProfile(
                new CourtColors(skin, iris, lips, hair, null, null, null),
                new CourtFace(fw, fh, eyes, brows, mouth),
                new CourtHair(hairStyle, 0, false),
                new CourtDetails(freckles, false, blush, 0)
        );
    }

    static CourtProfile knight(
            Color skin,
            double fw,
            double fh,
            int eyes,
            Color iris,
            int brows,
            int mouth,
            int hairStyle,
            Color hair,
            Color beard,
            double beardLen,
            boolean mustache
    ) {
        return new CourtProfile(
                new CourtColors(skin, iris, null, hair, beard, null, null),
                new CourtFace(fw, fh, eyes, brows, mouth),
                new CourtHair(hairStyle, beardLen, mustache),
                new CourtDetails(false, false, false, 0)
        );
    }

    static CourtProfile queen(
            Color skin,
            double fw,
            double fh,
            int eyes,
            Color iris,
            int brows,
            int mouth,
            Color lips,
            int hairStyle,
            Color hair,
            boolean mole,
            boolean blush,
            int earringStyle,
            Color earring,
            Color jewel
    ) {
        return new CourtProfile(
                new CourtColors(skin, iris, lips, hair, null, earring, jewel),
                new CourtFace(fw, fh, eyes, brows, mouth),
                new CourtHair(hairStyle, 0, false),
                new CourtDetails(false, mole, blush, earringStyle)
        );
    }

    static CourtProfile king(
            Color skin,
            double fw,
            double fh,
            int eyes,
            Color iris,
            int brows,
            int mouth,
            Color hair,
            Color beard,
            double beardLen,
            boolean mustache,
            boolean freckles,
            boolean mole,
            Color jewel
    ) {
        return new CourtProfile(
                new CourtColors(skin, iris, null, hair, beard, null, jewel),
                new CourtFace(fw, fh, eyes, brows, mouth),
                new CourtHair(0, beardLen, mustache),
                new CourtDetails(freckles, mole, false, 0)
        );
    }

    static final CourtProfile[][] COURT_PROFILES = {
            {
                    // ПЕНТАКЛИ — надёжные, земные, тёплые тона
                    page(
            Color.web("#f2c9a2"),
            1.02,
            1.00,
            0,
            Color.web("#6b4a2a"),
            1,
            0,
            null,
            0,
            Color.web("#8a5a32"),
            true,
            true
    ),
                    knight(
            Color.web("#dfb184"),
            1.03,
            1.03,
            0,
            Color.web("#4f9b6a"),
            1,
            2,
            0,
            Color.web("#6b4a30"),
            Color.web("#5a4636"),
            0.30,
            false
    ),
                    queen(
            Color.web("#e8b98c"),
            1.00,
            1.00,
            0,
            Color.web("#6f8f4e"),
            4,
            0,
            Color.web("#c46a6e"),
            0,
            Color.web("#6e4423"),
            false,
            true,
            1,
            Color.web(CardRenderUtils.HEX_FFD166),
            Color.web("#6fd39a")
    ),
                    king(
            Color.web("#e3b183"),
            1.04,
            1.02,
            0,
            Color.web("#6b4a2a"),
            0,
            0,
            Color.web("#d9d2c4"),
            Color.web("#e9e3d8"),
            1.00,
            true,
            false,
            true,
            Color.web("#6fd39a")
    ),
            },
            {
                    // ЖЕЗЛЫ — огненные, энергичные, бронза и рыжина
                    page(
            Color.web("#d9a274"),
            0.99,
            1.00,
            1,
            Color.web(CardRenderUtils.HEX_E0A537),
            3,
            3,
            null,
            1,
            Color.web("#b8552c"),
            false,
            false
    ),
                    knight(
            Color.web("#c08a5e"),
            1.00,
            1.03,
            1,
            Color.web(CardRenderUtils.HEX_E0A537),
            2,
            3,
            0,
            Color.web("#9e4a25"),
            Color.web("#a8492a"),
            0.42,
            true
    ),
                    queen(
            Color.web("#c98f62"),
            0.98,
            1.02,
            1,
            Color.web(CardRenderUtils.HEX_E0A537),
            4,
            3,
            Color.web("#c4503f"),
            1,
            Color.web("#c8502a"),
            true,
            true,
            2,
            Color.web("#ffb36b"),
            Color.web(CardRenderUtils.HEX_EMBER)
    ),
                    king(
            Color.web("#b97c52"),
            1.04,
            1.03,
            3,
            Color.web(CardRenderUtils.HEX_E0A537),
            2,
            3,
            Color.web("#a8492a"),
            Color.web("#c5562c"),
            0.85,
            true,
            false,
            false,
            Color.web(CardRenderUtils.HEX_EMBER)
    ),
            },
            {
                    // КУБКИ — мягкие, мечтательные, прохладные сине-бирюзовые тона
                    page(
            Color.web("#f4d3c2"),
            0.98,
            0.97,
            1,
            Color.web(CardRenderUtils.HEX_3FB3AD),
            4,
            1,
            Color.web("#d17f8c"),
            2,
            Color.web("#2b2547"),
            false,
            true
    ),
                    knight(
            Color.web("#efd0bd"),
            0.99,
            1.00,
            0,
            Color.web(CardRenderUtils.HEX_3FB3AD),
            0,
            0,
            4,
            Color.web("#2c2549"),
            null,
            0,
            false
    ),
                    queen(
            Color.web("#eed3c7"),
            0.99,
            1.00,
            2,
            Color.web(CardRenderUtils.HEX_3FB3AD),
            4,
            0,
            Color.web("#cc7187"),
            2,
            Color.web("#1d2748"),
            false,
            true,
            4,
            Color.web("#a9f0e8"),
            Color.web(CardRenderUtils.HEX_TEAL)
    ),
                    king(
            Color.web("#8f5c3f"),
            1.02,
            1.02,
            0,
            Color.web(CardRenderUtils.HEX_3FB3AD),
            1,
            0,
            Color.web("#23263f"),
            Color.web("#262a44"),
            0.78,
            true,
            false,
            false,
            Color.web(CardRenderUtils.HEX_TEAL)
    ),
            },
            {
                    // МЕЧИ — холодные, строгие, бледные тона
                    page(
            Color.web("#f1dcd2"),
            0.97,
            1.01,
            4,
            Color.web(CardRenderUtils.HEX_7F9BD6),
            1,
            2,
            null,
            3,
            Color.web("#b9bed6"),
            false,
            false
    ),
                    knight(
            Color.web("#ecd8ce"),
            0.98,
            1.04,
            3,
            Color.web(CardRenderUtils.HEX_7F9BD6),
            2,
            4,
            0,
            Color.web("#7f86a3"),
            Color.web("#8d93ad"),
            0.34,
            true
    ),
                    queen(
            Color.web("#e9d6d2"),
            0.97,
            1.02,
            3,
            Color.web(CardRenderUtils.HEX_7F9BD6),
            2,
            2,
            Color.web("#b56a7a"),
            0,
            Color.web("#c3c6dd"),
            true,
            false,
            3,
            Color.web(CardRenderUtils.HEX_A9C8FF),
            Color.web(CardRenderUtils.HEX_A9C8FF)
    ),
                    king(
            Color.web("#e6d2c8"),
            1.00,
            1.04,
            3,
            Color.web(CardRenderUtils.HEX_7F9BD6),
            2,
            4,
            Color.web("#3d4362"),
            Color.web("#3f4560"),
            1.00,
            true,
            false,
            false,
            Color.web(CardRenderUtils.HEX_A9C8FF)
    ),
            },
    };
}
