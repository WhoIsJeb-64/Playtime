import java.io.*;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

public class PlaytimeListener extends PluginListener {
    private static final Logger log = Logger.getLogger("Minecraft");

    public boolean onCommand(Player player, String[] split) {
        if ((split[0].equalsIgnoreCase("/playtime") || split[0].equalsIgnoreCase("/pt"))
                && player.canUseCommand("/playtime")) {
            String subject;
            if (split.length < 2) {
                subject = player.getName();
            } else {
                subject = split[1];
            }

            if (Playtime.loadedPlaytimes.containsKey(subject)) {
                if (subject.equals(player.getName()) || etc.getServer().getPlayer(subject).isConnected()) {
                    try {
                        updatePlaytime(subject);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
                long playtimeRaw = Long.parseLong(Playtime.loadedPlaytimes.getProperty(subject));
                String playtime = formatPlaytime(playtimeRaw);
                player.sendMessage("§9" + subject + "'s playtime:§3 " + playtime);
            } else {
                player.sendMessage("§cFailed to retrieve " + subject + "§c's playtime!");
            }
            return true;
        }
        if ((split[0].equalsIgnoreCase("/playtimetop") || split[0].equalsIgnoreCase("/ptt"))
                && player.canUseCommand("/playtimetop")) {
            Map<Long, String> map = topPlaytimes(Playtime.loadedPlaytimes).descendingMap();
            player.sendMessage("§6===== Top Playtimes: =====");
            int rank = 1;
            for (Map.Entry<Long, String> entry : map.entrySet()) {
                if (etc.getServer().getPlayer(entry.getValue()) != null) {
                    if (etc.getServer().getPlayer(entry.getValue()).isConnected()) {
                        try {
                            updatePlaytime(entry.getValue());
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
                player.sendMessage(rank + ": §9" + entry.getValue() + ":§3 " + formatPlaytime(entry.getKey()));
                if (rank >= 10) {
                    break;
                }
                rank++;
            }
            return true;
        }
        return false;
    }

    public boolean onConsoleCommand(String[] split) {
        if (split[0].equalsIgnoreCase("playtime") || split[0].equalsIgnoreCase("pt")) {
            String subject;
            if (split.length < 2) {
                log.info("A player must be specified if command is run from console!");
                return true;
            } else {
                subject = split[1];
            }
            if (etc.getServer().getPlayer(subject) == null) {
                log.info("Invalid Player!");
                return true;
            }
            if (Playtime.loadedPlaytimes.containsKey(subject)) {
                if (etc.getServer().getPlayer(subject).isConnected()) {
                    try {
                        updatePlaytime(subject);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }
                long playtimeRaw = Long.parseLong(Playtime.loadedPlaytimes.getProperty(subject));
                String playtime = formatPlaytime(playtimeRaw);
                log.info(subject + "'s playtime: " + playtime);
            } else {
                log.info("Failed to retrieve " + subject + "'s playtime!");
            }
        }
        return true;
    }

    private TreeMap<Long, String> topPlaytimes(Properties loadedPlaytimes) {
        //Swap keys and values of the loaded playtimes to have it sorted by playtimes
        Properties flippedPlaytimes = new Properties();
        for (Map.Entry<Object, Object> entry: loadedPlaytimes.entrySet()) {
            flippedPlaytimes.put(entry.getValue(), entry.getKey());
        }
        TreeMap<Long, String> playtimesTreeMap = flippedPlaytimes.entrySet().stream()
                .filter(entry -> entry.getKey() instanceof String && entry.getValue() instanceof String)
                .map(entry -> new AbstractMap.SimpleEntry<>(
                        Long.parseLong((String) entry.getKey()),
                        (String) entry.getValue()
                ))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (oldVal, newVal) -> newVal,
                        TreeMap::new
                ));
        return new TreeMap<>(playtimesTreeMap);
    }

    private String formatPlaytime(Long raw) {
        long minutes = (raw / (1000 * 60)) % 60;
        long hours = (raw / (1000 * 60 * 60));

        return String.format("%02dh %02dm", hours, minutes);
    }

    private void savePlaytimes(Properties loadedPlayers) throws IOException {
        loadedPlayers.store(new FileWriter("playtimes.properties"), "Playtimes Properties File");
    }

    public void onLogin(Player player) {
        String name = player.getName();
        if (!Playtime.loadedPlaytimes.containsKey(name)) {
            Playtime.loadedPlaytimes.put(name, String.valueOf(0L));
            try {
                savePlaytimes(Playtime.loadedPlaytimes);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            log.info("Playtime: Created entry for " + name + "!");
        } else {
            log.info("Playtime: Loaded " + name + "'s playtime successfully!");
        }
        Playtime.sessionStarts.put(name, System.currentTimeMillis());
        Playtime.sessionLengths.put(name, 0L);
    }

    public void onDisconnect(Player player) {
        String name = player.getName();
        if (Playtime.loadedPlaytimes.containsKey(name)) {
            try {
                updatePlaytime(name);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            log.info("Playtime: " + name + "disconnected but was never loaded!");
        }
    }

    private void updatePlaytime(String name) throws IOException {
        long sessionLength;
        long sessionStart = Playtime.sessionStarts.get(name);
        Long playtime = new Long(Playtime.loadedPlaytimes.getProperty(name));

        sessionLength = System.currentTimeMillis() - sessionStart;
        playtime = playtime + sessionLength;
        Playtime.loadedPlaytimes.replace(name, String.valueOf(playtime));

        savePlaytimes(Playtime.loadedPlaytimes);
        Playtime.sessionStarts.put(name, System.currentTimeMillis());
        Playtime.sessionLengths.put(name, 0L);
    }
}
