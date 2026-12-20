package utils;

public class Logger {
    public enum Level {
        TRACE(0),
        DEBUG(1),
        INFO(2),
        WARN(3),
        ERROR(4);

        // final讓新的Level被創建後該物件本身的等級不可被修改
        private final int priority;

        Level(int priority) {
            this.priority = priority;
        }
    }

    // 預設 Log 等級
    private static Level currentLevel = Level.INFO;

    // 設定 Log 等級
    public static void setLevel(Level level) {
        if (level != null) {
            currentLevel = level;
        }
    }

    // 判斷是否需要輸出
    private static boolean isEnabled(Level level) {
        return level.priority >= currentLevel.priority;
    }

    // Log 輸出核心
    private static void log(Level level, String message) {

        if (!isEnabled(level)) {
            return;
        }

        String output = String.format(
                "[%s] %s",
                level.name(),
                message
        );

        if (level == Level.ERROR || level == Level.WARN) {
            System.err.println(output);
        } else {
            System.out.println(output);
        }
    }

    public static void trace(String message) {
        log(Level.TRACE, message);
    }

    public static void debug(String message) {
        log(Level.DEBUG, message);
    }

    public static void info(String message) {
        log(Level.INFO, message);
    }

    public static void warn(String message) {
        log(Level.WARN, message);
    }

    public static void error(String message) {
        log(Level.ERROR, message);
    }
}
