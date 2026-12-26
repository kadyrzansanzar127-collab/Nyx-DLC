package dev.nyx;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public final class NyxClient implements ClientModInitializer {
    public static Config config;

    @Override
    public void onInitializeClient() {
        config = Config.load();
        TargetEsp esp = new TargetEsp();
        HudElementRegistry.addLast(Identifier.of("nyxdlc", "target_esp"), esp::render);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient()) esp.mark(entity);
            return ActionResult.PASS;
        });
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("Nyx DLC: Target ESP", GLFW.GLFW_KEY_K, KeyBinding.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) client.setScreen(new EspScreen());
        });
    }
}
