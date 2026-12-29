package com.starvisuals;

import com.starvisuals.cfg.Config;
import com.starvisuals.ui.MenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class StarVisuals implements ClientModInitializer {
    public static final String ID = "starvisuals";
    public static final Logger LOG = LoggerFactory.getLogger("StarVisuals");
    public static KeyBinding openKey;

    @Override
    public void onInitializeClient() {
        Config.load();

        openKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.starvisuals.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.starvisuals"));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.wasPressed()) {
                if (mc.currentScreen == null) mc.setScreen(new MenuScreen());
            }
            Effects.tick(mc);
            Combat.tick(mc);
        });

        HudRenderCallback.EVENT.register((ctx, tc) -> Hud.render(ctx));
        WorldRenderEvents.LAST.register(Effects::render);
        AttackEntityCallback.EVENT.register(Combat::onAttack);

        LOG.info("Star Visuals загружен. Меню: Right Shift");
    }
}
