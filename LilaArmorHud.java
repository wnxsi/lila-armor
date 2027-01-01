package de.lilafrost.armorhud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class LilaArmorHud implements ClientModInitializer {
    private static final Identifier PANEL = id("panel");
    private static final Identifier WARNING = id("warning");
    private static final EquipmentSlot[] SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    // Abstand zum rechten und unteren Bildschirmrand
    private static final int RIGHT = 6;
    private static final int BOTTOM = 6;

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath("lilaarmor", path);
    }

    @Override
    public void onInitializeClient() {
        HudElementRegistry.addLast(id("armor"), this::draw);
    }

    private void draw(GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.isSpectator()) return;

        boolean wearing = false;
        for (EquipmentSlot slot : SLOTS) {
            if (!mc.player.getItemBySlot(slot).isEmpty()) wearing = true;
        }
        if (!wearing) return;

        int x = graphics.guiWidth() - RIGHT - 44;
        int y = graphics.guiHeight() - BOTTOM - 82;
        graphics.blitSprite(GuiPipeline.TEXTURED, PANEL, x, y, 22, 82);

        for (int i = 0; i < SLOTS.length; i++) {
            ItemStack stack = mc.player.getItemBySlot(SLOTS[i]);
            if (stack.isEmpty()) continue;

            int rowY = y + 3 + i * 20;
            graphics.item(stack, x + 3, rowY);

            if (!stack.isDamageableItem()) continue;
            int left = stack.getMaxDamage() - stack.getDamageValue();
            boolean low = left <= stack.getMaxDamage() * 0.15;
            if (low) graphics.blitSprite(GuiPipeline.TEXTURED, WARNING, x - 1, rowY - 3, 24, 23);
            graphics.blitSprite(GuiPipeline.TEXTURED, id("badge_" + i), x + 24, rowY - 2, 20, 20);
            String number = String.valueOf(left);
            graphics.text(mc.font, number, x + 34 - mc.font.width(number) / 2, rowY + 4,
                    low ? 0xFFFF5566 : 0xFFF6D9FF, true);
        }
    }
}
