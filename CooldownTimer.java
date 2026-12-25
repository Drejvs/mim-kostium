package pl.mimcooldown;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Logika licznika, bez zależności od Minecrafta. */
public final class CooldownTimer {
    private static final Pattern SECONDS =
            Pattern.compile("(\\d{1,3})(?:[.,]\\d+)?\\s*(?:s|sek|sekund|sekundy|sekunde|sekundę)(?!\\p{L})");

    private long endNanos;
    private boolean running;
    private boolean started;

    public void start(int seconds) {
        endNanos = System.nanoTime() + seconds * 1_000_000_000L;
        running = true;
        started = true;
    }

    public void reset() {
        running = false;
        started = false;
    }

    /** Pozostałe sekundy (zaokrąglone w górę); 0 = gotowe. */
    public int remaining() {
        if (!running) return 0;
        long left = endNanos - System.nanoTime();
        if (left <= 0) {
            running = false;
            return 0;
        }
        return (int) ((left + 999_999_999L) / 1_000_000_000L);
    }

    /** Czy odliczanie skończyło się nie dawniej niż podaną liczbę sekund temu. */
    public boolean justFinished(int seconds) {
        if (!started) return false;
        long since = System.nanoTime() - endNanos;
        return since >= 0 && since < seconds * 1_000_000_000L;
    }

    /** Zwraca sekundy z komunikatu serwera albo -1, gdy komunikat nie dotyczy Mima. */
    public static int parse(String message, List<String> keywords) {
        String text = message.replaceAll("§.", "").toLowerCase(Locale.ROOT);
        for (String keyword : keywords) {
            int at = text.indexOf(keyword);
            if (at < 0) continue;
            // czas szukany po słowie kluczowym, żeby nie złapać innego cooldownu z tego samego paska
            Matcher m = SECONDS.matcher(text);
            if (m.find(at)) return Integer.parseInt(m.group(1));
        }
        return -1;
    }
}
