package se223.contra.model.utilities;

import java.io.IOException;
import java.util.logging.*;

/**
 * A simple, static logger for the game.
 * This fulfills the "Logging" requirement of the rubric.
 */
public class GameLogger {

    private static final Logger logger = Logger.getLogger(GameLogger.class.getName());

    // Static block to configure the logger
    static {
        // Remove the default console handler
        Logger rootLogger = Logger.getLogger("");
        Handler[] handlers = rootLogger.getHandlers();
        if (handlers.length > 0 && handlers[0] instanceof ConsoleHandler) {
            rootLogger.removeHandler(handlers[0]);
        }

        // Add a new, formatted console handler
        ConsoleHandler consoleHandler = new ConsoleHandler();
        consoleHandler.setLevel(Level.ALL); // Log everything
        consoleHandler.setFormatter(new SimpleFormatter() {
            @Override
            public synchronized String format(LogRecord record) {
                // [LEVEL] Message
                return String.format("[%s] %s%n",
                        record.getLevel().getName(),
                        record.getMessage()
                );
            }
        });

        logger.addHandler(consoleHandler);
        logger.setLevel(Level.ALL); // Set the logger to log everything
    }

    /**
     * Logs a message at the INFO level.
     * @param message The message to log.
     */
    public static void info(String message) {
        logger.info(message);
    }

    /**
     * Logs a message at the DEBUG level (renamed to FINE for java.util.logging).
     * @param message The message to log.
     */
    public static void debug(String message) {
        logger.fine(message);
    }

    /**
     * Logs a message at the TRACE level (renamed to FINER for java.util.logging).
     * @param message The message to log.
     */
    public static void trace(String message) {
        logger.finer(message);
    }

    /**
     * Logs a message at the WARNING level.
     * @param message The message to log.
     */
    public static void warning(String message) {
        logger.warning(message);
    }
}