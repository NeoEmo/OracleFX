package org.fxstudy.oraclefx.logic.service;

/**
 * Внешние ссылки меню настроек: репозиторий проекта, Telegram и email автора.
 */
public enum ExternalLink {
    GITHUB("github", "https://github.com/NeoEmo/OracleFX"),
    TELEGRAM("telegram", "https://t.me/ImLunev"),
    EMAIL("email", "mailto:ochenash14@gmail.com"),;
    private final String code;
    private final String url;

    ExternalLink(String code, String url) {
        this.code = code;
        this.url = url;
    }

    public String code() {
        return code;
    }

    public String url() {
        return url;
    }
}
