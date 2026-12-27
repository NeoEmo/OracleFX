package org.fxstudy.oraclefx.engine.pipe;

/**
 * Наборы ассетов, которые умеет генерировать единый пайплайн.
 */
enum AssetKind {
    PREVIEW("preview"),
    CURSORS("cursors"),
    MOCKUPS("mockups"),;
    private final String cliName;

    AssetKind(String cliName) {
        this.cliName = cliName;
    }

    String cliName() {
        return cliName;
    }

    static AssetKind fromCliName(String value) {
        for (AssetKind kind : values()) {
            if (kind.cliName.equals(value)) {
                return kind;
            }
        }
        return null;
    }
}
