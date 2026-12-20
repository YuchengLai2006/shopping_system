package io.fluentqb.execution;

import java.sql.Connection;
import java.util.Objects;

/** 使用呼叫端自行管理的連線；框架不會關閉它，交易的 commit / rollback 與關閉都由呼叫端負責。 */
public final class ExternalConnectionProvider implements ConnectionProvider {

    private final Connection connection;

    public ExternalConnectionProvider(Connection connection) {
        this.connection = Objects.requireNonNull(connection, "connection");
    }

    @Override
    public Connection acquire() {
        return connection;
    }

    @Override
    public void release(Connection connection) {
        // 連線由外部管理，刻意不關閉
    }
}
