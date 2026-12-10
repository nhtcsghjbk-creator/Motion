package dev.snapshift;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import org.slf4j.LoggerFactory;

public final class Settings {
    public enum Draw {
        SNAP("Snap", "Quick lift with a tiny kick."),
        FLICK("Flick", "Rolls in from the outside edge."),
        SLIDE("Slide", "Glides up from the bottom."),
        POP("Pop", "Pushes forward, then settles back."),
        VANILLA("Vanilla", "Original Minecraft draw.");
        public final String label, hint;
        Draw(String label, String hint) { this.label = label; this.hint = hint; }
    }
    public enum Swing {
        JAB("Jab", "Straight forward with a quick recoil."),
        CLEAVE("Cleave", "A heavy diagonal cut."),
        HOOK("Hook", "Sweeps in from the side."),
        VANILLA("Vanilla", "Original Minecraft swing.");
        public final String label, hint;
        Swing(String label, String hint) { this.label = label; this.hint = hint; }
    }
    private static final Draw[] DRAWS = Draw.values();
    private static final Swing[] SWINGS = Swing.values();
    public static Draw draw = Draw.SNAP;
    public static Swing swing = Swing.JAB;
    public static int power = 100;
    public static boolean enabled = true;
    // Slider values are normalized to 0..100; 50 is neutral.
    public static int handX = 50, handY = 50, handZ = 50;
    public static int handPitch = 50, handYaw = 50, handRoll = 50;
    private static Path path;
    private Settings() {}
    public static void load() {
        path = FabricLoader.getInstance().getConfigDir().resolve("snapshift.properties");
        if (!Files.isRegularFile(path)) return;
        try (var stream = Files.newInputStream(path)) {
            Properties p = new Properties();
            p.load(stream);
            draw = read(Draw.class, p.getProperty("draw"), Draw.SNAP);
            swing = read(Swing.class, p.getProperty("swing"), Swing.JAB);
            enabled = !"false".equalsIgnoreCase(p.getProperty("enabled"));
            handX = readRange(p, "hand_x", 50);
            handY = readRange(p, "hand_y", 50);
            handZ = readRange(p, "hand_z", 50);
            handPitch = readRange(p, "hand_pitch", 50);
            handYaw = readRange(p, "hand_yaw", 50);
            handRoll = readRange(p, "hand_roll", 50);
            try { power = Math.clamp(Integer.parseInt(p.getProperty("intensity", "100")), 25, 125); }
            catch (NumberFormatException ignored) { power = 100; }
        } catch (IOException | IllegalArgumentException ex) {
            LoggerFactory.getLogger("More Motion").warn("Could not read settings", ex);
        }
    }
    private static int readRange(Properties p, String key, int fallback) {
        try { return Math.clamp(Integer.parseInt(p.getProperty(key, Integer.toString(fallback))), 0, 100); }
        catch (NumberFormatException ignored) { return fallback; }
    }
    private static <E extends Enum<E>> E read(Class<E> type, String value, E fallback) {
        if (value == null) return fallback;
        try { return Enum.valueOf(type, value); } catch (IllegalArgumentException ex) { return fallback; }
    }
    public static void save() {
        if (path == null) return;
        Path temp = path.resolveSibling("snapshift.properties.tmp");
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(temp, "draw=" + draw.name() + "\nswing=" + swing.name() + "\nintensity=" + power + "\nenabled=" + enabled
                + "\nhand_x=" + handX + "\nhand_y=" + handY + "\nhand_z=" + handZ
                + "\nhand_pitch=" + handPitch + "\nhand_yaw=" + handYaw + "\nhand_roll=" + handRoll + "\n");
            try { Files.move(temp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING); }
            catch (java.nio.file.AtomicMoveNotSupportedException ignored) { Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING); }
        } catch (IOException | SecurityException ex) {
            LoggerFactory.getLogger("More Motion").warn("Could not save settings", ex);
        }
    }
    public static void cycleDraw() { draw = DRAWS[(draw.ordinal() + 1) % DRAWS.length]; }
    public static void cycleSwing() { swing = SWINGS[(swing.ordinal() + 1) % SWINGS.length]; }
    public static void cyclePower() { power = power >= 125 ? 25 : Math.min(125, power + 25); }
    public static void reset() { draw = Draw.SNAP; swing = Swing.JAB; power = 100; enabled = true; resetHand(); }
    public static void resetHand() { handX = handY = handZ = handPitch = handYaw = handRoll = 50; save(); }
}
