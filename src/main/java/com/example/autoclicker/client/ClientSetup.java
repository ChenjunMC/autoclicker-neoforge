package com.example.autoclicker.client;

import com.example.autoclicker.AutoClickerMod;
import com.example.autoclicker.core.ClickerCore;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * 客户端事件处理：按键注册、每 tick 连点、HUD 渲染。
 */
public class ClientSetup {

    private static boolean loaded = false;
    private static boolean bindingsRegistered = false;

    /** 注册按键分类与按键绑定，注册后可在「选项 → 控制 → 按键绑定」中修改。 */
    public static void registerBindings(RegisterKeyMappingsEvent event) {
        if (bindingsRegistered) return;
        bindingsRegistered = true;
        event.registerCategory(ClickerCore.CATEGORY);
        event.register(ClickerCore.OPEN_GUI);
        event.register(ClickerCore.TOGGLE);
        AutoClickerMod.LOGGER.info("[AutoClicker] 按键注册完成：openGui={}, toggle={}, category={}",
                ClickerCore.OPEN_GUI.getName(), ClickerCore.TOGGLE.getName(), ClickerCore.CATEGORY.id());
    }

    /** 每个客户端 tick 调用 */
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (!loaded) {
            loaded = true;
            AutoClickerMod.CORE.clientReady();
        }
        AutoClickerMod.CORE.onClientTick(mc);
    }

    /** HUD 渲染（1.21.11：GuiGraphics + drawString，ARGB 颜色） */
    public static void onHudRender(RenderGuiEvent.Pre event) {
        var config = AutoClickerMod.CONFIG.hud;
        if (!config.enabled || !AutoClickerMod.CONFIG.masterActive) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        GuiGraphics gfx = event.getGuiGraphics();
        DeltaTracker delta = event.getPartialTick();

        String state = I18n.get("hud.autoclicker.active");
        Component text = Component.literal("[AutoClicker] " + state);

        int x = getHudX(mc, text, config.location);
        int y = getHudY(mc, config.location);

        // 1.21.11 drawString 使用 ARGB 颜色（0xFF = 完全不透明）
        gfx.drawString(mc.font, text.getVisualOrderText(), x, y, 0xFF00FF00);
    }

    private static int getHudX(Minecraft mc, Component text, String location) {
        int width = mc.getWindow().getGuiScaledWidth();
        return switch (location) {
            case "top-right", "bottom-right" -> width - 10 - mc.font.width(text);
            default -> 10;
        };
    }

    private static int getHudY(Minecraft mc, String location) {
        int height = mc.getWindow().getGuiScaledHeight();
        return switch (location) {
            case "bottom-left", "bottom-right" -> height - 30;
            default -> 10;
        };
    }
}
