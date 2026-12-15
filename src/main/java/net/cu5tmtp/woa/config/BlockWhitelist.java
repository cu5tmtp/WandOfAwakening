package net.cu5tmtp.woa.config;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class BlockWhitelist {
    public static final BlockWhitelist EMPTY = new BlockWhitelist(Set.of(), List.of());

    private final Set<ResourceLocation> blockIds;
    private final List<TagKey<Block>> blockTags;

    private BlockWhitelist(Set<ResourceLocation> blockIds, List<TagKey<Block>> blockTags) {
        this.blockIds = blockIds;
        this.blockTags = blockTags;
    }

    public static BlockWhitelist of(Iterable<?> entries) {
        Set<ResourceLocation> ids = new HashSet<>();
        List<TagKey<Block>> tags = new ArrayList<>();

        for (Object entry : entries) {
            ResourceLocation id = parseId(entry);
            if (id == null) continue;

            if (isTag(entry)) {
                tags.add(TagKey.create(Registries.BLOCK, id));
            } else {
                ids.add(id);
            }
        }

        if (ids.isEmpty() && tags.isEmpty()) return EMPTY;
        return new BlockWhitelist(Set.copyOf(ids), List.copyOf(tags));
    }

    public static boolean isValidEntry(Object entry) {
        return parseId(entry) != null;
    }

    @Nullable
    private static ResourceLocation parseId(Object entry) {
        if (!(entry instanceof CharSequence)) return null;

        String text = entry.toString().trim();
        if (text.startsWith("#")) text = text.substring(1);
        return text.isEmpty() ? null : ResourceLocation.tryParse(text);
    }

    private static boolean isTag(Object entry) {
        return entry.toString().trim().startsWith("#");
    }

    public boolean isEmpty() {
        return this.blockIds.isEmpty() && this.blockTags.isEmpty();
    }

    public boolean matches(BlockState state) {
        if (this.blockIds.contains(ForgeRegistries.BLOCKS.getKey(state.getBlock()))) return true;

        for (TagKey<Block> tag : this.blockTags) {
            if (state.is(tag)) return true;
        }
        return false;
    }
}
