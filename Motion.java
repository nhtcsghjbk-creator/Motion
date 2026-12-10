package dev.snapshift;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import org.joml.Quaternionf;

public final class Motion {
    private static final float DEG = (float)(Math.PI / 180.0);
    private static final Quaternionf ROT = new Quaternionf(); // render thread only
    private Motion() {}
    private static void pose(MatrixStack m, float x, float y, float z, float pitch, float yaw, float roll) {
        m.translate(x, y, z);
        if (pitch != 0 || yaw != 0 || roll != 0) m.multiply(ROT.rotationXYZ(pitch * DEG, yaw * DEG, roll * DEG));
    }
    private static float smooth(float x) { return x*x*(3-2*x); }
    private static float phase(float x) { return Math.clamp(x, 0f, 1f); }
    private static float pulse(float t, float peak) { return t < peak ? smooth(t / peak) : 1 - smooth((t - peak) / (1 - peak)); }
    private static boolean isTool(ItemStack stack) {
        return !stack.isEmpty() && (stack.isIn(ItemTags.PICKAXES) || stack.isIn(ItemTags.AXES)
            || stack.isIn(ItemTags.HOES) || stack.isIn(ItemTags.SHOVELS));
    }

    // Return true if we supplied the full equip transform; caller skips vanilla.
    public static boolean draw(MatrixStack m, float side, float equip, ItemStack stack) {
        if (!Settings.enabled || Settings.draw == Settings.Draw.VANILLA) return false;
        m.translate(side*.56f, -.52f, -.72f);
        if (equip <= 0f) return true;
        float e = phase(equip), k = Settings.power * .01f;
        float drop = e*e*k, bump = 4*e*(1-e)*k;
        switch (Settings.draw) {
            case SNAP -> pose(m, .07f*side*drop, -.66f*drop+.034f*bump, .14f*drop, 29*drop-6*bump, 9*side*drop, 8*side*drop);
            case FLICK -> pose(m, side*(.40f*drop+.04f*bump), -.49f*drop, .16f*drop, 9*drop, -22*side*drop, side*(76*drop-8*bump));
            case SLIDE -> pose(m, -.22f*side*smooth(e)*k, -.75f*smooth(e)*k, .06f*drop, 5*drop, 0, 0);
            case POP -> pose(m, -.08f*side*drop, -.60f*drop, .29f*drop-.17f*bump, -24*drop+7*bump, 0, -12*side*drop);
            default -> { }
        }
        // Original item-specific settle accents. These are deliberately additive to
        // the selected global pull-out style, so the UI preset remains consistent.
        if (stack != null && !stack.isEmpty()) {
            if (stack.isOf(Items.MACE)) pose(m, 0, -.07f*drop, -.09f*drop, 13*drop, 0, 0);
            else if (stack.isOf(Items.TOTEM_OF_UNDYING)) pose(m, 0, .045f*bump, -.08f*bump, -9*bump, 0, 0);
            else if (stack.isOf(Items.SHIELD)) pose(m, -.035f*side*drop, 0, -.035f*drop, 0, -8*side*drop, 0);
            else if (isTool(stack)) pose(m, 0, -.025f*drop, 0, 5*drop, 0, 0);
            else if (stack.isIn(ItemTags.SWORDS)) pose(m, 0, 0, -.025f*bump, -5*bump, 0, 3*side*bump);
        }
        return true;
    }

    public static boolean swing(MatrixStack m, float side, float progress, ItemStack stack) {
        if (!Settings.enabled || Settings.swing == Settings.Swing.VANILLA) return false;
        if (progress <= 0 || progress >= 1) return true;
        float k = Settings.power*.01f;
        // A fast, weighty downswing with a short recovery, designed for mining tools.
        if (isTool(stack)) {
            float t = phase(progress);
            float drive = t < .30f ? smooth(t/.30f) : 1f - smooth((t-.30f)/.70f);
            float recover = t <= .30f ? 0f : smooth(phase((t-.30f)/.24f));
            pose(m, side*(.08f*drive-.035f*recover), .08f*drive-.045f*recover,
                -.30f*drive+.055f*recover, 34f*drive-12f*recover,
                side*(-12f*drive+5f*recover), side*(18f*drive-7f*recover));
            return true;
        }
        if (stack.isOf(Items.MACE)) {
            float hit = pulse(progress, .36f)*k;
            pose(m, -.035f*side*hit, .12f*hit, -.43f*hit, 42f*hit, -7f*side*hit, 9f*side*hit);
            return true;
        }
        if (stack.isIn(ItemTags.SWORDS) || stack.isOf(Items.TRIDENT)) {
            float cut = pulse(progress, .23f)*k;
            pose(m, side*(.19f*cut), .06f*cut, -.31f*cut, 23f*cut, -18f*side*cut, 28f*side*cut);
            return true;
        }
        if (stack.isOf(Items.SHIELD)) {
            float brace = pulse(progress, .32f)*k;
            pose(m, -.08f*side*brace, .08f*brace, -.18f*brace, 17f*brace, 10f*side*brace, 0);
            return true;
        }
        switch (Settings.swing) {
            case JAB -> {
                float a = pulse(progress, .27f)*k, b = pulse(progress, .67f)*k;
                pose(m, side*(-.09f*a+.028f*b), .055f*a-.065f*b, -.36f*a+.07f*b, -26*a+8*b, -13*side*a, -8*side*a);
            }
            case CLEAVE -> {
                float a = pulse(progress,.18f)*k, b = pulse(progress,.47f)*k;
                pose(m, side*(.23f*a-.34f*b), .24f*a-.12f*b, .08f*a-.17f*b, 29*a-41*b, side*(19*a-30*b), side*(27*a-48*b));
            }
            case HOOK -> {
                float a = pulse(progress,.20f)*k, b = pulse(progress,.52f)*k;
                pose(m, side*(.30f*a-.27f*b), -.10f*a+.09f*b, -.06f*a-.14f*b, -14*b, side*(37*a-43*b), side*(15*a-23*b));
            }
            default -> { }
        }
        return true;
    }

    public static void editor(MatrixStack m, float side) {
        float x = (Settings.handX - 50) * .004f;
        float y = (Settings.handY - 50) * .004f;
        float z = (Settings.handZ - 50) * .004f;
        float pitch = (Settings.handPitch - 50) * .6f;
        float yaw = (Settings.handYaw - 50) * .6f;
        float roll = (Settings.handRoll - 50) * .6f;
        pose(m, x*side, y, z, pitch, yaw*side, roll*side);
    }

    public static void bare(MatrixStack m, float side, float equip, float swing) {
        if (!Settings.enabled) return;
        float k = Settings.power*.01f;
        if (Settings.draw != Settings.Draw.VANILLA && equip > 0) {
            float e = phase(equip), b = 4*e*(1-e)*k;
            switch (Settings.draw) {
                case FLICK -> pose(m, .18f*side*b, .02f*b, 0, 0, -18*side*b, 25*side*b);
                case SLIDE -> pose(m, -.18f*side*b, -.06f*b, 0, 0, 0, 0);
                case POP -> pose(m, 0, .08f*b, -.19f*b, -11*b, 0, 0);
                case SNAP -> pose(m, .04f*side*b, .09f*b, -.05f*b, -12*b, 0, 8*side*b);
                default -> { }
            }
        }
        if (Settings.swing != Settings.Swing.VANILLA && swing > 0 && swing < 1) {
            float a = pulse(swing, .27f)*k, b = pulse(swing,.51f)*k;
            switch (Settings.swing) {
                case JAB -> pose(m, .085f*side*a, .06f*a, -.30f*a, -9*a, 12*side*a, 0);
                case CLEAVE -> pose(m, -.12f*side*b, -.06f*b, -.09f*b, -24*b, -7*side*b, -33*side*b);
                case HOOK -> pose(m, .15f*side*a-.10f*side*b, .05f*b, -.10f*b, 0, side*(24*a-19*b), -9*side*b);
                default -> { }
            }
        }
    }
}
