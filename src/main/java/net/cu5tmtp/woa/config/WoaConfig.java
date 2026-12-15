package net.cu5tmtp.woa.config;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import java.util.List;

public final class WoaConfig {

    private static final List<String> DEFAULT_AWAKENABLE_BLOCKS = List.of();
    private static final List<String> DEFAULT_FORBIDDEN_BLOCKS = List.of(
            "minecraft:air",
            "minecraft:bedrock",
            "minecraft:barrier",
            "minecraft:reinforced_deepslate",
            "minecraft:nether_portal",
            "minecraft:end_portal",
            "minecraft:end_gateway",
            "minecraft:end_portal_frame"
    );

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> AWAKENABLE_BLOCKS;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> FORBIDDEN_BLOCKS;

    private static volatile BlockWhitelist awakenableBlocks = BlockWhitelist.of(DEFAULT_AWAKENABLE_BLOCKS);
    private static volatile BlockWhitelist forbiddenBlocks = BlockWhitelist.of(DEFAULT_FORBIDDEN_BLOCKS);

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        AWAKENABLE_BLOCKS = builder
                .comment(
                        "Blocks the Wand of Awakening can bring to life. Leave the whitelist empty to allow every block.",
                        "Each entry is a block id (\"minecraft:stone\") or a block tag starting with # (\"#minecraft:logs\").",
                        "Wands added with KubeJS use their own whitelists, unless they opt in to this one.")
                .defineListAllowEmpty(List.of("awakenableBlocks"), () -> DEFAULT_AWAKENABLE_BLOCKS, BlockWhitelist::isValidEntry);

        FORBIDDEN_BLOCKS = builder
                .comment(
                        "Blocks that can never be awakened, by any wand.",
                        "This list wins over every whitelist, including the whitelists of KubeJS wands.",
                        "Each entry is a block id (\"minecraft:bedrock\") or a block tag starting with # (\"#minecraft:logs\").")
                .defineListAllowEmpty(List.of("forbiddenBlocks"), () -> DEFAULT_FORBIDDEN_BLOCKS, BlockWhitelist::isValidEntry);

        SPEC = builder.build();
    }

    private WoaConfig() {
    }

    public static boolean isAwakenable(BlockState state) {
        BlockWhitelist whitelist = awakenableBlocks;
        return whitelist.isEmpty() || whitelist.matches(state);
    }

    public static boolean isForbidden(BlockState state) {
        return forbiddenBlocks.matches(state);
    }

    public static void onLoad(ModConfigEvent.Loading event) {
        refresh(event.getConfig());
    }

    public static void onReload(ModConfigEvent.Reloading event) {
        refresh(event.getConfig());
    }

    private static void refresh(ModConfig config) {
        if (config.getSpec() == SPEC) {
            awakenableBlocks = BlockWhitelist.of(AWAKENABLE_BLOCKS.get());
            forbiddenBlocks = BlockWhitelist.of(FORBIDDEN_BLOCKS.get());
        }
    }
}
