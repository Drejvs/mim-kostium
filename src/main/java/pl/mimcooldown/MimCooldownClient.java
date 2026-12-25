package pl.mimcooldown;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class MimCooldownClient implements ClientModInitializer {
    private final CooldownTimer timer = new CooldownTimer();
    private Config config;

    @Override
    public void onInitializeClient() {
        config = Config.load();

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("mimcooldown", "main"));
        KeyMapping start = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.mimcooldown.start", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, category));
        KeyMapping reset = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.mimcooldown.reset", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (start.consumeClick()) {
                // nie restartuje trwającego odliczania
                if (timer.remaining() == 0) timer.start(config.cooldownSeconds);
            }
            while (reset.consumeClick()) timer.reset();
        });

        // tylko pasek nad hotbarem, bo na czacie inni gracze mogliby oszukać licznik
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) return;
            int seconds = CooldownTimer.parse(message.getString(), config.keywords);
            if (seconds > 0) timer.start(seconds);
        });

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath("mimcooldown", "timer"), this::render);
    }

    private void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) return;

        int left = timer.remaining();
        String text = left > 0 ? "Mim: " + left + "s" : "Mim: GOTOWY";
        int color = left > 0 ? 0xFFFF5555 : 0xFF55FF55;
        int x = (graphics.guiWidth() - client.font.width(text)) / 2;
        int y = graphics.guiHeight() / 2 + config.offsetY;
        graphics.drawString(client.font, text, x, y, color, true);
    }
}
