package com.example.visualtoggle;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Shift+M alterna entre:
 *  - modo "sem balanço": View Bobbing OFF, FOV Effects 0%, Damage Tilt 0%
 *  - modo vanilla:       View Bobbing ON,  FOV Effects 100%, Damage Tilt 100%
 */
public class VisualToggleClient implements ClientModInitializer {
    private boolean mWasDown = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
    }

    private void onTick(Minecraft mc) {
        if (mc.player == null) {
            return;
        }

        // Só reage quando nenhuma tela está aberta (chat, inventário, menus...)
        boolean mDown = mc.screen == null
                && InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_M);
        boolean shiftDown = InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_LEFT_SHIFT)
                || InputConstants.isKeyDown(mc.getWindow(), GLFW.GLFW_KEY_RIGHT_SHIFT);

        // Dispara só na borda (quando M acabou de ser apertado)
        if (mDown && !mWasDown && shiftDown) {
            toggle(mc);
        }
        mWasDown = mDown;
    }

    private void toggle(Minecraft mc) {
        Options o = mc.options;

        boolean noBobActive = !o.bobView().get()
                && o.fovEffectScale().get() <= 0.0
                && o.damageTiltStrength().get() <= 0.0;

        if (noBobActive) {
            // Volta ao vanilla
            o.bobView().set(true);
            o.fovEffectScale().set(1.0);
            o.damageTiltStrength().set(1.0);
            mc.player.displayClientMessage(Component.literal("Visual: vanilla"), true);
        } else {
            // Desliga balanço, efeitos de FOV e tilt de dano
            o.bobView().set(false);
            o.fovEffectScale().set(0.0);
            o.damageTiltStrength().set(0.0);
            mc.player.displayClientMessage(Component.literal("Visual: sem balanço"), true);
        }
    }
}
