package org.fxstudy.oraclefx.launcher;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import org.fxstudy.oraclefx.logic.service.content.TarotCatalog;
import org.fxstudy.oraclefx.logic.service.content.YesNoContentRepository;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryEntry;
import org.fxstudy.oraclefx.logic.service.history.ReadingHistoryService;
import org.fxstudy.oraclefx.logic.service.i18n.Messages;
import org.fxstudy.oraclefx.logic.service.settings.GraphicsSettingsPreferences;
import org.fxstudy.oraclefx.logic.service.settings.InterfaceLanguagePreferences;
import org.fxstudy.oraclefx.ui.OracleView;
import org.fxstudy.oraclefx.ui.internal.AppCursors;
import org.fxstudy.oraclefx.ui.internal.CardImageCache;
import org.fxstudy.oraclefx.ui.internal.CardSceneLayout;
import org.fxstudy.oraclefx.ui.internal.art.CardFaceAssetCache;
import org.fxstudy.oraclefx.ui.internal.art.CardFonts;

/**
 * Реальная подготовка запуска: каждый этап читает настройки и язык, прогревает
 * каталоги и историю, готовит шрифты/курсоры, кеши карт и статический слой
 * выбранного варианта Оракула. Тяжёлые загрузки идут вне FX-потока, а
 * JavaFX-узлы и Canvas подготавливаются на FX-потоке.
 */
final class StartupPreparation {
    private final StartupContext context;
    private final FxThreadRunner fxRunner;
    private final double viewWidth;
    private final double viewHeight;
    private final Supplier<YesNoContentRepository> contentRepositoryFactory;

    StartupPreparation(StartupContext context, FxThreadRunner fxRunner, double viewWidth, double viewHeight) {
        this(context, fxRunner, viewWidth, viewHeight, YesNoContentRepository::applicationDefaults);
    }

    StartupPreparation(
            StartupContext context,
            FxThreadRunner fxRunner,
            double viewWidth,
            double viewHeight,
            Supplier<YesNoContentRepository> contentRepositoryFactory
    ) {
        this.context = Objects.requireNonNull(context, "context");
        this.fxRunner = Objects.requireNonNull(fxRunner, "fxRunner");
        this.viewWidth = viewWidth;
        this.viewHeight = viewHeight;
        this.contentRepositoryFactory = Objects.requireNonNull(contentRepositoryFactory, "contentRepositoryFactory");
    }

    /**
     * Шаги конвейера в объявленном порядке этапов {@link StartupStage}.
     */
    List<StartupPipeline.Step> steps() {
        List<StartupPipeline.Step> steps = new ArrayList<>(StartupStage.orderedStages().size());
        for (StartupStage stage : StartupStage.orderedStages()) {
            steps.add(new StartupPipeline.Step(stage, taskFor(stage)));
        }
        return List.copyOf(steps);
    }

    private StartupPipeline.Task taskFor(StartupStage stage) {
        return switch (stage) {
            case SETTINGS_AND_LANGUAGE -> this::loadSettingsAndLanguage;
            case CONTENT_CATALOGS -> this::warmContentCatalogs;
            case READING_HISTORY -> this::warmReadingHistory;
            case FONTS_AND_CURSORS -> this::warmFontsAndCursors;
            case CARD_CACHES -> this::warmCardCaches;
            case ORACLE_STATIC_LAYERS -> this::warmOracleStaticLayers;
        };
    }

    private void loadSettingsAndLanguage() {
        context.setLanguage(InterfaceLanguagePreferences.applicationDefaults().load());
        context.setGraphicsSettings(GraphicsSettingsPreferences.applicationDefaults().load());
    }

    private void warmContentCatalogs() {
        YesNoContentRepository contentRepository = contentRepositoryFactory.get();
        context.setYesNoContentRepository(contentRepository);
        var language = context.language();
        TarotCatalog.standard(language);
        contentRepository.content(language);
        context.setMessages(new Messages(language));
    }

    private void warmReadingHistory() {
        ReadingHistoryService historyService = ReadingHistoryService.applicationDefaults();
        context.setHistoryService(historyService);
        List<ReadingHistoryEntry> entries = historyService.entries();
        if (!entries.isEmpty()) {
            context.setHistoryCardIds(entries.getFirst().cardIds());
        }
    }

    private void warmFontsAndCursors() throws Exception {
        fxRunner.run(() -> {
            context.setCardFontFamily(CardFonts.CARD_FONT_FAMILY);
            AppCursors.defaultCursor();
            AppCursors.interactiveCursor();
            context.ensureIcons();
        });
    }

    private void warmCardCaches() throws Exception {
        CardFaceAssetCache.warmUp(context.historyCardIds());
        fxRunner.run(() -> {
            CardImageCache cardImageCache = new CardImageCache();
            cardImageCache.warmUp(context.language(), new CardSceneLayout(viewWidth, viewHeight));
        });
    }

    private void warmOracleStaticLayers() throws Exception {
        var graphicsSettings = context.graphicsSettings();
        fxRunner.run(() -> OracleView.warmUpStaticLayer(
                graphicsSettings.oracleVariant(),
                viewWidth,
                viewHeight,
                graphicsSettings.particlesEnabled()
        ));
    }
}
