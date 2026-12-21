package org.fxstudy.oraclefx.ui;

import java.util.Locale;
import javafx.geometry.VPos;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import org.fxstudy.oraclefx.logic.model.Card;
import org.fxstudy.oraclefx.logic.model.MajorArcana;
import org.fxstudy.oraclefx.logic.model.MinorArcana;
import org.fxstudy.oraclefx.logic.model.Rank;
import org.fxstudy.oraclefx.logic.model.Suit;

/**
 * Векторная отрисовка карт Таро в стилистике проекта: тёмный индиго-фон, золотая
 * линия, бирюзовое и аметистовое свечение. 22 старших аркана — со своими сюжетами,
 * 56 младших — числовые раскладки мастей и придворные карты.
 * Карта рисуется один раз в логическом размере 300x520 и сохраняется в Image.
 */
final class TarotCardRenderer {
	static final double CARD_W = 300.0;
	static final double CARD_H = 520.0;
	static final double CARD_ASPECT = CARD_W / CARD_H;
	private static final String FONT = "Palatino Linotype";
	private static final String[] MAJOR_NAMES = {
			"ШУТ",
			"МАГ",
			"ЖРИЦА",
			"ИМПЕРАТРИЦА",
			"ИМПЕРАТОР",
			"ИЕРОФАНТ",
			"ВЛЮБЛЕННЫЕ",
			"КОЛЕСНИЦА",
			"СИЛА",
			"ОТШЕЛЬНИК",
			"КОЛЕСО ФОРТУНЫ",
			"ПРАВОСУДИЕ",
			"ПОВЕШЕННЫЙ",
			"СМЕРТЬ",
			"УМЕРЕННОСТЬ",
			"ДЬЯВОЛ",
			"БАШНЯ",
			"ЗВЕЗДА",
			"ЛУНА",
			"СОЛНЦЕ",
			"СУД",
			"МИР",
	};
	private static final String[] ROMAN = {
			"0",
			"I",
			"II",
			"III",
			"IV",
			"V",
			"VI",
			"VII",
			"VIII",
			"IX",
			"X",
			"XI",
			"XII",
			"XIII",
			"XIV",
			"XV",
			"XVI",
			"XVII",
			"XVIII",
			"XIX",
			"XX",
			"XXI",
	};
	private static final String[] COURT_RU = {"ПАЖ", "РЫЦАРЬ", "КОРОЛЕВА", "КОРОЛЬ"};
	private static final Color GOLD = Color.web("#e6c36a");
	private static final Color GOLD_LIGHT = Color.web("#ffe6a6");
	private static final Color GOLD_DARK = Color.web("#9d7333");
	private static final Color IVORY = Color.web("#f4ecd8");
	private static final Color SKIN = Color.web("#f0c8a0");
	private static final Color TEAL = Color.web("#59e0d2");
	private static final Color VIOLET = Color.web("#9b7bff");
	private static final Color EMBER = Color.web("#ff9a4d");
	private static final Color CRIMSON = Color.web("#c94b63");
	private static final Color EMERALD = Color.web("#6fd39a");
	private static final Color STEEL = Color.web("#bfe9f2");
	private static final Color DEEP = Color.web("#0d0822");
	private static final Color[] MAJOR_ACCENT = {
			Color.web("#ffd166"), // 0 Fool
			Color.web("#59e0d2"), // I Magician
			Color.web("#8f9bff"), // II High Priestess
			Color.web("#ffb36b"), // III Empress
			Color.web("#e6c36a"), // IV Emperor
			Color.web("#d9a94f"), // V Hierophant
			Color.web("#ff8fa3"), // VI Lovers
			Color.web("#bfe9f2"), // VII Chariot
			Color.web("#ffc857"), // VIII Strength
			Color.web("#9fb7ff"), // IX Hermit
			Color.web("#e6c36a"), // X Wheel
			Color.web("#b79cff"), // XI Justice
			Color.web("#7fe3d4"), // XII Hanged Man
			Color.web("#b9c7e8"), // XIII Death
			Color.web("#7fe3d4"), // XIV Temperance
			Color.web("#e0607a"), // XV Devil
			Color.web("#ff9a4d"), // XVI Tower
			Color.web("#59e0d2"), // XVII Star
			Color.web("#8f9bff"), // XVIII Moon
			Color.web("#ffd166"), // XIX Sun
			Color.web("#ffe0a3"), // XX Judgement
			Color.web("#6fd39a"), // XXI World
	};

	private TarotCardRenderer() {
	}

	// =====================================================================
	//  Публичный рендер
	// =====================================================================
	static Image render(Card card, double pixelW, double pixelH) {
		int pw = Math.max(8, (int) Math.round(pixelW));
		int ph = Math.max(8, (int) Math.round(pixelH));
		Canvas canvas = new Canvas(pw, ph);
		GraphicsContext gc = canvas.getGraphicsContext2D();
		gc.scale(pw / CARD_W, ph / CARD_H);
		gc.setFillRule(FillRule.NON_ZERO);
		gc.setLineCap(StrokeLineCap.ROUND);
		gc.setLineJoin(StrokeLineJoin.ROUND);
		drawCard(gc, card);
		return snapshot(canvas);
	}

	static Image renderBack(double pixelW, double pixelH) {
		int pw = Math.max(8, (int) Math.round(pixelW));
		int ph = Math.max(8, (int) Math.round(pixelH));
		Canvas canvas = new Canvas(pw, ph);
		GraphicsContext gc = canvas.getGraphicsContext2D();
		gc.scale(pw / CARD_W, ph / CARD_H);
		gc.setFillRule(FillRule.NON_ZERO);
		gc.setLineCap(StrokeLineCap.ROUND);
		gc.setLineJoin(StrokeLineJoin.ROUND);
		drawBack(gc);
		return snapshot(canvas);
	}

	private static Image snapshot(Canvas canvas) {
		SnapshotParameters params = new SnapshotParameters();
		params.setFill(Color.TRANSPARENT);
		return canvas.snapshot(params, null);
	}

	private static void drawCard(GraphicsContext gc, Card card) {
		Color accent = accentFor(card);
		drawBase(gc, card, accent);
		gc.save();
		// Внутренняя область иллюстрации
		gc.beginPath();
		gc.rect(22, 76, 256, 388);
		gc.closePath();
		gc.clip();
		if (isMajor(card)) {
			drawMajor(gc, number(card), accent);
		} else if (number(card) <= 10) {
			if (number(card) == 1) {
				drawAce(gc, suit(card), accent);
			} else {
				drawPips(gc, suit(card), number(card), accent);
			}
		} else {
			drawCourt(gc, card, accent);
		}
		gc.restore();
		drawFrameOverlay(gc, card);
	}

	static Color accentColor(Card card) {
		return accentFor(card);
	}

	private static Color accentFor(Card card) {
		if (isMajor(card)) {
			return MAJOR_ACCENT[Math.max(0, Math.min(21, number(card)))];
		}
		return switch (suit(card)) {
			case PENTACLES -> Color.web("#f0c96a");
			case WANDS -> Color.web("#ff9a4d");
			case CUPS -> Color.web("#59e0d2");
			case SWORDS -> Color.web("#a9c8ff");
		};
	}

	// =====================================================================
	//  База, рамка и рубашка
	// =====================================================================
	private static void drawBase(GraphicsContext gc, Card card, Color accent) {
		Paint base = new LinearGradient(
				0,
				0,
				0,
				CARD_H,
				false,
				CycleMethod.NO_CYCLE,
				new Stop(0, Color.web("#241750")),
				new Stop(0.45, Color.web("#160e36")),
				new Stop(1, Color.web("#0a061a"))
		);
		gc.setFill(base);
		gc.fillRoundRect(0, 0, CARD_W, CARD_H, 22, 22);

		gc.save();
		gc.beginPath();
		roundRectPath(gc, 1, 1, CARD_W - 2, CARD_H - 2, 21);
		gc.closePath();
		gc.clip();
		gc.setFill(
				new RadialGradient(
						0,
						0,
						150,
						250,
						230,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, alpha(accent, 0.30)),
						new Stop(0.55, alpha(accent, 0.10)),
						new Stop(1, alpha(accent, 0.0))
				)
		);
		gc.fillRect(0, 0, CARD_W, CARD_H);
		// Лёгкая звёздная пыль
		for (int i = 0; i < 26; i++) {
			double x = 16 + (i * 97 % 268);
			double y = 18 + (i * 53 % 484);
			dot(gc, x, y, 0.7 + (i % 3) * 0.35, alpha(accent, 0.16 + 0.04 * (i % 4)));
		}
		gc.restore();
	}

	private static void drawFrameOverlay(GraphicsContext gc, Card card) {
		// Тонкая вуаль под верхней и нижней подписью
		gc.setFill(
				new LinearGradient(
						0,
						0,
						0,
						80,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.rgb(9, 5, 22, 0.92)),
						new Stop(1, Color.rgb(9, 5, 22, 0.0))
				)
		);
		gc.fillRect(12, 12, 276, 68);
		gc.setFill(
				new LinearGradient(
						0,
						450,
						0,
						508,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.rgb(9, 5, 22, 0.0)),
						new Stop(1, Color.rgb(9, 5, 22, 0.94))
				)
		);
		gc.fillRect(12, 450, 276, 60);
		// Двойная золотая рамка
		strokeRoundRect(gc, 7, 7, CARD_W - 14, CARD_H - 14, 18, 18, gold(0.9), 2.0);
		strokeRoundRect(gc, 14, 14, CARD_W - 28, CARD_H - 28, 12, 12, gold(0.36), 1.0);
		// Уголки
		star(gc, 159, 28, 4, 5.2, 1.3, 0, gold(0.8));
		star(gc, CARD_W - 159, 28, 4, 5.2, 1.3, 0, gold(0.8));
		// Нижняя пара — по бокам от названия, чтобы не накладываться на подпись
		star(gc, 30, 491, 4, 4.5, 1.15, 0, gold(0.8));
		star(gc, CARD_W - 30, 491, 4, 4.5, 1.15, 0, gold(0.8));
		// Боковые ромбики
		diamond(gc, 15, 180, 4, 8, gold(0.55));
		diamond(gc, 15, 340, 4, 8, gold(0.55));
		diamond(gc, CARD_W - 15, 180, 4, 8, gold(0.55));
		diamond(gc, CARD_W - 15, 340, 4, 8, gold(0.55));
		// Верхний разделитель
		line(gc, 44, 68, 118, 68, 1.0, gold(0.45));
		line(gc, 182, 68, 256, 68, 1.0, gold(0.45));
		star(gc, 150, 68, 4, 5.0, 1.2, 0, gold(0.85));
		// Нижний разделитель
		line(gc, 44, 470, 118, 470, 1.0, gold(0.45));
		line(gc, 182, 470, 256, 470, 1.0, gold(0.45));
		star(gc, 150, 470, 4, 5.0, 1.2, 0, gold(0.85));
		// Верхний ранг
		String top = topLabel(card);
		double topSize = court(card) ? 13.0 : 21.0;
		text(gc, top, 150, 47, topSize, FontWeight.BOLD, gold(0.97), 0.10);
		if (!isMajor(card)) {
			// Маленькие значки масти по бокам от ранга
			drawMiniSuit(gc, suit(card), 84, 47, 0.55);
			drawMiniSuit(gc, suit(card), 216, 47, 0.55);
		}
		// Название карты
		String caption = caption(card);
		double size = 15.0;
		while (size > 9.0 && caption.length() * size * 0.70 > 228) {
			size -= 0.5;
		}
		text(gc, caption, 150, 491, size, FontWeight.BOLD, gold(0.97), 0.06);
	}

	private static boolean isMajor(Card card) {
		return card instanceof MajorArcana;
	}

	private static int number(Card card) {
		return switch (card) {
			case MajorArcana major -> major.number();
			case MinorArcana minor -> minor.rank().ordinal() + 1;
		};
	}

	private static Suit suit(Card card) {
		return ((MinorArcana) card).suit();
	}

	private static boolean court(Card card) {
		return card instanceof MinorArcana minor && minor.rank().ordinal() >= Rank.PAGE.ordinal();
	}

	private static int courtRank(Card card) {
		return ((MinorArcana) card).rank().ordinal() - Rank.PAGE.ordinal();
	}

	private static String caption(Card card) {
		if (card instanceof MajorArcana major) {
			return MAJOR_NAMES[major.number()];
		}
		MinorArcana minor = (MinorArcana) card;
		return (minor.rank().displayName() + " " + minor.suit().displayName()).toUpperCase(Locale.ROOT);
	}

	private static String topLabel(Card card) {
		if (isMajor(card)) {
			return ROMAN[number(card)];
		}
		if (number(card) <= 10) {
			return number(card) == 1 ? "ТУЗ" : ROMAN[number(card)];
		}
		return COURT_RU[courtRank(card)];
	}

	private static void drawMiniSuit(GraphicsContext gc, Suit suit, double x, double y, double s) {
		switch (suit) {
			case PENTACLES -> pentacleIcon(gc, x, y, 11 * s, s);
			case WANDS -> wandIcon(gc, x, y, 28 * s, -28, s);
			case CUPS -> cupIcon(gc, x, y, 0.8 * s);
			case SWORDS -> swordIcon(gc, x, y, 28 * s, 0, s * 0.9);
		}
	}

	private static void drawBack(GraphicsContext gc) {
		gc.setFill(
				new LinearGradient(
						0,
						0,
						0,
						CARD_H,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#2c1a63")),
						new Stop(0.5, Color.web("#170d3a")),
						new Stop(1, Color.web("#0b0620"))
				)
		);
		gc.fillRoundRect(0, 0, CARD_W, CARD_H, 22, 22);

		gc.save();
		gc.beginPath();
		roundRectPath(gc, 1, 1, CARD_W - 2, CARD_H - 2, 21);
		gc.closePath();
		gc.clip();
		gc.setFill(
				new RadialGradient(
						0,
						0,
						150,
						260,
						190,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, rgba(89, 224, 210, 0.22)),
						new Stop(0.45, rgba(155, 123, 255, 0.20)),
						new Stop(1, rgba(10, 6, 26, 0.0))
				)
		);
		gc.fillRect(0, 0, CARD_W, CARD_H);
		// Узор из звёзд и ромбов
		for (int i = 0; i < 40; i++) {
			double x = 18 + (i * 131 % 264);
			double y = 16 + (i * 71 % 488);
			if (i % 4 == 0) {
				diamond(gc, x, y, 4, 7, gold(0.28));
			} else {
				star(gc, x, y, 4, 4.5 + (i % 3), 1.0, 0, gold(0.20 + 0.05 * (i % 3)));
			}
		}
		gc.restore();

		strokeRoundRect(gc, 7, 7, CARD_W - 14, CARD_H - 14, 18, 18, gold(0.9), 2.2);
		strokeRoundRect(gc, 15, 15, CARD_W - 30, CARD_H - 30, 12, 12, gold(0.38), 1.0);
		strokeRoundRect(gc, 24, 24, CARD_W - 48, CARD_H - 48, 8, 8, gold(0.18), 1.0);

		double cx = 150, cy = 260;
		// Мандала: концентрические круги, лучи и полумесяцы
		ring(gc, cx, cy, 112, gold(0.55), 1.6);
		ring(gc, cx, cy, 104, gold(0.25), 1.0);
		ring(gc, cx, cy, 78, gold(0.70), 2.0);
		ring(gc, cx, cy, 70, gold(0.28), 1.0);
		ring(gc, cx, cy, 40, gold(0.45), 1.2);

		for (int i = 0; i < 16; i++) {
			double a = Math.toRadians(i * 22.5);
			double r1 = (i % 2 == 0) ? 82 : 84;
			double r2 = (i % 2 == 0) ? 102 : 98;
			line(
					gc,
					cx + Math.cos(a) * r1,
					cy + Math.sin(a) * r1,
					cx + Math.cos(a) * r2,
					cy + Math.sin(a) * r2,
					(i % 2 == 0) ? 2.0 : 1.2,
					gold((i % 2 == 0) ? 0.65 : 0.35)
			);
		}
		// Центральная восьмиконечная звезда
		star(gc, cx, cy, 8, 62, 22, 22.5, gold(0.30));
		star(gc, cx, cy, 8, 52, 18, 0, gold(0.75));
		star(gc, cx, cy, 4, 44, 7, 22.5, rgba(89, 224, 210, 0.35));
		ring(gc, cx, cy, 18, gold(0.85), 1.6);
		dot(gc, cx, cy, 6.5, gold(0.95));
		dot(gc, cx, cy, 3.2, Color.web("#59e0d2"));
		// Полумесяцы сверху и снизу
		crescent(gc, cx, cy - 148, 26, -90, gold(0.85));
		crescent(gc, cx, cy + 148, 26, 90, gold(0.85));
		star(gc, cx, 62, 4, 10, 2.4, 0, gold(0.8));
		star(gc, cx, 458, 4, 10, 2.4, 0, gold(0.8));
		// Углы
		star(gc, 44, 58, 4, 9, 2.2, 0, gold(0.55));
		star(gc, 256, 58, 4, 9, 2.2, 0, gold(0.55));
		star(gc, 44, 462, 4, 9, 2.2, 0, gold(0.55));
		star(gc, 256, 462, 4, 9, 2.2, 0, gold(0.55));
		diamond(gc, 150, 38, 5, 10, gold(0.7));
		diamond(gc, 150, 482, 5, 10, gold(0.7));
	}

	// =====================================================================
	//  Старшие арканы
	// =====================================================================
	private static void drawMajor(GraphicsContext gc, int number, Color accent) {
		switch (number) {
			case 0 -> majorFool(gc, accent);
			case 1 -> majorMagician(gc, accent);
			case 2 -> majorPriestess(gc, accent);
			case 3 -> majorEmpress(gc, accent);
			case 4 -> majorEmperor(gc, accent);
			case 5 -> majorHierophant(gc, accent);
			case 6 -> majorLovers(gc, accent);
			case 7 -> majorChariot(gc, accent);
			case 8 -> majorStrength(gc, accent);
			case 9 -> majorHermit(gc, accent);
			case 10 -> majorWheel(gc, accent);
			case 11 -> majorJustice(gc, accent);
			case 12 -> majorHangedMan(gc, accent);
			case 13 -> majorDeath(gc, accent);
			case 14 -> majorTemperance(gc, accent);
			case 15 -> majorDevil(gc, accent);
			case 16 -> majorTower(gc, accent);
			case 17 -> majorStar(gc, accent);
			case 18 -> majorMoon(gc, accent);
			case 19 -> majorSun(gc, accent);
			case 20 -> majorJudgement(gc, accent);
			case 21 -> majorWorld(gc, accent);
			default -> {
			}
		}
	}

	// ---------------------------------------------------------------- 0 Шут
	private static void majorFool(GraphicsContext gc, Color accent) {
		glow(gc, 216, 126, 82, "#ffd166", 0.42);
		// Солнце
		for (int i = 0; i < 12; i++) {
			double a = i * Math.PI / 6.0;
			line(
					gc,
					216 + Math.cos(a) * 32,
					126 + Math.sin(a) * 32,
					216 + Math.cos(a) * 44,
					126 + Math.sin(a) * 44,
					2.4,
					gold(0.55)
			);
		}
		dot(gc, 216, 126, 27, gold(0.95));
		dot(gc, 216, 126, 20, Color.web("#ffe6a6"));
		// Горы вдали
		mountain(
				gc,
				new double[] {22, 84, 132, 188, 250, 278},
				new double[] {336, 272, 312, 248, 300, 336},
				rgba(96, 78, 160, 0.55)
		);
		mountain(
				gc,
				new double[] {60, 122, 168, 218, 278},
				new double[] {336, 286, 320, 276, 336},
				rgba(150, 126, 220, 0.38)
		);
		// Обрыв
		gc.setFill(
				new LinearGradient(
						0,
						330,
						0,
						460,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#3c2d63")),
						new Stop(1, Color.web("#17102f"))
				)
		);
		gc.beginPath();
		gc.moveTo(22, 336);
		gc.lineTo(132, 328);
		gc.lineTo(126, 372);
		gc.lineTo(112, 400);
		gc.lineTo(118, 440);
		gc.lineTo(22, 456);
		gc.closePath();
		gc.fill();
		line(gc, 22, 336, 132, 328, 3, gold(0.65));
		line(gc, 132, 328, 126, 372, 2.2, gold(0.45));
		// Фигура странника
		// Плащ
		gc.setFill(Color.web("#4b2c88"));
		gc.beginPath();
		gc.moveTo(116, 250);
		gc.bezierCurveTo(96, 268, 86, 308, 82, 346);
		gc.lineTo(118, 348);
		gc.closePath();
		gc.fill();
		// Ноги
		line(gc, 112, 330, 104, 360, 6, Color.web("#e9dcc5"));
		line(gc, 124, 330, 130, 356, 6, Color.web("#d6c6ad"));
		// Туника
		gc.setFill(Color.web("#f0e6d2"));
		gc.beginPath();
		gc.moveTo(110, 250);
		gc.lineTo(132, 250);
		gc.lineTo(140, 332);
		gc.lineTo(104, 332);
		gc.closePath();
		gc.fill();
		// Узор на тунике
		dot(gc, 114, 274, 3.2, CRIMSON);
		dot(gc, 124, 290, 2.6, TEAL);
		dot(gc, 112, 306, 2.8, gold(0.9));
		// Голова
		dot(gc, 122, 232, 16, SKIN);
		// Волосы и колпак
		gc.setFill(Color.web("#5a3a2a"));
		gc.fillOval(108, 214, 28, 17);
		gc.setFill(Color.web("#7d4fc0"));
		gc.beginPath();
		gc.moveTo(104, 224);
		gc.quadraticCurveTo(122, 198, 142, 222);
		gc.lineTo(139, 228);
		gc.lineTo(106, 230);
		gc.closePath();
		gc.fill();
		leaf(gc, 132, 212, 22, -52, alpha(CRIMSON, 0.9));
		dot(gc, 122, 232, 2.2, Color.web("#3a2233"));
		// Посох через плечо
		line(gc, 100, 272, 176, 212, 4, Color.web("#9a6a3a"));
		dot(gc, 179, 210, 13, Color.web("#3b8f8a"));
		ring(gc, 179, 210, 13, gold(0.8), 2);
		dot(gc, 179, 210, 3.5, gold(0.95));
		// Рука к посоху
		line(gc, 130, 258, 160, 230, 6, SKIN);
		// Вторая рука с белой розой
		line(gc, 108, 268, 86, 288, 6, SKIN);
		line(gc, 86, 288, 82, 274, 2.2, EMERALD);
		dot(gc, 82, 268, 9, IVORY);
		dot(gc, 82, 268, 4, Color.web("#ffd9e2"));
		// Собачка
		gc.setFill(IVORY);
		gc.fillOval(180, 350, 42, 22);
		dot(gc, 220, 346, 11, IVORY);
		gc.fillPolygon(new double[] {212, 218, 222}, new double[] {338, 326, 340}, 3);
		gc.fillPolygon(new double[] {224, 232, 230}, new double[] {338, 328, 342}, 3);
		line(gc, 186, 368, 184, 386, 5, IVORY);
		line(gc, 208, 368, 210, 386, 5, IVORY);
		line(gc, 182, 360, 168, 350, 4, IVORY);
		line(gc, 214, 362, 226, 362, 2.4, CRIMSON);
		dot(gc, 225, 347, 2.2, Color.web("#2a1a33"));
		// Край бездны
		wavyLine(gc, 150, 404, 262, 416, 7, 28, rgba(190, 170, 250, 0.22), 2.0);
	}

	// ---------------------------------------------------------------- I Маг
	private static void majorMagician(GraphicsContext gc, Color accent) {
		glow(gc, 150, 202, 120, "#59e0d2", 0.26);
		// Гирлянда из роз сверху
		gc.setStroke(alpha(EMERALD, 0.55));
		gc.setLineWidth(4);
		gc.beginPath();
		gc.moveTo(44, 100);
		gc.quadraticCurveTo(150, 140, 256, 100);
		gc.stroke();
		for (int i = 0; i < 9; i++) {
			double u = i / 8.0;
			double x = 44 + 212 * u;
			double y = 100 + 4 * 20 * u * (1 - u);
			leaf(gc, x - 10, y, 14, 200 + (i % 2) * 40, alpha(EMERALD, 0.8));
			dot(gc, x, y + 2, 4.2, i % 2 == 0 ? CRIMSON : Color.web("#ffd9e2"));
		}
		// Знак бесконечности
		glow(gc, 150, 112, 44, "#59e0d2", 0.35);
		gc.setStroke(TEAL);
		gc.setLineWidth(4.2);
		gc.strokeOval(104, 100, 48, 24);
		gc.strokeOval(148, 100, 48, 24);
		// Стол
		gc.setFill(Color.web("#2a1650"));
		gc.fillOval(64, 350, 172, 34);
		gc.setStroke(gold(0.8));
		gc.setLineWidth(2.4);
		gc.strokeOval(64, 350, 172, 34);
		line(gc, 84, 372, 80, 430, 7, Color.web("#1a0f38"));
		line(gc, 216, 372, 220, 430, 7, Color.web("#1a0f38"));
		// Мантия
		gc.setFill(
				new LinearGradient(
						0,
						206,
						0,
						368,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#f7f0e2")),
						new Stop(1, Color.web("#b9a8dc"))
				)
		);
		gc.beginPath();
		gc.moveTo(128, 210);
		gc.lineTo(172, 210);
		gc.bezierCurveTo(188, 250, 198, 310, 208, 360);
		gc.lineTo(92, 360);
		gc.bezierCurveTo(102, 310, 112, 250, 128, 210);
		gc.closePath();
		gc.fill();
		// Лента-пояс
		gc.setStroke(CRIMSON);
		gc.setLineWidth(6);
		gc.strokeLine(118, 262, 182, 330);
		gc.strokeLine(182, 262, 118, 330);
		// Голова
		dot(gc, 150, 182, 18, SKIN);
		gc.setFill(Color.web("#2b1730"));
		gc.beginPath();
		gc.moveTo(132, 180);
		gc.quadraticCurveTo(150, 154, 168, 180);
		gc.quadraticCurveTo(152, 168, 132, 180);
		gc.closePath();
		gc.fill();
		// Поднятая рука с жезлом
		line(gc, 128, 222, 108, 188, 7, SKIN);
		line(gc, 108, 188, 102, 166, 7, SKIN);
		line(gc, 102, 162, 102, 124, 5, gold(0.95));
		leaf(gc, 102, 136, 15, -60, alpha(EMERALD, 0.9));
		leaf(gc, 102, 136, 15, 200, alpha(EMERALD, 0.9));
		dot(gc, 102, 122, 3.5, TEAL);
		// Указующая рука
		line(gc, 172, 224, 194, 292, 7, SKIN);
		line(gc, 194, 292, 186, 334, 6, SKIN);
		// Предметы на столе
		cupIcon(gc, 98, 333, 7.0);
		pentacleIcon(gc, 126, 346, 9.5, 0.8);
		swordIcon(gc, 154, 338, 46, 0, 0.55);
		wandIcon(gc, 184, 342, 42, 24, 0.55);
	}

	// ---------------------------------------------------------------- II Жрица
	private static void majorPriestess(GraphicsContext gc, Color accent) {
		glow(gc, 150, 250, 130, "#8f9bff", 0.26);
		// Занавес между колоннами
		gc.setFill(
				new LinearGradient(
						0,
						136,
						0,
						360,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#25356e")),
						new Stop(1, Color.web("#141b46"))
				)
		);
		gc.fillRect(92, 136, 116, 226);
		// Гранаты на занавесе
		for (int i = 0; i < 7; i++) {
			for (int j = 0; j < 8; j++) {
				double x = 102 + i * 16 + (j % 2) * 8;
				double y = 152 + j * 26;
				if (x < 202) {
					dot(gc, x, y, 3.0, (i + j) % 3 == 0 ? alpha(TEAL, 0.55) : alpha(CRIMSON, 0.55));
					dot(gc, x - 0.8, y - 0.8, 1.0, gold(0.55));
				}
			}
		}
		// Колонны
		gc.setFill(Color.web("#1c1738"));
		gc.fillRect(52, 138, 40, 298);
		gc.setFill(Color.web("#bfb3de"));
		gc.fillRect(208, 138, 40, 298);
		gc.setFill(Color.web("#6b628a"));
		gc.fillRoundRect(46, 126, 52, 14, 5, 5);
		gc.fillRoundRect(46, 434, 52, 14, 5, 5);
		gc.fillRoundRect(202, 126, 52, 14, 5, 5);
		gc.fillRoundRect(202, 434, 52, 14, 5, 5);
		strokeRoundRect(gc, 52, 138, 40, 298, 0, 0, gold(0.45), 1.6);
		strokeRoundRect(gc, 208, 138, 40, 298, 0, 0, gold(0.45), 1.6);
		crescent(gc, 72, 162, 12, -90, gold(0.85));
		dot(gc, 228, 162, 9, gold(0.85));
		for (int i = 0; i < 8; i++) {
			double a = i * Math.PI / 4;
			line(
					gc,
					228 + Math.cos(a) * 11,
					162 + Math.sin(a) * 11,
					228 + Math.cos(a) * 15,
					162 + Math.sin(a) * 15,
					1.6,
					gold(0.7)
			);
		}
		text(gc, "B", 72, 300, 24, FontWeight.BOLD, gold(0.62), 0);
		text(gc, "J", 228, 300, 24, FontWeight.BOLD, rgba(35, 25, 60, 0.75), 0);
		// Сидящая жрица
		gc.setFill(
				new LinearGradient(
						0,
						230,
						0,
						440,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#6aa9ff")),
						new Stop(1, Color.web("#2a3f9a"))
				)
		);
		gc.beginPath();
		gc.moveTo(132, 232);
		gc.bezierCurveTo(104, 270, 88, 360, 96, 432);
		gc.lineTo(204, 432);
		gc.bezierCurveTo(212, 360, 196, 270, 168, 232);
		gc.closePath();
		gc.fill();
		// Светлая накидка на плечах
		gc.setFill(rgba(240, 240, 255, 0.88));
		gc.beginPath();
		gc.moveTo(150, 196);
		gc.bezierCurveTo(122, 206, 108, 240, 100, 280);
		gc.lineTo(126, 296);
		gc.bezierCurveTo(132, 262, 140, 240, 150, 232);
		gc.bezierCurveTo(160, 240, 168, 262, 174, 296);
		gc.lineTo(200, 280);
		gc.bezierCurveTo(192, 240, 178, 206, 150, 196);
		gc.closePath();
		gc.fill();
		dot(gc, 150, 204, 17, SKIN);
		gc.setFill(Color.web("#1c2c5c"));
		gc.beginPath();
		gc.moveTo(133, 202);
		gc.quadraticCurveTo(150, 180, 167, 202);
		gc.lineTo(170, 232);
		gc.quadraticCurveTo(150, 246, 130, 232);
		gc.closePath();
		gc.fill();
		// Корона из рогов/полумесяцев
		crescent(gc, 150, 184, 20, -90, gold(0.95));
		dot(gc, 150, 160, 4.5, TEAL);
		// Свиток на коленях
		gc.setFill(IVORY);
		gc.fillRoundRect(114, 336, 72, 18, 5, 5);
		gc.setStroke(gold(0.8));
		gc.setLineWidth(3);
		gc.strokeLine(114, 345, 104, 340);
		gc.strokeLine(186, 345, 196, 340);
		line(gc, 126, 341, 178, 341, 1.4, rgba(60, 45, 100, 0.7));
		line(gc, 126, 347, 170, 347, 1.4, rgba(60, 45, 100, 0.7));
		// Полумесяц у ног
		glow(gc, 150, 424, 42, "#59e0d2", 0.32);
		crescent(gc, 150, 422, 22, -90, gold(0.95));
	}

	// ---------------------------------------------------------------- III Императрица
	private static void majorEmpress(GraphicsContext gc, Color accent) {
		glow(gc, 150, 250, 140, "#ffb36b", 0.26);
		// Дальние холмы и река
		gc.setFill(rgba(110, 86, 170, 0.45));
		gc.fillOval(30, 336, 130, 70);
		gc.fillOval(150, 328, 130, 80);
		gc.setFill(alpha(TEAL, 0.40));
		gc.beginPath();
		gc.moveTo(196, 350);
		gc.bezierCurveTo(176, 380, 224, 404, 182, 452);
		gc.lineTo(244, 452);
		gc.bezierCurveTo(268, 402, 228, 380, 232, 350);
		gc.closePath();
		gc.fill();
		// Пшеница по бокам
		for (int side = 0; side < 2; side++) {
			double baseX = side == 0 ? 66 : 234;
			double dir = side == 0 ? 1 : -1;
			gc.setStroke(gold(0.75));
			gc.setLineWidth(2.6);
			gc.beginPath();
			gc.moveTo(baseX, 430);
			gc.quadraticCurveTo(baseX + dir * 14, 340, baseX + dir * 2, 236);
			gc.stroke();
			for (int i = 0; i < 8; i++) {
				double y = 260 + i * 18;
				double x = baseX + dir * (8 - i * 0.7);
				gc.setFill(gold(0.85));
				gc.fillOval(x - 5, y - 8, 10, 15);
			}
		}
		// Трон-подушка
		gc.setFill(Color.web("#8f2b55"));
		gc.fillRoundRect(92, 384, 116, 36, 16, 16);
		gc.setStroke(gold(0.75));
		gc.setLineWidth(2.2);
		gc.strokeLine(98, 402, 202, 402);
		// Платье
		gc.setFill(
				new LinearGradient(
						0,
						224,
						0,
						394,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#fff2e4")),
						new Stop(0.55, Color.web("#f4c9d8")),
						new Stop(1, Color.web("#c98bb0"))
				)
		);
		gc.beginPath();
		gc.moveTo(132, 226);
		gc.bezierCurveTo(100, 248, 74, 330, 82, 392);
		gc.lineTo(218, 392);
		gc.bezierCurveTo(226, 330, 200, 248, 168, 226);
		gc.closePath();
		gc.fill();
		// Золотые звёзды на платье
		for (int i = 0; i < 5; i++) {
			star(gc, 104 + i * 23, 358 - (i % 2) * 22, 4, 6, 1.6, 0, gold(0.65));
		}
		// Голова и волосы
		dot(gc, 150, 192, 18, SKIN);
		gc.setFill(Color.web("#e7b85c"));
		gc.beginPath();
		gc.moveTo(132, 194);
		gc.quadraticCurveTo(130, 162, 150, 166);
		gc.quadraticCurveTo(170, 162, 168, 194);
		gc.quadraticCurveTo(162, 178, 150, 178);
		gc.quadraticCurveTo(138, 178, 132, 194);
		gc.closePath();
		gc.fill();
		// Венец из звёзд
		for (int i = 0; i < 7; i++) {
			double a = Math.toRadians(-150 + i * 20);
			star(gc, 150 + Math.cos(a) * 29, 176 + Math.sin(a) * 24, 4, 5.5, 1.4, 0, gold(0.95));
		}
		// Скипетр
		line(gc, 198, 326, 198, 202, 4.2, gold(0.9));
		glow(gc, 198, 196, 20, "#ffd166", 0.4);
		dot(gc, 198, 196, 9, gold(0.98));
		ring(gc, 198, 196, 12, gold(0.6), 1.6);
		// Щит с сердцем и знаком Венеры
		gc.setFill(CRIMSON);
		gc.beginPath();
		gc.moveTo(104, 300);
		gc.bezierCurveTo(104, 274, 78, 268, 76, 292);
		gc.bezierCurveTo(74, 314, 96, 330, 104, 342);
		gc.bezierCurveTo(112, 330, 134, 314, 132, 292);
		gc.bezierCurveTo(130, 268, 104, 274, 104, 300);
		gc.closePath();
		gc.fill();
		gc.setStroke(gold(0.9));
		gc.setLineWidth(2.2);
		gc.stroke();
		ring(gc, 104, 298, 8, gold(0.95), 2.4);
		line(gc, 104, 306, 104, 322, 2.6, gold(0.95));
		line(gc, 97, 315, 111, 315, 2.6, gold(0.95));
	}

	// ---------------------------------------------------------------- IV Император
	private static void majorEmperor(GraphicsContext gc, Color accent) {
		glow(gc, 150, 250, 130, "#e6c36a", 0.24);
		// Горы
		mountain(
				gc,
				new double[] {22, 72, 112, 146, 184, 222, 278},
				new double[] {330, 248, 300, 232, 288, 254, 330},
				rgba(104, 82, 160, 0.6)
		);
		mountain(
				gc,
				new double[] {48, 104, 150, 204, 264},
				new double[] {332, 278, 302, 268, 332},
				rgba(60, 44, 104, 0.75)
		);
		// Трон
		gc.setFill(
				new LinearGradient(
						0,
						150,
						0,
						424,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#5a5478")),
						new Stop(1, Color.web("#272242"))
				)
		);
		gc.fillRoundRect(84, 150, 132, 274, 16, 16);
		strokeRoundRect(gc, 84, 150, 132, 274, 16, 16, gold(0.55), 2.0);
		gc.fillRoundRect(68, 286, 32, 86, 10, 10);
		gc.fillRoundRect(200, 286, 32, 86, 10, 10);
		strokeRoundRect(gc, 68, 286, 32, 86, 10, 10, gold(0.45), 1.6);
		strokeRoundRect(gc, 200, 286, 32, 86, 10, 10, gold(0.45), 1.6);
		// Бараньи головы на спинке трона
		for (double rx : new double[] {86, 214}) {
			dot(gc, rx, 176, 15, Color.web("#8a7a62"));
			ring(gc, rx, 176, 15, gold(0.8), 2.0);
			gc.setStroke(gold(0.9));
			gc.setLineWidth(3.0);
			gc.beginPath();
			gc.arc(rx - 7, 172, 14, 14, 70, 280);
			gc.stroke();
			gc.beginPath();
			gc.arc(rx - 7, 178, 14, 14, 290, 280);
			gc.stroke();
			dot(gc, rx - 3, 174, 2.2, Color.web("#2a1a33"));
		}
		// Король
		gc.setFill(
				new LinearGradient(
						0,
						222,
						0,
						414,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#a63550")),
						new Stop(1, Color.web("#521a36"))
				)
		);
		gc.beginPath();
		gc.moveTo(124, 222);
		gc.lineTo(176, 222);
		gc.bezierCurveTo(190, 268, 196, 348, 194, 414);
		gc.lineTo(106, 414);
		gc.bezierCurveTo(104, 348, 110, 268, 124, 222);
		gc.closePath();
		gc.fill();
		// Золотая отделка и броня на плечах
		gc.setStroke(gold(0.75));
		gc.setLineWidth(2.4);
		gc.strokeLine(150, 232, 150, 414);
		gc.strokeLine(120, 358, 180, 358);
		gc.setFill(Color.web("#6c6b8c"));
		gc.fillOval(104, 220, 38, 28);
		gc.fillOval(158, 220, 38, 28);
		strokeRoundRect(gc, 104, 220, 38, 28, 14, 14, gold(0.65), 1.6);
		strokeRoundRect(gc, 158, 220, 38, 28, 14, 14, gold(0.65), 1.6);
		// Голова, борода, корона
		dot(gc, 150, 198, 18, SKIN);
		gc.setFill(Color.web("#e9dfcb"));
		gc.beginPath();
		gc.moveTo(133, 204);
		gc.bezierCurveTo(132, 244, 140, 268, 150, 276);
		gc.bezierCurveTo(160, 268, 168, 244, 167, 204);
		gc.bezierCurveTo(160, 216, 140, 216, 133, 204);
		gc.closePath();
		gc.fill();
		gc.setStroke(gold(0.5));
		gc.setLineWidth(1.2);
		gc.strokeLine(150, 222, 150, 270);
		crown(gc, 150, 186, 0.95, gold(0.98), CRIMSON, false);
		// Держава
		glow(gc, 116, 330, 24, "#ffd166", 0.35);
		dot(gc, 116, 330, 13, gold(0.95));
		ring(gc, 116, 330, 13, gold(0.8), 2.0);
		line(gc, 116, 318, 116, 342, 2.2, Color.web("#7a5520"));
		line(gc, 108, 327, 124, 327, 2.2, Color.web("#7a5520"));
		// Скипетр-анкх
		line(gc, 190, 356, 190, 256, 4.5, gold(0.9));
		ring(gc, 190, 244, 10, gold(0.95), 3.4);
		line(gc, 178, 270, 202, 270, 3.4, gold(0.95));
		dot(gc, 190, 352, 6, gold(0.95));
	}

	// ---------------------------------------------------------------- V Иерофант
	private static void majorHierophant(GraphicsContext gc, Color accent) {
		glow(gc, 150, 250, 130, "#d9a94f", 0.28);
		// Колонны
		gc.setFill(Color.web("#39335a"));
		gc.fillRect(54, 138, 30, 290);
		gc.fillRect(216, 138, 30, 290);
		strokeRoundRect(gc, 54, 138, 30, 290, 0, 0, gold(0.45), 1.6);
		strokeRoundRect(gc, 216, 138, 30, 290, 0, 0, gold(0.45), 1.6);
		gc.fillRoundRect(48, 128, 42, 12, 4, 4);
		gc.fillRoundRect(210, 128, 42, 12, 4, 4);
		// Мантия
		gc.setFill(
				new LinearGradient(
						0,
						212,
						0,
						434,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#9c334c")),
						new Stop(1, Color.web("#57182f"))
				)
		);
		gc.beginPath();
		gc.moveTo(126, 214);
		gc.lineTo(174, 214);
		gc.bezierCurveTo(194, 270, 204, 360, 204, 434);
		gc.lineTo(96, 434);
		gc.bezierCurveTo(96, 360, 106, 270, 126, 214);
		gc.closePath();
		gc.fill();
		gc.setStroke(gold(0.75));
		gc.setLineWidth(3);
		gc.strokeLine(150, 218, 150, 430);
		gc.strokeLine(136, 260, 136, 430);
		gc.strokeLine(164, 260, 164, 430);
		// Голова и борода
		dot(gc, 150, 190, 17, SKIN);
		gc.setFill(Color.web("#ebe0cc"));
		gc.beginPath();
		gc.moveTo(135, 198);
		gc.bezierCurveTo(136, 232, 144, 254, 150, 260);
		gc.bezierCurveTo(156, 254, 164, 232, 165, 198);
		gc.bezierCurveTo(158, 208, 142, 208, 135, 198);
		gc.closePath();
		gc.fill();
		// Тройная корона
		for (int i = 0; i < 3; i++) {
			double y = 178 - i * 13;
			double w = 20 - i * 2;
			gc.setFill(gold(0.98));
			gc.fillRoundRect(150 - w, y - 5, w * 2, 8, 4, 4);
			dot(gc, 150, y - 1, 2.4, TEAL);
			dot(gc, 150 - w + 3, y - 1, 2, CRIMSON);
			dot(gc, 150 + w - 3, y - 1, 2, CRIMSON);
		}
		dot(gc, 150, 134, 4, gold(0.98));
		line(gc, 150, 126, 150, 142, 2.6, gold(0.95));
		// Благословляющая рука
		line(gc, 124, 228, 108, 246, 8, Color.web("#7c2740"));
		line(gc, 108, 246, 102, 234, 6, SKIN);
		line(gc, 102, 236, 98, 218, 4.2, SKIN);
		line(gc, 106, 236, 106, 220, 4.2, SKIN);
		// Посох с тройным крестом
		line(gc, 196, 154, 196, 434, 5, gold(0.92));
		line(gc, 184, 178, 208, 178, 3.6, gold(0.92));
		line(gc, 178, 210, 214, 210, 3.6, gold(0.92));
		line(gc, 172, 242, 220, 242, 3.6, gold(0.92));
		// Послушники
		for (int side = 0; side < 2; side++) {
			double x = side == 0 ? 98 : 202;
			gc.setFill(Color.web(side == 0 ? "#d9d2ef" : "#cfc6ea"));
			gc.beginPath();
			gc.moveTo(x - 14, 426);
			gc.quadraticCurveTo(x - 16, 386, x, 378);
			gc.quadraticCurveTo(x + 16, 386, x + 14, 426);
			gc.closePath();
			gc.fill();
			dot(gc, x, 370, 10, SKIN);
			gc.setFill(Color.web("#3a2a4f"));
			gc.fillOval(x - 11, 360, 22, 10);
			// Тонзура
			dot(gc, x, 361, 3.4, SKIN);
			// Срезанная макушка
			dot(gc, x, 357, 2.2, gold(0.75));
		}
		// Ключи
		line(gc, 122, 416, 178, 442, 3.4, gold(0.92));
		line(gc, 178, 416, 122, 442, 3.4, gold(0.92));
		ring(gc, 116, 412, 7, gold(0.92), 3);
		ring(gc, 184, 412, 7, gold(0.92), 3);
	}

	// ---------------------------------------------------------------- VI Влюблённые
	private static void majorLovers(GraphicsContext gc, Color accent) {
		glow(gc, 150, 126, 86, "#ffb36b", 0.38);
		cloudPuff(gc, 66, 132, 30, rgba(220, 210, 245, 0.20));
		cloudPuff(gc, 234, 132, 30, rgba(220, 210, 245, 0.20));
		// Ангел-солнце с крыльями
		for (int i = 0; i < 14; i++) {
			double a = i * Math.PI * 2 / 14;
			line(
					gc,
					150 + Math.cos(a) * 38,
					122 + Math.sin(a) * 38,
					150 + Math.cos(a) * 52,
					122 + Math.sin(a) * 52,
					2.2,
					gold(0.55)
			);
		}
		gc.setFill(rgba(255, 245, 225, 0.9));
		gc.beginPath();
		gc.moveTo(132, 122);
		gc.quadraticCurveTo(92, 76, 46, 96);
		gc.quadraticCurveTo(78, 104, 70, 126);
		gc.quadraticCurveTo(100, 118, 104, 142);
		gc.quadraticCurveTo(118, 134, 132, 142);
		gc.closePath();
		gc.fill();
		gc.beginPath();
		gc.moveTo(168, 122);
		gc.quadraticCurveTo(208, 76, 254, 96);
		gc.quadraticCurveTo(222, 104, 230, 126);
		gc.quadraticCurveTo(200, 118, 196, 142);
		gc.quadraticCurveTo(182, 134, 168, 142);
		gc.closePath();
		gc.fill();
		dot(gc, 150, 122, 30, gold(0.95));
		dot(gc, 150, 122, 20, SKIN);
		gc.setFill(gold(0.9));
		gc.fillOval(132, 103, 36, 18);
		ring(gc, 150, 122, 32, gold(0.65), 1.8);
		dot(gc, 144, 121, 1.8, Color.web("#3a2233"));
		dot(gc, 156, 121, 1.8, Color.web("#3a2233"));
		line(gc, 146, 130, 154, 130, 1.6, Color.web("#8f4c58"));
		// Гора между людьми
		mountain(gc, new double[] {96, 150, 206}, new double[] {340, 268, 340}, rgba(92, 72, 150, 0.75));
		mountain(gc, new double[] {118, 150, 182}, new double[] {310, 272, 310}, rgba(150, 128, 220, 0.45));
		// Земля
		gc.setFill(
				new LinearGradient(
						0,
						368,
						0,
						460,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#2c5c56")),
						new Stop(1, Color.web("#152b30"))
				)
		);
		gc.fillRect(22, 374, 256, 90);
		wavyLine(gc, 22, 384, 278, 384, 6, 34, alpha(EMERALD, 0.35), 2.2);
		// Дерево слева с плодами и змеем
		line(gc, 62, 380, 64, 268, 9, Color.web("#6b4630"));
		for (double[] c : new double[][] {{62, 250, 27}, {42, 272, 22}, {84, 274, 22}, {62, 284, 24}}) {
			dot(gc, c[0], c[1], c[2], alpha(EMERALD, 0.72));
		}
		wavyLine(gc, 68, 372, 58, 278, 7, 22, CRIMSON, 4.0);
		dot(gc, 58, 276, 5, CRIMSON);
		dot(gc, 44, 286, 4, CRIMSON);
		dot(gc, 82, 290, 4, CRIMSON);
		// Мужчина
		gc.setFill(Color.web("#e9ddc9"));
		gc.fillRoundRect(86, 276, 22, 62, 8, 8);
		line(gc, 92, 338, 88, 382, 6, SKIN);
		line(gc, 102, 338, 106, 382, 6, SKIN);
		dot(gc, 97, 262, 13, SKIN);
		gc.setFill(Color.web("#4a2c2a"));
		gc.fillOval(85, 248, 24, 13);
		line(gc, 106, 290, 88, 314, 6, SKIN);
		line(gc, 86, 290, 70, 302, 6, SKIN);
		// Женщина
		gc.setFill(
				new LinearGradient(
						0,
						276,
						0,
						386,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#ffd9e2")),
						new Stop(1, Color.web("#b46aa0"))
				)
		);
		gc.beginPath();
		gc.moveTo(198, 280);
		gc.lineTo(222, 280);
		gc.bezierCurveTo(234, 320, 238, 360, 234, 386);
		gc.lineTo(190, 386);
		gc.bezierCurveTo(188, 356, 190, 316, 198, 280);
		gc.closePath();
		gc.fill();
		dot(gc, 210, 262, 13, SKIN);
		gc.setFill(Color.web("#d9a85c"));
		gc.beginPath();
		gc.moveTo(197, 262);
		gc.quadraticCurveTo(196, 240, 210, 244);
		gc.quadraticCurveTo(224, 240, 223, 262);
		gc.quadraticCurveTo(216, 250, 210, 250);
		gc.quadraticCurveTo(202, 250, 197, 262);
		gc.closePath();
		gc.fill();
		line(gc, 196, 294, 214, 318, 6, SKIN);
		line(gc, 222, 294, 240, 302, 6, SKIN);
		// Дерево справа (огненное)
		line(gc, 244, 380, 240, 268, 9, Color.web("#5c3b2c"));
		for (double[] c : new double[][] {{240, 246, 25}, {222, 270, 19}, {258, 268, 19}}) {
			dot(gc, c[0], c[1], c[2], alpha(EMBER, 0.65));
		}
		leaf(gc, 240, 252, 20, -40, alpha(Color.web("#ffd166"), 0.75));
		dot(gc, 230, 290, 4, EMBER);
		dot(gc, 252, 286, 4, EMBER);
		// Цветы
		for (int i = 0; i < 5; i++) {
			dot(gc, 58 + i * 46, 416 + (i % 2) * 14, 4, i % 2 == 0 ? CRIMSON : gold(0.85));
		}
	}

	// ---------------------------------------------------------------- VII Колесница
	private static void majorChariot(GraphicsContext gc, Color accent) {
		glow(gc, 150, 260, 130, "#bfe9f2", 0.22);
		// Городская стена вдали
		gc.setFill(rgba(92, 84, 140, 0.55));
		gc.fillRect(34, 286, 232, 58);
		for (int i = 0; i < 12; i++) {
			gc.fillRect(34 + i * 20, 276, 12, 14);
		}
		line(gc, 34, 286, 266, 286, 1.6, gold(0.35));
		// Звёздный полог
		gc.setFill(
				new LinearGradient(
						0,
						110,
						0,
						176,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#1d2f7a")),
						new Stop(1, Color.web("#131a4d"))
				)
		);
		gc.beginPath();
		gc.moveTo(86, 176);
		gc.quadraticCurveTo(150, 86, 214, 176);
		gc.closePath();
		gc.fill();
		gc.setStroke(gold(0.9));
		gc.setLineWidth(2.8);
		gc.beginPath();
		gc.moveTo(86, 176);
		gc.quadraticCurveTo(150, 86, 214, 176);
		gc.stroke();
		for (int i = 0; i < 8; i++) {
			double x = 108 + i * 12 + (i % 2) * 5;
			double y = 140 + (i % 3) * 12;
			star(gc, x, y, 4, 4.5, 1.2, 0, gold(0.85));
		}
		line(gc, 88, 176, 88, 280, 4, gold(0.8));
		line(gc, 212, 176, 212, 280, 4, gold(0.8));
		// Возничий
		gc.setFill(
				new LinearGradient(
						0,
						212,
						0,
						286,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#6a76a8")),
						new Stop(1, Color.web("#2c315e"))
				)
		);
		gc.beginPath();
		gc.moveTo(122, 216);
		gc.lineTo(178, 216);
		gc.lineTo(190, 284);
		gc.lineTo(110, 284);
		gc.closePath();
		gc.fill();
		gc.fillOval(106, 212, 38, 26);
		gc.fillOval(156, 212, 38, 26);
		gc.setStroke(gold(0.75));
		gc.setLineWidth(2.0);
		gc.strokeLine(150, 218, 150, 284);
		strokeRoundRect(gc, 106, 212, 38, 26, 13, 13, gold(0.6), 1.6);
		strokeRoundRect(gc, 156, 212, 38, 26, 13, 13, gold(0.6), 1.6);
		dot(gc, 150, 196, 17, SKIN);
		gc.setFill(gold(0.95));
		gc.beginPath();
		gc.moveTo(128, 192);
		gc.quadraticCurveTo(150, 162, 172, 192);
		gc.closePath();
		gc.fill();
		star(gc, 150, 184, 4, 6, 1.5, 0, TEAL);
		// Передок колесницы
		gc.setFill(Color.web("#34205f"));
		gc.fillRoundRect(92, 276, 116, 86, 14, 14);
		strokeRoundRect(gc, 92, 276, 116, 86, 14, 14, gold(0.85), 2.6);
		// Крылатый диск
		glow(gc, 150, 314, 42, "#59e0d2", 0.35);
		leaf(gc, 150, 314, 42, 180, alpha(TEAL, 0.8));
		leaf(gc, 150, 314, 42, 0, alpha(TEAL, 0.8));
		dot(gc, 150, 314, 17, gold(0.95));
		dot(gc, 150, 314, 11, Color.web("#3b2a6e"));
		star(gc, 150, 314, 4, 8, 2.0, 0, gold(0.95));
		// Сфинксы
		drawSphinx(gc, 92, 404, false, Color.web("#241a44"), gold(0.75));
		drawSphinx(gc, 208, 404, true, Color.web("#e9e0cd"), Color.web("#3b2a6e"));
		line(gc, 48, 436, 252, 436, 2.2, gold(0.55));
		line(gc, 66, 446, 234, 446, 1.4, gold(0.3));
	}

	private static void drawSphinx(
			GraphicsContext gc,
			double cx,
			double cy,
			boolean light,
			Color body,
			Color detail
	) {
		gc.setFill(body);
		gc.fillOval(cx - 36, cy - 16, 62, 34);
		gc.fillOval(cx - 8, cy - 38, 40, 38);
		gc.fillOval(cx - 22, cy - 38, 34, 28);
		// Лапы
		gc.fillRoundRect(cx - 34, cy + 6, 16, 26, 8, 8);
		gc.fillRoundRect(cx + 4, cy + 6, 16, 26, 8, 8);
		// Голова
		dot(gc, cx, cy - 22, 16, body);
		// Немес (полосатый платок)
		gc.setStroke(detail);
		gc.setLineWidth(2.2);
		for (int i = -1; i <= 1; i++) {
			gc.strokeLine(cx - 17, cy - 30 + i * 6, cx - 26, cy - 8 + i * 6);
			gc.strokeLine(cx + 17, cy - 30 + i * 6, cx + 26, cy - 8 + i * 6);
		}
		gc.strokeArc(cx - 17, cy - 42, 34, 32, 0, 180, ArcType.OPEN);
		dot(gc, cx - 6, cy - 23, 2.0, light ? Color.web("#5a3a8a") : gold(0.95));
		dot(gc, cx + 6, cy - 23, 2.0, light ? Color.web("#5a3a8a") : gold(0.95));
		// Ошейник
		gc.setStroke(gold(0.85));
		gc.setLineWidth(2.6);
		gc.strokeArc(cx - 16, cy - 10, 32, 14, 200, 140, ArcType.OPEN);
	}

	// ---------------------------------------------------------------- VIII Сила
	private static void majorStrength(GraphicsContext gc, Color accent) {
		glow(gc, 150, 260, 140, "#ffc857", 0.30);
		// Гирлянда с розами
		gc.setStroke(alpha(EMERALD, 0.55));
		gc.setLineWidth(4);
		gc.beginPath();
		gc.moveTo(40, 128);
		gc.quadraticCurveTo(150, 170, 260, 128);
		gc.stroke();
		for (int i = 0; i < 7; i++) {
			double u = i / 6.0;
			double x = 40 + 220 * u;
			double y = 128 + 4 * 21 * u * (1 - u);
			leaf(gc, x - 9, y, 14, 190, alpha(EMERALD, 0.8));
			dot(gc, x, y + 2, 5, i % 2 == 0 ? CRIMSON : Color.web("#ffd9e2"));
		}
		// Женщина в светлом платье
		gc.setFill(
				new LinearGradient(
						0,
						238,
						0,
						424,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#fff4e8")),
						new Stop(1, Color.web("#e7b8c8"))
				)
		);
		gc.beginPath();
		gc.moveTo(108, 234);
		gc.lineTo(138, 234);
		gc.bezierCurveTo(146, 300, 158, 372, 152, 424);
		gc.lineTo(76, 424);
		gc.bezierCurveTo(80, 356, 88, 286, 108, 234);
		gc.closePath();
		gc.fill();
		// Цветочный узор на платье
		for (int i = 0; i < 4; i++) {
			dot(gc, 100 + i * 9, 386 - i * 30, 4.2, i % 2 == 0 ? CRIMSON : alpha(EMERALD, 0.8));
			leaf(gc, 100 + i * 9, 386 - i * 30, 11, 30 + i * 40, alpha(EMERALD, 0.65));
		}
		dot(gc, 118, 206, 17, SKIN);
		gc.setFill(Color.web("#b9793f"));
		gc.beginPath();
		gc.moveTo(101, 208);
		gc.quadraticCurveTo(100, 180, 118, 184);
		gc.quadraticCurveTo(136, 180, 135, 208);
		gc.quadraticCurveTo(128, 194, 118, 194);
		gc.quadraticCurveTo(108, 194, 101, 208);
		gc.closePath();
		gc.fill();
		// Бесконечность над головой
		glow(gc, 118, 156, 32, "#ffc857", 0.4);
		gc.setStroke(gold(0.95));
		gc.setLineWidth(3.4);
		gc.strokeOval(88, 145, 32, 19);
		gc.strokeOval(118, 145, 32, 19);
		// Руки к пасти льва
		line(gc, 130, 252, 166, 296, 7, SKIN);
		line(gc, 130, 262, 172, 310, 7, SKIN);
		dot(gc, 172, 298, 6, SKIN);
		dot(gc, 176, 312, 6, SKIN);
		// Лев
		glow(gc, 190, 330, 76, "#ffb347", 0.35);
		gc.setFill(Color.web("#a96a2c"));
		gc.fillOval(146, 356, 98, 54);
		// Лапы
		gc.setFill(Color.web("#c88a3e"));
		gc.fillRoundRect(154, 392, 18, 36, 9, 9);
		gc.fillRoundRect(210, 392, 18, 36, 9, 9);
		// Хвост
		gc.setStroke(Color.web("#c88a3e"));
		gc.setLineWidth(6);
		gc.beginPath();
		gc.moveTo(240, 372);
		gc.quadraticCurveTo(266, 360, 260, 330);
		gc.stroke();
		dot(gc, 260, 326, 8, Color.web("#8a5420"));
		// Грива
		star(gc, 190, 328, 18, 56, 40, 8, Color.web("#d99a3e"));
		star(gc, 190, 328, 18, 48, 36, 0, Color.web("#b8772c"));
		dot(gc, 190, 328, 36, Color.web("#e2ae57"));
		// Морда
		dot(gc, 190, 328, 23, Color.web("#f0c878"));
		dot(gc, 174, 320, 9, Color.web("#f0c878"));
		dot(gc, 206, 320, 9, Color.web("#f0c878"));
		dot(gc, 181, 322, 3, Color.web("#3a2233"));
		dot(gc, 199, 322, 3, Color.web("#3a2233"));
		gc.setFill(Color.web("#5a3324"));
		gc.fillPolygon(new double[] {185, 195, 190}, new double[] {330, 330, 338}, 3);
		gc.setStroke(Color.web("#5a3324"));
		gc.setLineWidth(2.2);
		gc.beginPath();
		gc.moveTo(190, 338);
		gc.quadraticCurveTo(182, 346, 176, 340);
		gc.stroke();
		gc.beginPath();
		gc.moveTo(190, 338);
		gc.quadraticCurveTo(198, 346, 204, 340);
		gc.stroke();
		// Розы внизу
		for (int i = 0; i < 3; i++) {
			double x = 62 + i * 88;
			leaf(gc, x, 430, 20, i % 2 == 0 ? -40 : 220, alpha(EMERALD, 0.8));
			dot(gc, x, 424, 8, CRIMSON);
			dot(gc, x - 2, 422, 3, Color.web("#ffd9e2"));
		}
		line(gc, 40, 438, 260, 438, 1.6, alpha(EMERALD, 0.45));
	}

	// ---------------------------------------------------------------- IX Отшельник
	private static void majorHermit(GraphicsContext gc, Color accent) {
		glow(gc, 96, 300, 76, "#b9fff5", 0.30);
		// Звёзды на тёмном небе
		for (double[] s :
				new double[][] {{70, 116, 5}, {220, 132, 4}, {246, 210, 5}, {52, 200, 4}, {190, 102, 4}}) {
			star(gc, s[0], s[1], 4, s[2], s[2] * 0.28, 0, gold(0.6));
		}
		// Снежная вершина
		mountain(
				gc,
				new double[] {22, 96, 156, 206, 278},
				new double[] {452, 372, 404, 352, 452},
				rgba(178, 186, 220, 0.55)
		);
		mountain(gc, new double[] {78, 140, 190}, new double[] {444, 392, 444}, rgba(236, 238, 250, 0.55));
		// Плащ старца
		gc.setFill(
				new LinearGradient(
						0,
						196,
						0,
						440,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#4a4f8c")),
						new Stop(0.5, Color.web("#2c2d5e")),
						new Stop(1, Color.web("#171736"))
				)
		);
		gc.beginPath();
		gc.moveTo(150, 186);
		gc.bezierCurveTo(112, 196, 100, 250, 88, 316);
		gc.bezierCurveTo(80, 366, 78, 404, 76, 438);
		gc.lineTo(222, 438);
		gc.bezierCurveTo(220, 400, 214, 356, 206, 310);
		gc.bezierCurveTo(196, 250, 186, 198, 150, 186);
		gc.closePath();
		gc.fill();
		// Складки плаща
		gc.setStroke(rgba(160, 170, 240, 0.22));
		gc.setLineWidth(2.4);
		gc.beginPath();
		gc.moveTo(132, 270);
		gc.quadraticCurveTo(118, 350, 112, 434);
		gc.stroke();
		gc.beginPath();
		gc.moveTo(176, 262);
		gc.quadraticCurveTo(190, 350, 196, 434);
		gc.stroke();
		// Пояс
		line(gc, 106, 348, 198, 356, 3.2, gold(0.65));
		// Капюшон и лицо
		gc.setFill(Color.web("#3c427c"));
		gc.fillOval(118, 172, 64, 62);
		dot(gc, 150, 204, 14, SKIN);
		gc.setFill(Color.web("#2a2a4d"));
		gc.fillOval(134, 186, 32, 21);
		// Борода
		gc.setFill(Color.web("#ebe4d6"));
		gc.beginPath();
		gc.moveTo(136, 208);
		gc.bezierCurveTo(134, 250, 142, 286, 150, 302);
		gc.bezierCurveTo(158, 286, 166, 250, 164, 208);
		gc.bezierCurveTo(158, 220, 142, 220, 136, 208);
		gc.closePath();
		gc.fill();
		gc.setStroke(gold(0.45));
		gc.setLineWidth(1.2);
		gc.strokeLine(150, 226, 150, 294);
		// Рука с фонарём
		line(gc, 110, 246, 82, 286, 9, Color.web("#4a4f8c"));
		dot(gc, 80, 288, 6, SKIN);
		line(gc, 80, 292, 92, 306, 2.4, gold(0.9));
		glow(gc, 96, 324, 48, "#b9fff5", 0.45);
		gc.setStroke(gold(0.95));
		gc.setLineWidth(3);
		gc.strokeRoundRect(80, 306, 32, 40, 8, 8);
		line(gc, 80, 316, 112, 316, 2.2, gold(0.9));
		line(gc, 80, 336, 112, 336, 2.2, gold(0.9));
		star(gc, 96, 326, 6, 12, 5, 0, Color.web("#fff7d6"));
		dot(gc, 96, 326, 4, TEAL);
		// Посох
		line(gc, 204, 188, 214, 438, 5, Color.web("#8a5f34"));
		line(gc, 200, 228, 210, 232, 6, SKIN);
		line(gc, 210, 232, 208, 438, 4.2, alpha(gold(0.6), 0.7));
		// Снежинки
		for (int i = 0; i < 7; i++) {
			dot(gc, 48 + (i * 37 % 210), 116 + (i * 53 % 200), 2.0, rgba(230, 245, 255, 0.4));
		}
	}

	// ---------------------------------------------------------------- X Колесо Фортуны
	private static void majorWheel(GraphicsContext gc, Color accent) {
		glow(gc, 150, 268, 116, "#e6c36a", 0.32);
		cloudPuff(gc, 66, 112, 28, rgba(180, 170, 240, 0.20));
		cloudPuff(gc, 234, 112, 28, rgba(180, 170, 240, 0.20));
		cloudPuff(gc, 62, 420, 26, rgba(180, 170, 240, 0.16));
		cloudPuff(gc, 238, 420, 26, rgba(180, 170, 240, 0.16));
		double cx = 150, cy = 268, R = 82;
		// Ободья
		ring(gc, cx, cy, R, gold(0.95), 4.5);
		ring(gc, cx, cy, R - 12, gold(0.55), 2.0);
		ring(gc, cx, cy, 28, gold(0.85), 2.6);
		ring(gc, cx, cy, 20, gold(0.4), 1.2);
		// Спицы
		for (int i = 0; i < 8; i++) {
			double a = i * Math.PI / 4 + Math.PI / 8;
			line(
					gc,
					cx + Math.cos(a) * 28,
					cy + Math.sin(a) * 28,
					cx + Math.cos(a) * (R - 12),
					cy + Math.sin(a) * (R - 12),
					2.4,
					gold(0.75)
			);
		}
		dot(gc, cx, cy, 11, Color.web("#1a1240"));
		ring(gc, cx, cy, 11, gold(0.95), 2.4);
		dot(gc, cx, cy, 4.5, TEAL);
		// Символы на ободе
		text(gc, "T", cx, cy - R + 19, 17, FontWeight.BOLD, gold(0.95), 0);
		text(gc, "A", cx + R - 19, cy, 17, FontWeight.BOLD, gold(0.95), 0);
		text(gc, "R", cx, cy + R - 19, 17, FontWeight.BOLD, gold(0.95), 0);
		text(gc, "O", cx - R + 19, cy, 17, FontWeight.BOLD, gold(0.95), 0);
		for (int i = 0; i < 4; i++) {
			double a = Math.PI / 4 + i * Math.PI / 2;
			double x = cx + Math.cos(a) * (R - 19);
			double y = cy + Math.sin(a) * (R - 19);
			if (i % 2 == 0) {
				crescent(gc, x, y, 7, 30, TEAL);
			} else {
				star(gc, x, y, 4, 6, 1.6, 0, alpha(EMBER, 0.9));
			}
		}
		// Сфинкс сверху с мечом
		gc.setFill(Color.web("#3e7f8f"));
		gc.fillOval(132, 166, 36, 22);
		dot(gc, 150, 156, 12, Color.web("#e9d9a8"));
		gc.setFill(Color.web("#2f6680"));
		gc.fillPolygon(new double[] {136, 150, 164}, new double[] {156, 138, 156}, 3);
		line(gc, 150, 136, 150, 96, 3.6, STEEL);
		line(gc, 140, 132, 160, 132, 3.0, gold(0.95));
		dot(gc, 150, 94, 3.2, gold(0.95));
		// Змея слева
		wavyLine(gc, 58, 178, 52, 388, 11, 32, Color.web("#b58cff"), 6.0);
		dot(gc, 58, 178, 7, Color.web("#b58cff"));
		dot(gc, 56, 176, 2, Color.web("#2a1a33"));
		// Анубис справа
		gc.setStroke(Color.web("#3d3558"));
		gc.setLineWidth(11);
		gc.beginPath();
		gc.moveTo(242, 392);
		gc.quadraticCurveTo(252, 300, 238, 226);
		gc.stroke();
		dot(gc, 238, 214, 12, Color.web("#59507a"));
		gc.setFill(Color.web("#59507a"));
		gc.fillPolygon(new double[] {226, 232, 238}, new double[] {208, 178, 208}, 3);
		gc.fillPolygon(new double[] {238, 244, 250}, new double[] {208, 178, 208}, 3);
		dot(gc, 238, 214, 2.2, gold(0.9));
		line(gc, 232, 296, 254, 318, 5, gold(0.75));
		line(gc, 244, 380, 262, 388, 5, Color.web("#59507a"));
	}

	// ---------------------------------------------------------------- XI Правосудие
	private static void majorJustice(GraphicsContext gc, Color accent) {
		glow(gc, 150, 250, 130, "#b79cff", 0.26);
		// Занавес
		gc.setFill(
				new LinearGradient(
						0,
						132,
						0,
						380,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#4c2b86")),
						new Stop(1, Color.web("#261548"))
				)
		);
		gc.beginPath();
		gc.moveTo(86, 132);
		gc.lineTo(214, 132);
		gc.lineTo(208, 360);
		gc.quadraticCurveTo(150, 386, 92, 360);
		gc.closePath();
		gc.fill();
		for (int i = 0; i < 5; i++) {
			line(gc, 102 + i * 24, 136, 106 + i * 22, 356 + (i == 2 ? 16 : 0), 2.0, rgba(20, 10, 50, 0.35));
		}
		gc.setStroke(gold(0.55));
		gc.setLineWidth(2.2);
		gc.beginPath();
		gc.moveTo(86, 132);
		gc.lineTo(92, 360);
		gc.quadraticCurveTo(150, 386, 208, 360);
		gc.lineTo(214, 132);
		gc.stroke();
		// Колонны
		gc.setFill(Color.web("#3a3358"));
		gc.fillRect(50, 144, 30, 286);
		gc.fillRect(220, 144, 30, 286);
		strokeRoundRect(gc, 50, 144, 30, 286, 0, 0, gold(0.45), 1.6);
		strokeRoundRect(gc, 220, 144, 30, 286, 0, 0, gold(0.45), 1.6);
		gc.fillRoundRect(44, 134, 42, 12, 4, 4);
		gc.fillRoundRect(214, 134, 42, 12, 4, 4);
		// Фигура
		gc.setFill(
				new LinearGradient(
						0,
						212,
						0,
						432,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#9c334f")),
						new Stop(1, Color.web("#4b1b3a"))
				)
		);
		gc.beginPath();
		gc.moveTo(126, 214);
		gc.lineTo(174, 214);
		gc.bezierCurveTo(192, 282, 200, 370, 202, 430);
		gc.lineTo(98, 430);
		gc.bezierCurveTo(100, 370, 108, 282, 126, 214);
		gc.closePath();
		gc.fill();
		gc.setStroke(gold(0.75));
		gc.setLineWidth(2.6);
		gc.strokeLine(150, 216, 150, 430);
		gc.strokeLine(136, 262, 136, 430);
		gc.strokeLine(164, 262, 164, 430);
		// Голова и корона
		dot(gc, 150, 194, 17, SKIN);
		gc.setFill(Color.web("#3a2238"));
		gc.fillOval(131, 176, 38, 20);
		crown(gc, 150, 183, 0.85, gold(0.98), TEAL, true);
		// Меч в правой руке
		gc.setFill(
				new LinearGradient(
						192,
						0,
						204,
						0,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#8aa8c8")),
						new Stop(0.5, Color.web("#f7fcff")),
						new Stop(1, Color.web("#7088ac"))
				)
		);
		gc.fillPolygon(new double[] {193, 203, 203, 193}, new double[] {160, 172, 262, 262}, 4);
		gc.fillPolygon(new double[] {193, 198, 203}, new double[] {160, 146, 160}, 3);
		line(gc, 181, 262, 215, 262, 6, gold(0.95));
		line(gc, 198, 262, 198, 284, 5, Color.web("#6d431f"));
		dot(gc, 198, 290, 6, gold(0.95));
		line(gc, 184, 294, 200, 276, 7, SKIN);
		// Весы в левой руке
		line(gc, 104, 236, 104, 306, 3.6, gold(0.95));
		dot(gc, 104, 232, 6, gold(0.95));
		line(gc, 66, 252, 142, 252, 3.4, gold(0.95));
		for (double px : new double[] {66, 142}) {
			line(gc, px, 252, px - 14, 300, 1.6, gold(0.8));
			line(gc, px, 252, px + 14, 300, 1.6, gold(0.8));
			gc.setStroke(gold(0.9));
			gc.setLineWidth(2.4);
			gc.strokeArc(px - 24, 278, 48, 44, 180, 180, ArcType.OPEN);
			line(gc, px - 24, 300, px + 24, 300, 2.0, gold(0.75));
		}
		line(gc, 122, 262, 108, 256, 6, SKIN);
		// Основание
		line(gc, 52, 434, 248, 434, 2.2, gold(0.6));
	}

	// ---------------------------------------------------------------- XII Повешенный
	private static void majorHangedMan(GraphicsContext gc, Color accent) {
		glow(gc, 150, 320, 110, "#7fe3d4", 0.24);
		// Дерево
		line(gc, 150, 112, 150, 446, 16, Color.web("#6b4a2f"));
		line(gc, 150, 112, 150, 446, 4, rgba(190, 140, 86, 0.45));
		line(gc, 72, 124, 228, 124, 14, Color.web("#6b4a2f"));
		line(gc, 72, 124, 228, 124, 3.2, rgba(190, 140, 86, 0.4));
		gc.setFill(Color.web("#2f5a44"));
		gc.fillOval(136, 432, 28, 12);
		// Листва на балке
		for (int i = 0; i < 5; i++) {
			leaf(gc, 74 + i * 6, 116, 20, -130 - i * 16, alpha(EMERALD, 0.75));
			leaf(gc, 226 - i * 6, 116, 20, 130 + i * 16, alpha(EMERALD, 0.75));
		}
		for (int i = 0; i < 4; i++) {
			leaf(gc, 150, 190 + i * 34, 18, 150 + (i % 2) * 40, alpha(EMERALD, 0.55));
		}
		// Веревка и поднятая нога
		line(gc, 178, 132, 178, 164, 4, Color.web("#d9b37a"));
		line(gc, 178, 164, 166, 232, 10, Color.web("#5a8fbe"));
		line(gc, 172, 166, 168, 180, 7, SKIN);
		// Согнутая вторая нога
		line(gc, 166, 232, 122, 246, 9, Color.web("#5a8fbe"));
		line(gc, 122, 246, 166, 276, 9, Color.web("#4f7fae"));
		dot(gc, 170, 280, 7, SKIN);
		// Торс в тунике
		gc.setFill(
				new LinearGradient(
						0,
						232,
						0,
						316,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#4f95c4")),
						new Stop(1, Color.web("#2b4f88"))
				)
		);
		gc.beginPath();
		gc.moveTo(152, 230);
		gc.lineTo(188, 236);
		gc.bezierCurveTo(190, 270, 194, 296, 190, 318);
		gc.lineTo(136, 312);
		gc.bezierCurveTo(140, 286, 140, 258, 152, 230);
		gc.closePath();
		gc.fill();
		line(gc, 144, 244, 186, 250, 3.2, gold(0.7));
		// Сложенные за спиной руки
		line(gc, 138, 308, 108, 330, 7, SKIN);
		line(gc, 108, 330, 142, 350, 7, SKIN);
		// Голова и ореол
		glow(gc, 150, 348, 52, "#ffe6a6", 0.36);
		ring(gc, 150, 348, 34, gold(0.85), 2.6);
		dot(gc, 150, 348, 21, SKIN);
		gc.setFill(Color.web("#c98d4e"));
		gc.beginPath();
		gc.moveTo(129, 348);
		gc.quadraticCurveTo(126, 324, 150, 326);
		gc.quadraticCurveTo(174, 324, 171, 348);
		gc.quadraticCurveTo(162, 336, 150, 336);
		gc.quadraticCurveTo(138, 336, 129, 348);
		gc.closePath();
		gc.fill();
		gc.setStroke(Color.web("#5c3345"));
		gc.setLineWidth(1.8);
		gc.strokeArc(136, 344, 11, 8, 20, 140, ArcType.OPEN);
		gc.strokeArc(153, 344, 11, 8, 20, 140, ArcType.OPEN);
		line(gc, 144, 361, 156, 361, 1.8, Color.web("#8f4c58"));
		// Кошель на балке
		line(gc, 208, 130, 208, 148, 2.0, gold(0.7));
		gc.setFill(Color.web("#4d3a86"));
		gc.fillRoundRect(198, 148, 20, 24, 8, 8);
		dot(gc, 208, 158, 3.4, TEAL);
	}

	// ---------------------------------------------------------------- XIII Смерть
	private static void majorDeath(GraphicsContext gc, Color accent) {
		glow(gc, 214, 310, 60, "#ffe0a3", 0.34);
		// Солнце на горизонте и две башни
		dot(gc, 214, 312, 26, Color.web("#ffe6a6"));
		gc.setFill(Color.web("#2c2148"));
		gc.fillRect(190, 250, 14, 62);
		gc.fillRect(232, 250, 14, 62);
		fillTriangle(gc, 186, 250, 197, 232, 208, 250);
		fillTriangle(gc, 228, 250, 239, 232, 250, 250);
		dot(gc, 197, 266, 2.6, gold(0.9));
		dot(gc, 239, 266, 2.6, gold(0.9));
		// Земля и река
		gc.setFill(Color.web("#1b1438"));
		gc.fillRect(22, 366, 256, 96);
		gc.setFill(alpha(TEAL, 0.20));
		gc.beginPath();
		gc.moveTo(30, 404);
		gc.bezierCurveTo(88, 384, 130, 424, 184, 400);
		gc.bezierCurveTo(214, 388, 244, 400, 270, 392);
		gc.lineTo(270, 422);
		gc.bezierCurveTo(220, 430, 170, 416, 120, 436);
		gc.bezierCurveTo(84, 448, 50, 432, 30, 438);
		gc.closePath();
		gc.fill();
		// Конь
		gc.setFill(
				new LinearGradient(
						0,
						326,
						0,
						400,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#f0f2fb")),
						new Stop(1, Color.web("#b9c2dd"))
				)
		);
		gc.beginPath();
		gc.moveTo(70, 356);
		gc.bezierCurveTo(84, 322, 150, 318, 190, 346);
		gc.bezierCurveTo(212, 360, 216, 380, 196, 394);
		gc.bezierCurveTo(154, 408, 92, 402, 68, 384);
		gc.bezierCurveTo(60, 374, 62, 364, 70, 356);
		gc.closePath();
		gc.fill();
		// Шея и голова коня
		gc.setFill(Color.web("#e7ebf7"));
		gc.beginPath();
		gc.moveTo(176, 344);
		gc.lineTo(202, 292);
		gc.quadraticCurveTo(222, 284, 226, 306);
		gc.lineTo(210, 346);
		gc.closePath();
		gc.fill();
		gc.fillOval(200, 278, 36, 24);
		fillTriangle(gc, 222, 282, 234, 268, 236, 290);
		// Глаз, уздечка, грива
		dot(gc, 224, 290, 2.6, Color.web("#2a1a33"));
		line(gc, 202, 292, 220, 314, 2.4, gold(0.9));
		line(gc, 220, 300, 238, 294, 2.4, gold(0.9));
		gc.setStroke(Color.web("#c9cfe4"));
		gc.setLineWidth(4);
		for (int i = 0; i < 4; i++) {
			gc.strokeLine(184 + i * 5, 334 - i * 8, 206 + i * 4, 340 - i * 4);
		}
		// Ноги
		line(gc, 92, 392, 84, 436, 8, Color.web("#cdd4e8"));
		line(gc, 118, 398, 116, 438, 8, Color.web("#c3cade"));
		line(gc, 176, 398, 182, 436, 8, Color.web("#c3cade"));
		line(gc, 194, 388, 216, 424, 8, Color.web("#b9c2dd"));
		// Хвост
		gc.setStroke(Color.web("#c3cade"));
		gc.setLineWidth(7);
		gc.beginPath();
		gc.moveTo(72, 366);
		gc.quadraticCurveTo(44, 368, 40, 402);
		gc.stroke();
		// Всадник-Смерть
		gc.setFill(Color.web("#211a36"));
		gc.beginPath();
		gc.moveTo(124, 250);
		gc.lineTo(168, 250);
		gc.bezierCurveTo(180, 286, 182, 320, 170, 350);
		gc.lineTo(122, 350);
		gc.bezierCurveTo(112, 312, 114, 280, 124, 250);
		gc.closePath();
		gc.fill();
		gc.setFill(Color.web("#3a3156"));
		gc.fillOval(108, 250, 34, 25);
		gc.fillOval(152, 250, 34, 25);
		strokeRoundRect(gc, 108, 250, 34, 25, 12, 12, gold(0.65), 1.6);
		strokeRoundRect(gc, 152, 250, 34, 25, 12, 12, gold(0.65), 1.6);
		// Череп
		dot(gc, 150, 226, 20, IVORY);
		gc.setFill(Color.web("#2a1a33"));
		gc.fillOval(137, 220, 10, 12);
		gc.fillOval(153, 220, 10, 12);
		gc.fillPolygon(new double[] {146, 154, 150}, new double[] {234, 234, 240}, 3);
		for (int i = -2; i <= 2; i++) {
			line(gc, 150 + i * 4, 242, 150 + i * 4, 248, 1.4, Color.web("#6b5e58"));
		}
		// Знамя с белой розой
		line(gc, 178, 140, 178, 346, 5, Color.web("#2a1a33"));
		gc.setFill(Color.web("#1c1433"));
		gc.beginPath();
		gc.moveTo(178, 140);
		gc.bezierCurveTo(210, 126, 234, 160, 262, 146);
		gc.lineTo(258, 212);
		gc.bezierCurveTo(234, 226, 206, 198, 178, 216);
		gc.closePath();
		gc.fill();
		strokeRoundRect(gc, 178, 140, 82, 78, 0, 0, gold(0.25), 1.0);
		glow(gc, 218, 180, 34, "#ffffff", 0.25);
		dot(gc, 218, 180, 17, IVORY);
		gc.setStroke(CRIMSON);
		gc.setLineWidth(1.8);
		gc.strokeArc(209, 171, 18, 18, 30, 290, ArcType.OPEN);
		gc.strokeArc(213, 175, 10, 10, 190, 250, ArcType.OPEN);
		leaf(gc, 218, 196, 15, 60, alpha(EMERALD, 0.8));
		leaf(gc, 218, 196, 15, 120, alpha(EMERALD, 0.8));
		// Упавшая корона
		gc.save();
		gc.translate(92, 428);
		gc.rotate(-24);
		crown(gc, 0, 0, 0.8, gold(0.95), CRIMSON, false);
		gc.restore();
	}

	// ---------------------------------------------------------------- XIV Умеренность
	private static void majorTemperance(GraphicsContext gc, Color accent) {
		glow(gc, 208, 132, 58, "#ffe6a6", 0.4);
		dot(gc, 208, 134, 18, Color.web("#ffe6a6"));
		for (int i = 0; i < 10; i++) {
			double a = i * Math.PI / 5;
			line(
					gc,
					208 + Math.cos(a) * 22,
					134 + Math.sin(a) * 22,
					208 + Math.cos(a) * 32,
					134 + Math.sin(a) * 32,
					2,
					gold(0.5)
			);
		}
		mountain(gc, new double[] {100, 148, 186}, new double[] {330, 262, 330}, rgba(110, 96, 180, 0.55));
		// Поляна и водоём
		gc.setFill(
				new LinearGradient(
						0,
						380,
						0,
						460,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#2c5c56")),
						new Stop(1, Color.web("#173038"))
				)
		);
		gc.fillRect(22, 380, 256, 84);
		gc.setFill(alpha(TEAL, 0.36));
		gc.fillOval(156, 380, 130, 76);
		wavyLine(gc, 172, 410, 276, 410, 5, 26, alpha(TEAL, 0.6), 2.0);
		wavyLine(gc, 160, 428, 264, 428, 5, 26, alpha(TEAL, 0.4), 2.0);
		// Тропинка к солнцу
		wavyLine(gc, 180, 384, 210, 320, 4, 20, gold(0.35), 3.0);
		// Ирисы слева
		for (int i = 0; i < 3; i++) {
			double x = 48 + i * 15;
			double y = 354 - i * 10;
			line(gc, x, 438, x + i * 4, y, 2.6, alpha(EMERALD, 0.8));
			leaf(gc, x + 2, 420, 22, 200 + i * 30, alpha(EMERALD, 0.75));
			for (int p = 0; p < 3; p++) {
				double a = -130 + p * 40;
				gc.save();
				gc.translate(x + i * 4, y);
				gc.rotate(a + 90);
				gc.setFill(alpha(VIOLET, 0.85));
				gc.fillOval(-6, -20, 12, 22);
				gc.restore();
			}
			dot(gc, x + i * 4, y - 2, 3.2, gold(0.9));
		}
		// Крылья ангела
		gc.setFill(
				new LinearGradient(
						0,
						150,
						0,
						290,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#f8f4ff")),
						new Stop(1, Color.web("#b9c6f2"))
				)
		);
		gc.beginPath();
		gc.moveTo(132, 232);
		gc.bezierCurveTo(100, 170, 52, 138, 28, 158);
		gc.bezierCurveTo(56, 166, 58, 190, 42, 204);
		gc.bezierCurveTo(74, 206, 76, 234, 60, 250);
		gc.bezierCurveTo(90, 246, 100, 270, 92, 286);
		gc.bezierCurveTo(114, 274, 124, 258, 132, 248);
		gc.closePath();
		gc.fill();
		gc.beginPath();
		gc.moveTo(168, 232);
		gc.bezierCurveTo(200, 170, 248, 138, 272, 158);
		gc.bezierCurveTo(244, 166, 242, 190, 258, 204);
		gc.bezierCurveTo(226, 206, 224, 234, 240, 250);
		gc.bezierCurveTo(210, 246, 200, 270, 208, 286);
		gc.bezierCurveTo(186, 274, 176, 258, 168, 248);
		gc.closePath();
		gc.fill();
		gc.setStroke(rgba(140, 150, 220, 0.45));
		gc.setLineWidth(1.6);
		for (int i = 0; i < 3; i++) {
			gc.strokeArc(50 - i * 6, 178 + i * 24, 70, 50, 190 + i * 8, 80, ArcType.OPEN);
			gc.strokeArc(196 + i * 6, 178 + i * 24, 70, 50, 270 - i * 8, 80, ArcType.OPEN);
		}
		// Платье
		gc.setFill(
				new LinearGradient(
						0,
						232,
						0,
						438,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#f6f2ff")),
						new Stop(0.6, Color.web("#cfd8f6")),
						new Stop(1, Color.web("#8b9bd6"))
				)
		);
		gc.beginPath();
		gc.moveTo(128, 234);
		gc.lineTo(172, 234);
		gc.bezierCurveTo(190, 300, 204, 378, 208, 438);
		gc.lineTo(92, 438);
		gc.bezierCurveTo(98, 374, 110, 300, 128, 234);
		gc.closePath();
		gc.fill();
		gc.setStroke(gold(0.7));
		gc.setLineWidth(2.2);
		gc.strokeLine(150, 238, 150, 436);
		gc.strokeLine(128, 306, 172, 306);
		// Треугольник в квадрате на груди
		gc.setStroke(TEAL);
		gc.setLineWidth(2.4);
		gc.strokeRect(134, 258, 32, 32);
		gc.strokePolygon(new double[] {150, 164, 136}, new double[] {262, 286, 286}, 3);
		// Голова и волосы
		dot(gc, 150, 202, 18, SKIN);
		gc.setFill(Color.web("#e7b85c"));
		gc.beginPath();
		gc.moveTo(131, 204);
		gc.quadraticCurveTo(128, 174, 150, 178);
		gc.quadraticCurveTo(172, 174, 169, 204);
		gc.quadraticCurveTo(160, 190, 150, 190);
		gc.quadraticCurveTo(140, 190, 131, 204);
		gc.closePath();
		gc.fill();
		ring(gc, 150, 200, 24, gold(0.75), 2.0);
		// Руки с чашами
		line(gc, 130, 252, 112, 300, 8, Color.web("#f1edff"));
		line(gc, 112, 300, 108, 314, 6, SKIN);
		line(gc, 170, 252, 190, 286, 8, Color.web("#f1edff"));
		line(gc, 190, 286, 194, 298, 6, SKIN);
		cupIcon(gc, 102, 326, 7.5);
		cupIcon(gc, 200, 296, 7.5);
		// Поток воды между чашами
		glow(gc, 152, 304, 54, "#59e0d2", 0.25);
		gc.setStroke(alpha(TEAL, 0.9));
		gc.setLineWidth(4.2);
		gc.beginPath();
		gc.moveTo(198, 300);
		gc.bezierCurveTo(188, 330, 140, 292, 112, 322);
		gc.stroke();
		for (int i = 0; i < 5; i++) {
			dot(gc, 188 - i * 18, 310 + (i % 2) * 10 + i * 2, 2.4, alpha(TEAL, 0.85));
		}
		// Ноги: одна в воде, другая на земле
		line(gc, 140, 432, 180, 440, 8, SKIN);
		line(gc, 128, 432, 100, 440, 8, SKIN);
	}

	// ---------------------------------------------------------------- XV Дьявол
	private static void majorDevil(GraphicsContext gc, Color accent) {
		glow(gc, 150, 250, 140, "#e0607a", 0.30);
		// Крылья
		gc.setFill(rgba(42, 20, 58, 0.92));
		gc.beginPath();
		gc.moveTo(136, 238);
		gc.bezierCurveTo(104, 196, 58, 150, 28, 168);
		gc.bezierCurveTo(46, 188, 30, 208, 48, 226);
		gc.bezierCurveTo(34, 244, 52, 266, 72, 272);
		gc.bezierCurveTo(70, 292, 96, 306, 118, 292);
		gc.closePath();
		gc.fill();
		gc.beginPath();
		gc.moveTo(164, 238);
		gc.bezierCurveTo(196, 196, 242, 150, 272, 168);
		gc.bezierCurveTo(254, 188, 270, 208, 252, 226);
		gc.bezierCurveTo(266, 244, 248, 266, 228, 272);
		gc.bezierCurveTo(230, 292, 204, 306, 182, 292);
		gc.closePath();
		gc.fill();
		gc.setStroke(alpha(VIOLET, 0.4));
		gc.setLineWidth(1.6);
		gc.strokeArc(48, 190, 62, 70, 190, 70, ArcType.OPEN);
		gc.strokeArc(190, 190, 62, 70, 280, 70, ArcType.OPEN);
		// Тело
		gc.setFill(
				new LinearGradient(
						0,
						232,
						0,
						346,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#3a1b4e")),
						new Stop(1, Color.web("#170b28"))
				)
		);
		gc.beginPath();
		gc.moveTo(118, 238);
		gc.lineTo(182, 238);
		gc.bezierCurveTo(196, 280, 190, 318, 176, 344);
		gc.lineTo(124, 344);
		gc.bezierCurveTo(110, 318, 104, 280, 118, 238);
		gc.closePath();
		gc.fill();
		// Руки
		line(gc, 122, 252, 98, 300, 10, Color.web("#2c163e"));
		line(gc, 98, 300, 88, 334, 8, Color.web("#5a3448"));
		line(gc, 178, 252, 204, 288, 10, Color.web("#2c163e"));
		line(gc, 204, 288, 212, 268, 8, Color.web("#5a3448"));
		// Факел в левой руке
		line(gc, 88, 332, 74, 366, 5, Color.web("#6b4a2f"));
		glow(gc, 72, 372, 34, "#ff9a4d", 0.5);
		flameShape(gc, 72, 384, 22, 38, EMBER, Color.web("#ffe08a"));
		// Голова козла
		dot(gc, 150, 186, 28, Color.web("#4a2a4a"));
		gc.setFill(Color.web("#5e3658"));
		gc.fillOval(130, 196, 40, 26);
		// Рога
		gc.setStroke(gold(0.95));
		gc.setLineWidth(5);
		gc.beginPath();
		gc.moveTo(134, 166);
		gc.bezierCurveTo(118, 136, 124, 108, 148, 104);
		gc.stroke();
		gc.beginPath();
		gc.moveTo(166, 166);
		gc.bezierCurveTo(182, 136, 176, 108, 152, 104);
		gc.stroke();
		// Уши
		gc.setFill(Color.web("#4a2a4a"));
		gc.fillPolygon(new double[] {124, 102, 126}, new double[] {184, 172, 198}, 3);
		gc.fillPolygon(new double[] {176, 198, 174}, new double[] {184, 172, 198}, 3);
		// Перевёрнутая пентаграмма на лбу
		ring(gc, 150, 180, 13, gold(0.9), 1.8);
		star(gc, 150, 180, 5, 12, 5, 180, gold(0.95));
		// Глаза и морда
		dot(gc, 139, 190, 3.8, Color.web("#ff7a59"));
		dot(gc, 161, 190, 3.8, Color.web("#ff7a59"));
		dot(gc, 145, 208, 2.2, Color.web("#2a1424"));
		dot(gc, 155, 208, 2.2, Color.web("#2a1424"));
		line(gc, 144, 216, 156, 216, 1.8, Color.web("#2a1424"));
		// Постамент
		gc.setFill(Color.web("#241436"));
		gc.fillRoundRect(114, 344, 72, 60, 10, 10);
		strokeRoundRect(gc, 114, 344, 72, 60, 10, 10, gold(0.65), 2.2);
		ring(gc, 150, 372, 12, gold(0.85), 2.6);
		dot(gc, 150, 372, 5, TEAL);
		// Цепи и две фигурки
		wavyLine(gc, 104, 396, 138, 374, 4, 12, gold(0.75), 2.6);
		wavyLine(gc, 196, 396, 162, 374, 4, 12, gold(0.75), 2.6);
		drawChainedFigure(gc, 96, 404, false, false);
		drawChainedFigure(gc, 204, 404, true, true);
		// Искры
		for (int i = 0; i < 8; i++) {
			dot(gc, 48 + (i * 43 % 204), 330 + (i * 29 % 100), 2.2, alpha(EMBER, 0.45));
		}
	}

	private static void drawChainedFigure(
			GraphicsContext gc,
			double cx,
			double cy,
			boolean female,
			boolean tail
	) {
		gc.setFill(female ? Color.web("#d8c8e8") : Color.web("#c8b8a8"));
		gc.beginPath();
		gc.moveTo(cx - 13, cy + 30);
		gc.quadraticCurveTo(cx - 14, cy - 6, cx, cy - 10);
		gc.quadraticCurveTo(cx + 14, cy - 6, cx + 13, cy + 30);
		gc.closePath();
		gc.fill();
		dot(gc, cx, cy - 18, 10, SKIN);
		gc.setFill(Color.web("#3a2233"));
		gc.fillOval(cx - 11, cy - 32, 22, 12);
		if (!female) {
			gc.setStroke(gold(0.85));
			gc.setLineWidth(2.6);
			gc.beginPath();
			gc.moveTo(cx - 8, cy - 28);
			gc.quadraticCurveTo(cx - 18, cy - 40, cx - 12, cy - 44);
			gc.stroke();
			gc.beginPath();
			gc.moveTo(cx + 8, cy - 28);
			gc.quadraticCurveTo(cx + 18, cy - 40, cx + 12, cy - 44);
			gc.stroke();
		}
		if (tail) {
			wavyLine(gc, cx + 10, cy + 22, cx + 26, cy + 12, 4, 10, CRIMSON, 3.0);
			dot(gc, cx + 27, cy + 10, 3.2, CRIMSON);
		}
		// Ошейник
		line(gc, cx - 8, cy - 8, cx + 8, cy - 8, 2.6, gold(0.9));
	}

	// ---------------------------------------------------------------- XVI Башня
	private static void majorTower(GraphicsContext gc, Color accent) {
		glow(gc, 150, 220, 120, "#ff9a4d", 0.34);
		// Грозовые тучи
		cloudPuff(gc, 72, 108, 40, rgba(86, 70, 140, 0.55));
		cloudPuff(gc, 226, 108, 40, rgba(86, 70, 140, 0.55));
		cloudPuff(gc, 150, 96, 34, rgba(70, 56, 120, 0.55));
		// Дождь
		for (int i = 0; i < 18; i++) {
			double x = 34 + (i * 47 % 230);
			double y = 118 + (i * 29 % 210);
			line(gc, x, y, x - 5, y + 16, 1.4, alpha(STEEL, 0.28));
		}
		// Молния
		glow(gc, 96, 128, 50, "#fff3c4", 0.5);
		gc.setStroke(Color.web("#fff3c4"));
		gc.setLineWidth(5.5);
		gc.beginPath();
		gc.moveTo(44, 86);
		gc.lineTo(86, 126);
		gc.lineTo(68, 134);
		gc.lineTo(122, 186);
		gc.stroke();
		line(gc, 86, 126, 102, 108, 3.0, Color.web("#ffe08a"));
		// Башня
		gc.setFill(
				new LinearGradient(
						0,
						170,
						0,
						424,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#7a709c")),
						new Stop(0.5, Color.web("#4c456b")),
						new Stop(1, Color.web("#2a2448"))
				)
		);
		gc.fillRect(118, 174, 64, 250);
		strokeRoundRect(gc, 118, 174, 64, 250, 0, 0, gold(0.5), 2.0);
		// Зубцы
		for (int i = 0; i < 4; i++) {
			gc.fillRect(112 + i * 18, 158, 12, 18);
		}
		// Камни
		gc.setStroke(rgba(20, 14, 44, 0.35));
		gc.setLineWidth(1.4);
		for (int i = 0; i < 7; i++) {
			double y = 208 + i * 28;
			gc.strokeLine(120, y, 180, y);
			gc.strokeLine(138 + (i % 2) * 22, y, 138 + (i % 2) * 22, y + 28);
		}
		// Окна с пламенем
		for (double[] w : new double[][] {{140, 268}, {140, 336}}) {
			glow(gc, w[0], w[1], 28, "#ffb057", 0.6);
			gc.setFill(Color.web("#ffcf6b"));
			gc.fillRoundRect(w[0] - 9, w[1] - 16, 18, 32, 9, 9);
			flameShape(gc, w[0], w[1] - 8, 18, 34, EMBER, Color.web("#fff0b0"));
		}
		// Дверь
		gc.setFill(Color.web("#1a1234"));
		gc.fillRoundRect(138, 378, 24, 46, 12, 12);
		// Пламя на крыше и справа
		flameShape(gc, 150, 186, 46, 76, EMBER, Color.web("#ffe08a"));
		flameShape(gc, 122, 200, 26, 46, Color.web("#ff7a4d"), Color.web("#ffe08a"));
		flameShape(gc, 184, 192, 32, 58, Color.web("#ff7a4d"), Color.web("#ffe08a"));
		flameShape(gc, 192, 300, 28, 52, EMBER, Color.web("#ffe08a"));
		flameShape(gc, 108, 270, 20, 38, EMBER, Color.web("#ffe08a"));
		for (int i = 0; i < 10; i++) {
			dot(gc, 106 + (i * 43 % 100), 140 + (i * 37 % 120), 2.2, alpha(EMBER, 0.75));
		}
		// Слетевшая корона
		gc.save();
		gc.translate(214, 124);
		gc.rotate(28);
		crown(gc, 0, 0, 0.9, gold(0.98), CRIMSON, false);
		gc.restore();
		// Падающие фигуры
		fallingFigure(gc, 86, 230, 150, Color.web("#c94b63"));
		fallingFigure(gc, 218, 262, -40, Color.web("#b9c8f2"));
		fallingFigure(gc, 106, 210, 120, Color.web("#e9dcc5"));
		// Скала
		mountain(
				gc,
				new double[] {30, 96, 150, 204, 270},
				new double[] {458, 412, 426, 404, 458},
				Color.web("#211a3d")
		);
		line(gc, 30, 458, 96, 412, 2.0, gold(0.35));
	}

	private static void fallingFigure(GraphicsContext gc, double cx, double cy, double rot, Color robe) {
		gc.save();
		gc.translate(cx, cy);
		gc.rotate(rot);
		gc.setFill(robe);
		gc.beginPath();
		gc.moveTo(-11, -18);
		gc.lineTo(11, -18);
		gc.lineTo(16, 22);
		gc.lineTo(-16, 22);
		gc.closePath();
		gc.fill();
		dot(gc, 0, -30, 11, SKIN);
		line(gc, -10, -14, -30, -34, 5, SKIN);
		line(gc, 10, -14, 30, 0, 5, SKIN);
		line(gc, -8, 22, -18, 46, 6, robe);
		line(gc, 8, 22, 16, 44, 6, robe);
		gc.restore();
	}

	// ---------------------------------------------------------------- XVII Звезда
	private static void majorStar(GraphicsContext gc, Color accent) {
		glow(gc, 150, 134, 70, "#ffe6a6", 0.42);
		star(gc, 150, 134, 8, 38, 15, 0, Color.web("#fff3c4"));
		star(gc, 150, 134, 4, 46, 6, 0, gold(0.75));
		double[][] small = {
				{78, 108, 13},
				{106, 160, 9},
				{196, 156, 10},
				{224, 106, 13},
				{88, 206, 8},
				{214, 206, 8},
				{150, 196, 7},
		};
		for (double[] s : small) {
			glow(gc, s[0], s[1], s[2] * 2.2, "#ffe6a6", 0.28);
			star(gc, s[0], s[1], 8, s[2], s[2] * 0.38, 0, s[2] > 11 ? gold(0.95) : TEAL);
		}
		// Пруд справа
		gc.setFill(alpha(TEAL, 0.30));
		gc.fillOval(162, 372, 116, 78);
		wavyLine(gc, 176, 404, 272, 404, 5, 24, alpha(TEAL, 0.65), 2.2);
		wavyLine(gc, 186, 424, 266, 424, 4, 24, alpha(TEAL, 0.45), 2.0);
		ring(gc, 222, 404, 16, alpha(TEAL, 0.5), 1.6);
		// Земля слева
		gc.setFill(
				new LinearGradient(
						0,
						380,
						0,
						456,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#2f6a57")),
						new Stop(1, Color.web("#163138"))
				)
		);
		gc.beginPath();
		gc.moveTo(22, 456);
		gc.lineTo(22, 398);
		gc.bezierCurveTo(72, 372, 122, 392, 174, 414);
		gc.bezierCurveTo(160, 432, 148, 446, 140, 456);
		gc.closePath();
		gc.fill();
		// Дерево справа с ибисом
		line(gc, 236, 396, 232, 316, 8, Color.web("#4f3b33"));
		for (double[] c : new double[][] {{232, 300, 24}, {212, 318, 18}, {250, 320, 18}}) {
			dot(gc, c[0], c[1], c[2], rgba(36, 92, 74, 0.85));
		}
		// Ибис
		gc.setFill(IVORY);
		gc.fillOval(216, 284, 26, 14);
		dot(gc, 240, 282, 7, IVORY);
		line(gc, 245, 281, 262, 292, 3.0, Color.web("#e6a85c"));
		line(gc, 226, 298, 226, 310, 1.8, Color.web("#d9a34c"));
		line(gc, 232, 298, 232, 310, 1.8, Color.web("#d9a34c"));
		leaf(gc, 222, 288, 15, 190, rgba(240, 240, 255, 0.7));
		// Коленопреклонённая женщина
		// Ноги
		line(gc, 146, 350, 92, 388, 12, SKIN);
		line(gc, 92, 388, 128, 414, 11, SKIN);
		line(gc, 150, 350, 180, 384, 12, SKIN);
		line(gc, 180, 384, 192, 414, 11, SKIN);
		// Торс
		gc.setFill(
				new LinearGradient(
						0,
						286,
						0,
						356,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#f6d6b8")),
						new Stop(1, Color.web("#d9a77f"))
				)
		);
		gc.beginPath();
		gc.moveTo(132, 290);
		gc.lineTo(158, 288);
		gc.bezierCurveTo(172, 314, 172, 340, 160, 360);
		gc.lineTo(132, 354);
		gc.bezierCurveTo(124, 330, 124, 308, 132, 290);
		gc.closePath();
		gc.fill();
		// Голова и волосы
		dot(gc, 140, 270, 14, SKIN);
		gc.setFill(Color.web("#e7b85c"));
		gc.beginPath();
		gc.moveTo(126, 268);
		gc.quadraticCurveTo(128, 248, 144, 252);
		gc.quadraticCurveTo(162, 252, 160, 276);
		gc.quadraticCurveTo(150, 264, 142, 282);
		gc.closePath();
		gc.fill();
		// Руки с кувшинами
		line(gc, 136, 300, 96, 314, 8, SKIN);
		line(gc, 96, 314, 86, 326, 7, SKIN);
		line(gc, 156, 300, 188, 312, 8, SKIN);
		line(gc, 188, 312, 200, 322, 7, SKIN);
		drawJug(gc, 78, 324, -32);
		drawJug(gc, 208, 322, 34);
		// Потоки воды
		gc.setStroke(alpha(TEAL, 0.9));
		gc.setLineWidth(3.6);
		gc.beginPath();
		gc.moveTo(72, 336);
		gc.bezierCurveTo(60, 366, 74, 392, 66, 418);
		gc.stroke();
		gc.beginPath();
		gc.moveTo(218, 336);
		gc.bezierCurveTo(232, 360, 224, 384, 234, 408);
		gc.stroke();
		for (int i = 0; i < 4; i++) {
			dot(gc, 70 + i * 14, 410 + (i % 2) * 10, 2.4, alpha(TEAL, 0.85));
			dot(gc, 228 + (i % 2) * 12, 388 + i * 12, 2.2, alpha(TEAL, 0.8));
		}
		// Травинки
		for (int i = 0; i < 5; i++) {
			leaf(gc, 48 + i * 12, 444, 16, -110, alpha(EMERALD, 0.65));
		}
	}

	private static void drawJug(GraphicsContext gc, double cx, double cy, double tilt) {
		gc.save();
		gc.translate(cx, cy);
		gc.rotate(tilt);
		gc.setFill(gold(0.92));
		gc.beginPath();
		gc.moveTo(-9, -16);
		gc.lineTo(9, -16);
		gc.lineTo(12, 4);
		gc.quadraticCurveTo(10, 16, 0, 16);
		gc.quadraticCurveTo(-10, 16, -12, 4);
		gc.closePath();
		gc.fill();
		gc.setStroke(gold(0.85));
		gc.setLineWidth(3);
		gc.strokeArc(8, -8, 14, 20, -90, 180, ArcType.OPEN);
		line(gc, -7, -18, 7, -18, 3.2, gold(0.95));
		gc.restore();
	}

	// ---------------------------------------------------------------- XVIII Луна
	private static void majorMoon(GraphicsContext gc, Color accent) {
		glow(gc, 150, 140, 92, "#c9b8ff", 0.36);
		// Луна с профилем
		crescent(gc, 150, 140, 56, -90, gold(0.95));
		dot(gc, 156, 142, 37, Color.web("#fff3d6"));
		dot(gc, 156, 142, 37, rgba(230, 195, 106, 0.25));
		// Профиль лица
		gc.setStroke(Color.web("#a9854a"));
		gc.setLineWidth(2.0);
		gc.strokeArc(138, 132, 18, 10, 200, 100, ArcType.OPEN);
		gc.beginPath();
		gc.moveTo(186, 134);
		gc.quadraticCurveTo(193, 146, 184, 152);
		gc.quadraticCurveTo(190, 158, 182, 162);
		gc.stroke();
		gc.strokeArc(160, 160, 14, 8, 20, 120, ArcType.OPEN);
		// Капли-йоды
		for (int i = 0; i < 12; i++) {
			double x = 68 + (i * 59 % 165);
			double y = 192 + (i * 41 % 74);
			gc.setFill(gold(0.8));
			gc.fillOval(x - 2.2, y - 3.2, 4.4, 8.8);
			line(gc, x, y - 10, x, y - 4, 1.4, gold(0.55));
		}
		// Две башни
		for (double tx : new double[] {58, 242}) {
			gc.setFill(Color.web("#2a2148"));
			gc.fillRect(tx - 14, 238, 28, 132);
			gc.fillPolygon(new double[] {tx - 18, tx, tx + 18}, new double[] {238, 214, 238}, 3);
			strokeRoundRect(gc, tx - 14, 238, 28, 132, 0, 0, gold(0.4), 1.6);
			dot(gc, tx, 274, 5, gold(0.85));
			line(gc, tx, 286, tx, 296, 2.0, gold(0.6));
		}
		// Холмы и тропа
		mountain(
				gc,
				new double[] {30, 86, 132, 184, 236, 270},
				new double[] {400, 356, 388, 360, 392, 400},
				rgba(52, 44, 96, 0.85)
		);
		gc.setFill(
				new LinearGradient(
						0,
						392,
						0,
						458,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#232045")),
						new Stop(1, Color.web("#12102c"))
				)
		);
		gc.fillRect(22, 396, 256, 68);
		gc.setStroke(alpha(gold(0.55), 0.6));
		gc.setLineWidth(8);
		gc.beginPath();
		gc.moveTo(150, 458);
		gc.bezierCurveTo(124, 436, 178, 422, 150, 400);
		gc.stroke();
		// Собака и волк
		howlingCanid(gc, 92, 388, 1.0, false, Color.web("#f0e6d2"));
		howlingCanid(gc, 208, 388, 1.0, true, Color.web("#9a90b8"));
		// Озеро и рак
		gc.setFill(alpha(TEAL, 0.34));
		gc.fillOval(84, 408, 132, 46);
		wavyLine(gc, 96, 432, 204, 432, 5, 24, alpha(TEAL, 0.55), 2.0);
		drawCrayfish(gc, 150, 432);
		// Звёзды
		for (double[] s : new double[][] {{46, 108, 4}, {238, 84, 5}, {72, 178, 4}, {244, 190, 4}}) {
			star(gc, s[0], s[1], 4, s[2], s[2] * 0.28, 0, gold(0.55));
		}
	}

	private static void howlingCanid(
			GraphicsContext gc,
			double cx,
			double baseY,
			double s,
			boolean right,
			Color body
	) {
		gc.save();
		gc.translate(cx, baseY);
		gc.scale(right ? -s : s, s);
		gc.setFill(body);
		gc.fillOval(-34, -34, 62, 30);
		gc.fillOval(10, -58, 28, 44);
		gc.fillOval(22, -72, 24, 18);
		gc.fillPolygon(new double[] {28, 34, 42}, new double[] {-70, -86, -68}, 3);
		gc.fillPolygon(new double[] {38, 46, 50}, new double[] {-68, -82, -62}, 3);
		// Лапы
		gc.fillRoundRect(-32, -14, 12, 30, 6, 6);
		gc.fillRoundRect(-14, -14, 12, 30, 6, 6);
		gc.fillRoundRect(10, -14, 12, 30, 6, 6);
		gc.fillRoundRect(22, -14, 12, 30, 6, 6);
		// Хвост
		gc.setStroke(body);
		gc.setLineWidth(7 * s);
		gc.beginPath();
		gc.moveTo(-32, -26);
		gc.quadraticCurveTo(-54, -34, -50, -14);
		gc.stroke();
		dot(gc, 40, -70, 2.4, Color.web("#2a1a33"));
		gc.restore();
	}

	private static void drawCrayfish(GraphicsContext gc, double cx, double cy) {
		glow(gc, cx, cy, 24, "#ff9a4d", 0.3);
		gc.setFill(EMBER);
		gc.fillOval(cx - 10, cy - 7, 20, 14);
		gc.fillOval(cx - 6, cy + 4, 12, 10);
		line(gc, cx - 8, cy - 4, cx - 22, cy - 12, 3, EMBER);
		line(gc, cx + 8, cy - 4, cx + 22, cy - 12, 3, EMBER);
		dot(gc, cx - 24, cy - 14, 5, EMBER);
		dot(gc, cx + 24, cy - 14, 5, EMBER);
		dot(gc, cx - 4, cy - 4, 1.8, Color.web("#2a1a33"));
		dot(gc, cx + 4, cy - 4, 1.8, Color.web("#2a1a33"));
	}

	// ---------------------------------------------------------------- XIX Солнце
	private static void majorSun(GraphicsContext gc, Color accent) {
		glow(gc, 150, 146, 110, "#ffd166", 0.46);
		// Лучи
		for (int i = 0; i < 16; i++) {
			double a = i * Math.PI / 8;
			double r1 = 58, r2 = (i % 2 == 0) ? 84 : 74;
			line(
					gc,
					150 + Math.cos(a) * r1,
					146 + Math.sin(a) * r1,
					150 + Math.cos(a) * r2,
					146 + Math.sin(a) * r2,
					3.2,
					alpha(i % 2 == 0 ? EMBER : gold(1), 0.75)
			);
		}
		dot(gc, 150, 146, 48, gold(0.98));
		dot(gc, 150, 146, 41, Color.web("#fff0b8"));
		// Лицо солнца
		gc.setStroke(Color.web("#8f5a24"));
		gc.setLineWidth(2.6);
		gc.strokeArc(129, 134, 16, 12, 200, 100, ArcType.OPEN);
		gc.strokeArc(155, 134, 16, 12, 200, 100, ArcType.OPEN);
		gc.beginPath();
		gc.moveTo(138, 158);
		gc.quadraticCurveTo(150, 170, 162, 158);
		gc.stroke();
		dot(gc, 124, 154, 5, rgba(255, 140, 110, 0.35));
		dot(gc, 176, 154, 5, rgba(255, 140, 110, 0.35));
		// Подсолнухи
		for (int i = 0; i < 6; i++) {
			double fx = 48 + i * 41;
			double fy = 322 + (i % 2) * 12;
			line(gc, fx, 406, fx, fy, 4, alpha(EMERALD, 0.85));
			leaf(gc, fx, fy + 30, 22, i % 2 == 0 ? -150 : 30, alpha(EMERALD, 0.8));
			leaf(gc, fx, fy + 46, 20, i % 2 == 0 ? 30 : 150, alpha(EMERALD, 0.7));
			star(gc, fx, fy, 12, 18, 9, i * 11, EMBER);
			star(gc, fx, fy, 12, 15, 8, i * 11 + 8, gold(0.95));
			dot(gc, fx, fy, 8.5, Color.web("#5a3620"));
			dot(gc, fx - 2, fy - 2, 2.2, gold(0.7));
		}
		// Стена
		gc.setFill(
				new LinearGradient(
						0,
						366,
						0,
						406,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#5e568a")),
						new Stop(1, Color.web("#3a3362"))
				)
		);
		gc.fillRect(22, 372, 256, 34);
		gc.setStroke(rgba(20, 14, 44, 0.35));
		gc.setLineWidth(1.4);
		for (int i = 0; i < 3; i++) {
			gc.strokeLine(22, 382 + i * 10, 278, 382 + i * 10);
		}
		for (int i = 0; i < 9; i++) {
			gc.strokeLine(48 + i * 28, 372, 48 + i * 28, 406);
		}
		// Земля
		gc.setFill(
				new LinearGradient(
						0,
						406,
						0,
						458,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#3f7a52")),
						new Stop(1, Color.web("#1a3b36"))
				)
		);
		gc.fillRect(22, 406, 256, 58);
		// Белый конь
		gc.setFill(
				new LinearGradient(
						0,
						328,
						0,
						392,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#fffdf6")),
						new Stop(1, Color.web("#d3d6ea"))
				)
		);
		gc.fillOval(92, 330, 114, 52);
		gc.beginPath();
		gc.moveTo(184, 344);
		gc.lineTo(206, 302);
		gc.quadraticCurveTo(228, 296, 230, 316);
		gc.lineTo(212, 352);
		gc.closePath();
		gc.fill();
		gc.fillOval(206, 288, 38, 24);
		fillTriangle(gc, 228, 292, 240, 278, 242, 300);
		dot(gc, 230, 299, 2.6, Color.web("#2a1a33"));
		line(gc, 102, 378, 96, 436, 9, Color.web("#e9eaf5"));
		line(gc, 128, 380, 124, 438, 9, Color.web("#dfe2f0"));
		line(gc, 172, 380, 178, 436, 9, Color.web("#dfe2f0"));
		line(gc, 194, 366, 212, 416, 9, Color.web("#d3d6ea"));
		// Грива и сбруя
		for (int i = 0; i < 5; i++) {
			line(gc, 186 + i * 4, 334 - i * 6, 206 + i * 3, 344 - i * 4, 4, gold(0.85));
		}
		line(gc, 208, 304, 226, 324, 2.4, CRIMSON);
		line(gc, 222, 312, 240, 306, 2.4, CRIMSON);
		// Ребёнок
		gc.setFill(Color.web("#f2cfa8"));
		gc.fillRoundRect(136, 292, 24, 48, 10, 10);
		dot(gc, 148, 274, 15, SKIN);
		gc.setFill(Color.web("#e7b85c"));
		gc.fillOval(134, 258, 28, 14);
		line(gc, 140, 300, 110, 288, 6, SKIN);
		line(gc, 158, 300, 186, 286, 6, SKIN);
		line(gc, 140, 336, 132, 370, 7, SKIN);
		line(gc, 158, 336, 170, 368, 7, SKIN);
		// Красное знамя
		line(gc, 196, 262, 200, 350, 4.2, Color.web("#3a2233"));
		glow(gc, 226, 282, 42, "#ff8a6b", 0.25);
		gc.setFill(CRIMSON);
		gc.beginPath();
		gc.moveTo(198, 264);
		gc.bezierCurveTo(222, 252, 246, 274, 272, 260);
		gc.lineTo(268, 304);
		gc.bezierCurveTo(242, 316, 222, 296, 199, 306);
		gc.closePath();
		gc.fill();
		gc.setStroke(gold(0.65));
		gc.setLineWidth(1.8);
		gc.stroke();
		star(gc, 234, 284, 4, 9, 2.2, 0, gold(0.9));
	}

	// ---------------------------------------------------------------- XX Суд
	private static void majorJudgement(GraphicsContext gc, Color accent) {
		glow(gc, 150, 140, 100, "#ffe0a3", 0.36);
		cloudPuff(gc, 62, 156, 32, rgba(210, 200, 245, 0.30));
		cloudPuff(gc, 238, 156, 32, rgba(210, 200, 245, 0.30));
		cloudPuff(gc, 150, 220, 34, rgba(210, 200, 245, 0.22));
		// Крылья ангела
		gc.setFill(
				new LinearGradient(
						0,
						100,
						0,
						190,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#fbf7ff")),
						new Stop(1, Color.web("#b7c4f2"))
				)
		);
		gc.beginPath();
		gc.moveTo(136, 150);
		gc.bezierCurveTo(106, 100, 60, 78, 34, 98);
		gc.bezierCurveTo(58, 108, 56, 130, 42, 146);
		gc.bezierCurveTo(70, 146, 82, 168, 78, 184);
		gc.bezierCurveTo(100, 174, 120, 180, 136, 166);
		gc.closePath();
		gc.fill();
		gc.beginPath();
		gc.moveTo(164, 150);
		gc.bezierCurveTo(194, 100, 240, 78, 266, 98);
		gc.bezierCurveTo(242, 108, 244, 130, 258, 146);
		gc.bezierCurveTo(230, 146, 218, 168, 222, 184);
		gc.bezierCurveTo(200, 174, 180, 180, 164, 166);
		gc.closePath();
		gc.fill();
		// Одеяние и голова
		gc.setFill(
				new LinearGradient(
						0,
						154,
						0,
						250,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#dff5f2")),
						new Stop(1, Color.web("#7fa8c9"))
				)
		);
		gc.beginPath();
		gc.moveTo(132, 158);
		gc.lineTo(168, 158);
		gc.bezierCurveTo(182, 188, 190, 220, 192, 250);
		gc.lineTo(108, 250);
		gc.bezierCurveTo(110, 220, 118, 188, 132, 158);
		gc.closePath();
		gc.fill();
		dot(gc, 150, 138, 17, SKIN);
		gc.setFill(Color.web("#e7b85c"));
		gc.fillOval(132, 120, 36, 16);
		ring(gc, 150, 136, 25, gold(0.85), 2.4);
		// Труба
		glow(gc, 214, 208, 44, "#ffd166", 0.35);
		line(gc, 166, 148, 212, 194, 6, gold(0.95));
		gc.setFill(gold(0.95));
		gc.beginPath();
		gc.moveTo(206, 188);
		gc.lineTo(230, 212);
		gc.lineTo(218, 226);
		gc.lineTo(196, 202);
		gc.closePath();
		gc.fill();
		// Полотнище с крестом
		gc.setFill(IVORY);
		gc.beginPath();
		gc.moveTo(204, 202);
		gc.lineTo(248, 206);
		gc.lineTo(244, 278);
		gc.lineTo(200, 266);
		gc.closePath();
		gc.fill();
		gc.setStroke(CRIMSON);
		gc.setLineWidth(7);
		gc.strokeLine(224, 216, 224, 260);
		gc.strokeLine(210, 238, 238, 242);
		gc.setStroke(gold(0.5));
		gc.setLineWidth(1.6);
		gc.strokePolygon(new double[] {204, 248, 244, 200}, new double[] {202, 206, 278, 266}, 4);
		// Горы и море
		mountain(
				gc,
				new double[] {22, 66, 104, 142, 22},
				new double[] {330, 262, 300, 270, 330},
				rgba(105, 90, 170, 0.75)
		);
		mountain(
				gc,
				new double[] {60, 118, 156, 196, 60},
				new double[] {332, 280, 306, 286, 332},
				rgba(72, 58, 128, 0.8)
		);
		gc.setFill(alpha(TEAL, 0.22));
		gc.fillRect(22, 322, 256, 36);
		for (int i = 0; i < 4; i++) {
			wavyLine(gc, 134, 330 + i * 8, 276, 330 + i * 8, 4, 22, alpha(TEAL, 0.45 - i * 0.07), 2.0);
		}
		gc.setFill(
				new LinearGradient(
						0,
						350,
						0,
						458,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#28224e")),
						new Stop(1, Color.web("#12102c"))
				)
		);
		gc.fillRect(22, 352, 256, 112);
		// Восставшие из гробов
		for (int i = 0; i < 3; i++) {
			double cx = 80 + i * 70;
			glow(gc, cx, 412, 46, "#8ff7ec", 0.3);
			// Гроб
			gc.setFill(Color.web("#3a335a"));
			gc.fillRoundRect(cx - 36, 420, 72, 28, 8, 8);
			strokeRoundRect(gc, cx - 36, 420, 72, 28, 8, 8, gold(0.55), 1.8);
			gc.setFill(Color.web("#15112c"));
			gc.fillRoundRect(cx - 30, 424, 60, 16, 5, 5);
			// Фигура
			gc.setFill(i == 1 ? Color.web("#f0e6d2") : Color.web("#cdbfe2"));
			gc.beginPath();
			gc.moveTo(cx - 12, 426);
			gc.quadraticCurveTo(cx - 13, 392, cx, 384);
			gc.quadraticCurveTo(cx + 13, 392, cx + 12, 426);
			gc.closePath();
			gc.fill();
			dot(gc, cx, 374, 11, SKIN);
			line(gc, cx - 9, 394, cx - 26, 374, 5, SKIN);
			line(gc, cx + 9, 394, cx + 26, 370, 5, SKIN);
			line(gc, cx - 3, 384, cx - 12, 372, 4, i == 2 ? CRIMSON : EMERALD);
		}
	}

	// ---------------------------------------------------------------- XXI Мир
	private static void majorWorld(GraphicsContext gc, Color accent) {
		glow(gc, 150, 262, 140, "#6fd39a", 0.32);
		// Четыре угловых медальона
		drawWorldCorner(gc, 58, 112, 0);
		drawWorldCorner(gc, 242, 112, 1);
		drawWorldCorner(gc, 58, 420, 2);
		drawWorldCorner(gc, 242, 420, 3);
		// Лавровый венок
		double cx = 150, cy = 262, rx = 88, ry = 126;
		for (int i = 0; i < 40; i++) {
			double a = i * Math.PI * 2 / 40 - Math.PI / 2;
			double x = cx + Math.cos(a) * rx;
			double y = cy + Math.sin(a) * ry;
			double rot = Math.toDegrees(a) + 90 + (i % 2 == 0 ? 32 : -32);
			leaf(gc, x, y, 30, rot, i % 2 == 0 ? alpha(EMERALD, 0.88) : alpha(Color.web("#3f9e78"), 0.82));
		}
		gc.setStroke(gold(0.6));
		gc.setLineWidth(2.0);
		gc.strokeOval(cx - rx, cy - ry, rx * 2, ry * 2);
		// Ленты
		gc.setFill(CRIMSON);
		gc.fillPolygon(
				new double[] {132, 150, 168, 160, 150, 140},
				new double[] {140, 146, 140, 118, 132, 118},
				6
		);
		gc.fillPolygon(
				new double[] {132, 150, 168, 160, 150, 140},
				new double[] {384, 378, 384, 408, 394, 408},
				6
		);
		dot(gc, 150, 138, 5, gold(0.95));
		dot(gc, 150, 386, 5, gold(0.95));
		// Танцующая фигура
		// Шарф
		gc.setStroke(alpha(TEAL, 0.9));
		gc.setLineWidth(7);
		gc.beginPath();
		gc.moveTo(118, 292);
		gc.bezierCurveTo(88, 268, 92, 316, 122, 322);
		gc.stroke();
		gc.setStroke(alpha(VIOLET, 0.9));
		gc.setLineWidth(6);
		gc.beginPath();
		gc.moveTo(182, 292);
		gc.bezierCurveTo(212, 268, 208, 320, 178, 330);
		gc.stroke();
		gc.setStroke(alpha(TEAL, 0.75));
		gc.setLineWidth(4.5);
		gc.beginPath();
		gc.moveTo(132, 300);
		gc.bezierCurveTo(110, 344, 174, 352, 158, 376);
		gc.stroke();
		// Ноги
		line(gc, 148, 290, 154, 360, 9, SKIN);
		line(gc, 154, 360, 160, 374, 7, SKIN);
		line(gc, 152, 290, 122, 334, 9, SKIN);
		line(gc, 122, 334, 104, 320, 7, SKIN);
		// Торс
		gc.setFill(
				new LinearGradient(
						0,
						220,
						0,
						296,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, Color.web("#fbe3c8")),
						new Stop(1, Color.web("#d9a77f"))
				)
		);
		gc.beginPath();
		gc.moveTo(140, 220);
		gc.lineTo(160, 220);
		gc.bezierCurveTo(164, 248, 164, 274, 160, 294);
		gc.lineTo(140, 294);
		gc.bezierCurveTo(136, 274, 136, 248, 140, 220);
		gc.closePath();
		gc.fill();
		// Драпировка на бёдрах
		gc.setStroke(VIOLET);
		gc.setLineWidth(8);
		gc.beginPath();
		gc.moveTo(136, 286);
		gc.quadraticCurveTo(152, 304, 166, 288);
		gc.stroke();
		// Руки с жезлами
		line(gc, 142, 232, 108, 228, 7, SKIN);
		line(gc, 158, 232, 192, 222, 7, SKIN);
		line(gc, 100, 204, 100, 252, 4, gold(0.95));
		line(gc, 196, 196, 196, 246, 4, gold(0.95));
		dot(gc, 100, 204, 4.5, TEAL);
		dot(gc, 196, 196, 4.5, TEAL);
		// Голова и волосы
		dot(gc, 150, 202, 15, SKIN);
		gc.setFill(Color.web("#3a2238"));
		gc.beginPath();
		gc.moveTo(133, 204);
		gc.quadraticCurveTo(130, 180, 150, 184);
		gc.quadraticCurveTo(170, 180, 167, 204);
		gc.quadraticCurveTo(160, 192, 150, 192);
		gc.quadraticCurveTo(140, 192, 133, 204);
		gc.closePath();
		gc.fill();
	}

	private static void drawWorldCorner(GraphicsContext gc, double cx, double cy, int kind) {
		cloudPuff(gc, cx, cy + 4, 28, rgba(190, 180, 240, 0.22));
		gc.setFill(
				new RadialGradient(
						0,
						0,
						cx,
						cy,
						25,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, rgba(58, 42, 110, 0.92)),
						new Stop(1, rgba(24, 16, 58, 0.92))
				)
		);
		gc.fillOval(cx - 25, cy - 25, 50, 50);
		ring(gc, cx, cy, 25, gold(0.8), 2.2);
		ring(gc, cx, cy, 20, gold(0.3), 1.0);
		switch (kind) {
			case 0 -> {
				// Ангел/человек
				dot(gc, cx, cy - 9, 6, SKIN);
				gc.setFill(IVORY);
				gc.fillRoundRect(cx - 6, cy - 3, 12, 15, 5, 5);
				leaf(gc, cx - 4, cy + 1, 15, 200, alpha(TEAL, 0.85));
				leaf(gc, cx + 4, cy + 1, 15, -20, alpha(TEAL, 0.85));
			}
			case 1 -> {
				// Орёл
				gc.setFill(IVORY);
				gc.fillOval(cx - 5, cy - 5, 10, 16);
				dot(gc, cx, cy - 9, 4.5, IVORY);
				leaf(gc, cx - 3, cy - 2, 20, 200, alpha(gold(0.9), 0.9));
				leaf(gc, cx + 3, cy - 2, 20, -20, alpha(gold(0.9), 0.9));
				line(gc, cx + 4, cy - 9, cx + 10, cy - 6, 2, gold(0.9));
			}
			case 2 -> {
				// Бык
				dot(gc, cx, cy + 4, 9, Color.web("#c9a06c"));
				gc.setStroke(gold(0.9));
				gc.setLineWidth(3);
				gc.beginPath();
				gc.moveTo(cx - 9, cy - 2);
				gc.quadraticCurveTo(cx - 18, cy - 8, cx - 13, cy - 16);
				gc.stroke();
				gc.beginPath();
				gc.moveTo(cx + 9, cy - 2);
				gc.quadraticCurveTo(cx + 18, cy - 8, cx + 13, cy - 16);
				gc.stroke();
				dot(gc, cx - 3, cy + 2, 1.8, Color.web("#2a1a33"));
				dot(gc, cx + 3, cy + 2, 1.8, Color.web("#2a1a33"));
			}
			default -> {
				// Лев
				star(gc, cx, cy, 14, 16, 11, 0, Color.web("#d99a3e"));
				dot(gc, cx, cy, 10, Color.web("#f0c878"));
				dot(gc, cx - 3, cy - 2, 1.8, Color.web("#3a2233"));
				dot(gc, cx + 3, cy - 2, 1.8, Color.web("#3a2233"));
				line(gc, cx - 2, cy + 4, cx + 2, cy + 4, 1.6, Color.web("#5a3324"));
			}
		}
	}

	// =====================================================================
	//  Младшие арканы: тузы, числовые, придворные
	// =====================================================================
	// MINORS_PLACEHOLDER
	// =====================================================================
	//  Примитивы
	// =====================================================================
	private static void drawSuitBackdrop(GraphicsContext gc, Suit suit, Color accent) {
		switch (suit) {
			case CUPS -> {
				for (int i = 0; i < 5; i++) {
					double y = 392 + i * 14;
					wavyLine(gc, 24, y, 252, y, 11, 8, alpha(TEAL, 0.20 - i * 0.03), 2.0);
				}
				for (int i = 0; i < 9; i++) {
					double x = 42 + (i * 67 % 210);
					double y = 100 + (i * 41 % 240);
					ring(gc, x, y, 4 + (i % 3) * 2, alpha(TEAL, 0.16), 1.0);
				}
			}
			case WANDS -> {
				for (int i = 0; i < 14; i++) {
					double x = 32 + (i * 71 % 235);
					double y = 100 + (i * 53 % 330);
					dot(gc, x, y, 1.6 + (i % 3), alpha(EMBER, 0.22));
				}
				gc.setStroke(alpha(EMBER, 0.10));
				gc.setLineWidth(18);
				for (int i = 0; i < 3; i++) {
					gc.strokeLine(40 + i * 30, 440, 190 + i * 35, 90);
				}
			}
			case SWORDS -> {
				gc.setStroke(alpha(STEEL, 0.10));
				for (int i = 0; i < 5; i++) {
					gc.setLineWidth(6 - i);
					gc.strokeLine(20, 150 + i * 46, 280, 40 + i * 46);
				}
				cloudPuff(gc, 78, 120, 46, alpha(STEEL, 0.10));
			}
			case PENTACLES -> {
				for (int i = 0; i < 5; i++) {
					double y = 400 + i * 12;
					wavyLine(gc, 22, y, 254, y, 9, 6, alpha(EMERALD, 0.16 - i * 0.022), 2.0);
				}
				for (int i = 0; i < 7; i++) {
					double x = 40 + (i * 59 % 220);
					double y = 102 + (i * 67 % 110);
					star(gc, x, y, 4, 4.5, 1.1, 0, gold(0.22));
				}
			}
		}
	}

	private static void drawAce(GraphicsContext gc, Suit suit, Color accent) {
		drawSuitBackdrop(gc, suit, accent);
		double cx = 150, cy = 262;
		glow(gc, cx, cy, 118, accentHex(accent), 0.34);
		switch (suit) {
			case CUPS -> {
				cloudPuff(gc, 150, 128, 54, rgba(220, 210, 245, 0.22));
				// Голубь с облаткой
				dove(gc, 150, 128, 0.9, IVORY);
				dot(gc, 150, 150, 8, gold(0.95));
				ring(gc, 150, 150, 8, gold(0.9), 1.4);
				// Потоки воды
				for (int i = 0; i < 5; i++) {
					double sx = 114 + i * 18;
					wavyLine(gc, sx, 248, sx - 14 + i * 7, 378, 6, 9, alpha(TEAL, 0.72 - i * 0.07), 2.4);
				}
				cupIcon(gc, 150, 210, 29.0);
				// Лотос у подножия
				lotus(gc, 150, 392, 1.25, Color.web("#ffc0d4"), TEAL);
				wavyLine(gc, 42, 426, 258, 426, 8, 8, alpha(TEAL, 0.5), 2.4);
				wavyLine(gc, 62, 442, 238, 442, 8, 8, alpha(TEAL, 0.32), 2.0);
			}
			case WANDS -> {
				cloudPuff(gc, 108, 140, 46, rgba(220, 210, 245, 0.20));
				// Рука из облака держит жезл
				gc.setFill(SKIN);
				gc.fillRoundRect(104, 120, 38, 26, 12, 12);
				gc.setStroke(SKIN);
				gc.setLineWidth(8);
				gc.strokeLine(138, 124, 158, 136);
				gc.strokeLine(136, 144, 160, 146);
				wandIcon(gc, 150, 262, 180, -8, 2.7);
				for (int i = 0; i < 8; i++) {
					double x = 78 + (i * 53 % 150);
					double y = 100 + (i * 61 % 90);
					leaf(gc, x, y, 16, (i % 2 == 0 ? -35 : 25), alpha(EMBER, 0.8));
				}
				for (int i = 0; i < 7; i++) {
					double x = 88 + (i * 47 % 130);
					double y = 340 + (i * 29 % 90);
					star(gc, x, y, 4, 5, 1.2, 0, gold(0.55));
				}
			}
			case SWORDS -> {
				cloudPuff(gc, 96, 136, 44, rgba(220, 210, 245, 0.22));
				cloudPuff(gc, 214, 150, 40, rgba(220, 210, 245, 0.18));
				// Корона и ветви
				crown(gc, 150, 148, 1.0, gold(0.95), null, false);
				swordIcon(gc, 150, 272, 214, 0, 2.9);
				branch(gc, 54, 386, 84, 200, TEAL, 12);
				branch(gc, 246, 386, 216, 200, TEAL, 12);
				star(gc, 150, 112, 4, 9, 2.2, 0, gold(0.85));
			}
			case PENTACLES -> {
				// Садовая арка
				gc.setStroke(alpha(EMERALD, 0.55));
				gc.setLineWidth(3.2);
				gc.strokeArc(46, 96, 208, 300, 0, 180, ArcType.OPEN);
				for (int i = 0; i < 14; i++) {
					double a = Math.toRadians(180 + i * 180 / 13.0);
					double x = 150 + Math.cos(a) * 104;
					double y = 246 + Math.sin(a) * 150;
					dot(gc, x, y, 4, i % 2 == 0 ? alpha(EMERALD, 0.7) : gold(0.6));
				}
				pentacleIcon(gc, 150, 268, 62, 2.5);
				for (int i = 0; i < 6; i++) {
					double x = 62 + (i * 71 % 176);
					double y = 398 + (i % 2) * 16;
					leaf(gc, x, y, 16, i * 34, alpha(EMERALD, 0.65));
				}
				wavyLine(gc, 36, 436, 264, 436, 10, 7, alpha(EMERALD, 0.5), 2.2);
			}
		}
	}

	private static void drawPips(GraphicsContext gc, Suit suit, int number, Color accent) {
		drawSuitBackdrop(gc, suit, accent);
		glow(gc, 150, 262, 150, accentHex(accent), 0.20);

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
		double colStep = maxCols >= 4 ? 51 : (maxCols == 3 ? 70 : (maxCols == 2 ? 88 : 0));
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
					case PENTACLES -> pentacleIcon(gc, x, y, 18.5 * pipScale, pipScale);
					case CUPS -> cupIcon(gc, x, y, 11.5 * cupScale);
					case WANDS -> wandIcon(gc, x, y, 44 * pipScale, wandAngle(seed), pipScale * 1.22);
					case SWORDS -> swordIcon(gc, x, y, 50 * pipScale, 0, pipScale);
				}
				seed++;
			}
		}
		// Декоративная линия «земли» под раскладкой
		if (suit == Suit.PENTACLES) {
			wavyLine(gc, 40, 438, 260, 438, 9, 6, alpha(EMERALD, 0.35), 2.0);
		} else if (suit == Suit.CUPS) {
			wavyLine(gc, 40, 440, 260, 440, 9, 7, alpha(TEAL, 0.38), 2.2);
		} else if (suit == Suit.WANDS) {
			for (int i = 0; i < 5; i++) {
				star(gc, 70 + i * 40, 434 + (i % 2) * 5, 4, 4.5, 1.1, 0, alpha(EMBER, 0.5));
			}
		} else {
			line(gc, 70, 438, 230, 438, 1.4, alpha(STEEL, 0.35));
			diamond(gc, 150, 438, 5, 9, alpha(STEEL, 0.55));
		}
	}

	private static double wandAngle(int seed) {
		return switch (seed % 4) {
			case 0 -> -7;
			case 1 -> 6;
			case 2 -> -4;
			default -> 8;
		};
	}

	private static void drawCourt(GraphicsContext gc, Card card, Color accent) {
		drawSuitBackdrop(gc, suit(card), accent);
		// 0 Page, 1 Knight, 2 Queen, 3 King
		int rank = courtRank(card);
		double cx = 150;
		glow(gc, cx, 250, 130, accentHex(accent), 0.26);
		// Тронная арка
		gc.setFill(
				new LinearGradient(
						0,
						100,
						0,
						440,
						false,
						CycleMethod.NO_CYCLE,
						new Stop(0, alpha(accent, 0.20)),
						new Stop(1, rgba(8, 4, 20, 0.15))
				)
		);
		gc.fillRoundRect(66, 104, 168, 336, 60, 60);
		strokeRoundRect(gc, 66, 104, 168, 336, 60, 60, gold(0.6), 2.0);
		strokeRoundRect(gc, 75, 113, 150, 318, 52, 52, gold(0.25), 1.0);
		star(gc, cx, 104, 4, 11, 2.6, 0, gold(0.85));
		star(gc, 78, 168, 4, 6, 1.4, 0, gold(0.55));
		star(gc, 222, 168, 4, 6, 1.4, 0, gold(0.55));
		// Символы масти на фоне
		switch (suit(card)) {
			case CUPS -> {
				crescent(gc, 100, 190, 16, -20, alpha(TEAL, 0.45));
				ring(gc, 204, 388, 18, alpha(TEAL, 0.28), 1.5);
			}
			case WANDS -> {
				for (int i = 0; i < 5; i++) {
					double a = Math.toRadians(i * 72 - 90);
					line(
							gc,
							cx + Math.cos(a) * 76,
							330 + Math.sin(a) * 76,
							cx + Math.cos(a) * 96,
							330 + Math.sin(a) * 96,
							2,
							alpha(EMBER, 0.35)
					);
				}
			}
			case SWORDS -> {
				// у мечей облака только в верхней части — низ оставляем чистым под мантию
			}
			case PENTACLES -> {
				for (int i = 0; i < 4; i++) {
					leaf(gc, 88 + i * 6, 390 - i * 16, 15, i % 2 == 0 ? -30 : 30, alpha(EMERALD, 0.4));
					leaf(gc, 212 - i * 6, 390 - i * 16, 15, i % 2 == 0 ? 30 : -30, alpha(EMERALD, 0.4));
				}
			}
		}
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
						new Stop(0, mix(accent, Color.web("#2a1655"), 0.35)),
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
		gc.setStroke(gold(0.75));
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
			gc.setFill(alpha(STEEL, 0.75));
			gc.fillOval(cx - 72, shoulderY + 4, 42, 34);
			gc.fillOval(cx + 30, shoulderY + 4, 42, 34);
			gc.setStroke(gold(0.7));
			gc.setLineWidth(1.6);
			gc.strokeOval(cx - 72, shoulderY + 4, 42, 34);
			gc.strokeOval(cx + 30, shoulderY + 4, 42, 34);
		}
		// Индивидуальный профиль лица: у каждой из 16 придворных карт своя внешность
		CourtProfile prof = COURT_PROFILES[suit(card).ordinal()][rank];
		double headR = rank == 0 ? 24 : 26;
		double headY = rank == 0 ? 228 : 224;
		double rw = headR * prof.faceW;
		double rh = headR * prof.faceH;
		// Шея и голова
		gc.setFill(mix(prof.skin, Color.web("#6b3b2e"), 0.30));
		gc.fillRoundRect(cx - 10, 246, 20, 34, 8, 8);
		gc.setFill(prof.skin);
		gc.fillOval(cx - rw, headY - rh, rw * 2, rh * 2.1);
		// Лёгкая тень у лица
		gc.setFill(rgba(150, 85, 72, 0.16));
		gc.fillOval(cx - rw * 0.8, headY + 2, rw * 1.6, rh * 0.9);
		drawCourtFace(gc, cx, headY, rw, prof);
		// Причёска/головной убор по рангу
		switch (rank) {
			case 0 -> {
				// Паж: мягкий берет с пером и прядями волос
				if (prof.hairStyle == 2) {
					drawSlimLocks(gc, cx, headY, prof.hair, 294);
				}
				gc.setFill(mix(accent, Color.web("#2a1655"), 0.45));
				gc.fillOval(cx - 28, headY - 38, 56, 26);
				gc.setStroke(gold(0.8));
				gc.setLineWidth(2.0);
				gc.strokeArc(cx - 28, headY - 36, 56, 26, 0, 180, ArcType.OPEN);
				leaf(gc, cx + 24, headY - 34, 22, -48, alpha(TEAL, 0.9));
				star(gc, cx - 22, headY - 28, 4, 5, 1.3, 0, gold(0.9));
				drawPageHair(gc, cx, headY, prof);
			}
			case 1 -> {
				// Рыцарь: шлем с плюмажем
				if (prof.hairStyle == 4) {
					drawSlimLocks(gc, cx, headY, prof.hair, 288);
				}
				gc.setFill(Color.web("#8c9ab8"));
				gc.beginPath();
				gc.moveTo(cx - 28, headY - 2);
				gc.bezierCurveTo(cx - 32, headY - 40, cx + 32, headY - 40, cx + 28, headY - 2);
				gc.lineTo(cx + 24, headY - 18);
				gc.lineTo(cx - 24, headY - 18);
				gc.closePath();
				gc.fill();
				gc.setStroke(gold(0.8));
				gc.setLineWidth(2.0);
				gc.strokeArc(cx - 28, headY - 42, 56, 42, 0, 180, ArcType.OPEN);
				line(gc, cx, headY - 6, cx, headY + 6, 1.6, gold(0.7));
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
				crown(gc, cx, headY - 36, 0.82, gold(0.96), prof.crownJewel, true);
			}
			case 3 -> {
				// Король: волосы, корона и борода
				gc.setFill(prof.hair);
				gc.fillOval(cx - rw * 1.03, headY - 33, rw * 2.06, 22);
				crown(gc, cx, headY - 36, 1.0, gold(0.98), prof.crownJewel, false);
				drawBeard(gc, cx, headY, rw, prof);
			}
		}
		drawCourtEarrings(gc, cx, headY, rw, prof);
		// Украшение на груди: символ масти
		glow(gc, cx, 352, 46, accentHex(accent), 0.35);
		switch (suit(card)) {
			case PENTACLES -> pentacleIcon(gc, cx, 352, 27, 1.2);
			case CUPS -> cupIcon(gc, cx, 354, 13.0);
			case WANDS -> wandIcon(gc, cx, 354, 56, -8, 1.15);
			case SWORDS -> swordIcon(gc, cx, 354, 66, 0, 1.2);
		}
		// Скипетр/атрибут в руке (для Короля и Королевы)
		if (rank >= 2) {
			double side = rank == 2 ? -1 : 1;
			double x = cx + side * 82;
			line(gc, x, 282, x, 404, 5, gold(0.85));
			glow(gc, x, 276, 20, accentHex(accent), 0.45);
			if (rank == 2) {
				crescent(gc, x, 272, 14, 0, TEAL);
			} else {
				star(gc, x, 272, 4, 16, 4, 0, gold(0.98));
				dot(gc, x, 272, 5, accent);
			}
			dot(gc, x, 400, 5.5, gold(0.95));
		}
		// Лента-подпись под фигурой
		gc.setFill(rgba(10, 6, 26, 0.55));
		gc.fillRoundRect(56, 432, 188, 18, 9, 9);
		line(gc, 68, 432, 232, 432, 1.0, gold(0.35));
	}

	// =====================================================================
	//  Индивидуальные профили лиц придворных карт
	// =====================================================================
	/**
	 * Внешность одной придворной карты. eyes: 0 мягкие, 1 большие, 2 закрытые, 3 строгие, 4 взгляд в сторону.
	 *  brows: 0 дуги, 1 прямые, 2 суровые, 3 приподнятая, 4 тонкие изогнутые.
	 *  mouth: 0 мягкая улыбка, 1 тёплая улыбка, 2 спокойные губы, 3 ухмылка, 4 плотно сжатые.
	 */
	private static final class CourtProfile {
		final Color skin, iris, lips, hair, beard, earring, crownJewel;
		final double faceW, faceH, beardLen;
		final int eyes, brows, mouth, hairStyle, earringStyle;
		final boolean mustache, freckles, mole, blush;

		CourtProfile(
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

	private static CourtProfile page(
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
				skin,
				fw,
				fh,
				eyes,
				iris,
				brows,
				mouth,
				lips,
				hair,
				hairStyle,
				null,
				0,
				false,
				freckles,
				false,
				blush,
				0,
				null,
				null
		);
	}

	private static CourtProfile knight(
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
				skin,
				fw,
				fh,
				eyes,
				iris,
				brows,
				mouth,
				null,
				hair,
				hairStyle,
				beard,
				beardLen,
				mustache,
				false,
				false,
				false,
				0,
				null,
				null
		);
	}

	private static CourtProfile queen(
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
				skin,
				fw,
				fh,
				eyes,
				iris,
				brows,
				mouth,
				lips,
				hair,
				hairStyle,
				null,
				0,
				false,
				false,
				mole,
				blush,
				earringStyle,
				earring,
				jewel
		);
	}

	private static CourtProfile king(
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
				skin,
				fw,
				fh,
				eyes,
				iris,
				brows,
				mouth,
				null,
				hair,
				0,
				beard,
				beardLen,
				mustache,
				freckles,
				mole,
				false,
				0,
				null,
				jewel
		);
	}

	// Порядок мастей = порядок Suit: PENTACLES, WANDS, CUPS, SWORDS; ранг = courtRank: Паж, Рыцарь, Королева, Король
	private static final CourtProfile[][] COURT_PROFILES = {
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
					  Color.web("#ffd166"),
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
								  Color.web("#e0a537"),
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
									Color.web("#e0a537"),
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
									   Color.web("#e0a537"),
									   4,
									   3,
									   Color.web("#c4503f"),
									   1,
									   Color.web("#c8502a"),
									   true,
									   true,
									   2,
									   Color.web("#ffb36b"),
									   Color.web("#ff9a4d")
							   ),
							   king(
									   Color.web("#b97c52"),
									   1.04,
									   1.03,
									   3,
									   Color.web("#e0a537"),
									   2,
									   3,
									   Color.web("#a8492a"),
									   Color.web("#c5562c"),
									   0.85,
									   true,
									   false,
									   false,
									   Color.web("#ff9a4d")
							   ),
								   },
								   		{
									   // КУБКИ — мягкие, мечтательные, прохладные сине-бирюзовые тона
										   page(
												   Color.web("#f4d3c2"),
												   0.98,
												   0.97,
												   1,
												   Color.web("#3fb3ad"),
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
													 Color.web("#3fb3ad"),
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
														Color.web("#3fb3ad"),
														4,
														0,
														Color.web("#cc7187"),
														2,
														Color.web("#1d2748"),
														false,
														true,
														4,
														Color.web("#a9f0e8"),
														Color.web("#59e0d2")
												),
												   king(
														   Color.web("#8f5c3f"),
														   1.02,
														   1.02,
														   0,
														   Color.web("#3fb3ad"),
														   1,
														   0,
														   Color.web("#23263f"),
														   Color.web("#262a44"),
														   0.78,
														   true,
														   false,
														   false,
														   Color.web("#59e0d2")
												   ),
													   },
													   		{
														   // МЕЧИ — холодные, строгие, бледные тона
															   page(
																	   Color.web("#f1dcd2"),
																	   0.97,
																	   1.01,
																	   4,
																	   Color.web("#7f9bd6"),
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
																		 Color.web("#7f9bd6"),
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
																			Color.web("#7f9bd6"),
																			2,
																			2,
																			Color.web("#b56a7a"),
																			0,
																			Color.web("#c3c6dd"),
																			true,
																			false,
																			3,
																			Color.web("#a9c8ff"),
																			Color.web("#a9c8ff")
																	),
																	   king(
																			   Color.web("#e6d2c8"),
																			   1.00,
																			   1.04,
																			   3,
																			   Color.web("#7f9bd6"),
																			   2,
																			   4,
																			   Color.web("#3d4362"),
																			   Color.web("#3f4560"),
																			   1.00,
																			   true,
																			   false,
																			   false,
																			   Color.web("#a9c8ff")
																	   ),
																		   },
																		   };

																		   // ---------------------------------------------------------------- лица
																		   private static void drawCourtFace(
																				   GraphicsContext gc,
																				   double cx,
																				   double headY,
																				   double rw,
																				   CourtProfile p
																		   ) {
																			   // Румянец
																			   if (p.blush) {
																				   gc.setFill(rgba(230, 110, 120, 0.20));
																				   gc.fillOval(cx - rw * 0.88, headY + 2.6, 9.5, 5.5);
																				   gc.fillOval(cx + rw * 0.88 - 9.5, headY + 2.6, 9.5, 5.5);
																			   }
																			   // Веснушки
																			   if (p.freckles) {
																				   Color fc = alpha(mix(p.skin, Color.web("#9a5a3a"), 0.65), 0.60);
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
																					   dot(gc, cx + q[0], headY + q[1], 0.8, fc);
																				   }
																			   }
																			   // Нос
																			   gc.setStroke(alpha(mix(p.skin, Color.web("#6b3b2e"), 0.55), 0.80));
																			   gc.setLineWidth(1.25);
																			   gc.beginPath();
																			   gc.moveTo(cx - 1.1, headY + 2.0);
																			   gc.quadraticCurveTo(cx - 1.9, headY + 4.4, cx + 0.7, headY + 4.9);
																			   gc.stroke();

																			   double ex = Math.min(10.6, rw * 0.40);
																			   double ey = headY - 1.6;
																			   Color lineCol = mix(p.skin, Color.web("#2a1528"), 0.78);
																			   switch (p.eyes) {
																				   case 0 -> {
																					   drawOpenEye(gc, cx - ex, ey, 4.6, 2.8, p.iris, 0, lineCol);
																					   drawOpenEye(gc, cx + ex, ey, 4.6, 2.8, p.iris, 0, lineCol);
																				   }
																				   case 1 -> {
																					   drawOpenEye(gc, cx - ex, ey, 5.2, 3.3, p.iris, 0, lineCol);
																					   drawOpenEye(gc, cx + ex, ey, 5.2, 3.3, p.iris, 0, lineCol);
																				   }
																				   case 2 -> {
																					   drawClosedEye(gc, cx - ex, ey, -1, lineCol);
																					   drawClosedEye(gc, cx + ex, ey, 1, lineCol);
																				   }
																				   case 3 -> {
																					   drawSternEye(gc, cx - ex, ey, -1, p.iris, lineCol);
																					   drawSternEye(gc, cx + ex, ey, 1, p.iris, lineCol);
																				   }
																				   case 4 -> {
																					   drawOpenEye(gc, cx - ex, ey, 4.8, 2.9, p.iris, 1.7, lineCol);
																					   drawOpenEye(gc, cx + ex, ey, 4.8, 2.9, p.iris, 1.7, lineCol);
																				   }
																				   default -> {
																				   }
																			   }
																			   // Брови
																			   Color browCol = mix(p.hair, Color.web("#1f1426"), 0.35);
																			   double by = headY - 7.3;
																			   switch (p.brows) {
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
																				   }
																			   }
																			   // Губы
																			   double my = headY + 9.3;
																			   Color lipLine =
																			   		p.lips != null
																			   		? mix(p.lips, Color.web("#3a1626"), 0.45)
																			   		: mix(p.skin, Color.web("#7a2f3c"), 0.62);
																			   if (p.lips != null && p.mouth != 4) {
																				   gc.setFill(alpha(p.lips, 0.45));
																				   gc.fillOval(cx - 3.2, my + 0.2, 6.4, 2.9);
																			   }
																			   gc.setStroke(lipLine);
																			   gc.setLineWidth(1.5);
																			   switch (p.mouth) {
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
																				   case 2 -> line(gc, cx - 4.2, my + 0.4, cx + 4.2, my + 0.4, 1.5, lipLine);
																				   case 3 -> {
																					   gc.beginPath();
																					   gc.moveTo(cx - 5.2, my + 0.9);
																					   gc.quadraticCurveTo(cx + 1.2, my + 2.7, cx + 6.0, my - 1.4);
																					   gc.stroke();
																					   dot(gc, cx + 6.4, my - 1.8, 0.8, lipLine);
																				   }
																				   case 4 -> {
																					   gc.beginPath();
																					   gc.moveTo(cx - 5.0, my + 1.5);
																					   gc.quadraticCurveTo(cx, my - 1.0, cx + 5.0, my + 1.5);
																					   gc.stroke();
																				   }
																				   default -> {
																				   }
																			   }
																			   // Родинка
																			   if (p.mole) {
																				   dot(gc, cx + rw * 0.44, headY + 5.6, 0.95, rgba(70, 35, 45, 0.85));
																			   }
																		   }

																		   private static void drawOpenEye(
																				   GraphicsContext gc,
																				   double x,
																				   double y,
																				   double hw,
																				   double hh,
																				   Color iris,
																				   double shift,
																				   Color lineCol
																		   ) {
																			   gc.setFill(rgba(252, 246, 240, 0.96));
																			   gc.fillOval(x - hw, y - hh, hw * 2, hh * 2);
																			   double r = hh * 0.80;
																			   double ix = x + shift;
																			   dot(gc, ix, y + 0.15, r, iris);
																			   dot(gc, ix, y + 0.15, r * 0.48, rgba(22, 12, 30, 0.92));
																			   dot(
																					   gc,
																					   ix - r * 0.34,
																					   y - r * 0.30,
																					   Math.max(0.6, r * 0.30),
																					   rgba(255, 255, 255, 0.92)
																			   );
																			   // Верхнее веко с ресничным контуром
																			   gc.setStroke(lineCol);
																			   gc.setLineWidth(1.45);
																			   gc.beginPath();
																			   gc.moveTo(x - hw - 0.5, y + 0.2);
																			   gc.quadraticCurveTo(x, y - hh - 1.6, x + hw + 0.5, y + 0.2);
																			   gc.stroke();
																			   // Нижнее веко
																			   gc.setStroke(alpha(lineCol, 0.30));
																			   gc.setLineWidth(0.9);
																			   gc.beginPath();
																			   gc.moveTo(x - hw * 0.8, y + hh * 0.75);
																			   gc.quadraticCurveTo(x, y + hh + 0.5, x + hw * 0.8, y + hh * 0.75);
																			   gc.stroke();
																		   }

																		   private static void drawClosedEye(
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
																			   line(gc, x + side * 5.0, y + 0.1, x + side * 6.6, y - 1.1, 1.2, lineCol);
																		   }

																		   private static void drawSternEye(
																				   GraphicsContext gc,
																				   double x,
																				   double y,
																				   int side,
																				   Color iris,
																				   Color lineCol
																		   ) {
																			   gc.setFill(rgba(250, 244, 238, 0.95));
																			   gc.fillOval(x - 4.8, y - 1.7, 9.6, 3.4);
																			   dot(gc, x, y + 0.1, 1.85, iris);
																			   dot(gc, x, y + 0.1, 0.9, rgba(22, 12, 30, 0.92));
																			   dot(gc, x - 0.5, y - 0.35, 0.55, rgba(255, 255, 255, 0.9));
																			   // Верхнее веко: внешний уголок выше внутреннего
																			   gc.setStroke(lineCol);
																			   gc.setLineWidth(1.6);
																			   gc.beginPath();
																			   gc.moveTo(x + side * 5.2, y - 0.9);
																			   gc.quadraticCurveTo(x, y - 1.6, x - side * 5.2, y + 0.8);
																			   gc.stroke();
																		   }

																		   private static void drawBrow(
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
																		   private static void drawQueenHair(
																				   GraphicsContext gc,
																				   double cx,
																				   double headY,
																				   CourtProfile p
																		   ) {
																			   Color hair = p.hair;
																			   boolean wavy = p.hairStyle == 1 || p.hairStyle == 2;
																			   double out = p.hairStyle == 2 ? 50 : (p.hairStyle == 1 ? 48 : 44);
																			   double mid = p.hairStyle == 2 ? 42 : (p.hairStyle == 1 ? 40 : 44);
																			   double end = p.hairStyle == 2 ? 36 : 34;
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
																			   if (p.hairStyle == 2) {
																				   // Круглые завитки у плеч
																				   gc.fillOval(cx - end - 8, 288, 16, 18);
																				   gc.fillOval(cx + end - 8, 288, 16, 18);
																			   }
																			   // Шапочка волос надо лбом
																			   gc.fillOval(cx - 27, headY - 35, 54, 24);
																			   // Блик на волосах
																			   gc.setStroke(alpha(mix(hair, Color.WHITE, 0.45), 0.42));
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

																		   private static void drawSlimLocks(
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

																		   private static void drawPageHair(
																				   GraphicsContext gc,
																				   double cx,
																				   double headY,
																				   CourtProfile p
																		   ) {
																			   gc.setFill(p.hair);
																			   switch (p.hairStyle) {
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
																				   }
																			   }
																		   }

																		   private static void drawBeard(
																				   GraphicsContext gc,
																				   double cx,
																				   double headY,
																				   double rw,
																				   CourtProfile p
																		   ) {
																			   if (p.beard == null || p.beardLen <= 0) {
																				   return;
																			   }
																			   // Короткая щетина (len <= 0.32) — полупрозрачная, полноценная борода — плотная
																			   double opacity = p.beardLen <= 0.32 ? 0.42 : 0.96;
																			   double hw = rw * 0.92;
																			   double len = p.beardLen;
																			   double topY = headY + 10;
																			   gc.setFill(alpha(p.beard, opacity));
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
																				   Color strand = alpha(mix(p.beard, Color.web("#000000"), 0.25), 0.35 * opacity);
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
																				   line(
																						   gc,
																						   cx,
																						   topY + 28,
																						   cx,
																						   topY + 62 * len,
																						   1.1,
																						   alpha(mix(p.beard, Color.web("#000000"), 0.22), 0.30 * opacity)
																				   );
																			   }
																			   // Усы: под носом, кончиками к уголкам рта
																			   if (p.mustache) {
																				   gc.setStroke(alpha(p.beard, 0.92));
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

																		   private static void drawCourtEarrings(
																				   GraphicsContext gc,
																				   double cx,
																				   double headY,
																				   double rw,
																				   CourtProfile p
																		   ) {
																			   if (p.earringStyle <= 0 || p.earring == null) {
																				   return;
																			   }
																			   double x = rw + 1.6;
																			   double y = headY + 7.5;
																			   for (int side = -1; side <= 1; side += 2) {
																				   double ex = cx + side * x;
																				   switch (p.earringStyle) {
																					   case 1 -> dot(gc, ex, y, 1.9, p.earring);
																					   case 2 -> {
																						   line(gc, ex, y - 1, ex, y + 3.5, 1.0, gold(0.85));
																						   dot(gc, ex, y + 5.2, 2.4, p.earring);
																					   }
																					   case 3 -> diamond(gc, ex, y + 3.0, 2.6, 4.2, p.earring);
																					   case 4 -> {
																						   ring(gc, ex, y + 2.4, 2.5, p.earring, 1.3);
																						   dot(gc, ex, y + 2.4, 1.1, rgba(255, 255, 255, 0.85));
																					   }
																					   default -> {
																					   }
																				   }
																			   }
																		   }

																		   // =====================================================================
																		   //  Символы мастей и мелкие фигуры
																		   // =====================================================================
																		   private static void pentacleIcon(
																				   GraphicsContext gc,
																				   double cx,
																				   double cy,
																				   double r,
																				   double detail
																		   ) {
																			   glow(gc, cx, cy, r * 1.9, "#ffd166", 0.32);
																			   gc.setFill(
																					   new RadialGradient(
																							   0,
																							   0,
																							   cx - r * 0.3,
																							   cy - r * 0.3,
																							   r * 1.4,
																							   false,
																							   CycleMethod.NO_CYCLE,
																							   new Stop(0, Color.web("#fff3c4")),
																							   new Stop(0.55, Color.web("#e6c36a")),
																							   new Stop(1, Color.web("#9d7333"))
																					   )
																			   );
																			   gc.fillOval(cx - r, cy - r, r * 2, r * 2);
																			   gc.setStroke(gold(0.95));
																			   gc.setLineWidth(Math.max(1.2, r * 0.075));
																			   gc.strokeOval(cx - r, cy - r, r * 2, r * 2);
																			   if (detail > 0.8) {
																				   gc.setStroke(Color.rgb(120, 84, 28, 0.8));
																				   gc.setLineWidth(Math.max(1.0, r * 0.055));
																				   gc.strokeOval(cx - r * 0.8, cy - r * 0.8, r * 1.6, r * 1.6);
																				   star(gc, cx, cy, 5, r * 0.68, r * 0.28, -90, Color.rgb(92, 62, 18, 0.9));
																				   for (int i = 0; i < 5; i++) {
																					   double a = Math.toRadians(i * 72 - 90);
																					   dot(
																							   gc,
																							   cx + Math.cos(a) * r * 0.76,
																							   cy + Math.sin(a) * r * 0.76,
																							   r * 0.065,
																							   rgba(89, 224, 210, 0.85)
																					   );
																				   }
																			   } else {
																				   gc.setStroke(Color.rgb(120, 84, 28, 0.7));
																				   gc.setLineWidth(Math.max(1.0, r * 0.08));
																				   star(gc, cx, cy, 5, r * 0.68, r * 0.28, -90, Color.rgb(92, 62, 18, 0.9));
																			   }
																			   gc.setFill(rgba(255, 255, 255, 0.55));
																			   gc.fillOval(cx - r * 0.55, cy - r * 0.6, r * 0.42, r * 0.28);
																		   }

																		   private static void cupIcon(GraphicsContext gc, double cx, double cy, double s) {
																			   // s — примерная полуширина чаши; общая высота ~4.2*s
																			   glow(gc, cx, cy, s * 2.7, "#59e0d2", 0.26);
																			   double top = cy - s * 1.45;
																			   double rimHalf = s;
																			   double bowlBottom = cy + s * 0.55;
																			   // Чаша
																			   gc.setFill(
																					   new LinearGradient(
																							   cx - rimHalf,
																							   0,
																							   cx + rimHalf,
																							   0,
																							   false,
																							   CycleMethod.NO_CYCLE,
																							   new Stop(0, Color.web("#9d7333")),
																							   new Stop(0.35, Color.web("#ffe6a6")),
																							   new Stop(0.65, Color.web("#e6c36a")),
																							   new Stop(1, Color.web("#8c6428"))
																					   )
																			   );
																			   gc.beginPath();
																			   gc.moveTo(cx - rimHalf, top);
																			   gc.bezierCurveTo(
																					   cx - rimHalf * 0.9,
																					   cy + s * 0.15,
																					   cx - rimHalf * 0.42,
																					   bowlBottom,
																					   cx,
																					   bowlBottom + s * 0.08
																			   );
																			   gc.bezierCurveTo(
																					   cx + rimHalf * 0.42,
																					   bowlBottom,
																					   cx + rimHalf * 0.9,
																					   cy + s * 0.15,
																					   cx + rimHalf,
																					   top
																			   );
																			   gc.closePath();
																			   gc.fill();
																			   // Вода/блик у кромки
																			   gc.setFill(rgba(89, 224, 210, 0.75));
																			   gc.fillOval(cx - rimHalf * 0.92, top - s * 0.13, rimHalf * 1.84, s * 0.30);
																			   gc.setStroke(gold(0.92));
																			   gc.setLineWidth(Math.max(1.1, s * 0.09));
																			   gc.strokeOval(cx - rimHalf, top - s * 0.16, rimHalf * 2, s * 0.36);
																			   // Ножка и подставка
																			   gc.setStroke(gold(0.9));
																			   gc.setLineWidth(Math.max(1.6, s * 0.15));
																			   gc.strokeLine(cx, bowlBottom, cx, bowlBottom + s * 0.55);
																			   gc.setFill(gold(0.9));
																			   gc.fillOval(cx - s * 0.65, bowlBottom + s * 0.45, s * 1.3, s * 0.3);
																			   gc.fillOval(cx - s * 0.25, bowlBottom - s * 0.05, s * 0.5, s * 0.45);
																			   // Тонкая золотая деталь на чаше
																			   gc.setStroke(rgba(120, 84, 28, 0.55));
																			   gc.setLineWidth(Math.max(1.0, s * 0.06));
																			   gc.strokeArc(
																					   cx - rimHalf * 0.62,
																					   cy - s * 0.78,
																					   rimHalf * 1.24,
																					   s * 1.0,
																					   200,
																					   140,
																					   ArcType.OPEN
																			   );
																		   }

																		   private static void wandIcon(
																				   GraphicsContext gc,
																				   double cx,
																				   double cy,
																				   double len,
																				   double angleDeg,
																				   double s
																		   ) {
																			   gc.save();
																			   gc.translate(cx, cy);
																			   gc.rotate(angleDeg);
																			   glow(gc, 0, 0, len * 0.62, "#ff9a4d", 0.24);
																			   double half = len / 2;
																			   // Древко
																			   Paint wood = new LinearGradient(
																					   -s * 4,
																					   0,
																					   s * 4,
																					   0,
																					   false,
																					   CycleMethod.NO_CYCLE,
																					   new Stop(0, Color.web("#8a5a2b")),
																					   new Stop(0.4, Color.web("#e2b06a")),
																					   new Stop(0.65, Color.web("#b47a3c")),
																					   new Stop(1, Color.web("#6d431f"))
																			   );
																			   gc.setStroke(wood);
																			   gc.setLineWidth(Math.max(3.0, s * 4.6));
																			   gc.strokeLine(0, -half, 0, half);
																			   gc.setStroke(rgba(110, 66, 28, 0.55));
																			   gc.setLineWidth(Math.max(1.0, s * 0.7));
																			   for (int i = -2; i <= 2; i++) {
																				   double y = i * half * 0.34;
																				   gc.strokeLine(-s * 1.6, y - s, s * 1.4, y + s);
																			   }
																			   // Листья-ростки
																			   leaf(gc, -s * 1.5, -half * 0.45, s * 4.2, -150, alpha(EMERALD, 0.9));
																			   leaf(gc, s * 1.5, -half * 0.15, s * 4.0, 25, alpha(EMERALD, 0.85));
																			   leaf(gc, -s * 1.4, half * 0.28, s * 3.6, 160, alpha(EMERALD, 0.8));
																			   leaf(gc, s * 1.4, half * 0.52, s * 3.4, 20, alpha(EMERALD, 0.75));
																			   // Золотые навершия
																			   dot(gc, 0, -half, Math.max(2.2, s * 2.1), gold(0.95));
																			   dot(gc, 0, half, Math.max(2.0, s * 1.8), gold(0.85));
																			   star(gc, 0, -half - s * 2.2, 4, s * 2.6, s * 0.7, 0, alpha(EMBER, 0.95));
																			   gc.restore();
																		   }

																		   private static void swordIcon(
																				   GraphicsContext gc,
																				   double cx,
																				   double cy,
																				   double len,
																				   double angleDeg,
																				   double s
																		   ) {
																			   gc.save();
																			   gc.translate(cx, cy);
																			   gc.rotate(angleDeg);
																			   glow(gc, 0, 0, len * 0.55, "#bfe9f2", 0.24);
																			   double half = len / 2;
																			   double bw = Math.max(2.2, s * 3.0);
																			   // Клинок
																			   gc.setFill(
																					   new LinearGradient(
																							   -bw,
																							   0,
																							   bw,
																							   0,
																							   false,
																							   CycleMethod.NO_CYCLE,
																							   new Stop(0, Color.web("#7f9fc4")),
																							   new Stop(0.45, Color.web("#f4fbff")),
																							   new Stop(0.58, Color.web("#cfeaf5")),
																							   new Stop(1, Color.web("#6e8bb0"))
																					   )
																			   );
																			   gc.beginPath();
																			   gc.moveTo(0, -half);
																			   gc.lineTo(bw, -half + bw * 2.0);
																			   gc.lineTo(bw * 0.8, half * 0.45);
																			   gc.lineTo(-bw * 0.8, half * 0.45);
																			   gc.lineTo(-bw, -half + bw * 2.0);
																			   gc.closePath();
																			   gc.fill();
																			   // Гарда
																			   line(
																					   gc,
																					   -bw * 2.6,
																					   half * 0.45,
																					   bw * 2.6,
																					   half * 0.45,
																					   Math.max(2.4, s * 2.6),
																					   gold(0.95)
																			   );
																			   // Рукоять
																			   gc.setStroke(Color.web("#6d431f"));
																			   gc.setLineWidth(Math.max(2.4, s * 3.4));
																			   gc.strokeLine(0, half * 0.45, 0, half * 0.86);
																			   dot(gc, 0, half * 0.91, Math.max(2.6, s * 3.2), gold(0.98));
																			   dot(gc, 0, half * 0.91, Math.max(1.0, s * 1.2), TEAL);
																			   gc.restore();
																		   }

																		   private static void roundRectPath(
																				   GraphicsContext gc,
																				   double x,
																				   double y,
																				   double w,
																				   double h,
																				   double arc
																		   ) {
																			   gc.moveTo(x + arc, y);
																			   gc.lineTo(x + w - arc, y);
																			   gc.quadraticCurveTo(x + w, y, x + w, y + arc);
																			   gc.lineTo(x + w, y + h - arc);
																			   gc.quadraticCurveTo(x + w, y + h, x + w - arc, y + h);
																			   gc.lineTo(x + arc, y + h);
																			   gc.quadraticCurveTo(x, y + h, x, y + h - arc);
																			   gc.lineTo(x, y + arc);
																			   gc.quadraticCurveTo(x, y, x + arc, y);
																		   }

																		   private static void strokeRoundRect(
																				   GraphicsContext gc,
																				   double x,
																				   double y,
																				   double w,
																				   double h,
																				   double aw,
																				   double ah,
																				   Color color,
																				   double lw
																		   ) {
																			   gc.setStroke(color);
																			   gc.setLineWidth(lw);
																			   gc.strokeRoundRect(x, y, w, h, aw, ah);
																		   }

																		   private static void ring(
																				   GraphicsContext gc,
																				   double cx,
																				   double cy,
																				   double r,
																				   Color color,
																				   double lw
																		   ) {
																			   gc.setStroke(color);
																			   gc.setLineWidth(lw);
																			   gc.strokeOval(cx - r, cy - r, r * 2, r * 2);
																		   }

																		   private static void dot(
																				   GraphicsContext gc,
																				   double cx,
																				   double cy,
																				   double r,
																				   Color color
																		   ) {
																			   gc.setFill(color);
																			   gc.fillOval(cx - r, cy - r, r * 2, r * 2);
																		   }

																		   private static void line(
																				   GraphicsContext gc,
																				   double x1,
																				   double y1,
																				   double x2,
																				   double y2,
																				   double width,
																				   Color color
																		   ) {
																			   gc.setStroke(color);
																			   gc.setLineWidth(width);
																			   gc.strokeLine(x1, y1, x2, y2);
																		   }

																		   private static void diamond(
																				   GraphicsContext gc,
																				   double cx,
																				   double cy,
																				   double w,
																				   double h,
																				   Color color
																		   ) {
																			   gc.setFill(color);
																			   double[] xs = {cx, cx + w, cx, cx - w};
																			   double[] ys = {cy - h, cy, cy + h, cy};
																			   gc.fillPolygon(xs, ys, 4);
																		   }

																		   private static void star(
																				   GraphicsContext gc,
																				   double cx,
																				   double cy,
																				   int points,
																				   double rOuter,
																				   double rInner,
																				   double rotDeg,
																				   Color color
																		   ) {
																			   int n = points * 2;
																			   double[] xs = new double[n];
																			   double[] ys = new double[n];
																			   for (int i = 0; i < n; i++) {
																				   double r = (i % 2 == 0) ? rOuter : rInner;
																				   double a = Math.toRadians(rotDeg - 90 + i * 180.0 / points);
																				   xs[i] = cx + Math.cos(a) * r;
																				   ys[i] = cy + Math.sin(a) * r;
																			   }
																			   gc.setFill(color);
																			   gc.fillPolygon(xs, ys, n);
																		   }

																		   private static void crescent(
																				   GraphicsContext gc,
																				   double cx,
																				   double cy,
																				   double r,
																				   double rotDeg,
																				   Color color
																		   ) {
																			   gc.save();
																			   gc.translate(cx, cy);
																			   gc.rotate(rotDeg);
																			   gc.setFillRule(FillRule.EVEN_ODD);
																			   gc.beginPath();
																			   gc.arc(0, 0, r, r, 0, 360);
																			   gc.closePath();
																			   gc.arc(r * 0.42, -r * 0.12, r * 0.86, r * 0.86, 0, 360);
																			   gc.closePath();
																			   gc.setFill(color);
																			   gc.fill();
																			   gc.setFillRule(FillRule.NON_ZERO);
																			   gc.restore();
																		   }

																		   private static void glow(
																				   GraphicsContext gc,
																				   double cx,
																				   double cy,
																				   double r,
																				   String hex,
																				   double a
																		   ) {
																			   Color c = Color.web(hex);
																			   gc.setFill(
																					   new RadialGradient(
																							   0,
																							   0,
																							   cx,
																							   cy,
																							   r,
																							   false,
																							   CycleMethod.NO_CYCLE,
																							   new Stop(0, alpha(c, a)),
																							   new Stop(0.5, alpha(c, a * 0.35)),
																							   new Stop(1, alpha(c, 0.0))
																					   )
																			   );
																			   gc.fillOval(cx - r, cy - r, r * 2, r * 2);
																		   }

																		   private static void wavyLine(
																				   GraphicsContext gc,
																				   double x1,
																				   double y1,
																				   double x2,
																				   double y2,
																				   double amplitude,
																				   double wavelength,
																				   Color color,
																				   double lw
																		   ) {
																			   gc.setStroke(color);
																			   gc.setLineWidth(lw);
																			   gc.beginPath();
																			   int steps = Math.max(8, (int) Math.abs(x2 - x1));
																			   for (int i = 0; i <= steps; i++) {
																				   double u = i / (double) steps;
																				   double x = x1 + (x2 - x1) * u;
																				   double y =
																				   		y1
																				   		+ (y2 - y1) * u
																				   		+ Math.sin(u * Math.abs(x2 - x1) / wavelength * Math.PI * 2) * amplitude;
																				   if (i == 0) {
																					   gc.moveTo(x, y);
																				   } else {
																					   gc.lineTo(x, y);
																				   }
																			   }
																			   gc.stroke();
																		   }

																		   private static void cloudPuff(
																				   GraphicsContext gc,
																				   double cx,
																				   double cy,
																				   double r,
																				   Color color
																		   ) {
																			   gc.setFill(color);
																			   gc.fillOval(cx - r, cy - r * 0.55, r * 2, r * 1.1);
																			   gc.fillOval(cx - r * 0.85, cy - r * 0.85, r * 1.2, r * 1.2);
																			   gc.fillOval(cx - r * 0.15, cy - r * 1.0, r * 1.3, r * 1.3);
																			   gc.fillOval(cx + r * 0.35, cy - r * 0.65, r * 0.9, r * 0.95);
																		   }

																		   private static void leaf(
																				   GraphicsContext gc,
																				   double cx,
																				   double cy,
																				   double len,
																				   double rotDeg,
																				   Color color
																		   ) {
																			   gc.save();
																			   gc.translate(cx, cy);
																			   gc.rotate(rotDeg);
																			   gc.setFill(color);
																			   gc.beginPath();
																			   gc.moveTo(0, 0);
																			   gc.bezierCurveTo(len * 0.25, -len * 0.34, len * 0.72, -len * 0.30, len, 0);
																			   gc.bezierCurveTo(len * 0.72, len * 0.30, len * 0.25, len * 0.34, 0, 0);
																			   gc.closePath();
																			   gc.fill();
																			   gc.restore();
																		   }

																		   private static void branch(
																				   GraphicsContext gc,
																				   double x1,
																				   double y1,
																				   double x2,
																				   double y2,
																				   Color color,
																				   int leafCount
																		   ) {
																			   line(gc, x1, y1, x2, y2, 4, alpha(color, 0.8));
																			   for (int i = 1; i < leafCount; i++) {
																				   double u = i / (double) leafCount;
																				   double x = x1 + (x2 - x1) * u;
																				   double y = y1 + (y2 - y1) * u;
																				   double side = (i % 2 == 0) ? 1 : -1;
																				   leaf(gc, x, y, 16, (x2 > x1 ? -28 : 208) + side * 38, color);
																			   }
																		   }

																		   private static void lotus(
																				   GraphicsContext gc,
																				   double cx,
																				   double cy,
																				   double s,
																				   Color petal,
																				   Color center
																		   ) {
																			   for (int i = 0; i < 7; i++) {
																				   double a = -150 + i * 20;
																				   gc.save();
																				   gc.translate(cx, cy);
																				   gc.rotate(a + 90);
																				   gc.setFill(alpha(petal, 0.85));
																				   gc.fillOval(-7 * s, -34 * s, 14 * s, 38 * s);
																				   gc.restore();
																			   }
																			   dot(gc, cx, cy - 8 * s, 8 * s, gold(0.95));
																			   dot(gc, cx, cy - 8 * s, 4 * s, center);
																		   }

																		   private static void dove(
																				   GraphicsContext gc,
																				   double cx,
																				   double cy,
																				   double s,
																				   Color color
																		   ) {
																			   gc.save();
																			   gc.translate(cx, cy);
																			   gc.scale(s, s);
																			   gc.setFill(color);
																			   gc.fillOval(-22, -12, 44, 22);
																			   dot(gc, 18, -14, 9, color);
																			   // Крыло
																			   gc.beginPath();
																			   gc.moveTo(-8, -6);
																			   gc.quadraticCurveTo(-20, -36, -40, -34);
																			   gc.quadraticCurveTo(-22, -22, -16, -2);
																			   gc.closePath();
																			   gc.fill();
																			   // Хвост
																			   gc.beginPath();
																			   gc.moveTo(-18, -2);
																			   gc.lineTo(-42, 10);
																			   gc.lineTo(-34, -6);
																			   gc.closePath();
																			   gc.fill();
																			   dot(gc, 23, -16, 1.8, gold(0.95));
																			   gc.restore();
																		   }

																		   private static void crown(
																				   GraphicsContext gc,
																				   double cx,
																				   double cy,
																				   double s,
																				   Color color,
																				   Color jewel,
																				   boolean rounded
																		   ) {
																			   double[] xs = {
																			   		cx - 30 * s,
																			   		cx - 35 * s,
																			   		cx - 20 * s,
																			   		cx - 14 * s,
																			   		cx - 5 * s,
																			   		cx,
																			   		cx + 5 * s,
																			   		cx + 14 * s,
																			   		cx + 20 * s,
																			   		cx + 35 * s,
																			   		cx + 30 * s,
																			   };
																			   double[] ys = {
																			   		cy - 4 * s,
																			   		cy - 17 * s,
																			   		cy - 9 * s,
																			   		cy - 31 * s,
																			   		cy - 10 * s,
																			   		cy - 38 * s,
																			   		cy - 10 * s,
																			   		cy - 31 * s,
																			   		cy - 9 * s,
																			   		cy - 17 * s,
																			   		cy - 4 * s,
																			   };
																			   gc.setFill(color);
																			   gc.fillPolygon(xs, ys, xs.length);
																			   gc.fillRoundRect(cx - 31 * s, cy - 8 * s, 62 * s, 12 * s, 5 * s, 5 * s);
																			   if (jewel != null) {
																				   dot(gc, cx, cy - 2 * s, 3.4 * s, jewel);
																				   dot(gc, cx - 33 * s, cy - 19 * s, 2.8 * s, jewel);
																				   dot(gc, cx + 33 * s, cy - 19 * s, 2.8 * s, jewel);
																			   } else {
																				   dot(gc, cx, cy - 2 * s, 3.0 * s, Color.web("#b23a56"));
																				   dot(gc, cx - 33 * s, cy - 19 * s, 2.5 * s, gold(0.95));
																				   dot(gc, cx + 33 * s, cy - 19 * s, 2.5 * s, gold(0.95));
																			   }
																			   dot(gc, cx, cy - 38 * s, 2.8 * s, gold(0.98));
																			   dot(gc, cx - 14 * s, cy - 32 * s, 2.2 * s, gold(0.98));
																			   dot(gc, cx + 14 * s, cy - 32 * s, 2.2 * s, gold(0.98));
																		   }

																		   private static void fillTriangle(
																				   GraphicsContext gc,
																				   double x1,
																				   double y1,
																				   double x2,
																				   double y2,
																				   double x3,
																				   double y3
																		   ) {
																			   gc.fillPolygon(new double[] {x1, x2, x3}, new double[] {y1, y2, y3}, 3);
																		   }

																		   private static void mountain(
																				   GraphicsContext gc,
																				   double[] xs,
																				   double[] ys,
																				   Color color
																		   ) {
																			   gc.setFill(color);
																			   gc.fillPolygon(xs, ys, xs.length);
																		   }

																		   private static void flameShape(
																				   GraphicsContext gc,
																				   double cx,
																				   double cy,
																				   double w,
																				   double h,
																				   Color outer,
																				   Color inner
																		   ) {
																			   gc.setFill(outer);
																			   gc.beginPath();
																			   gc.moveTo(cx, cy - h);
																			   gc.bezierCurveTo(cx + w * 0.75, cy - h * 0.45, cx + w * 0.55, cy, cx, cy);
																			   gc.bezierCurveTo(cx - w * 0.55, cy, cx - w * 0.75, cy - h * 0.45, cx, cy - h);
																			   gc.closePath();
																			   gc.fill();
																			   gc.setFill(inner);
																			   gc.beginPath();
																			   gc.moveTo(cx, cy - h * 0.62);
																			   gc.bezierCurveTo(
																					   cx + w * 0.35,
																					   cy - h * 0.28,
																					   cx + w * 0.28,
																					   cy - h * 0.04,
																					   cx,
																					   cy - h * 0.04
																			   );
																			   gc.bezierCurveTo(
																					   cx - w * 0.28,
																					   cy - h * 0.04,
																					   cx - w * 0.35,
																					   cy - h * 0.28,
																					   cx,
																					   cy - h * 0.62
																			   );
																			   gc.closePath();
																			   gc.fill();
																		   }

																		   private static Color gold(double a) {
																			   return Color.rgb(230, 195, 106, clamp(a));
																		   }

																		   private static Color rgba(int r, int g, int b, double a) {
																			   return Color.rgb(r, g, b, clamp(a));
																		   }

																		   private static Color alpha(Color c, double a) {
																			   return new Color(c.getRed(), c.getGreen(), c.getBlue(), clamp(a));
																		   }

																		   private static Color mix(Color a, Color b, double t) {
																			   t = clamp(t);
																			   return new Color(
																					   a.getRed() + (b.getRed() - a.getRed()) * t,
																					   a.getGreen() + (b.getGreen() - a.getGreen()) * t,
																					   a.getBlue() + (b.getBlue() - a.getBlue()) * t,
																					   a.getOpacity() + (b.getOpacity() - a.getOpacity()) * t
																			   );
																		   }

																		   private static String accentHex(Color c) {
																			   return String.format(
																					   "#%02x%02x%02x",
																					   (int) Math.round(clamp(c.getRed()) * 255),
																					   (int) Math.round(clamp(c.getGreen()) * 255),
																					   (int) Math.round(clamp(c.getBlue()) * 255)
																			   );
																		   }

																		   private static double clamp(double v) {
																			   return Math.max(0.0, Math.min(1.0, v));
																		   }

																		   private static void text(
																				   GraphicsContext gc,
																				   String s,
																				   double x,
																				   double y,
																				   double size,
																				   FontWeight weight,
																				   Color color,
																				   double letterSpacingEm
																		   ) {
																			   Font font = Font.font(FONT, weight, size);
																			   gc.setFont(font);
																			   gc.setTextBaseline(VPos.CENTER);
																			   gc.setFill(color);
																			   double tracking = Math.max(0.0, letterSpacingEm) * size;
																			   if (tracking <= 0.01 || s.length() < 2) {
																				   gc.setTextAlign(TextAlignment.CENTER);
																				   gc.fillText(s, x, y);
																				   return;
																			   }
																			   // Ручная разрядка: Canvas не поддерживает letter-spacing, поэтому рисуем по символу.
																			   double[] advances = new double[s.length()];
																			   double total = tracking * (s.length() - 1);
																			   for (int i = 0; i < s.length(); i++) {
																				   Text probe = new Text(String.valueOf(s.charAt(i)));
																				   probe.setFont(font);
																				   advances[i] = probe.getLayoutBounds().getWidth();
																				   total += advances[i];
																			   }
																			   gc.setTextAlign(TextAlignment.LEFT);
																			   double pen = x - total / 2.0;
																			   for (int i = 0; i < s.length(); i++) {
																				   gc.fillText(String.valueOf(s.charAt(i)), pen, y);
																				   pen += advances[i] + tracking;
																			   }
																		   }
																	   }
