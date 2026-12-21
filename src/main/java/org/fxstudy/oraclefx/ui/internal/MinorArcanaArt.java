package org.fxstudy.oraclefx.ui.internal;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import org.fxstudy.oraclefx.logic.model.Card;
import org.fxstudy.oraclefx.logic.model.Suit;

final class MinorArcanaArt {
	private MinorArcanaArt() {
	}

	static void drawSuitBackdrop(GraphicsContext gc, Suit suit) {
		switch (suit) {
			case CUPS -> {
				for (int i = 0; i < 5; i++) {
					double y = 392.0 + i * 14.0;
					TarotCardRenderer.wavyLine(
							gc,
							24,
							y,
							252,
							y,
							11,
							8,
							TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.20 - i * 0.03),
							2.0
					);
				}
				for (int i = 0; i < 9; i++) {
					double x = 42.0 + (i * 67.0 % 210.0);
					double y = 100.0 + (i * 41.0 % 240.0);
					TarotCardRenderer.ring(
							gc,
							x,
							y,
							4.0 + (i % 3.0) * 2.0,
							TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.16),
							1.0
					);
				}
			}
			case WANDS -> {
				for (int i = 0; i < 14; i++) {
					double x = 32.0 + (i * 71.0 % 235.0);
					double y = 100.0 + (i * 53.0 % 330.0);
					TarotCardRenderer.dot(
							gc,
							x,
							y,
							1.6 + (i % 3),
							TarotCardRenderer.alpha(TarotCardRenderer.EMBER, 0.22)
					);
				}
				gc.setStroke(TarotCardRenderer.alpha(TarotCardRenderer.EMBER, 0.10));
				gc.setLineWidth(18);
				for (int i = 0; i < 3; i++) {
					gc.strokeLine(40.0 + i * 30.0, 440, 190.0 + i * 35.0, 90);
				}
			}
			case SWORDS -> {
				gc.setStroke(TarotCardRenderer.alpha(TarotCardRenderer.STEEL, 0.10));
				for (int i = 0; i < 5; i++) {
					gc.setLineWidth(6.0 - i);
					gc.strokeLine(20, 150.0 + i * 46.0, 280, 40.0 + i * 46.0);
				}
				TarotCardRenderer.cloudPuff(gc, 78, 120, 46, TarotCardRenderer.alpha(TarotCardRenderer.STEEL, 0.10));
			}
			case PENTACLES -> {
				for (int i = 0; i < 5; i++) {
					double y = 400.0 + i * 12.0;
					TarotCardRenderer.wavyLine(
							gc,
							22,
							y,
							254,
							y,
							9,
							6,
							TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.16 - i * 0.022),
							2.0
					);
				}
				for (int i = 0; i < 7; i++) {
					double x = 40.0 + (i * 59.0 % 220.0);
					double y = 102.0 + (i * 67.0 % 110.0);
					TarotCardRenderer.star(gc, x, y, 4, 4.5, 1.1, 0, TarotCardRenderer.gold(0.22));
				}
			}
		}
	}

	static void drawAce(GraphicsContext gc, Suit suit, Color accent) {
		drawSuitBackdrop(gc, suit);
		double cx = 150;
		double cy = 262;
		TarotCardRenderer.glow(gc, cx, cy, 118, TarotCardRenderer.accentHex(accent), 0.34);
		switch (suit) {
			case CUPS -> drawAceCups(gc);
			case WANDS -> drawAceWands(gc);
			case SWORDS -> drawAceSwords(gc);
			case PENTACLES -> drawAcePentacles(gc);
		}
	}

	private static void drawAceCups(GraphicsContext gc) {
		TarotCardRenderer.cloudPuff(gc, 150, 128, 54, TarotCardRenderer.rgba(220, 210, 245, 0.22));
		// Голубь с облаткой
		TarotCardRenderer.dove(gc, 150, 128, 0.9, TarotCardRenderer.IVORY);
		TarotCardRenderer.dot(gc, 150, 150, 8, TarotCardRenderer.gold(0.95));
		TarotCardRenderer.ring(gc, 150, 150, 8, TarotCardRenderer.gold(0.9), 1.4);
		// Потоки воды
		for (int i = 0; i < 5; i++) {
			double sx = 114.0 + i * 18.0;
			TarotCardRenderer.wavyLine(
					gc,
					sx,
					248,
					sx - 14 + i * 7,
					378,
					6,
					9,
					TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.72 - i * 0.07),
					2.4
			);
		}
		TarotCardRenderer.cupIcon(gc, 150, 210, 29.0);
		// Лотос у подножия
		TarotCardRenderer.lotus(gc, 150, 392, 1.25, Color.web("#ffc0d4"), TarotCardRenderer.TEAL);
		TarotCardRenderer.wavyLine(
				gc,
				42,
				426,
				258,
				426,
				8,
				8,
				TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.5),
				2.4
		);
		TarotCardRenderer.wavyLine(
				gc,
				62,
				442,
				238,
				442,
				8,
				8,
				TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.32),
				2.0
		);
	}

	private static void drawAceWands(GraphicsContext gc) {
		TarotCardRenderer.cloudPuff(gc, 108, 140, 46, TarotCardRenderer.rgba(220, 210, 245, 0.20));
		// Рука из облака держит жезл
		gc.setFill(TarotCardRenderer.SKIN);
		gc.fillRoundRect(104, 120, 38, 26, 12, 12);
		gc.setStroke(TarotCardRenderer.SKIN);
		gc.setLineWidth(8);
		gc.strokeLine(138, 124, 158, 136);
		gc.strokeLine(136, 144, 160, 146);
		TarotCardRenderer.wandIcon(gc, 150, 262, 180, -8, 2.7);
		for (int i = 0; i < 8; i++) {
			double x = 78.0 + (i * 53.0 % 150.0);
			double y = 100.0 + (i * 61.0 % 90.0);
			TarotCardRenderer.leaf(
					gc,
					x,
					y,
					16,
					(i % 2 == 0 ? -35 : 25),
					TarotCardRenderer.alpha(TarotCardRenderer.EMBER, 0.8)
			);
		}
		for (int i = 0; i < 7; i++) {
			double x = 88.0 + (i * 47.0 % 130.0);
			double y = 340.0 + (i * 29.0 % 90.0);
			TarotCardRenderer.star(gc, x, y, 4, 5, 1.2, 0, TarotCardRenderer.gold(0.55));
		}
	}

	private static void drawAceSwords(GraphicsContext gc) {
		TarotCardRenderer.cloudPuff(gc, 96, 136, 44, TarotCardRenderer.rgba(220, 210, 245, 0.22));
		TarotCardRenderer.cloudPuff(gc, 214, 150, 40, TarotCardRenderer.rgba(220, 210, 245, 0.18));
		// Корона и ветви
		TarotCardRenderer.crown(gc, 150, 148, 1.0, TarotCardRenderer.gold(0.95), null, false);
		TarotCardRenderer.swordIcon(gc, 150, 272, 214, 0, 2.9);
		TarotCardRenderer.branch(gc, 54, 386, 84, 200, TarotCardRenderer.TEAL, 12);
		TarotCardRenderer.branch(gc, 246, 386, 216, 200, TarotCardRenderer.TEAL, 12);
		TarotCardRenderer.star(gc, 150, 112, 4, 9, 2.2, 0, TarotCardRenderer.gold(0.85));
	}

	private static void drawAcePentacles(GraphicsContext gc) {
		// Садовая арка
		gc.setStroke(TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.55));
		gc.setLineWidth(3.2);
		gc.strokeArc(46, 96, 208, 300, 0, 180, ArcType.OPEN);
		for (int i = 0; i < 14; i++) {
			double a = Math.toRadians(180 + i * 180 / 13.0);
			double x = 150 + Math.cos(a) * 104;
			double y = 246 + Math.sin(a) * 150;
			TarotCardRenderer.dot(
					gc,
					x,
					y,
					4,
					i % 2 == 0 ? TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.7) : TarotCardRenderer.gold(0.6)
			);
		}
		TarotCardRenderer.pentacleIcon(gc, 150, 268, 62, 2.5);
		for (int i = 0; i < 6; i++) {
			double x = 62.0 + (i * 71.0 % 176.0);
			double y = 398.0 + (i % 2.0) * 16.0;
			TarotCardRenderer.leaf(
					gc,
					x,
					y,
					16,
					i * 34.0,
					TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.65)
			);
		}
		TarotCardRenderer.wavyLine(
				gc,
				36,
				436,
				264,
				436,
				10,
				7,
				TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.5),
				2.2
		);
	}

	static void drawPips(GraphicsContext gc, Suit suit, int number, Color accent) {
		drawSuitBackdrop(gc, suit);
		TarotCardRenderer.glow(gc, 150, 262, 150, TarotCardRenderer.accentHex(accent), 0.20);

		int[][] rows = switch (number) {
			case 2 -> new int[][] {{1}, {1}};
			case 3 -> new int[][] {{1}, {2}};
			case 4 -> new int[][] {{2}, {2}};
			case 5 -> new int[][] {{2}, {1}, {2}};
			case 6 -> new int[][] {{2}, {2}, {2}};
			case 7 -> new int[][] {{2}, {1}, {2}, {2}};
			case 8 -> new int[][] {{2}, {2}, {2}, {2}};
			case 9 -> new int[][] {{4}, {1}, {4}};
			case 10 -> new int[][] {{4}, {2}, {4}};
			default -> new int[][] {{1}};
		};
		int rowCount = rows.length;
		int maxCols = 0;
		for (int[] r : rows) {
			maxCols = Math.max(maxCols, r[0]);
		}
		// Чем меньше значков на карте, тем крупнее каждый из них — чтобы ряд не «тонул» в пустом поле
		double pipScale = switch (number) {
			case 2, 3 -> 1.33;
			case 4 -> 1.30;
			case 5, 6 -> 1.26;
			case 7, 8 -> 1.06;
			default -> 0.96;
		};
		// чаши и так миниатюрнее остальных знаков
		double cupScale = pipScale * 1.15;
		double colStep;
		if (maxCols >= 4) {
			colStep = 51;
		} else if (maxCols == 3) {
			colStep = 70;
		} else if (maxCols == 2) {
			colStep = 88;
		} else {
			colStep = 0;
		}
		double topY = 138;
		double bottomY = 392;
		double yStep = rowCount == 1 ? 0 : (bottomY - topY) / (rowCount - 1);

		int seed = 0;
		for (int r = 0; r < rowCount; r++) {
			int count = rows[r][0];
			double y = topY + r * yStep;
			for (int c = 0; c < count; c++) {
				double x = 150 + (c - (count - 1) / 2.0) * colStep;
				switch (suit) {
					case PENTACLES -> TarotCardRenderer.pentacleIcon(gc, x, y, 18.5 * pipScale, pipScale);
					case CUPS -> TarotCardRenderer.cupIcon(gc, x, y, 11.5 * cupScale);
					case WANDS -> TarotCardRenderer.wandIcon(gc, x, y, 44 * pipScale, wandAngle(seed), pipScale * 1.22);
					case SWORDS -> TarotCardRenderer.swordIcon(gc, x, y, 50 * pipScale, 0, pipScale);
				}
				seed++;
			}
		}
		// Декоративная линия «земли» под раскладкой
		switch (suit) {
			case PENTACLES -> TarotCardRenderer.wavyLine(
					gc,
					40,
					438,
					260,
					438,
					9,
					6,
					TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.35),
					2.0
			);
			case CUPS -> TarotCardRenderer.wavyLine(
					gc,
					40,
					440,
					260,
					440,
					9,
					7,
					TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.38),
					2.2
			);
			case WANDS -> {
				for (int i = 0; i < 5; i++) {
					TarotCardRenderer.star(
							gc,
							70.0 + i * 40.0,
							434.0 + (i % 2.0) * 5.0,
							4,
							4.5,
							1.1,
							0,
							TarotCardRenderer.alpha(TarotCardRenderer.EMBER, 0.5)
					);
				}
			}
			case SWORDS -> {
				TarotCardRenderer.line(
						gc,
						70,
						438,
						230,
						438,
						1.4,
						TarotCardRenderer.alpha(TarotCardRenderer.STEEL, 0.35)
				);
				TarotCardRenderer.diamond(gc, 150, 438, 5, 9, TarotCardRenderer.alpha(TarotCardRenderer.STEEL, 0.55));
			}
		}
	}

	static double wandAngle(int seed) {
		return switch (seed % 4) {
			case 0 -> -7;
			case 1 -> 6;
			case 2 -> -4;
			default -> 8;
		};
	}

	static void drawCourt(GraphicsContext gc, Card card, Color accent) {
		drawSuitBackdrop(gc, TarotCardRenderer.suit(card));
		// 0 Page, 1 Knight, 2 Queen, 3 King
		int rank = TarotCardRenderer.courtRank(card);
		double cx = 150;
		TarotCardRenderer.glow(gc, cx, 250, 130, TarotCardRenderer.accentHex(accent), 0.26);
		drawCourtThrone(gc, card, cx, accent);
		// Мантия и плечи
		double shoulderY = rank == 0 ? 310 : 300;
		gc.setFill(
				new LinearGradient(
						0,
						shoulderY,
						0,
						450,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, TarotCardRenderer.mix(accent, Color.web("#2a1655"), 0.35)),
						new Stop(1, Color.web("#170c36"))
				)
		);
		gc.beginPath();
		gc.moveTo(cx - 16, 262);
		gc.bezierCurveTo(cx - 56, shoulderY - 6, cx - 68, shoulderY + 62, cx - 78, 444);
		gc.lineTo(cx + 78, 444);
		gc.bezierCurveTo(cx + 68, shoulderY + 62, cx + 56, shoulderY - 6, cx + 16, 262);
		gc.closePath();
		gc.fill();
		// Золотая отделка мантии
		gc.setStroke(TarotCardRenderer.gold(0.75));
		gc.setLineWidth(2.2);
		gc.beginPath();
		gc.moveTo(cx - 16, 262);
		gc.bezierCurveTo(cx - 40, shoulderY - 2, cx - 56, shoulderY + 30, cx - 62, 444);
		gc.stroke();
		gc.beginPath();
		gc.moveTo(cx + 16, 262);
		gc.bezierCurveTo(cx + 40, shoulderY - 2, cx + 56, shoulderY + 30, cx + 62, 444);
		gc.stroke();
		// Королевский/рыцарский декор плеч
		if (rank == 1) {
			gc.setFill(TarotCardRenderer.alpha(TarotCardRenderer.STEEL, 0.75));
			gc.fillOval(cx - 72, shoulderY + 4, 42, 34);
			gc.fillOval(cx + 30, shoulderY + 4, 42, 34);
			gc.setStroke(TarotCardRenderer.gold(0.7));
			gc.setLineWidth(1.6);
			gc.strokeOval(cx - 72, shoulderY + 4, 42, 34);
			gc.strokeOval(cx + 30, shoulderY + 4, 42, 34);
		}
		drawCourtHead(gc, card, rank, cx, accent);
		// Украшение на груди: символ масти
		TarotCardRenderer.glow(gc, cx, 352, 46, TarotCardRenderer.accentHex(accent), 0.35);
		switch (TarotCardRenderer.suit(card)) {
			case PENTACLES -> TarotCardRenderer.pentacleIcon(gc, cx, 352, 27, 1.2);
			case CUPS -> TarotCardRenderer.cupIcon(gc, cx, 354, 13.0);
			case WANDS -> TarotCardRenderer.wandIcon(gc, cx, 354, 56, -8, 1.15);
			case SWORDS -> TarotCardRenderer.swordIcon(gc, cx, 354, 66, 0, 1.2);
		}
		drawCourtScepter(gc, cx, rank, accent);
		gc.setFill(TarotCardRenderer.rgba(10, 6, 26, 0.55));
		gc.fillRoundRect(56, 432, 188, 18, 9, 9);
		TarotCardRenderer.line(gc, 68, 432, 232, 432, 1.0, TarotCardRenderer.gold(0.35));
	}

	private static void drawCourtThrone(GraphicsContext gc, Card card, double cx, Color accent) {
		// Тронная арка
		gc.setFill(
				new LinearGradient(
						0,
						100,
						0,
						440,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, TarotCardRenderer.alpha(accent, 0.20)),
						new Stop(1, TarotCardRenderer.rgba(8, 4, 20, 0.15))
				)
		);
		gc.fillRoundRect(66, 104, 168, 336, 60, 60);
		TarotCardRenderer.strokeRoundRect(gc, 66, 104, 168, 336, 60, 60, TarotCardRenderer.gold(0.6), 2.0);
		TarotCardRenderer.strokeRoundRect(gc, 75, 113, 150, 318, 52, 52, TarotCardRenderer.gold(0.25), 1.0);
		TarotCardRenderer.star(gc, cx, 104, 4, 11, 2.6, 0, TarotCardRenderer.gold(0.85));
		TarotCardRenderer.star(gc, 78, 168, 4, 6, 1.4, 0, TarotCardRenderer.gold(0.55));
		TarotCardRenderer.star(gc, 222, 168, 4, 6, 1.4, 0, TarotCardRenderer.gold(0.55));
		// Символы масти на фоне
		switch (TarotCardRenderer.suit(card)) {
			case CUPS -> {
				TarotCardRenderer.crescent(
						gc,
						100,
						190,
						16,
						-20,
						TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.45)
				);
				TarotCardRenderer.ring(gc, 204, 388, 18, TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.28), 1.5);
			}
			case WANDS -> {
				for (int i = 0; i < 5; i++) {
					double a = Math.toRadians(i * 72.0 - 90.0);
					TarotCardRenderer.line(
							gc,
							cx + Math.cos(a) * 76,
							330 + Math.sin(a) * 76,
							cx + Math.cos(a) * 96,
							330 + Math.sin(a) * 96,
							2,
							TarotCardRenderer.alpha(TarotCardRenderer.EMBER, 0.35)
					);
				}
			}
			case SWORDS -> {
				// у мечей облака только в верхней части — низ оставляем чистым под мантию
			}
			case PENTACLES -> {
				for (int i = 0; i < 4; i++) {
					TarotCardRenderer.leaf(
							gc,
							88.0 + i * 6.0,
							390.0 - i * 16.0,
							15,
							i % 2 == 0 ? -30 : 30,
							TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.4)
					);
					TarotCardRenderer.leaf(
							gc,
							212.0 - i * 6.0,
							390.0 - i * 16.0,
							15,
							i % 2 == 0 ? 30 : -30,
							TarotCardRenderer.alpha(TarotCardRenderer.EMERALD, 0.4)
					);
				}
			}
		}
	}

	private static void drawCourtHead(GraphicsContext gc, Card card, int rank, double cx, Color accent) {
		// Индивидуальный профиль лица: у каждой из 16 придворных карт своя внешность
		CourtProfile prof = COURT_PROFILES[TarotCardRenderer.suit(card).ordinal()][rank];
		double headR = rank == 0 ? 24 : 26;
		double headY = rank == 0 ? 228 : 224;
		double rw = headR * prof.face().widthFactor();
		double rh = headR * prof.face().heightFactor();
		// Шея и голова
		gc.setFill(TarotCardRenderer.mix(prof.colors().skin(), Color.web("#6b3b2e"), 0.30));
		gc.fillRoundRect(cx - 10, 246, 20, 34, 8, 8);
		gc.setFill(prof.colors().skin());
		gc.fillOval(cx - rw, headY - rh, rw * 2, rh * 2.1);
		// Лёгкая тень у лица
		gc.setFill(TarotCardRenderer.rgba(150, 85, 72, 0.16));
		gc.fillOval(cx - rw * 0.8, headY + 2, rw * 1.6, rh * 0.9);
		drawCourtFace(gc, cx, headY, rw, prof);
		// Причёска/головной убор по рангу
		switch (rank) {
			case 0 -> {
				// Паж: мягкий берет с пером и прядями волос
				if (prof.hair().style() == 2) {
					drawSlimLocks(gc, cx, headY, prof.colors().hair(), 294);
				}
				gc.setFill(TarotCardRenderer.mix(accent, Color.web("#2a1655"), 0.45));
				gc.fillOval(cx - 28, headY - 38, 56, 26);
				gc.setStroke(TarotCardRenderer.gold(0.8));
				gc.setLineWidth(2.0);
				gc.strokeArc(cx - 28, headY - 36, 56, 26, 0, 180, ArcType.OPEN);
				TarotCardRenderer.leaf(
						gc,
						cx + 24,
						headY - 34,
						22,
						-48,
						TarotCardRenderer.alpha(TarotCardRenderer.TEAL, 0.9)
				);
				TarotCardRenderer.star(gc, cx - 22, headY - 28, 4, 5, 1.3, 0, TarotCardRenderer.gold(0.9));
				drawPageHair(gc, cx, headY, prof);
			}
			case 1 -> {
				// Рыцарь: шлем с плюмажем
				if (prof.hair().style() == 4) {
					drawSlimLocks(gc, cx, headY, prof.colors().hair(), 288);
				}
				gc.setFill(Color.web("#8c9ab8"));
				gc.beginPath();
				gc.moveTo(cx - 28, headY - 2);
				gc.bezierCurveTo(cx - 32, headY - 40, cx + 32, headY - 40, cx + 28, headY - 2);
				gc.lineTo(cx + 24, headY - 18);
				gc.lineTo(cx - 24, headY - 18);
				gc.closePath();
				gc.fill();
				gc.setStroke(TarotCardRenderer.gold(0.8));
				gc.setLineWidth(2.0);
				gc.strokeArc(cx - 28, headY - 42, 56, 42, 0, 180, ArcType.OPEN);
				TarotCardRenderer.line(gc, cx, headY - 6, cx, headY + 6, 1.6, TarotCardRenderer.gold(0.7));
				// Плюмаж
				gc.setStroke(accent);
				gc.setLineWidth(6);
				gc.beginPath();
				gc.moveTo(cx + 4, headY - 36);
				gc.bezierCurveTo(cx + 24, headY - 58, cx + 44, headY - 44, cx + 46, headY - 20);
				gc.stroke();
				drawBeard(gc, cx, headY, rw, prof);
			}
			case 2 -> {
				// Королева: корона и длинные волосы (лицо открыто)
				drawQueenHair(gc, cx, headY, prof);
				TarotCardRenderer.crown(
						gc,
						cx,
						headY - 36,
						0.82,
						TarotCardRenderer.gold(0.96),
						prof.colors().crownJewel(),
						true
				);
			}
			case 3 -> {
				// Король: волосы, корона и борода
				gc.setFill(prof.colors().hair());
				gc.fillOval(cx - rw * 1.03, headY - 33, rw * 2.06, 22);
				TarotCardRenderer.crown(
						gc,
						cx,
						headY - 36,
						1.0,
						TarotCardRenderer.gold(0.98),
						prof.colors().crownJewel(),
						false
				);
				drawBeard(gc, cx, headY, rw, prof);
			}
			default -> {
				// nothing to draw
			}
		}
		drawCourtEarrings(gc, cx, headY, rw, prof);
	}

	private static void drawCourtScepter(GraphicsContext gc, double cx, int rank, Color accent) {
		// Скипетр/атрибут в руке (для Короля и Королевы)
		if (rank >= 2) {
			double side = rank == 2 ? -1 : 1;
			double x = cx + side * 82;
			TarotCardRenderer.line(gc, x, 282, x, 404, 5, TarotCardRenderer.gold(0.85));
			TarotCardRenderer.glow(gc, x, 276, 20, TarotCardRenderer.accentHex(accent), 0.45);
			if (rank == 2) {
				TarotCardRenderer.crescent(gc, x, 272, 14, 0, TarotCardRenderer.TEAL);
			} else {
				TarotCardRenderer.star(gc, x, 272, 4, 16, 4, 0, TarotCardRenderer.gold(0.98));
				TarotCardRenderer.dot(gc, x, 272, 5, accent);
			}
			TarotCardRenderer.dot(gc, x, 400, 5.5, TarotCardRenderer.gold(0.95));
		}
		// Лента-подпись под фигурой
	}

	// =====================================================================
	//  Индивидуальные профили лиц придворных карт
	// =====================================================================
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

	// Порядок мастей = порядок Suit: PENTACLES, WANDS, CUPS, SWORDS; ранг = courtRank: Паж, Рыцарь, Королева, Король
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
					  Color.web(TarotCardRenderer.HEX_FFD166),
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
								  Color.web(TarotCardRenderer.HEX_E0A537),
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
									Color.web(TarotCardRenderer.HEX_E0A537),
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
									   Color.web(TarotCardRenderer.HEX_E0A537),
									   4,
									   3,
									   Color.web("#c4503f"),
									   1,
									   Color.web("#c8502a"),
									   true,
									   true,
									   2,
									   Color.web("#ffb36b"),
									   Color.web(TarotCardRenderer.HEX_EMBER)
							   ),
							   king(
									   Color.web("#b97c52"),
									   1.04,
									   1.03,
									   3,
									   Color.web(TarotCardRenderer.HEX_E0A537),
									   2,
									   3,
									   Color.web("#a8492a"),
									   Color.web("#c5562c"),
									   0.85,
									   true,
									   false,
									   false,
									   Color.web(TarotCardRenderer.HEX_EMBER)
							   ),
								   },
								   		{
									   // КУБКИ — мягкие, мечтательные, прохладные сине-бирюзовые тона
										   page(
												   Color.web("#f4d3c2"),
												   0.98,
												   0.97,
												   1,
												   Color.web(TarotCardRenderer.HEX_3FB3AD),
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
													 Color.web(TarotCardRenderer.HEX_3FB3AD),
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
														Color.web(TarotCardRenderer.HEX_3FB3AD),
														4,
														0,
														Color.web("#cc7187"),
														2,
														Color.web("#1d2748"),
														false,
														true,
														4,
														Color.web("#a9f0e8"),
														Color.web(TarotCardRenderer.HEX_TEAL)
												),
												   king(
														   Color.web("#8f5c3f"),
														   1.02,
														   1.02,
														   0,
														   Color.web(TarotCardRenderer.HEX_3FB3AD),
														   1,
														   0,
														   Color.web("#23263f"),
														   Color.web("#262a44"),
														   0.78,
														   true,
														   false,
														   false,
														   Color.web(TarotCardRenderer.HEX_TEAL)
												   ),
													   },
													   		{
														   // МЕЧИ — холодные, строгие, бледные тона
															   page(
																	   Color.web("#f1dcd2"),
																	   0.97,
																	   1.01,
																	   4,
																	   Color.web(TarotCardRenderer.HEX_7F9BD6),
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
																		 Color.web(TarotCardRenderer.HEX_7F9BD6),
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
																			Color.web(TarotCardRenderer.HEX_7F9BD6),
																			2,
																			2,
																			Color.web("#b56a7a"),
																			0,
																			Color.web("#c3c6dd"),
																			true,
																			false,
																			3,
																			Color.web(TarotCardRenderer.HEX_A9C8FF),
																			Color.web(TarotCardRenderer.HEX_A9C8FF)
																	),
																	   king(
																			   Color.web("#e6d2c8"),
																			   1.00,
																			   1.04,
																			   3,
																			   Color.web(TarotCardRenderer.HEX_7F9BD6),
																			   2,
																			   4,
																			   Color.web("#3d4362"),
																			   Color.web("#3f4560"),
																			   1.00,
																			   true,
																			   false,
																			   false,
																			   Color.web(TarotCardRenderer.HEX_A9C8FF)
																	   ),
																		   },
																		   };

																		   // ---------------------------------------------------------------- лица
																		   static void drawCourtFace(
																				   GraphicsContext gc,
																				   double cx,
																				   double headY,
																				   double rw,
																				   CourtProfile p
																		   ) {
																			   // Румянец
																			   if (p.details().blush()) {
																				   gc.setFill(TarotCardRenderer.rgba(230, 110, 120, 0.20));
																				   gc.fillOval(cx - rw * 0.88, headY + 2.6, 9.5, 5.5);
																				   gc.fillOval(cx + rw * 0.88 - 9.5, headY + 2.6, 9.5, 5.5);
																			   }
																			   // Веснушки
																			   if (p.details().freckles()) {
																				   Color fc =
																				   		TarotCardRenderer.alpha(
																					   TarotCardRenderer.mix(p.colors().skin(), Color.web("#9a5a3a"), 0.65),
																					   0.60
																				   );
																				   double[][] pts = {
																				   		{-10.2, 0.7},
																				   		{-7.4, 2.5},
																				   		{-11.4, 2.9},
																				   		{0.8, 3.0},
																				   		{7.4, 2.5},
																				   		{10.2, 0.7},
																				   		{11.4, 2.9},
																				   };
																				   for (double[] q : pts) {
																					   TarotCardRenderer.dot(gc, cx + q[0], headY + q[1], 0.8, fc);
																				   }
																			   }
																			   // Нос
																			   gc.setStroke(TarotCardRenderer.alpha(
																					   TarotCardRenderer.mix(p.colors().skin(), Color.web("#6b3b2e"), 0.55),
																					   0.80
																			   ));
																			   gc.setLineWidth(1.25);
																			   gc.beginPath();
																			   gc.moveTo(cx - 1.1, headY + 2.0);
																			   gc.quadraticCurveTo(cx - 1.9, headY + 4.4, cx + 0.7, headY + 4.9);
																			   gc.stroke();

																			   double ex = Math.min(10.6, rw * 0.40);
																			   double ey = headY - 1.6;
																			   Color lineCol =
																			   		TarotCardRenderer.mix(p.colors().skin(), Color.web("#2a1528"), 0.78);
																			   switch (p.face().eyes()) {
																				   case 0 -> {
																					   drawOpenEye(gc, cx - ex, ey, 4.6, 2.8, p.colors().iris(), 0, lineCol);
																					   drawOpenEye(gc, cx + ex, ey, 4.6, 2.8, p.colors().iris(), 0, lineCol);
																				   }
																				   case 1 -> {
																					   drawOpenEye(gc, cx - ex, ey, 5.2, 3.3, p.colors().iris(), 0, lineCol);
																					   drawOpenEye(gc, cx + ex, ey, 5.2, 3.3, p.colors().iris(), 0, lineCol);
																				   }
																				   case 2 -> {
																					   drawClosedEye(gc, cx - ex, ey, -1, lineCol);
																					   drawClosedEye(gc, cx + ex, ey, 1, lineCol);
																				   }
																				   case 3 -> {
																					   drawSternEye(gc, cx - ex, ey, -1, p.colors().iris(), lineCol);
																					   drawSternEye(gc, cx + ex, ey, 1, p.colors().iris(), lineCol);
																				   }
																				   case 4 -> {
																					   drawOpenEye(gc, cx - ex, ey, 4.8, 2.9, p.colors().iris(), 1.7, lineCol);
																					   drawOpenEye(gc, cx + ex, ey, 4.8, 2.9, p.colors().iris(), 1.7, lineCol);
																				   }
																				   default -> {
																					   // nothing to draw
																				   }
																			   }
																			   // Брови
																			   Color browCol =
																			   		TarotCardRenderer.mix(p.colors().hair(), Color.web("#1f1426"), 0.35);
																			   double by = headY - 7.3;
																			   switch (p.face().brows()) {
																				   case 0 -> {
																					   drawBrow(gc, cx - ex, by, -1, 0, browCol, 1.6);
																					   drawBrow(gc, cx + ex, by, 1, 0, browCol, 1.6);
																				   }
																				   case 1 -> {
																					   drawBrow(gc, cx - ex, by, -1, 1, browCol, 1.7);
																					   drawBrow(gc, cx + ex, by, 1, 1, browCol, 1.7);
																				   }
																				   case 2 -> {
																					   drawBrow(gc, cx - ex, by, -1, 2, browCol, 1.9);
																					   drawBrow(gc, cx + ex, by, 1, 2, browCol, 1.9);
																				   }
																				   case 3 -> {
																					   drawBrow(gc, cx - ex, by, -1, 1, browCol, 1.6);
																					   drawBrow(gc, cx + ex, by - 2.4, 1, 0, browCol, 1.6);
																				   }
																				   case 4 -> {
																					   drawBrow(gc, cx - ex, by + 0.3, -1, 4, browCol, 1.2);
																					   drawBrow(gc, cx + ex, by + 0.3, 1, 4, browCol, 1.2);
																				   }
																				   default -> {
																					   // nothing to draw
																				   }
																			   }
																			   // Губы
																			   double my = headY + 9.3;
																			   Color lipLine = p.colors().lips() != null
																			   		? TarotCardRenderer.mix(p.colors().lips(), Color.web("#3a1626"), 0.45)
																			   		: TarotCardRenderer.mix(p.colors().skin(), Color.web("#7a2f3c"), 0.62);
																			   if (p.colors().lips() != null && p.face().mouth() != 4) {
																				   gc.setFill(TarotCardRenderer.alpha(p.colors().lips(), 0.45));
																				   gc.fillOval(cx - 3.2, my + 0.2, 6.4, 2.9);
																			   }
																			   gc.setStroke(lipLine);
																			   gc.setLineWidth(1.5);
																			   switch (p.face().mouth()) {
																				   case 0 -> {
																					   gc.beginPath();
																					   gc.moveTo(cx - 4.8, my - 0.3);
																					   gc.quadraticCurveTo(cx, my + 2.3, cx + 4.8, my - 0.3);
																					   gc.stroke();
																				   }
																				   case 1 -> {
																					   gc.beginPath();
																					   gc.moveTo(cx - 6.2, my - 0.7);
																					   gc.quadraticCurveTo(cx, my + 3.7, cx + 6.2, my - 0.7);
																					   gc.stroke();
																				   }
																				   case 2 -> TarotCardRenderer.line(
																						   gc,
																						   cx - 4.2,
																						   my + 0.4,
																						   cx + 4.2,
																						   my + 0.4,
																						   1.5,
																						   lipLine
																				   );
																				   case 3 -> {
																					   gc.beginPath();
																					   gc.moveTo(cx - 5.2, my + 0.9);
																					   gc.quadraticCurveTo(cx + 1.2, my + 2.7, cx + 6.0, my - 1.4);
																					   gc.stroke();
																					   TarotCardRenderer.dot(gc, cx + 6.4, my - 1.8, 0.8, lipLine);
																				   }
																				   case 4 -> {
																					   gc.beginPath();
																					   gc.moveTo(cx - 5.0, my + 1.5);
																					   gc.quadraticCurveTo(cx, my - 1.0, cx + 5.0, my + 1.5);
																					   gc.stroke();
																				   }
																				   default -> {
																					   // nothing to draw
																				   }
																			   }
																			   // Родинка
																			   if (p.details().mole()) {
																				   TarotCardRenderer.dot(
																						   gc,
																						   cx + rw * 0.44,
																						   headY + 5.6,
																						   0.95,
																						   TarotCardRenderer.rgba(70, 35, 45, 0.85)
																				   );
																			   }
																		   }

																		   static void drawOpenEye(
																				   GraphicsContext gc,
																				   double x,
																				   double y,
																				   double hw,
																				   double hh,
																				   Color iris,
																				   double shift,
																				   Color lineCol
																		   ) {
																			   gc.setFill(TarotCardRenderer.rgba(252, 246, 240, 0.96));
																			   gc.fillOval(x - hw, y - hh, hw * 2, hh * 2);
																			   double r = hh * 0.80;
																			   double ix = x + shift;
																			   TarotCardRenderer.dot(gc, ix, y + 0.15, r, iris);
																			   TarotCardRenderer.dot(
																					   gc,
																					   ix,
																					   y + 0.15,
																					   r * 0.48,
																					   TarotCardRenderer.rgba(22, 12, 30, 0.92)
																			   );
																			   TarotCardRenderer.dot(
																					   gc,
																					   ix - r * 0.34,
																					   y - r * 0.30,
																					   Math.max(0.6, r * 0.30),
																					   TarotCardRenderer.rgba(255, 255, 255, 0.92)
																			   );
																			   // Верхнее веко с ресничным контуром
																			   gc.setStroke(lineCol);
																			   gc.setLineWidth(1.45);
																			   gc.beginPath();
																			   gc.moveTo(x - hw - 0.5, y + 0.2);
																			   gc.quadraticCurveTo(x, y - hh - 1.6, x + hw + 0.5, y + 0.2);
																			   gc.stroke();
																			   // Нижнее веко
																			   gc.setStroke(TarotCardRenderer.alpha(lineCol, 0.30));
																			   gc.setLineWidth(0.9);
																			   gc.beginPath();
																			   gc.moveTo(x - hw * 0.8, y + hh * 0.75);
																			   gc.quadraticCurveTo(x, y + hh + 0.5, x + hw * 0.8, y + hh * 0.75);
																			   gc.stroke();
																		   }

																		   static void drawClosedEye(
																				   GraphicsContext gc,
																				   double x,
																				   double y,
																				   int side,
																				   Color lineCol
																		   ) {
																			   gc.setStroke(lineCol);
																			   gc.setLineWidth(1.6);
																			   gc.beginPath();
																			   gc.moveTo(x - 5.0, y + 0.1);
																			   gc.quadraticCurveTo(x, y + 3.2, x + 5.0, y + 0.1);
																			   gc.stroke();
																			   // Ресничка у внешнего уголка
																			   TarotCardRenderer.line(
																					   gc,
																					   x + side * 5.0,
																					   y + 0.1,
																					   x + side * 6.6,
																					   y - 1.1,
																					   1.2,
																					   lineCol
																			   );
																		   }

																		   static void drawSternEye(
																				   GraphicsContext gc,
																				   double x,
																				   double y,
																				   int side,
																				   Color iris,
																				   Color lineCol
																		   ) {
																			   gc.setFill(TarotCardRenderer.rgba(250, 244, 238, 0.95));
																			   gc.fillOval(x - 4.8, y - 1.7, 9.6, 3.4);
																			   TarotCardRenderer.dot(gc, x, y + 0.1, 1.85, iris);
																			   TarotCardRenderer.dot(
																					   gc,
																					   x,
																					   y + 0.1,
																					   0.9,
																					   TarotCardRenderer.rgba(22, 12, 30, 0.92)
																			   );
																			   TarotCardRenderer.dot(
																					   gc,
																					   x - 0.5,
																					   y - 0.35,
																					   0.55,
																					   TarotCardRenderer.rgba(255, 255, 255, 0.9)
																			   );
																			   // Верхнее веко: внешний уголок выше внутреннего
																			   gc.setStroke(lineCol);
																			   gc.setLineWidth(1.6);
																			   gc.beginPath();
																			   gc.moveTo(x + side * 5.2, y - 0.9);
																			   gc.quadraticCurveTo(x, y - 1.6, x - side * 5.2, y + 0.8);
																			   gc.stroke();
																		   }

																		   static void drawBrow(
																				   GraphicsContext gc,
																				   double x,
																				   double y,
																				   int side,
																				   int style,
																				   Color color,
																				   double lw
																		   ) {
																			   gc.setStroke(color);
																			   gc.setLineWidth(lw);
																			   gc.beginPath();
																			   switch (style) {
																				   case 0 -> {
																					   // мягкая дуга
																					   gc.moveTo(x - 5.2, y + 0.9);
																					   gc.quadraticCurveTo(x, y - 1.7, x + 5.2, y + 0.9);
																				   }
																				   case 1 -> {
																					   // спокойная прямая
																					   gc.moveTo(x - 5.0, y + 0.3);
																					   gc.quadraticCurveTo(x, y - 0.4, x + 5.0, y + 0.1);
																				   }
																				   case 2 -> {
																					   // суровая: внешний конец вверх, внутренний вниз
																					   gc.moveTo(x + side * 5.4, y - 0.9);
																					   gc.quadraticCurveTo(x, y + 0.1, x - side * 5.4, y + 1.6);
																				   }
																				   case 4 -> {
																					   // тонкая изящная дуга
																					   gc.moveTo(x - side * 5.6, y + 1.2);
																					   gc.quadraticCurveTo(x, y - 2.6, x + side * 5.6, y + 1.8);
																				   }
																				   default -> {
																					   gc.moveTo(x - 5, y);
																					   gc.lineTo(x + 5, y);
																				   }
																			   }
																			   gc.stroke();
																		   }

																		   // ---------------------------------------------------------------- волосы, борода, украшения
																		   static void drawQueenHair(
																				   GraphicsContext gc,
																				   double cx,
																				   double headY,
																				   CourtProfile p
																		   ) {
																			   Color hair = p.colors().hair();
																			   boolean wavy = p.hair().style() == 1 || p.hair().style() == 2;
																			   int hairStyle = p.hair().style();
																			   double[] hairSizes = switch (hairStyle) {
																				   case 2 -> new double[] {50, 42};
																				   case 1 -> new double[] {48, 40};
																				   default -> new double[] {44, 44};
																			   };
																			   double out = hairSizes[0];
																			   double mid = hairSizes[1];
																			   double end = p.hair().style() == 2 ? 36 : 34;
																			   gc.setFill(hair);
																			   // Левая прядь
																			   gc.beginPath();
																			   gc.moveTo(cx - 24, headY - 18);
																			   gc.bezierCurveTo(cx - out, headY + 14, cx - mid, headY + 54, cx - end, 302);
																			   gc.lineTo(cx - 16, 296);
																			   gc.bezierCurveTo(cx - 24, headY + 42, cx - 22, headY + 10, cx - 13, headY - 16);
																			   gc.closePath();
																			   gc.fill();
																			   // Правая прядь
																			   gc.beginPath();
																			   gc.moveTo(cx + 24, headY - 18);
																			   gc.bezierCurveTo(cx + out, headY + 14, cx + mid, headY + 54, cx + end, 302);
																			   gc.lineTo(cx + 16, 296);
																			   gc.bezierCurveTo(cx + 24, headY + 42, cx + 22, headY + 10, cx + 13, headY - 16);
																			   gc.closePath();
																			   gc.fill();
																			   if (p.hair().style() == 2) {
																				   // Круглые завитки у плеч
																				   gc.fillOval(cx - end - 8, 288, 16, 18);
																				   gc.fillOval(cx + end - 8, 288, 16, 18);
																			   }
																			   // Шапочка волос надо лбом
																			   gc.fillOval(cx - 27, headY - 35, 54, 24);
																			   // Блик на волосах
																			   gc.setStroke(TarotCardRenderer.alpha(
																					   TarotCardRenderer.mix(hair, Color.WHITE, 0.45),
																					   0.42
																			   ));
																			   gc.setLineWidth(1.5);
																			   gc.beginPath();
																			   gc.moveTo(cx - 16, headY - 26);
																			   gc.quadraticCurveTo(cx, headY - 32, cx + 16, headY - 26);
																			   gc.stroke();
																			   if (wavy) {
																				   gc.beginPath();
																				   gc.moveTo(cx - 31, headY + 12);
																				   gc.quadraticCurveTo(cx - 37, headY + 30, cx - 32, headY + 46);
																				   gc.stroke();
																				   gc.beginPath();
																				   gc.moveTo(cx + 31, headY + 12);
																				   gc.quadraticCurveTo(cx + 37, headY + 30, cx + 32, headY + 46);
																				   gc.stroke();
																			   }
																		   }

																		   static void drawSlimLocks(
																				   GraphicsContext gc,
																				   double cx,
																				   double headY,
																				   Color hair,
																				   double endY
																		   ) {
																			   gc.setFill(hair);
																			   // Левая прядь
																			   gc.beginPath();
																			   gc.moveTo(cx - 23, headY - 16);
																			   gc.bezierCurveTo(cx - 40, headY + 12, cx - 36, headY + 44, cx - 29, endY);
																			   gc.lineTo(cx - 15, endY - 5);
																			   gc.bezierCurveTo(cx - 21, headY + 36, cx - 21, headY + 8, cx - 12, headY - 15);
																			   gc.closePath();
																			   gc.fill();
																			   // Правая прядь
																			   gc.beginPath();
																			   gc.moveTo(cx + 23, headY - 16);
																			   gc.bezierCurveTo(cx + 40, headY + 12, cx + 36, headY + 44, cx + 29, endY);
																			   gc.lineTo(cx + 15, endY - 5);
																			   gc.bezierCurveTo(cx + 21, headY + 36, cx + 21, headY + 8, cx + 12, headY - 15);
																			   gc.closePath();
																			   gc.fill();
																		   }

																		   static void drawPageHair(
																				   GraphicsContext gc,
																				   double cx,
																				   double headY,
																				   CourtProfile p
																		   ) {
																			   gc.setFill(p.colors().hair());
																			   switch (p.hair().style()) {
																				   case 0 -> {
																					   // короткие пряди у висков
																					   gc.fillOval(cx - 27.5, headY - 11, 8.5, 17);
																					   gc.fillOval(cx + 19, headY - 11, 8.5, 17);
																				   }
																				   case 1 -> {
																					   // зачёс набок
																					   gc.beginPath();
																					   gc.moveTo(cx - 21, headY - 13);
																					   gc.quadraticCurveTo(cx - 2, headY - 15, cx + 16, headY - 10);
																					   gc.quadraticCurveTo(cx + 23, headY - 8, cx + 26, headY - 1);
																					   gc.quadraticCurveTo(cx + 12, headY - 7, cx - 4, headY - 8);
																					   gc.quadraticCurveTo(cx - 14, headY - 9, cx - 22, headY - 5);
																					   gc.closePath();
																					   gc.fill();
																					   gc.fillOval(cx - 27.5, headY - 10, 7.5, 12);
																				   }
																				   case 2 -> {
																					   // длинные локоны уже нарисованы; маленькие пряди у висков
																					   gc.fillOval(cx - 27, headY - 11, 6.5, 12);
																					   gc.fillOval(cx + 20.5, headY - 11, 6.5, 12);
																				   }
																				   case 3 -> {
																					   // «ветер» влево
																					   gc.beginPath();
																					   gc.moveTo(cx + 21, headY - 13);
																					   gc.quadraticCurveTo(cx + 4, headY - 16, cx - 14, headY - 12);
																					   gc.quadraticCurveTo(cx - 26, headY - 10, cx - 33, headY - 2);
																					   gc.quadraticCurveTo(cx - 22, headY - 8, cx - 10, headY - 9.5);
																					   gc.quadraticCurveTo(cx + 6, headY - 10.5, cx + 19, headY - 9.5);
																					   gc.closePath();
																					   gc.fill();
																					   gc.fillOval(cx + 20.5, headY - 10, 6.5, 12);
																				   }
																				   default -> {
																					   // nothing to draw
																				   }
																			   }
																		   }

																		   static void drawBeard(
																				   GraphicsContext gc,
																				   double cx,
																				   double headY,
																				   double rw,
																				   CourtProfile p
																		   ) {
																			   if (p.colors().beard() == null || p.hair().beardLength() <= 0) {
																				   return;
																			   }
																			   // Короткая щетина (len <= 0.32) — полупрозрачная, полноценная борода — плотная
																			   double opacity = p.hair().beardLength() <= 0.32 ? 0.42 : 0.96;
																			   double hw = rw * 0.92;
																			   double len = p.hair().beardLength();
																			   double topY = headY + 10;
																			   gc.setFill(TarotCardRenderer.alpha(p.colors().beard(), opacity));
																			   gc.beginPath();
																			   gc.moveTo(cx - hw, topY);
																			   gc.bezierCurveTo(
																					   cx - hw * 1.12,
																					   topY + 44 * len,
																					   cx - hw * 0.42,
																					   topY + 66 * len,
																					   cx,
																					   topY + 72 * len
																			   );
																			   gc.bezierCurveTo(
																					   cx + hw * 0.42,
																					   topY + 66 * len,
																					   cx + hw * 1.12,
																					   topY + 44 * len,
																					   cx + hw,
																					   topY
																			   );
																			   gc.bezierCurveTo(
																					   cx + hw * 0.40,
																					   topY + 14,
																					   cx - hw * 0.40,
																					   topY + 14,
																					   cx - hw,
																					   topY
																			   );
																			   gc.closePath();
																			   gc.fill();
																			   // Пряди на длинной бороде
																			   if (len >= 0.7) {
																				   Color strand = TarotCardRenderer.alpha(
																						   TarotCardRenderer.mix(p.colors().beard(), Color.web("#000000"), 0.25),
																						   0.35 * opacity
																				   );
																				   gc.setStroke(strand);
																				   gc.setLineWidth(1.2);
																				   gc.beginPath();
																				   gc.moveTo(cx - hw * 0.36, topY + 22);
																				   gc.quadraticCurveTo(
																						   cx - hw * 0.32,
																						   topY + 48 * len,
																						   cx - hw * 0.10,
																						   topY + 64 * len
																				   );
																				   gc.stroke();
																				   gc.beginPath();
																				   gc.moveTo(cx + hw * 0.36, topY + 22);
																				   gc.quadraticCurveTo(
																						   cx + hw * 0.32,
																						   topY + 48 * len,
																						   cx + hw * 0.10,
																						   topY + 64 * len
																				   );
																				   gc.stroke();
																				   TarotCardRenderer.line(
																						   gc,
																						   cx,
																						   topY + 28,
																						   cx,
																						   topY + 62 * len,
																						   1.1,
																						   TarotCardRenderer.alpha(
																								   TarotCardRenderer.mix(p.colors().beard(), Color.web("#000000"), 0.22),
																								   0.30 * opacity
																						   )
																				   );
																			   }
																			   // Усы: под носом, кончиками к уголкам рта
																			   if (p.hair().mustache()) {
																				   gc.setStroke(TarotCardRenderer.alpha(p.colors().beard(), 0.92));
																				   gc.setLineWidth(2.1);
																				   gc.beginPath();
																				   gc.moveTo(cx - 0.4, headY + 6.3);
																				   gc.quadraticCurveTo(cx - 6, headY + 5.0, cx - 11.4, headY + 8.1);
																				   gc.stroke();
																				   gc.beginPath();
																				   gc.moveTo(cx + 0.4, headY + 6.3);
																				   gc.quadraticCurveTo(cx + 6, headY + 5.0, cx + 11.4, headY + 8.1);
																				   gc.stroke();
																			   }
																		   }

																		   static void drawCourtEarrings(
																				   GraphicsContext gc,
																				   double cx,
																				   double headY,
																				   double rw,
																				   CourtProfile p
																		   ) {
																			   if (p.details().earringStyle() <= 0 || p.colors().earring() == null) {
																				   return;
																			   }
																			   double x = rw + 1.6;
																			   double y = headY + 7.5;
																			   for (int side = -1; side <= 1; side += 2) {
																				   double ex = cx + side * x;
																				   switch (p.details().earringStyle()) {
																					   case 1 -> TarotCardRenderer.dot(gc, ex, y, 1.9, p.colors().earring());
																					   case 2 -> {
																						   TarotCardRenderer.line(
																								   gc,
																								   ex,
																								   y - 1,
																								   ex,
																								   y + 3.5,
																								   1.0,
																								   TarotCardRenderer.gold(0.85)
																						   );
																						   TarotCardRenderer.dot(gc, ex, y + 5.2, 2.4, p.colors().earring());
																					   }
																					   case 3 -> TarotCardRenderer.diamond(
																							   gc,
																							   ex,
																							   y + 3.0,
																							   2.6,
																							   4.2,
																							   p.colors().earring()
																					   );
																					   case 4 -> {
																						   TarotCardRenderer.ring(gc, ex, y + 2.4, 2.5, p.colors().earring(), 1.3);
																						   TarotCardRenderer.dot(
																								   gc,
																								   ex,
																								   y + 2.4,
																								   1.1,
																								   TarotCardRenderer.rgba(255, 255, 255, 0.85)
																						   );
																					   }
																					   default -> {
																						   // nothing to draw
																					   }
																				   }
																			   }
																		   }
																	   }
