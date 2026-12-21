package org.fxstudy.oraclefx.ui;

import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Сцена с картами Таро в центре окна: рисует одну или три карты (веером)
 * в области справа от гадалки. Карты выезжают из колоды с переворотом и
 * мягким свечением; в покое остаётся только лёгкое «дыхание» ауры (12 к/с).
 */
public class TarotView extends Region {
    private static final double ASPECT = TarotCardRenderer.CARD_ASPECT;
    private static final double SUPERSAMPLE = 1.5;
    private static final double DEAL_DUR = 0.62;
    private static final double DEAL_STAGGER = 0.11;
    private static final long AURA_INTERVAL_NANOS = 80_000_000L; // ~12 к/с
    private static final int MAX_CARDS = 3;
    private static final int CACHE_LIMIT = 12;

    private final Canvas canvas = new Canvas(900, 700);
    private final AnimationTimer timer;
    private final List<Slot> slots = new ArrayList<>();
    private final Map<Long, Image> cache = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Long, Image> eldest) {
            return size() > CACHE_LIMIT;
        }
    };

    private long backKey = -1L;
    private Image backImage;
    private boolean dealing = false;
    private boolean running = false;
    private long dealStartNanos = 0L;
    private long lastPaintNanos = 0L;
    private double dealEndTime = 0.0;
    private double auraTime = 0.0;
    private double zoneCx = 0.0;
    private double centerY = 0.0;

    public TarotView() {
        // Слой декоративный: не перехватывает клики/фокус и растягивается на всю ячейку
        setMinSize(0, 0);
        setPrefSize(0, 0);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        setFocusTraversable(false);
        setMouseTransparent(true);
        canvas.setMouseTransparent(true);
        getChildren().add(canvas);

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (dealing) {
                    if (dealStartNanos == 0L) {
                        dealStartNanos = now;
                    }
                    double t = (now - dealStartNanos) / 1_000_000_000.0;
                    paint(t, false);
                    lastPaintNanos = now;
                    if (t >= dealEndTime) {
                        dealing = false;
                        auraTime = 0.0;
                        paint(auraTime, true);
                    }
                    return;
                }
                if (slots.isEmpty()) {
                    updateTimer();
                    return;
                }
                if (lastPaintNanos == 0L || now - lastPaintNanos >= AURA_INTERVAL_NANOS) {
                    lastPaintNanos = now;
                    auraTime += 0.085;
                    paint(auraTime, true);
                }
            }
        };
        sceneProperty().addListener((obs, oldScene, newScene) -> updateTimer());
    }

    // =====================================================================
    //  Публичный API
    // =====================================================================

    /** Показывает 1–3 карты по их идентификаторам (0..77). Пустой список — очистить сцену. */
    public void show(List<Integer> ids) {
        List<Integer> valid = new ArrayList<>();
        if (ids != null) {
            Set<Integer> seen = new HashSet<>();
            for (Integer id : ids) {
                if (id == null || id < 0 || id >= TarotDeck.COUNT) {
                    continue;
                }
                if (seen.add(id)) {
                    valid.add(id);
                }
                if (valid.size() == MAX_CARDS) {
                    break;
                }
            }
        }
        if (valid.isEmpty()) {
            clear();
            return;
        }
        slots.clear();
        for (int i = 0; i < valid.size(); i++) {
            TarotDeck.Card card = TarotDeck.card(valid.get(i));
            if (card != null) {
                slots.add(new Slot(card, i));
            }
        }
        if (slots.isEmpty()) {
            clear();
            return;
        }
        layoutSlots();
        ensureImages();

        dealing = true;
        dealStartNanos = 0L;
        lastPaintNanos = 0L;
        auraTime = 0.0;
        dealEndTime = DEAL_STAGGER * (slots.size() - 1) + DEAL_DUR + 0.12;

        paint(0.0, false);
        updateTimer();
    }

    /** Убирает карты и возвращает на сцену закрытую колоду. */
    public void clear() {
        if (slots.isEmpty() && !dealing) {
            paint(auraTime, true);
            return;
        }
        slots.clear();
        dealing = false;
        auraTime = 0.0;
        updateTimer();
        paint(auraTime, true);
    }

    // =====================================================================
    //  Компоновка
    // =====================================================================

    @Override
    protected void layoutChildren() {
        double w = Math.max(1.0, getWidth());
        double h = Math.max(1.0, getHeight());
        if (canvas.getWidth() != w || canvas.getHeight() != h) {
            canvas.setWidth(w);
            canvas.setHeight(h);
            canvas.relocate(0, 0);
        }
        if (!slots.isEmpty()) {
            layoutSlots();
            ensureImages();
        }
        if (dealing) {
            // Анимация сама перерисует кадр на следующем тике
            if (!running) {
                updateTimer();
            }
        } else {
            paint(auraTime, true);
        }
    }

    private void layoutSlots() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 1.0 || h <= 1.0 || slots.isEmpty()) {
            return;
        }
        // Слева оставляем место гадалке, карты живут в оставшейся части окна
        double leftInset = Math.min(470.0, w * 0.44);
        double zoneW = Math.max(80.0, w - leftInset - 10.0);
        double zoneX = leftInset;
        zoneCx = zoneX + zoneW * 0.5;
        double availH = Math.max(140.0, h - 64.0);
        centerY = h * 0.47;

        int n = slots.size();
        double cardW;
        if (n == 1) {
            cardW = Math.min(zoneW * 0.72, availH * 0.76 * ASPECT);
            cardW = Math.max(90.0, Math.min(cardW, 330.0));
            Slot s = slots.get(0);
            s.w = cardW;
            s.h = cardW / ASPECT;
            s.cx = zoneCx;
            s.cy = centerY;
            s.rot = -2.5;
            s.z = 1;
            s.delay = 0.0;
        } else if (n == 2) {
            cardW = Math.min((zoneW - 26.0) / 2.16, availH * 0.72 * ASPECT);
            cardW = Math.max(80.0, Math.min(cardW, 285.0));
            double cardH = cardW / ASPECT;
            double step = cardW * 0.56;
            double[] dx = {-step, step};
            double[] rot = {-4.5, 4.5};
            for (int i = 0; i < 2; i++) {
                Slot s = slots.get(i);
                s.w = cardW;
                s.h = cardH;
                s.cx = zoneCx + dx[i];
                s.cy = centerY + 6.0;
                s.rot = rot[i];
                s.z = i + 1;
                s.delay = i * DEAL_STAGGER;
            }
        } else {
            cardW = Math.min((zoneW - 14.0) / 2.84, availH * 0.66 * ASPECT);
            cardW = Math.max(74.0, Math.min(cardW, 208.0));
            double cardH = cardW / ASPECT;
            double step = cardW * 0.94;
            for (int i = 0; i < 3; i++) {
                Slot s = slots.get(i);
                s.w = cardW;
                s.h = cardH;
                s.delay = i * DEAL_STAGGER;
                if (i == 0) {
                    s.cx = zoneCx - step;
                    s.cy = centerY + 14.0;
                    s.rot = -7.0;
                    s.z = 1;
                } else if (i == 1) {
                    s.cx = zoneCx;
                    s.cy = centerY - 10.0;
                    s.rot = 0.0;
                    s.z = 3;
                } else {
                    s.cx = zoneCx + step;
                    s.cy = centerY + 14.0;
                    s.rot = 7.0;
                    s.z = 2;
                }
            }
        }
    }

    private void ensureImages() {
        for (Slot s : slots) {
            int pw = Math.max(8, (int) Math.round(s.w * SUPERSAMPLE));
            int ph = Math.max(8, (int) Math.round(s.h * SUPERSAMPLE));
            long key = ((long) s.card.id() << 42) | ((long) pw << 21) | ph;
            Image face = cache.get(key);
            if (face == null) {
                face = TarotCardRenderer.render(s.card, pw, ph);
                cache.put(key, face);
            }
            s.face = face;
        }
        int pw = Math.max(8, (int) Math.round(defaultDeckWidth() * SUPERSAMPLE));
        int ph = Math.max(8, (int) Math.round(defaultDeckWidth() / ASPECT * SUPERSAMPLE));
        long key = ((long) pw << 21) | ph;
        if (key != backKey || backImage == null) {
            backKey = key;
            backImage = TarotCardRenderer.renderBack(pw, ph);
        }
    }

    private double defaultDeckWidth() {
        double w = Math.max(1.0, canvas.getWidth());
        double h = Math.max(1.0, canvas.getHeight());
        double zoneW = Math.max(80.0, w - Math.min(470.0, w * 0.44) - 10.0);
        double availH = Math.max(140.0, h - 64.0);
        double cardW = Math.min(zoneW * 0.5, availH * 0.48 * ASPECT);
        return Math.max(84.0, Math.min(cardW, 230.0));
    }

    // =====================================================================
    //  Отрисовка
    // =====================================================================

    private void paint(double t, boolean settled) {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (w <= 1.0 || h <= 1.0) {
            return;
        }
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);

        double leftInset = Math.min(470.0, w * 0.44);
        double zoneW = Math.max(80.0, w - leftInset - 10.0);
        double cx = leftInset + zoneW * 0.5;
        double cy = h * 0.47;
        double pulse = settled ? 0.72 + 0.28 * Math.sin(auraTime * 0.55) : Math.min(1.0, 0.35 + t * 1.2);
        drawAura(gc, cx, cy, Math.max(zoneW * 0.62, h * 0.42), Math.min(1.0, pulse), settled ? 0.16 : 0.20);

        if (slots.isEmpty()) {
            drawDeck(gc, cx, cy, defaultDeckWidth(), -3.0, 0.62, 0.5);
            return;
        }
        if (dealing && !settled) {
            drawDeck(gc, cx, cy, defaultDeckWidth(), -3.0, 0.8, 0.38 * Math.max(0.0, 1.0 - t / 0.35));
        }

        List<Slot> order = new ArrayList<>(slots);
        order.sort(Comparator.comparingInt(s -> s.z));

        for (Slot s : order) {
            double p = settled ? 1.0 : clamp((t - s.delay) / DEAL_DUR);
            if (p <= 0.0) {
                continue;
            }
            double e = 1.0 - Math.pow(1.0 - p, 3.0);
            double startCx = cx;
            double startCy = cy + 120.0;
            double startRot = s.rot - 16.0;
            double startSc = 0.66;

            double pcx = startCx + (s.cx - startCx) * e;
            double pcy = startCy + (s.cy - startCy) * e;
            double prot = startRot + (s.rot - startRot) * e;
            double psc = startSc + (1.0 - startSc) * e;

            // Переворот: 0..pi. До середины видна рубашка, после — лицо.
            double theta = Math.PI * clamp((p - 0.30) / 0.46);
            boolean faceUp = theta > Math.PI * 0.5;
            double flip = Math.max(0.045, Math.abs(Math.cos(theta)));

            // Свечение: разгорается при появлении, вспыхивает на перевороте, гаснет в покое до мягкой ауры
            double twinkle = settled ? 0.55 + 0.35 * Math.sin(auraTime * 0.8 + s.order * 1.7) : 1.0;
            double glow;
            if (settled) {
                glow = twinkle;
            } else {
                double appear = Math.min(1.0, p / 0.25);
                double burst = Math.exp(-Math.pow((p - 0.55) / 0.16, 2.0));
                double fade = 1.0 - 0.45 * clamp((p - 0.80) / 0.20);
                glow = Math.min(1.3, (appear * 0.55 + burst * 0.9) * fade);
            }

            drawCardShadow(gc, pcx, pcy, s.w * psc, s.h * psc, Math.min(1.0, p * 1.4));
            drawCardGlow(gc, pcx, pcy, s.w * psc, s.h * psc, s.accent, glow);

            Image img = faceUp ? s.face : backImage;
            if (img == null) {
                continue;
            }
            gc.save();
            gc.translate(pcx, pcy);
            gc.rotate(prot);
            gc.scale(psc * flip, psc);
            gc.drawImage(img, -s.w * 0.5, -s.h * 0.5, s.w, s.h);
            gc.restore();

            // Искры в момент переворота
            if (!settled && p > 0.48 && p < 0.92) {
                drawSparkles(gc, pcx, pcy, s.w * psc, s.h * psc, s.accent, (p - 0.48) / 0.44, s.order);
            }
        }
    }

    private void drawAura(GraphicsContext gc, double cx, double cy, double r, double strength, double alphaMax) {
        gc.setFill(new RadialGradient(0, 0, cx, cy, r, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.rgb(89, 224, 210, alphaMax * 0.55 * strength)),
                new Stop(0.45, Color.rgb(110, 80, 210, alphaMax * 0.75 * strength)),
                new Stop(0.78, Color.rgb(44, 24, 96, alphaMax * 0.45 * strength)),
                new Stop(1.0, Color.rgb(10, 6, 24, 0.0))));
        gc.fillOval(cx - r, cy - r * 0.92, r * 2, r * 1.84);
    }

    private void drawDeck(GraphicsContext gc, double cx, double cy, double cardW, double rotDeg, double alpha, double glowA) {
        if (backImage == null) {
            // Картинка рубашки ещё не готова — подготовим по текущему размеру
            int pw = Math.max(8, (int) Math.round(defaultDeckWidth() * SUPERSAMPLE));
            int ph = Math.max(8, (int) Math.round(defaultDeckWidth() / ASPECT * SUPERSAMPLE));
            backKey = ((long) pw << 21) | ph;
            backImage = TarotCardRenderer.renderBack(pw, ph);
        }
        double cardH = cardW / ASPECT;
        double prev = gc.getGlobalAlpha();
        // Стопка из трёх рубашек
        for (int i = 2; i >= 0; i--) {
            double off = i * 5.0;
            double a = alpha * (i == 0 ? 1.0 : 0.55);
            gc.save();
            gc.setGlobalAlpha(a);
            gc.translate(cx + off * 0.9, cy + off * 0.6);
            gc.rotate(rotDeg + i * 1.2);
            if (i == 0) {
                drawCardGlow(gc, 0, 0, cardW, cardH, Color.web("#9b7bff"), glowA);
            }
            gc.drawImage(backImage, -cardW * 0.5, -cardH * 0.5, cardW, cardH);
            gc.restore();
        }
        gc.setGlobalAlpha(prev);
    }

    private static void drawCardShadow(GraphicsContext gc, double cx, double cy, double w, double h, double a) {
        gc.setFill(Color.rgb(3, 1, 10, clamp(0.42 * a)));
        gc.fillOval(cx - w * 0.50, cy + h * 0.36, w * 1.0, h * 0.24);
    }

    private static void drawCardGlow(GraphicsContext gc, double cx, double cy, double w, double h, Color accent, double a) {
        if (a <= 0.01) {
            return;
        }
        double r = Math.max(w, h) * 0.86;
        gc.setFill(new RadialGradient(0, 0, cx, cy, r, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, alpha(accent, 0.32 * a)),
                new Stop(0.42, alpha(accent, 0.16 * a)),
                new Stop(0.75, alpha(accent, 0.05 * a)),
                new Stop(1.0, alpha(accent, 0.0))));
        gc.fillOval(cx - r, cy - r * 0.95, r * 2, r * 1.9);
    }

    private static void drawSparkles(GraphicsContext gc, double cx, double cy, double w, double h,
                                     Color accent, double u, int seed) {
        double fade = Math.sin(Math.PI * clamp(u));
        if (fade <= 0.02) {
            return;
        }
        int count = 7;
        for (int i = 0; i < count; i++) {
            double ang = (i * 51.4 + seed * 37.0) * Math.PI / 180.0;
            double dist = (0.58 + 0.18 * ((i * 7 + seed) % 3)) * Math.max(w, h) * (0.72 + 0.28 * u);
            double x = cx + Math.cos(ang) * dist * 0.82;
            double y = cy + Math.sin(ang) * dist;
            double r = (2.0 + (i % 3) * 1.3) * (0.6 + 0.6 * fade);
            gc.setFill(alpha(accent, 0.85 * fade));
            gc.fillOval(x - r, y - r, r * 2, r * 2);
            if (i % 2 == 0) {
                gc.setStroke(alpha(Color.web("#fff3d6"), 0.75 * fade));
                gc.setLineWidth(1.2);
                double l = r * 3.0;
                gc.strokeLine(x - l, y, x + l, y);
                gc.strokeLine(x, y - l, x, y + l);
            }
        }
    }

    private void updateTimer() {
        boolean need = getScene() != null && !slots.isEmpty();
        if (need && !running) {
            running = true;
            dealStartNanos = 0L;
            lastPaintNanos = 0L;
            timer.start();
        } else if (!need && running) {
            running = false;
            timer.stop();
        }
    }

    private static Color alpha(Color c, double a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0.0, Math.min(1.0, a)));
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private static final class Slot {
        final TarotDeck.Card card;
        final Color accent;
        final int order;
        Image face;
        double cx, cy, w, h, rot, delay;
        int z;

        Slot(TarotDeck.Card card, int order) {
            this.card = card;
            this.order = order;
            this.accent = TarotCardRenderer.accentColor(card);
        }
    }
}
