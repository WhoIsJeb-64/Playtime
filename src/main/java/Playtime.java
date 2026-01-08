import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Properties;
import java.util.logging.Logger;

public class Playtime extends Plugin {
    static final PlaytimeListener listener = new PlaytimeListener();
    private Logger log;
    private String name = "Playtime";
    private String version = "0.1";
    private String author = "WhoIsJeb";

    public static PropertiesFile playtimesFile;
    public static Properties loadedPlaytimes;
    public static HashMap<String, Long> sessionStarts;
    public static HashMap<String, Long> sessionLengths;

    public void enable() {
        log = Logger.getLogger("Minecraft");
        log.info(name + " " + version + " enabled");
    }

    public void disable() {
        log = Logger.getLogger("Minecraft");
        log.info(name + " " + version + " disabled");
    }

    public void initialize() {
        log = Logger.getLogger("Minecraft");
        log.info(name + " " + version + " initialized");
        playtimesFile = new PropertiesFile("playtimes.properties");
        try {
            loadPlaytimes();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        sessionStarts = new HashMap<>();
        sessionLengths = new HashMap<>();

        etc.getLoader().addListener(PluginLoader.Hook.COMMAND, listener, this, PluginListener.Priority.MEDIUM);
        etc.getLoader().addListener(PluginLoader.Hook.SERVERCOMMAND, listener, this, PluginListener.Priority.MEDIUM);
        etc.getLoader().addListener(PluginLoader.Hook.LOGIN, listener, this, PluginListener.Priority.MEDIUM);
        etc.getLoader().addListener(PluginLoader.Hook.DISCONNECT, listener, this, PluginListener.Priority.MEDIUM);
        etc.getInstance().addCommand("/playtime", "Displays the user's or specified player's playtime.");
    }

    private void loadPlaytimes() throws IOException {
        loadedPlaytimes = new Properties();
        loadedPlaytimes.load(new FileInputStream("playtimes.properties"));
    }
}