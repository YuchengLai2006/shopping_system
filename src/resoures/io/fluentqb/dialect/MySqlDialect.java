package io.fluentqb.dialect;

/** MySQL 方言：識別字以反引號包住。 */
public final class MySqlDialect implements DatabaseDialect {

    @Override
    public String name() {
        return "MySQL";
    }

    @Override
    public String quoteIdentifier(String segment) {
        return "`" + segment.replace("`", "``") + "`";
    }
}
