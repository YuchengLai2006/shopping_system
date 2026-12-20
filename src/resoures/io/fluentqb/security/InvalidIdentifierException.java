package io.fluentqb.security;

/** 識別字（表名、欄位名）未通過識別字政策時丟出。 */
public class InvalidIdentifierException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public InvalidIdentifierException(String message) {
        super(message);
    }
}
