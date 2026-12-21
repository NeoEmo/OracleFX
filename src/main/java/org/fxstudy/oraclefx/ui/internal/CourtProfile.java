package org.fxstudy.oraclefx.ui.internal;

import javafx.scene.paint.Color;

/**
 * Параметры внешности придворной карты: черты лица, причёска, борода и украшения.
 */
public final class CourtProfile {
	public final Color skin;
	public final Color iris;
	public final Color lips;
	public final Color hair;
	public final Color beard;
	public final Color earring;
	public final Color crownJewel;
	public final double faceW;
	public final double faceH;
	public final double beardLen;
	public final int eyes;
	public final int brows;
	public final int mouth;
	public final int hairStyle;
	public final int earringStyle;
	public final boolean mustache;
	public final boolean freckles;
	public final boolean mole;
	public final boolean blush;

	public CourtProfile(
			Color skin,
			double faceW,
			double faceH,
			int eyes,
			Color iris,
			int brows,
			int mouth,
			Color lips,
			Color hair,
			int hairStyle,
			Color beard,
			double beardLen,
			boolean mustache,
			boolean freckles,
			boolean mole,
			boolean blush,
			int earringStyle,
			Color earring,
			Color crownJewel
	) {
		this.skin = skin;
		this.faceW = faceW;
		this.faceH = faceH;
		this.eyes = eyes;
		this.iris = iris;
		this.brows = brows;
		this.mouth = mouth;
		this.lips = lips;
		this.hair = hair;
		this.hairStyle = hairStyle;
		this.beard = beard;
		this.beardLen = beardLen;
		this.mustache = mustache;
		this.freckles = freckles;
		this.mole = mole;
		this.blush = blush;
		this.earringStyle = earringStyle;
		this.earring = earring;
		this.crownJewel = crownJewel;
	}
}
