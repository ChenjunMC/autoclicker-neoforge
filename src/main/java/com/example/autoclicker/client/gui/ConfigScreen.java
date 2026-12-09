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
 * 布局按 GUI 逻辑高度自适应，小窗口下自动压缩行距，保证顶部标签与底部按钮始终可见。
 * 切换标签时通过 setScreen 重建实例，避免依赖版本不稳定的 rebuildWidgets。
 */
public class ConfigScreen extends Screen {

    private static final String[] LOCATIONS = {"top-left", "top-right", "bottom-left", "bottom-right"};

    private final Map<Button, String> buttonTooltips = new HashMap<>();
    private final Map<EditBox, String> fieldTooltips = new HashMap<>();
    private final Map<Button, Boolean> onOffStates = new HashMap<>();

    private final int tab;

    // 布局参数（init 时计算）
    private int rowY;
    private int rowGap;
    private int doneY;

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

        // 小窗口（GUI 缩放较大）时压缩行距
        boolean compact = this.height < 220;
        int tabY = compact ? 16 : 24;
        rowY = compact ? 38 : 52;
        rowGap = compact ? 19 : 24;
        doneY = this.height - (compact ? 22 : 26);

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
                    .bounds(cx - 153 + i * 102, tabY, 98, 20).build());
        }

        switch (tab) {
            case 0 -> buildAttackTab(cx);
            case 1 -> buildUseTab(cx);
            case 2 -> buildGlobalTab(cx);
        }

        // 完成按钮贴底，保证任何高度下都可见
        this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.autoclicker.done"),
                        b -> this.onClose())
                .bounds(cx - 75, doneY, 150, 20).build());
    }

    private void buildAttackTab(int cx) {
        ClickerConfig.LeftConfig cfg = AutoClickerMod.CONFIG.left;
        int leftX = cx - 180;
        int rightX = cx + 10;
        int r = rowY;

        // 第 1 行：CPS 范围
        createCpsField(leftX + 70, r, cfg.minCps, v -> cfg.minCps = v);
        createCpsField(rightX + 70, r, cfg.maxCps, v -> cfg.maxCps = v);

        // 第 2~6 行：两列条件开关
        addToggle(leftX, r + rowGap, 170, "gui.autoclicker.active", cfg.active, v -> cfg.active = v);
        addToggle(leftX, r + rowGap * 2, 170, "gui.autoclicker.cooldown",
                cfg.respectCooldown, v -> cfg.respectCooldown = v);
        addToggle(leftX, r + rowGap * 3, 170, "gui.autoclicker.mobMode",
                cfg.mobMode, v -> cfg.mobMode = v);
        addToggle(leftX, r + rowGap * 4, 170, "gui.autoclicker.hostileOnly",
                cfg.hostileOnly, v -> cfg.hostileOnly = v);

        ClickerConfig.Conditions c = cfg.whenHolding;
        addToggle(rightX, r + rowGap, 170, "gui.autoclicker.holdBlock", c.holdBlock, v -> c.holdBlock = v);
        addToggle(rightX, r + rowGap * 2, 170, "gui.autoclicker.holdTool", c.holdTool, v -> c.holdTool = v);
        addToggle(rightX, r + rowGap * 3, 170, "gui.autoclicker.holdSword", c.holdSword, v -> c.holdSword = v);
        addToggle(rightX, r + rowGap * 4, 170, "gui.autoclicker.holdFood", c.holdFood, v -> c.holdFood = v);
        addToggle(rightX, r + rowGap * 5, 170, "gui.autoclicker.holdNothing", c.holdNothing, v -> c.holdNothing = v);
    }

    private void buildUseTab(int cx) {
        ClickerConfig.RightConfig cfg = AutoClickerMod.CONFIG.right;
        int leftX = cx - 180;
        int rightX = cx + 10;
        int r = rowY;

        // 第 1 行：CPS 范围
        createCpsField(leftX + 70, r, cfg.minCps, v -> cfg.minCps = v);
        createCpsField(rightX + 70, r, cfg.maxCps, v -> cfg.maxCps = v);

        // 第 2~6 行：两列条件开关
        addToggle(leftX, r + rowGap, 170, "gui.autoclicker.active", cfg.active, v -> cfg.active = v);
        addToggle(rightX, r + rowGap, 170, "gui.autoclicker.holdBlock", cfg.whenHolding.holdBlock,
                v -> cfg.whenHolding.holdBlock = v);

        addToggle(leftX, r + rowGap * 2, 170, "gui.autoclicker.blockOnly",
                cfg.blockOnly, v -> cfg.blockOnly = v);
        addToggle(rightX, r + rowGap * 2, 170, "gui.autoclicker.holdTool", cfg.whenHolding.holdTool,
                v -> cfg.whenHolding.holdTool = v);

        addToggle(leftX, r + rowGap * 3, 170, "gui.autoclicker.holdSword", cfg.whenHolding.holdSword,
                v -> cfg.whenHolding.holdSword = v);
        addToggle(rightX, r + rowGap * 3, 170, "gui.autoclicker.holdFood", cfg.whenHolding.holdFood,
                v -> cfg.whenHolding.holdFood = v);

        addToggle(leftX, r + rowGap * 4, 170, "gui.autoclicker.holdNothing", cfg.whenHolding.holdNothing,
                v -> cfg.whenHolding.holdNothing = v);
    }

    private void buildGlobalTab(int cx) {
        ClickerConfig.GlobalConfig g = AutoClickerMod.CONFIG.global;
        int r = rowY;
        int x = cx - 180;

        addToggle(x, r, 350, "gui.autoclicker.pauseOnSneak",
                g.pauseOnSneak, v -> g.pauseOnSneak = v);
        addToggle(x, r + rowGap, 350, "gui.autoclicker.pauseWhenUiOpen",
                g.pauseWhenUiOpen, v -> g.pauseWhenUiOpen = v);
        addToggle(x, r + rowGap * 2, 350, "gui.autoclicker.pauseWhenSpectator",
                g.pauseWhenSpectator, v -> g.pauseWhenSpectator = v);
        addToggle(x, r + rowGap * 3, 350, "gui.autoclicker.disableOnDeath",
                g.disableOnDeath, v -> g.disableOnDeath = v);

        ClickerConfig.HudConfig hud = AutoClickerMod.CONFIG.hud;
        addToggle(x, r + rowGap * 4, 170, "gui.autoclicker.hudEnabled",
                hud.enabled, v -> hud.enabled = v);

        Button hudLocationButton = this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.autoclicker.hudLocation", locationName(hud.location)),
                        b -> {
                            hud.location = nextLocation(hud.location);
                            b.setMessage(Component.translatable("gui.autoclicker.hudLocation", locationName(hud.location)));
                            save();
                        })
                .bounds(cx + 10, r + rowGap * 4, 170, 20).build());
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

    /** 将配置里的位置标识（top-left）转成当前语言的显示名。 */
    private static Component locationName(String location) {
        return Component.translatable("gui.autoclicker.pos." + location.replace('-', '_'));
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
        // 半透明遮罩，保证界面文字在游戏画面上也清晰可读
        context.fill(0, 0, this.width, this.height, 0x99000000);
        super.render(context, mouseX, mouseY, delta);

        int cx = this.width / 2;

        Component title = this.getTitle();
        context.drawString(this.font, title.getVisualOrderText(),
                cx - this.font.width(title) / 2, Math.max(4, rowY - 48), 0xFFFFFFFF);

        // CPS 行标签（仅左键/右键页显示，与输入框对齐）
        if (tab < 2) {
            int cpsLabelY = rowY + 6;
            context.drawString(this.font, Component.translatable("gui.autoclicker.minCps").getVisualOrderText(),
                    cx - 180, cpsLabelY, 0xFFFFFFFF);
            context.drawString(this.font, Component.translatable("gui.autoclicker.maxCps").getVisualOrderText(),
                    cx + 10, cpsLabelY, 0xFFFFFFFF);
        }

        // 空间不足（GUI 缩放很大）时省略提示文字，避免压住按钮
        if (this.height >= 220) {
            context.drawString(this.font, Component.translatable("gui.autoclicker.tip1").getVisualOrderText(),
                    cx - 180, doneY - 14, 0xFFAAAAAA);
        }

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
        // 使用 KeyMapping 匹配，用户改键后依然有效
        if (ClickerCore.OPEN_GUI.matches(event)) {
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
