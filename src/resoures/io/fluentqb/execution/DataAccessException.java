package io.fluentqb.execution;

import java.sql.SQLException;

/**
 * 資料存取失敗。訊息只含 SQL 字串（不含參數值）、SQLState 與廠商錯誤碼。
 * 取得連線失敗時不附帶原始 SQLException，避免驅動程式把連線字串或密碼帶進訊息或堆疊。
 */
public class DataAccessException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String sqlState;
    private final int vendorCode;

    private DataAccessException(String message, SQLException source, Throwable cause) {
        super(message, cause);
        this.sqlState = source.getSQLState();
        this.vendorCode = source.getErrorCode();
    }

    public static DataAccessException connectionFailure(SQLException source) {
        return new DataAccessException("Failed to acquire database connection ("
                + describe(source) + ")", source, null);
    }

    public static DataAccessException executionFailure(String sql, SQLException source) {
        return new DataAccessException("Failed to execute SQL [" + sql + "] ("
                + describe(source) + ")", source, source);
    }

    private static String describe(SQLException e) {
        return "SQLState=" + e.getSQLState() + ", vendorCode=" + e.getErrorCode();
    }

    public String getSqlState() {
        return sqlState;
    }

    public int getVendorCode() {
        return vendorCode;
    }
}
