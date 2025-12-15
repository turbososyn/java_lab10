package logging;

import java.io.IOException;
import java.util.logging.*;

public class LoggerConfig {
    public static Logger createLogger(String name) throws IOException {
        Logger logger = Logger.getLogger(name);
        logger.setUseParentHandlers(false);

        ConsoleHandler ch = new ConsoleHandler();
        ch.setLevel(Level.WARNING);
        ch.setFormatter(new SimpleFormatter());

        FileHandler fh = new FileHandler("app.log", true);
        fh.setLevel(Level.INFO);
        fh.setFormatter(new SimpleFormatter());

        logger.addHandler(ch);
        logger.addHandler(fh);
        logger.setLevel(Level.INFO);

        return logger;
    }
}
