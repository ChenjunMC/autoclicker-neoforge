package com.example.autoclicker.core;

import com.example.autoclicker.client.gui.ConfigScreen;
import com.example.autoclicker.config.ClickerConfig;
import com.google.common.base.Suppliers;
import com.google.gson.Gson;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Random;
import java.util.function.Supplier;

/**
 * 连点核心：按键注册、CPS 范围随机化连点、点击条件判断、配置持久化。
 *
 * 目标版本：Minecraft 1.21.11 + NeoForge 21.11.x（Java 21）
 * 该版本的 API：GLFW 键码、GuiGraphics、Identifier、KeyMapping#setDown。
 */
public class ClickerCore {

    // ===== 按键绑定 =====
    public static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("autoclicker", "keybinding-title"));

    public static final KeyMapping OPEN_GUI =
            new KeyMapping("key.autoclicker.openGui", GLFW.GLFW_KEY_O, CATEGORY);
    public static final KeyMapping TOGGLE =
            new KeyMapping("key.autoclicker.toggle", GLFW.GLFW_KEY_I, CATEGORY);

    private static final Supplier<Pair<Path, Path>> CONFIG_PATHS = Suppliers.memoize(() -> {
        Path dir = Paths.get(Minecraft.getInstance().gameDirectory.getPath(), "config");
        return Pair.of(dir, dir.resolve("autoclicker.json"));
    });

    private static final Gson GSON = new Gson();
    private static final Random RANDOM = new Random();

    private final ClickerConfig config;
    private final ButtonState left = new ButtonState();
    private final ButtonState right = new ButtonState();

    /** 单个按键的运行时点击状态 */
    private static class ButtonState {
        double cooldown = 0.0; // 距离下次点击还剩多少 tick（浮点累加，避免取整偏低）
        boolean down = false;  // 上一 tick 是否按下（用于形成 press-release）

        void reset() {
            cooldown = 0.0;
            down = false;
        }
    }

    public ClickerCore(ClickerConfig config) {
        this.config = config;
    }

    /** 客户端就绪后加载配置 */
    public void clientReady() {
        var paths = CONFIG_PATHS.get();
        try {
            Files.createDirectories(paths.key());
            if (Files.exists(paths.value())) {
                try (FileReader reader = new FileReader(paths.value().toFile())) {
                    ClickerConfig loaded = GSON.fromJson(reader, ClickerConfig.class);
                    if (loaded != null) {
                        if (loaded.left != null) config.left = loaded.left;
                        if (loaded.right != null) config.right = loaded.right;
                        if (loaded.global != null) config.global = loaded.global;
                        if (loaded.hud != null) config.hud = loaded.hud;
                        // 兼容旧配置：Conditions 字段可能缺失
                        if (config.left.whenHolding == null) config.left.whenHolding = new ClickerConfig.Conditions();
                        if (config.right.whenHolding == null) config.right.whenHolding = new ClickerConfig.Conditions();
                    }
                }
            } else {
                saveConfig();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void saveConfig() {
        var paths = CONFIG_PATHS.get();
        try (FileWriter writer = new FileWriter(paths.value().toFile())) {
            GSON.toJson(this.config, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /** 每个客户端 tick 调用 */
    public void onClientTick(Minecraft mc) {
        if (mc.player == null || mc.level == null) return;

        // 死亡时自动关闭
        if (config.global.disableOnDeath && !mc.player.isAlive() && config.masterActive) {
            setMasterActive(mc, false);
        }

        // 按键处理
        while (TOGGLE.consumeClick()) {
            setMasterActive(mc, !config.masterActive);
        }
        while (OPEN_GUI.consumeClick()) {
            mc.setScreen(ConfigScreen.create(null));
        }

        // 全局暂停条件
        if (config.masterActive && isGloballyPaused(mc)) {
            release(mc.options.keyAttack, left);
            release(mc.options.keyUse, right);
            return;
        }

        if (config.masterActive) {
            if (config.left.active) {
                tickButton(mc, mc.options.keyAttack, left,
                        config.left.getRandomCps(RANDOM), true);
            } else {
                release(mc.options.keyAttack, left);
            }

            if (config.right.active) {
                tickButton(mc, mc.options.keyUse, right,
                        config.right.getRandomCps(RANDOM), false);
            } else {
                release(mc.options.keyUse, right);
            }
        } else {
            release(mc.options.keyAttack, left);
            release(mc.options.keyUse, right);
        }
    }

    /** 全局暂停：潜行、打开界面、旁观模式 */
    private boolean isGloballyPaused(Minecraft mc) {
        ClickerConfig.GlobalConfig g = config.global;
        if (g.pauseOnSneak && mc.player.isCrouching()) return true;
        if (g.pauseWhenUiOpen && mc.screen != null) return true;
        if (g.pauseWhenSpectator && mc.player.isSpectator()) return true;
        return false;
    }

    private void release(KeyMapping key, ButtonState state) {
        if (state.down) {
            key.setDown(false);
            state.down = false;
        }
        state.cooldown = 0.0;
    }

    /**
     * 处理单个按键连点：按 CPS 范围随机化每次点击间隔。
     * 20 tick = 1 秒。间隔用浮点累加而不是整数取整，
     * 否则 15 CPS 会被算成 2 tick 一次（实际 10 CPS），明显低于设置值。
     */
    private void tickButton(Minecraft mc, KeyMapping key, ButtonState state,
                            int cps, boolean isAttack) {
        // 松开上一 tick 按下的键，形成完整的一次 press-release
        if (state.down) {
            key.setDown(false);
            state.down = false;
        }

        state.cooldown -= 1.0;
        if (state.cooldown > 0.0) {
            return;
        }

        // 点击条件：不满足则短暂等待后重试（不空转）
        if (isAttack) {
            if (!leftConditionsMet(mc)) {
                state.cooldown = 1.0;
                return;
            }
        } else {
            if (!rightConditionsMet(mc)) {
                state.cooldown = 1.0;
                return;
            }
        }

        if (isShielding(mc.player)) {
            state.cooldown = 2.0;
            return;
        }

        // 触发一次点击
        if (isAttack) {
            key.setDown(true);
            state.down = true;
            attemptAttack(mc);
        } else {
            // 右键不能只靠 setDown 模拟按住：原版 startUseItem 有 4 tick 冷却
            // （rightClickDelay），会把右键锁死在约 5 CPS。这里直接调用原版
            // startUseItem()，绕开该冷却，让实际点击频率真正等于 CPS 设置。
            triggerRightClick(mc, key, state);
        }

        // 累加间隔而不是覆盖，保证长期平均 CPS 精确
        state.cooldown += 20.0 / cps;
    }

    // ===== 点击条件 =====

    private boolean leftConditionsMet(Minecraft mc) {
        ClickerConfig.LeftConfig cfg = config.left;

        // 手持物品条件
        if (!holdingConditionsMet(mc, cfg.whenHolding)) return false;

        // 仅瞄准生物
        HitResult hit = mc.hitResult;
        if (cfg.mobMode && !(hit instanceof EntityHitResult)) return false;

        // 仅敌对生物
        if (cfg.hostileOnly) {
            if (!(hit instanceof EntityHitResult entityHit)) return false;
            Entity entity = entityHit.getEntity();
            if (!(entity instanceof Enemy) || !entity.isAlive() || !entity.isAttackable()) return false;
        }

        // 遵守攻击冷却
        if (cfg.respectCooldown && !isCooldownReady(mc)) return false;

        return true;
    }

    private boolean rightConditionsMet(Minecraft mc) {
        ClickerConfig.RightConfig cfg = config.right;

        if (!holdingConditionsMet(mc, cfg.whenHolding)) return false;

        // 仅瞄准方块时点击
        if (cfg.blockOnly && !(mc.hitResult instanceof BlockHitResult)) return false;

        return true;
    }

    /** 统一的手持物品条件判断 */
    private boolean holdingConditionsMet(Minecraft mc, ClickerConfig.Conditions cond) {
        if (cond == null || !cond.hasAny()) return true;

        ItemStack held = mc.player.getMainHandItem();
        boolean empty = held.isEmpty();

        if (cond.holdNothing && !empty) return false;
        if (cond.holdBlock && (empty || !(held.getItem() instanceof net.minecraft.world.item.BlockItem))) return false;
        if (cond.holdTool && (empty || !held.is(ItemTags.PICKAXES)
                && !held.is(ItemTags.AXES) && !held.is(ItemTags.SHOVELS) && !held.is(ItemTags.HOES))) return false;
        if (cond.holdSword && (empty || !held.is(ItemTags.SWORDS))) return false;
        if (cond.holdFood && (empty || !held.has(DataComponents.FOOD))) return false;

        return true;
    }

    private void setMasterActive(Minecraft mc, boolean active) {
        config.masterActive = active;
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.translatable(
                    active ? "msg.autoclicker.on" : "msg.autoclicker.off"
            ).withStyle(active ? ChatFormatting.GREEN : ChatFormatting.RED), true);
        }
    }

    private void attemptAttack(Minecraft mc) {
        HitResult hit = mc.hitResult;
        if (hit instanceof EntityHitResult entityHit && mc.gameMode != null && mc.player != null) {
            mc.gameMode.attack(mc.player, entityHit.getEntity());
            // 1.21.11 的 swing 为单参数重载
            mc.player.swing(InteractionHand.MAIN_HAND);
        }
    }

    // ===== 右键点击 =====

    /** 原版 Minecraft#startUseItem 的反射句柄（private 方法，缓存一次） */
    private static Method startUseItemMethod;
    private static boolean startUseItemReflectionFailed = false;

    /**
     * 触发一次右键使用。
     *
     * 原版对「按住右键」有 rightClickDelay = 4 tick 的硬性冷却，
     * 只把 KeyMapping 设为按下最多只有 5 CPS。直接调用 startUseItem()
     * 才能让每次点击都真正执行，频率由本模组的 CPS 设置决定。
     * 反射失败时降级为模拟按住（退化为原版 5 CPS）。
     */
    private void triggerRightClick(Minecraft mc, KeyMapping key, ButtonState state) {
        if (!startUseItemReflectionFailed) {
            try {
                if (startUseItemMethod == null) {
                    startUseItemMethod = Minecraft.class.getDeclaredMethod("startUseItem");
                    startUseItemMethod.setAccessible(true);
                }
                startUseItemMethod.invoke(mc);
                state.down = false;
                return;
            } catch (ReflectiveOperationException e) {
                startUseItemReflectionFailed = true;
                System.err.println("[AutoClicker] startUseItem reflection failed, right click falls back to vanilla speed: " + e);
            }
        }
        key.setDown(true);
        state.down = true;
    }

    private boolean isCooldownReady(Minecraft mc) {
        return mc.player != null && mc.player.getAttackStrengthScale(0.0f) >= 1.0f;
    }

    private boolean isShielding(LocalPlayer player) {
        return player != null && player.isUsingItem()
                && player.getUseItem().getItem() instanceof ShieldItem;
    }
}
