package org.fxstudy.oraclefx.logic.service.logging;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Статический фасад приложения над {@link LoggingService}: сервисы и
 * контроллеры пишут в него без прямых зависимостей от UI/Preferences, а запуск
 * и тесты/UI-smoke могут подменить и восстановить файловый sink.
 */
public final class AppLog {
    public static final String COMPONENT_APP = "app";
    public static final String COMPONENT_STARTUP = "startup";
    public static final String COMPONENT_SETTINGS = "settings";
    public static final String COMPONENT_READING = "reading";
    public static final String COMPONENT_HISTORY = "history";
    public static final String COMPONENT_EXPORT = "export";
    public static final String COMPONENT_CONTENT = "content";
    public static final String COMPONENT_UNCAUGHT = "uncaught";
    private static final Object LOCK = new Object();
    private static final AtomicReference<LoggingService> CURRENT = new AtomicReference<>();

    private AppLog() {
    }

    /**
     * Инициализирует логирование путём по умолчанию (с учётом override
     * {@value LoggingService#FILE_OVERRIDE_PROPERTY}); повторный вызов ничего не
     * меняет, пока сервис не подменён.
     */
    public static void initialize() {
        synchronized (LOCK) {
            if (CURRENT.get() == null) {
                CURRENT.set(LoggingService.applicationDefaults());
            }
        }
    }

    /**
     * Устанавливает сервис логирования и возвращает предыдущий (может быть
     * {@code null}) для последующего восстановления.
     */
    public static LoggingService install(LoggingService service) {
        synchronized (LOCK) {
            return CURRENT.getAndSet(service);
        }
    }

    public static LoggingService current() {
        return CURRENT.get();
    }

    public static void info(String component, String message) {
        LoggingService service = CURRENT.get();
        if (service != null) {
            service.info(component, message);
        }
    }

    public static void warn(String component, String message) {
        LoggingService service = CURRENT.get();
        if (service != null) {
            service.warn(component, message);
        }
    }

    public static void warn(String component, String message, Throwable error) {
        LoggingService service = CURRENT.get();
        if (service != null) {
            service.warn(component, message, error);
        }
    }

    public static void warnRedacted(String component, String message, Throwable error) {
        LoggingService service = CURRENT.get();
        if (service != null) {
            service.warnRedacted(component, message, error);
        }
    }

    public static void error(String component, String message) {
        LoggingService service = CURRENT.get();
        if (service != null) {
            service.error(component, message);
        }
    }

    public static void error(String component, String message, Throwable error) {
        LoggingService service = CURRENT.get();
        if (service != null) {
            service.error(component, message, error);
        }
    }

    public static void errorRedacted(String component, String message, Throwable error) {
        LoggingService service = CURRENT.get();
        if (service != null) {
            service.errorRedacted(component, message, error);
        }
    }

    public static void logUncaught(Thread thread, Throwable error) {
        LoggingService service = CURRENT.get();
        if (service == null) {
            return;
        }
        String threadName = thread == null ? "unknown" : thread.getName();
        if (error == null) {
            service.errorRedacted(COMPONENT_UNCAUGHT, "Uncaught exception in thread " + threadName, new Throwable());
        } else {
            service.errorRedacted(COMPONENT_UNCAUGHT, "Uncaught exception in thread " + threadName, error);
        }
    }
}
