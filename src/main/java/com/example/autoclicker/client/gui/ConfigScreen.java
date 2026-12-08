package com.example.autoclicker.client.gui;

import com.example.autoclicker.AutoClickerMod;
import com.example.autoclicker.config.ClickerConfig;
import com.example.autoclicker.core.ClickerCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * 连点器图形配置界面（Minecraft 1.21.11 API：GuiGraphics + render）。
 *
 * 三个标签页：
 * - 左键（攻击）：启用、CPS、冷却、生物限制、手持条件
 * - 右键（使用）：启用、CPS、瞄准方块、手持条件
 * - 全局 / HUD：暂停条件、状态显示
 *
 * 切换标签时通过 setScreen 重建实例，避免依赖版本不稳定的 rebuildWidgets。
 */
public class ConfigScreen extends Screen {

    private static final String[] LOCATIONS = {"top-left", "top-right", "bottom-left", "bottom-right"};

    private final Map<Button, String> buttonTooltips = new HashMap<>();
    private final Map<EditBox, String> fieldTooltips = new HashMap<>();
    private final Map<Button, Boolean> onOffStates = new HashMap<>();

    private final int tab;

    protected ConfigScreen(int tab) {
        super(Component.translatable("gui.autoclicker.title"));
        this.tab = tab;
    }

    public static Screen create(@Nullable Screen parent) {
        return new ConfigScreen(0);
    }

    @Override
    protected void init() {
        super.init();
        buttonTooltips.clear();
        fieldTooltips.clear();
        onOffStates.clear();

        int cx = this.width / 2;
        int cy = this.height / 2;
        int top = cy - 110;

        // ===== 标签栏 =====
        String[] tabs = {
                "gui.autoclicker.tab.attack",
                "gui.autoclicker.tab.use",
                "gui.autoclicker.tab.global"
        };
        for (int i = 0; i < tabs.length; i++) {
            final int idx = i;
            Component label = Component.translatable(tabs[i]);
            if (i == tab) label = Component.literal("[" + label.getString() + "]");
            this.addRenderableWidget(Button.builder(label, b ->
                    Minecraft.getInstance().setScreen(new ConfigScreen(idx)))
                    .bounds(cx - 150 + i * 102, top, 98, 20).build());
        }

        int y = cy - 68;

        switch (tab) {
            case 0 -> buildAttackTab(cx, y);
            case 1 -> buildUseTab(cx, y);
            case 2 -> buildGlobalTab(cx, y);
        }

        // 完成按钮
        this.addRenderableWidget(Button.builder(
                Component.translatable("gui.autoclicker.done"),
                b -> this.onClose())
                .bounds(cx - 75, cy + 118, 150, 20).build());
    }

    private void buildAttackTab(int cx, int y) {
        ClickerConfig.LeftConfig cfg = AutoClickerMod.CONFIG.left;

        addToggle(cx - 180, y, 170, "gui.autoclicker.active", cfg.active, v -> cfg.active = v);
        createCpsField(cx - 120, y + 30, cfg.minCps, v -> cfg.minCps = v);
        createCpsField(cx + 50, y + 30, cfg.maxCps, v -> cfg.maxCps = v);

        addToggle(cx - 180, y + 62, 170, "gui.autoclicker.cooldown",
                cfg.respectCooldown, v -> cfg.respectCooldown = v);
        addToggle(cx - 180, y + 88, 170, "gui.autoclicker.mobMode",
                cfg.mobMode, v -> cfg.mobMode = v);
        addToggle(cx - 180, y + 114, 170, "gui.autoclicker.hostileOnly",
                cfg.hostileOnly, v -> cfg.hostileOnly = v);

        ClickerConfig.Conditions c = cfg.whenHolding;
        addToggle(cx + 10, y + 62, 170, "gui.autoclicker.holdBlock", c.holdBlock, v -> c.holdBlock = v);
        addToggle(cx + 10, y + 88, 170, "gui.autoclicker.holdTool", c.holdTool, v -> c.holdTool = v);
        addToggle(cx + 10, y + 114, 170, "gui.autoclicker.holdSword", c.holdSword, v -> c.holdSword = v);
        addToggle(cx + 10, y + 140, 170, "gui.autoclicker.holdFood", c.holdFood, v -> c.holdFood = v);
        addToggle(cx + 10, y + 166, 170, "gui.autoclicker.holdNothing", c.holdNothing, v -> c.holdNothing = v);
    }

    private void buildUseTab(int cx, int y) {
        ClickerConfig.RightConfig cfg = AutoClickerMod.CONFIG.right;

        addToggle(cx - 180, y, 170, "gui.autoclicker.active", cfg.active, v -> cfg.active = v);
        createCpsField(cx - 120, y + 30, cfg.minCps, v -> cfg.minCps = v);
        createCpsField(cx + 50, y + 30, cfg.maxCps, v -> cfg.maxCps = v);

        addToggle(cx - 180, y + 62, 170, "gui.autoclicker.blockOnly",
                cfg.blockOnly, v -> cfg.blockOnly = v);

        ClickerConfig.Conditions c = cfg.whenHolding;
        addToggle(cx - 180, y + 88, 170, "gui.autoclicker.holdBlock", c.holdBlock, v -> c.holdBlock = v);
        addToggle(cx + 10, y + 88, 170, "gui.autoclicker.holdTool", c.holdTool, v -> c.holdTool = v);
        addToggle(cx - 180, y + 114, 170, "gui.autoclicker.holdSword", c.holdSword, v -> c.holdSword = v);
        addToggle(cx + 10, y + 114, 170, "gui.autoclicker.holdFood", c.holdFood, v -> c.holdFood = v);
        addToggle(cx - 180, y + 140, 170, "gui.autoclicker.holdNothing", c.holdNothing, v -> c.holdNothing = v);
    }

    private void buildGlobalTab(int cx, int y) {
        ClickerConfig.GlobalConfig g = AutoClickerMod.CONFIG.global;

        addToggle(cx - 180, y, 350, "gui.autoclicker.pauseOnSneak",
                g.pauseOnSneak, v -> g.pauseOnSneak = v);
        addToggle(cx - 180, y + 26, 350, "gui.autoclicker.pauseWhenUiOpen",
                g.pauseWhenUiOpen, v -> g.pauseWhenUiOpen = v);
        addToggle(cx - 180, y + 52, 350, "gui.autoclicker.pauseWhenSpectator",
                g.pauseWhenSpectator, v -> g.pauseWhenSpectator = v);
        addToggle(cx - 180, y + 78, 350, "gui.autoclicker.disableOnDeath",
                g.disableOnDeath, v -> g.disableOnDeath = v);

        ClickerConfig.HudConfig hud = AutoClickerMod.CONFIG.hud;
        addToggle(cx - 180, y + 116, 170, "gui.autoclicker.hudEnabled",
                hud.enabled, v -> hud.enabled = v);

        Button hudLocationButton = this.addRenderableWidget(Button.builder(
                Component.translatable("gui.autoclicker.hudLocation", hud.location),
                b -> {
                    hud.location = nextLocation(hud.location);
                    b.setMessage(Component.translatable("gui.autoclicker.hudLocation", hud.location));
                    save();
                })
                .bounds(cx, y + 116, 170, 20).build());
        buttonTooltips.put(hudLocationButton, "gui.autoclicker.hudLocation.help");
    }

    private void addToggle(int x, int y, int width, String labelKey,
                           boolean initial, java.util.function.Consumer<Boolean> onChange) {
        Button button = this.addRenderableWidget(
                Button.builder(
                        Component.translatable(labelKey, onOff(initial)),
                        b -> {
                            boolean now = !Boolean.TRUE.equals(onOffStates.get(b));
                            onOffStates.put(b, now);
                            onChange.accept(now);
                            b.setMessage(Component.translatable(labelKey, onOff(now)));
                            save();
                        })
                        .bounds(x, y, width, 20)
                        .build());
        onOffStates.put(button, initial);
        buttonTooltips.put(button, labelKey + ".help");
    }

    private void createCpsField(int x, int y, int initial, java.util.function.IntConsumer onChange) {
        EditBox box = new EditBox(this.font, x, y, 62, 20, Component.empty());
        box.setMaxLength(3);
        box.setValue(String.valueOf(initial));
        box.setResponder(s -> {
            try {
                int value = Integer.parseInt(s);
                if (value >= 1 && value <= 100) {
                    onChange.accept(value);
                    save();
                }
            } catch (NumberFormatException ignored) {
                // 忽略非法输入，保留上一次有效值
            }
        });
        this.addRenderableWidget(box);
        fieldTooltips.put(box, "gui.autoclicker.help.cps");
    }

    private Component onOff(boolean on) {
        return Component.translatable(on ? "gui.autoclicker.on" : "gui.autoclicker.off");
    }

    private String nextLocation(String current) {
        for (int i = 0; i < LOCATIONS.length; i++) {
            if (LOCATIONS[i].equals(current)) return LOCATIONS[(i + 1) % LOCATIONS.length];
        }
        return LOCATIONS[0];
    }

    private void save() {
        AutoClickerMod.CORE.saveConfig();
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int cx = this.width / 2;
        int cy = this.height / 2;

        Component title = this.getTitle();
        context.drawString(this.font, title.getVisualOrderText(),
                cx - this.font.width(title) / 2, cy - 130, 0xFFFFFFFF);

        if (tab == 0) {
            context.drawString(this.font, Component.translatable("gui.autoclicker.attack").getVisualOrderText(),
                    cx - 180, cy - 92, 0xFFFFFF00);
            context.drawString(this.font, Component.translatable("gui.autoclicker.minCps").getVisualOrderText(),
                    cx - 180, cy - 40, 0xFFFFFFFF);
            context.drawString(this.font, Component.translatable("gui.autoclicker.maxCps").getVisualOrderText(),
                    cx + 10, cy - 40, 0xFFFFFFFF);
            context.drawString(this.font, Component.translatable("gui.autoclicker.holdingConditions").getVisualOrderText(),
                    cx + 10, cy - 92, 0xFFFFFF00);
        } else if (tab == 1) {
            context.drawString(this.font, Component.translatable("gui.autoclicker.use").getVisualOrderText(),
                    cx - 180, cy - 92, 0xFFFFFF00);
            context.drawString(this.font, Component.translatable("gui.autoclicker.minCps").getVisualOrderText(),
                    cx - 180, cy - 40, 0xFFFFFFFF);
            context.drawString(this.font, Component.translatable("gui.autoclicker.maxCps").getVisualOrderText(),
                    cx + 10, cy - 40, 0xFFFFFFFF);
            context.drawString(this.font, Component.translatable("gui.autoclicker.holdingConditions").getVisualOrderText(),
                    cx - 180, cy - 6, 0xFFFFFF00);
            context.drawString(this.font, Component.translatable("gui.autoclicker.tip1").getVisualOrderText(),
                    cx - 180, cy + 80, 0xFFAAAAAA);
        } else {
            context.drawString(this.font, Component.translatable("gui.autoclicker.hudSettings").getVisualOrderText(),
                    cx - 180, cy + 100, 0xFFFFFF00);
        }

        context.drawString(this.font, Component.translatable("gui.autoclicker.tip1").getVisualOrderText(),
                cx - 180, cy + 104, 0xFFAAAAAA);

        for (Map.Entry<Button, String> entry : buttonTooltips.entrySet()) {
            if (entry.getKey().isHovered()) {
                renderTooltip(context, Component.translatable(entry.getValue()), mouseX, mouseY);
            }
        }
        for (Map.Entry<EditBox, String> entry : fieldTooltips.entrySet()) {
            if (entry.getKey().isHovered()) {
                renderTooltip(context, Component.translatable(entry.getValue()), mouseX, mouseY);
            }
        }
    }

    private void renderTooltip(GuiGraphics context, Component text, int mouseX, int mouseY) {
        context.renderTooltip(this.font,
                this.font.split(FormattedText.of(text.getString()), 250).stream()
                        .map(ClientTooltipComponent::create).toList(),
                mouseX, mouseY, DefaultTooltipPositioner.INSTANCE, null);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == ClickerCore.OPEN_GUI.getDefaultKey().getValue()) {
            this.onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        save();
        super.onClose();
    }
}
