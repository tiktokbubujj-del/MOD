package pl.bj.mods;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

public class Widgets {
    private static final int INK = 0xFF2B3A55, BG = 0xC0BDE6FF;

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;
        int y = card(ctx, mc);
        if (BjMods.armor) {
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            for (EquipmentSlot slot : slots) {
                ItemStack s = mc.player.getEquippedStack(slot);
                if (s.isEmpty()) continue;
                Hud.round(ctx, 6, y, 54, 20, 8, BG);
                ctx.drawItem(s, 9, y + 2);
                if (s.isDamageable()) {
                    int percent = 100 * (s.getMaxDamage() - s.getDamage()) / s.getMaxDamage();
                    ctx.drawText(mc.textRenderer, percent + "%", 29, y + 6, percent < 20 ? 0xFFC0103A : INK, false);
                }
                y += 22;
            }
        }
        if (BjMods.keys) {
            var o = mc.options;
            int x = ctx.getScaledWindowWidth() - 70;
            key(ctx, mc, o.forwardKey, "W", x + 22, 6, 20);
            key(ctx, mc, o.leftKey, "A", x, 28, 20);
            key(ctx, mc, o.backKey, "S", x + 22, 28, 20);
            key(ctx, mc, o.rightKey, "D", x + 44, 28, 20);
            key(ctx, mc, o.attackKey, "LPM", x, 50, 31);
            key(ctx, mc, o.useKey, "PPM", x + 33, 50, 31);
        }
    }

    // jedna wspólna karta: nazwa po lewej, wartość po prawej, pasek pod RAM
    private static int card(DrawContext ctx, MinecraftClient mc) {
        java.util.List<String[]> rows = new java.util.ArrayList<>();
        int fps = mc.getCurrentFps();
        if (BjMods.fps) rows.add(new String[] {"FPS", String.valueOf(fps)});
        if (BjMods.coords) {
            var p = mc.player.getBlockPos();
            rows.add(new String[] {"XYZ", p.getX() + " " + p.getY() + " " + p.getZ()});
            rows.add(new String[] {"Kierunek", mc.player.getHorizontalFacing().asString()});
            if (BjMods.death != null) rows.add(new String[] {"Śmierć",
                    BjMods.death.getX() + " " + BjMods.death.getY() + " " + BjMods.death.getZ()});
        }
        Runtime r = Runtime.getRuntime();
        long used = (r.totalMemory() - r.freeMemory()) >> 20, max = r.maxMemory() >> 20;
        if (BjMods.ram) rows.add(new String[] {"RAM", used + " / " + max + " MB"});
        if (rows.isEmpty()) return 6;

        int h = rows.size() * 12 + (BjMods.ram ? 14 : 8);
        Hud.round(ctx, 6, 6, 140, h, 9, 0xD0BDE6FF);
        int y = 11;
        for (String[] row : rows) {
            ctx.drawText(mc.textRenderer, row[0], 13, y, 0xFF5A6C8F, false);
            ctx.drawText(mc.textRenderer, row[1], 139 - mc.textRenderer.getWidth(row[1]), y, INK, false);
            y += 12;
        }
        if (BjMods.ram) {
            int bar = (int) (126 * used / Math.max(1, max));
            ctx.fill(13, y, 139, y + 3, 0xFFFFFFFF);
            ctx.fill(13, y, 13 + bar, y + 3, used * 100 / Math.max(1, max) > 85 ? 0xFFC0103A : 0xFFFF7FBF);
        }
        return 6 + h + 4;
    }

    private static void key(DrawContext ctx, MinecraftClient mc, KeyBinding k, String text, int x, int y, int w) {
        Hud.round(ctx, x, y, w, 20, 7, k.isPressed() ? 0xFFFFB3D9 : BG);
        ctx.drawText(mc.textRenderer, text, x + (w - mc.textRenderer.getWidth(text)) / 2, y + 6, INK, false);
    }
}
