package org.fxstudy.oraclefx.ui.internal.oracle;

import java.util.List;
import java.util.Objects;
import javafx.scene.canvas.GraphicsContext;
import org.fxstudy.oraclefx.logic.service.settings.OracleVariant;

/**
 * Стратегия отрисовки сцены Оракула. Быстрая стратегия полностью повторяет
 * прежнюю отрисовку, детальная добавляет процедурные Canvas-слои поверх неё.
 */
public final class OracleRenderStrategy {
    private static final OracleRenderStrategy FAST = new OracleRenderStrategy(OracleVariant.FAST);
    private static final OracleRenderStrategy DETAILED = new OracleRenderStrategy(OracleVariant.DETAILED);
    private final OracleVariant variant;

    private OracleRenderStrategy(OracleVariant variant) {
        this.variant = variant;
    }

    public static OracleRenderStrategy forVariant(OracleVariant variant) {
        Objects.requireNonNull(variant, "variant");
        return switch (variant) {
            case FAST -> FAST;
            case DETAILED -> DETAILED;
        };
    }

    public OracleVariant variant() {
        return variant;
    }

    /**
     * Учитывает ли статичный слой фона тумблер частиц: у детального варианта
     * в кешируемый слой входит статичная звёздная пыль.
     */
    public boolean staticBackdropDependsOnParticles() {
        return variant == OracleVariant.DETAILED;
    }

    public void renderStaticBackdrop(GraphicsContext graphics, double width, double height, boolean particlesEnabled) {
        OracleBackdropRenderer.renderStatic(graphics, width, height);
        if (variant == OracleVariant.DETAILED) {
            OracleDetailedBackdropRenderer.render(graphics, width, height, particlesEnabled);
        }
    }

    /**
     * Рисует фигуру и реквизит в логических координатах сцены 760x900.
     * Графический контекст уже переведён и отмасштабирован вызывающей стороной.
     */
    public void renderScene(
            GraphicsContext graphics,
            OraclePose pose,
            double sceneSeconds,
            double elapsedSeconds,
            List<Mote> motes,
            boolean particlesEnabled
    ) {
        if (variant == OracleVariant.FAST) {
            renderFastScene(graphics, pose, sceneSeconds, elapsedSeconds, motes, particlesEnabled);
        } else {
            renderDetailedScene(graphics, pose, sceneSeconds, elapsedSeconds, motes, particlesEnabled);
        }
    }

    private static void renderFastScene(
            GraphicsContext graphics,
            OraclePose pose,
            double sceneSeconds,
            double elapsedSeconds,
            List<Mote> motes,
            boolean particlesEnabled
    ) {
        graphics.save();
        graphics.translate(pose.bodyOffsetX(), pose.bodyOffsetY());
        OracleFigureRenderer.drawRobe(graphics, pose.visionEnvelope());
        OracleFigureRenderer.drawNeck(graphics);
        graphics.restore();

        OracleFigureRenderer.drawHead(
                graphics,
                pose.headOffsetX(),
                pose.headOffsetY(),
                pose.headTiltDegrees(),
                pose.blinkAmount(),
                pose.mouthOpenAmount(),
                pose.visionEnvelope(),
                sceneSeconds,
                pose.isTalking()
        );

        graphics.save();
        graphics.translate(pose.bodyOffsetX(), pose.bodyOffsetY());
        OracleFigureRenderer.drawNecklace(graphics);
        OracleFigureRenderer.drawArms(graphics, sceneSeconds, pose.visionEnvelope());
        graphics.restore();

        OraclePropsRenderer.drawTable(graphics);
        OraclePropsRenderer.drawCrystalBall(graphics, sceneSeconds, pose.visionEnvelope(), pose.visionElapsedSeconds());
        OraclePropsRenderer.drawCandles(graphics, sceneSeconds);
        if (particlesEnabled) {
            OraclePropsRenderer.drawMotes(graphics, elapsedSeconds, motes);
        }
    }

    private static void renderDetailedScene(
            GraphicsContext graphics,
            OraclePose pose,
            double sceneSeconds,
            double elapsedSeconds,
            List<Mote> motes,
            boolean particlesEnabled
    ) {
        double visionGlow = pose.visionEnvelope();
        OracleDetailedRenderer.drawAura(graphics, sceneSeconds, visionGlow);

        graphics.save();
        graphics.translate(pose.bodyOffsetX(), pose.bodyOffsetY());
        OracleFigureRenderer.drawRobe(graphics, visionGlow);
        OracleDetailedRenderer.drawRobeDetails(graphics, visionGlow);
        OracleFigureRenderer.drawNeck(graphics);
        OracleDetailedRenderer.drawNeckDetails(graphics);
        graphics.restore();

        OracleFigureRenderer.drawHead(
                graphics,
                pose.headOffsetX(),
                pose.headOffsetY(),
                pose.headTiltDegrees(),
                pose.blinkAmount(),
                pose.mouthOpenAmount(),
                pose.visionEnvelope(),
                sceneSeconds,
                pose.isTalking()
        );
        OracleDetailedRenderer.drawHeadDetails(graphics, pose, sceneSeconds);

        graphics.save();
        graphics.translate(pose.bodyOffsetX(), pose.bodyOffsetY());
        OracleFigureRenderer.drawNecklace(graphics);
        OracleDetailedRenderer.drawNecklaceDetails(graphics);
        OracleFigureRenderer.drawArms(graphics, sceneSeconds, visionGlow);
        OracleDetailedRenderer.drawArmDetails(graphics, sceneSeconds, visionGlow);
        graphics.restore();

        OraclePropsRenderer.drawTable(graphics);
        OracleDetailedRenderer.drawTableDetails(graphics);
        OraclePropsRenderer.drawCrystalBall(graphics, sceneSeconds, visionGlow, pose.visionElapsedSeconds());
        OracleDetailedRenderer.drawCrystalBallDetails(graphics, sceneSeconds, visionGlow);
        OraclePropsRenderer.drawCandles(graphics, sceneSeconds);
        OracleDetailedRenderer.drawCandleDetails(graphics, sceneSeconds);
        if (particlesEnabled) {
            OraclePropsRenderer.drawMotes(graphics, elapsedSeconds, motes);
        }
    }
}
