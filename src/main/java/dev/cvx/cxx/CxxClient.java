package dev.cvx.cxx;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class CxxClient implements ClientModInitializer {
    public static KeyMapping OPEN_MENU;

    @Override
    public void onInitializeClient() {
        Cxx.load();
        OPEN_MENU = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.cxx.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (OPEN_MENU.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new CxxScreen());
            }
        });
        ResourceManagerHelper.registerBuiltinResourcePack(
                Identifier.fromNamespaceAndPath("cxx", "cs_pickaxe"),
                FabricLoader.getInstance().getModContainer("cxx").orElseThrow(),
                Component.literal("CXX CS Pickaxe"),
                ResourcePackActivationType.NORMAL);
    }
}
