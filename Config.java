package pl.mimcooldown;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

public final class Config {
    public int cooldownSeconds = 60;
    public int top = 22;
    public int scalePercent = 80;
    public int sneakWindowMs = 1500;
    public int readySeconds = 3;
    public List<String> keywords = List.of("lustro", "mim");

    public static Config load() {
        Config config = new Config();
        Path file = FabricLoader.getInstance().getConfigDir().resolve("mimcooldown.properties");
        Properties p = new Properties();
        try {
            if (Files.exists(file)) {
                try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    p.load(reader);
                }
                config.cooldownSeconds = number(p, "cooldownSeconds", 60, 1, 3600);
                config.top = number(p, "top", 22, 0, 2000);
                config.scalePercent = number(p, "scalePercent", 80, 30, 300);
                config.sneakWindowMs = number(p, "sneakWindowMs", 1500, 300, 5000);
                config.readySeconds = number(p, "readySeconds", 3, 1, 60);
                config.keywords = Arrays.stream(p.getProperty("keywords", "lustro,mim").split(","))
                        .map(s -> s.trim().toLowerCase(Locale.ROOT))
                        .filter(s -> !s.isEmpty())
                        .toList();
            } else {
                p.setProperty("cooldownSeconds", "60");
                p.setProperty("top", "22");
                p.setProperty("scalePercent", "80");
                p.setProperty("sneakWindowMs", "1500");
                p.setProperty("readySeconds", "3");
                p.setProperty("keywords", "lustro,mim");
                try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                    p.store(writer, "Mim Cooldown");
                }
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("[mimcooldown] Blad pliku konfiguracji: " + e.getMessage());
        }
        return config;
    }

    private static int number(Properties p, String key, int fallback, int min, int max) {
        try {
            int value = Integer.parseInt(p.getProperty(key, "").trim());
            return Math.max(min, Math.min(max, value));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
