package org.fxstudy.oraclefx.ui.internal.art.minor;

import javafx.scene.paint.Color;
import org.fxstudy.oraclefx.ui.internal.art.CardPalette;

/**
 * Индивидуальные профили внешности придворных карт.
 */
@Deprecated(forRemoval = true)
final class CourtProfiles {
    private CourtProfiles() {
    }

    static CourtProfile pageProfile(
            Color skinColor,
            double faceWidthFactor,
            double faceHeightFactor,
            int eyeStyle,
            Color irisColor,
            int browStyle,
            int mouthStyle,
            Color lipsColor,
            int hairStyle,
            Color hairColor,
            boolean hasFreckles,
            boolean hasBlush
    ) {
        return new CourtProfile(
                new CourtColors(skinColor, irisColor, lipsColor, hairColor, null, null, null),
                new CourtFace(faceWidthFactor, faceHeightFactor, eyeStyle, browStyle, mouthStyle),
                new CourtHair(hairStyle, 0, false),
                new CourtDetails(hasFreckles, false, hasBlush, 0)
        );
    }

    static CourtProfile knightProfile(
            Color skinColor,
            double faceWidthFactor,
            double faceHeightFactor,
            int eyeStyle,
            Color irisColor,
            int browStyle,
            int mouthStyle,
            int hairStyle,
            Color hairColor,
            Color beardColor,
            double beardLength,
            boolean hasMustache
    ) {
        return new CourtProfile(
                new CourtColors(skinColor, irisColor, null, hairColor, beardColor, null, null),
                new CourtFace(faceWidthFactor, faceHeightFactor, eyeStyle, browStyle, mouthStyle),
                new CourtHair(hairStyle, beardLength, hasMustache),
                new CourtDetails(false, false, false, 0)
        );
    }

    static CourtProfile queenProfile(
            Color skinColor,
            double faceWidthFactor,
            double faceHeightFactor,
            int eyeStyle,
            Color irisColor,
            int browStyle,
            int mouthStyle,
            Color lipsColor,
            int hairStyle,
            Color hairColor,
            boolean hasMole,
            boolean hasBlush,
            int earringStyle,
            Color earringColor,
            Color crownJewelColor
    ) {
        return new CourtProfile(
                new CourtColors(skinColor, irisColor, lipsColor, hairColor, null, earringColor, crownJewelColor),
                new CourtFace(faceWidthFactor, faceHeightFactor, eyeStyle, browStyle, mouthStyle),
                new CourtHair(hairStyle, 0, false),
                new CourtDetails(false, hasMole, hasBlush, earringStyle)
        );
    }

    static CourtProfile kingProfile(
            Color skinColor,
            double faceWidthFactor,
            double faceHeightFactor,
            int eyeStyle,
            Color irisColor,
            int browStyle,
            int mouthStyle,
            Color hairColor,
            Color beardColor,
            double beardLength,
            boolean hasMustache,
            boolean hasFreckles,
            boolean hasMole,
            Color crownJewelColor
    ) {
        return new CourtProfile(
                new CourtColors(skinColor, irisColor, null, hairColor, beardColor, null, crownJewelColor),
                new CourtFace(faceWidthFactor, faceHeightFactor, eyeStyle, browStyle, mouthStyle),
                new CourtHair(0, beardLength, hasMustache),
                new CourtDetails(hasFreckles, hasMole, false, 0)
        );
    }

    static final CourtProfile[][] COURT_PROFILES = {
            {
                    // ПЕНТАКЛИ — надёжные, земные, тёплые тона
                    pageProfile(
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
                    knightProfile(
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
                    queenProfile(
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
            CardPalette.BRIGHT_GOLD,
            Color.web("#6fd39a")
    ),
                    kingProfile(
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
                    pageProfile(
            Color.web("#d9a274"),
            0.99,
            1.00,
            1,
            CardPalette.AMBER,
            3,
            3,
            null,
            1,
            Color.web("#b8552c"),
            false,
            false
    ),
                    knightProfile(
            Color.web("#c08a5e"),
            1.00,
            1.03,
            1,
            CardPalette.AMBER,
            2,
            3,
            0,
            Color.web("#9e4a25"),
            Color.web("#a8492a"),
            0.42,
            true
    ),
                    queenProfile(
            Color.web("#c98f62"),
            0.98,
            1.02,
            1,
            CardPalette.AMBER,
            4,
            3,
            Color.web("#c4503f"),
            1,
            Color.web("#c8502a"),
            true,
            true,
            2,
            Color.web("#ffb36b"),
            CardPalette.EMBER
    ),
                    kingProfile(
            Color.web("#b97c52"),
            1.04,
            1.03,
            3,
            CardPalette.AMBER,
            2,
            3,
            Color.web("#a8492a"),
            Color.web("#c5562c"),
            0.85,
            true,
            false,
            false,
            CardPalette.EMBER
    ),
            },
            {
                    // КУБКИ — мягкие, мечтательные, прохладные сине-бирюзовые тона
                    pageProfile(
            Color.web("#f4d3c2"),
            0.98,
            0.97,
            1,
            CardPalette.SEA_GREEN,
            4,
            1,
            Color.web("#d17f8c"),
            2,
            Color.web("#2b2547"),
            false,
            true
    ),
                    knightProfile(
            Color.web("#efd0bd"),
            0.99,
            1.00,
            0,
            CardPalette.SEA_GREEN,
            0,
            0,
            4,
            Color.web("#2c2549"),
            null,
            0,
            false
    ),
                    queenProfile(
            Color.web("#eed3c7"),
            0.99,
            1.00,
            2,
            CardPalette.SEA_GREEN,
            4,
            0,
            Color.web("#cc7187"),
            2,
            Color.web("#1d2748"),
            false,
            true,
            4,
            Color.web("#a9f0e8"),
            CardPalette.TEAL
    ),
                    kingProfile(
            Color.web("#8f5c3f"),
            1.02,
            1.02,
            0,
            CardPalette.SEA_GREEN,
            1,
            0,
            Color.web("#23263f"),
            Color.web("#262a44"),
            0.78,
            true,
            false,
            false,
            CardPalette.TEAL
    ),
            },
            {
                    // МЕЧИ — холодные, строгие, бледные тона
                    pageProfile(
            Color.web("#f1dcd2"),
            0.97,
            1.01,
            4,
            CardPalette.BLUE_VIOLET,
            1,
            2,
            null,
            3,
            Color.web("#b9bed6"),
            false,
            false
    ),
                    knightProfile(
            Color.web("#ecd8ce"),
            0.98,
            1.04,
            3,
            CardPalette.BLUE_VIOLET,
            2,
            4,
            0,
            Color.web("#7f86a3"),
            Color.web("#8d93ad"),
            0.34,
            true
    ),
                    queenProfile(
            Color.web("#e9d6d2"),
            0.97,
            1.02,
            3,
            CardPalette.BLUE_VIOLET,
            2,
            2,
            Color.web("#b56a7a"),
            0,
            Color.web("#c3c6dd"),
            true,
            false,
            3,
            CardPalette.PERIWINKLE,
            CardPalette.PERIWINKLE
    ),
                    kingProfile(
            Color.web("#e6d2c8"),
            1.00,
            1.04,
            3,
            CardPalette.BLUE_VIOLET,
            2,
            4,
            Color.web("#3d4362"),
            Color.web("#3f4560"),
            1.00,
            true,
            false,
            false,
            CardPalette.PERIWINKLE
    ),
            },
    };
}
