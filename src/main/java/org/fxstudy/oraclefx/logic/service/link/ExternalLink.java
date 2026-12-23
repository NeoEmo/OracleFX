package org.fxstudy.oraclefx.logic.service.link;

/**
 * Внешние ссылки меню настроек: репозиторий проекта, Telegram и email автора.
 */
public enum ExternalLink {
    GITHUB("github", "https://github.com/NeoEmo/OracleFX", "link.github"),
    TELEGRAM("telegram", "https://t.me/ImLunev", "link.telegram"),
    EMAIL("email", "mailto:ochenash14@gmail.com", "link.email"),;
    private final String code;
    private final String url;
    private final String messageKey;

    ExternalLink(String code, String url, String messageKey) {
        this.code = code;
        this.url = url;
        this.messageKey = messageKey;
    }

    public String code() {
        return code;
    }

    public String url() {
        return url;
    }

    public String messageKey() {
        return messageKey;
    }
}
