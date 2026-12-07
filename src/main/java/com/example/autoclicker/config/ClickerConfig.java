package com.example.autoclicker.config;

/**
 * 连点器配置数据，使用 Gson 序列化到 config 目录的 JSON 文件。
 *
 * 结构设计：
 * - left / right 分别配置左右键的 CPS 与"点击条件"（手持方块/工具/生物等）。
 * - global 存放与具体按键无关的全局条件（潜行暂停、旁观禁用等）。
 * - hud 控制状态显示。
 */
public class ClickerConfig {

    public LeftConfig left = new LeftConfig();
    public RightConfig right = new RightConfig();
    public GlobalConfig global = new GlobalConfig();
    public HudConfig hud = new HudConfig();

    /** 连点器总开关（运行时状态，不持久化） */
    public transient boolean masterActive = false;

    /** 手持物品类型的过滤条件（左右键共用同一套结构） */
    public static class Conditions {
        public boolean holdBlock = false;   // 仅手持方块时生效
        public boolean holdTool = false;    // 仅手持工具（镐/斧/铲/锄）时生效
        public boolean holdSword = false;   // 仅手持剑时生效
        public boolean holdFood = false;    // 仅手持食物时生效
        public boolean holdNothing = false; // 仅空手时生效

        public boolean hasAny() {
            return holdBlock || holdTool || holdSword || holdFood || holdNothing;
        }
    }

    public static class LeftConfig {
        public boolean active = true;            // 该键是否参与连点
        public int minCps = 8;                   // 最小 CPS
        public int maxCps = 14;                  // 最大 CPS

        // 点击条件
        public boolean mobMode = false;          // 仅瞄准生物时点击
        public boolean hostileOnly = false;      // 仅攻击敌对生物
        public boolean respectCooldown = true;   // 遵守攻击冷却（AFK 农场用）
        public Conditions whenHolding = new Conditions();

        public int getRandomCps(java.util.Random random) {
            if (minCps >= maxCps) return clamp(minCps);
            return clamp(minCps + random.nextInt(maxCps - minCps + 1));
        }

        private static int clamp(int cps) {
            return Math.max(1, Math.min(100, cps));
        }
    }

    public static class RightConfig {
        public boolean active = true;
        public int minCps = 6;
        public int maxCps = 10;

        // 点击条件
        public boolean blockOnly = false;        // 仅瞄准方块时点击（放置方块）
        public Conditions whenHolding = new Conditions();

        public int getRandomCps(java.util.Random random) {
            if (minCps >= maxCps) return clamp(minCps);
            return clamp(minCps + random.nextInt(maxCps - minCps + 1));
        }

        private static int clamp(int cps) {
            return Math.max(1, Math.min(100, cps));
        }
    }

    /** 全局条件：满足任意一条则整体暂停连点 */
    public static class GlobalConfig {
        public boolean pauseOnSneak = false;     // 潜行（Shift）时暂停
        public boolean pauseWhenUiOpen = false;  // 打开 GUI（箱子/聊天等）时暂停
        public boolean pauseWhenSpectator = true;// 旁观模式暂停
        public boolean disableOnDeath = true;    // 死亡时自动关闭
    }

    public static class HudConfig {
        public boolean enabled = true;
        public String location = "top-left"; // top-left / top-right / bottom-left / bottom-right
    }
}
