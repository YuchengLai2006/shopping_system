package io.fluentqb.execution;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * 連線生命週期：執行器每次操作都呼叫 acquire 取得連線，結束後（包含失敗時）必定呼叫 release。
 * 連線池實作在 release 時歸還連線；外部管理的連線（例如交易中）則在 release 時什麼都不做。
 */
public interface ConnectionProvider {

    Connection acquire() throws SQLException;

    void release(Connection connection) throws SQLException;
}
