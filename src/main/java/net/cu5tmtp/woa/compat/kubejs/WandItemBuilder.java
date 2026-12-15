package net.cu5tmtp.woa.compat.kubejs;

import dev.latvian.mods.kubejs.generator.AssetJsonGenerator;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import dev.latvian.mods.kubejs.typings.Info;
import net.cu5tmtp.woa.WandOfAwakening;
import net.cu5tmtp.woa.config.BlockWhitelist;
import net.cu5tmtp.woa.config.WoaConfig;
import net.cu5tmtp.woa.item.WandOfAwakeningItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class WandItemBuilder extends ItemBuilder {

    private static final String DEFAULT_MODEL = WandOfAwakening.id("item/wand_of_awakening").toString();

    private final List<String> whitelistEntries = new ArrayList<>();
    private boolean withConfigWhitelist = false;

    public WandItemBuilder(ResourceLocation id) {
        super(id);
        unstackable();
    }

    @Info("""
            Gives this wand durability: it can awaken this many blocks before it breaks.
            Wands are unbreakable unless this is set. 0 keeps the wand unbreakable.
            """)
    public WandItemBuilder maxDurability(int durability) {
        if (durability < 0) {
            throw new IllegalArgumentException("Invalid maxDurability " + durability + " for wand " + this.id
                    + ": expected 0 (unbreakable) or more");
        }
        maxDamage(durability);
        return this;
    }

    @Info("""
            Adds blocks this wand can awaken. Each entry is a block id ('minecraft:stone')
            or a block tag starting with # ('#minecraft:logs'). Takes one entry or an array.
            A wand with no whitelist uses the Wand of Awakening's config whitelist.
            """)
    public WandItemBuilder whitelist(List<String> entries) {
        for (Object entry : entries) {
            if (!BlockWhitelist.isValidEntry(entry)) {
                throw new IllegalArgumentException("Invalid whitelist entry '" + entry + "' for wand " + this.id
                        + ": expected a block id like 'minecraft:stone' or a block tag like '#minecraft:logs'");
            }
            this.whitelistEntries.add(entry.toString().trim());
        }
        return this;
    }

    @Info("Also lets this wand awaken every block in the config whitelist (config/woa-common.toml).")
    public WandItemBuilder includeConfigWhitelist(boolean include) {
        this.withConfigWhitelist = include;
        return this;
    }

    @Override
    public Item createObject() {
        BlockWhitelist own = BlockWhitelist.of(this.whitelistEntries);

        Predicate<BlockState> awakenable;
        if (own.isEmpty()) {
            awakenable = WoaConfig::isAwakenable;
        } else if (this.withConfigWhitelist) {
            awakenable = state -> own.matches(state) || WoaConfig.isAwakenable(state);
        } else {
            awakenable = own::matches;
        }

        return new WandOfAwakeningItem(createItemProperties(), awakenable);
    }

    @Override
    public void generateAssetJsons(AssetJsonGenerator generator) {
        if (this.modelJson == null && this.parentModel.isEmpty() && this.textureJson.size() == 0) {
            generator.itemModel(this.id, model -> model.parent(DEFAULT_MODEL));
        } else {
            super.generateAssetJsons(generator);
        }
    }
}
