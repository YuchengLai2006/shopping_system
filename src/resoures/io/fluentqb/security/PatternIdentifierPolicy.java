package io.fluentqb.security;

/**
 * 預設識別字政策：以逐字元檢查（不使用正規表示式）。
 * 規則：最多 3 段（schema.table.column）以 '.' 分隔；每段以 ASCII 字母或底線開頭，
 * 其後只能是 ASCII 字母、數字、底線或 '$'；整體長度上限 128。
 */
public final class PatternIdentifierPolicy implements IdentifierPolicy {

    private static final int MAX_LENGTH = 128;
    private static final int MAX_SEGMENTS = 3;
    private static final IdentifierPolicy STANDARD = new PatternIdentifierPolicy();

    public static IdentifierPolicy standard() {
        return STANDARD;
    }

    @Override
    public String validate(String identifier) {
        if (identifier == null) {
            throw new InvalidIdentifierException("identifier must not be null");
        }
        if (identifier.isEmpty()) {
            throw new InvalidIdentifierException("identifier must not be empty");
        }
        if (identifier.length() > MAX_LENGTH) {
            throw new InvalidIdentifierException("identifier is longer than " + MAX_LENGTH + " characters");
        }
        int segments = 1;
        boolean segmentStart = true;
        for (int i = 0; i < identifier.length(); i++) {
            char c = identifier.charAt(i);
            if (c == '.') {
                if (segmentStart) {
                    throw reject(identifier, "empty segment");
                }
                if (++segments > MAX_SEGMENTS) {
                    throw reject(identifier, "more than " + MAX_SEGMENTS + " segments");
                }
                segmentStart = true;
            } else if (segmentStart) {
                if (!isStart(c)) {
                    throw reject(identifier, "segment must start with a letter or '_'");
                }
                segmentStart = false;
            } else if (!isPart(c)) {
                throw reject(identifier, "illegal character");
            }
        }
        if (segmentStart) {
            throw reject(identifier, "trailing '.'");
        }
        return identifier;
    }

    private static boolean isStart(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_';
    }

    private static boolean isPart(char c) {
        return isStart(c) || (c >= '0' && c <= '9') || c == '$';
    }

    /** 錯誤訊息只帶有限長度且去除不可見字元的預覽，避免把整段惡意輸入寫進日誌。 */
    private static InvalidIdentifierException reject(String identifier, String reason) {
        StringBuilder preview = new StringBuilder();
        for (int i = 0; i < identifier.length() && preview.length() < 32; i++) {
            char c = identifier.charAt(i);
            preview.append(c >= 0x20 && c < 0x7f ? c : '?');
        }
        return new InvalidIdentifierException("Invalid identifier [" + preview + "]: " + reason);
    }
}
