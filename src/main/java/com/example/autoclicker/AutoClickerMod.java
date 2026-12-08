package com.example.autoclicker;

import com.example.autoclicker.client.ClientSetup;
import com.example.autoclicker.config.ClickerConfig;
import com.example.autoclicker.core.ClickerCore;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 左右键连点器模组主类。
 *
 * 功能：
 * - 左键 / 右键独立连点，支持 CPS（每秒点击次数）范围随机化
 * - O 键打开图形配置界面，I 键一键开关连点
 * - 可仅在进行攻击/使用时连点，遵守攻击冷却
 * - HUD 状态显示
 *
 * 注意：本模组为客户端辅助工具，请仅在单人游戏或允许此类模组的服务器使用。
 */
@Mod(value = AutoClickerMod.MOD_ID, dist = net.neoforged.api.distmarker.Dist.CLIENT)
public class AutoClickerMod {
    public static final String MOD_ID = "autoclicker";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** 全局配置（在客户端就绪时加载） */
    public static final ClickerConfig CONFIG = new ClickerConfig();

    /** 连点核心逻辑单例 */
    public static final ClickerCore CORE = new ClickerCore(CONFIG);

    public AutoClickerMod(IEventBus modEventBus) {
        // 按键注册：mod bus 与 forge bus 都注册，确保 1.21.11 上可靠触发（内部有防重复）
        modEventBus.addListener(ClientSetup::registerBindings);
        NeoForge.EVENT_BUS.addListener(ClientSetup::registerBindings);

        // 客户端 tick 与 HUD 渲染（forge bus）
        NeoForge.EVENT_BUS.addListener(ClientSetup::onClientTick);
        NeoForge.EVENT_BUS.addListener(ClientSetup::onHudRender);

        LOGGER.info("Auto Clicker 已加载 — 按 O 打开设置界面，按 I 开关连点。");
    }
}
