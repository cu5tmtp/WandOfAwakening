package net.cu5tmtp.woa.registry;

import net.cu5tmtp.woa.WandOfAwakening;
import net.cu5tmtp.woa.entity.AnimatedBlockEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class WoaEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, WandOfAwakening.MOD_ID);

    public static final RegistryObject<EntityType<AnimatedBlockEntity>> ANIMATED_BLOCK = ENTITY_TYPES.register("animated_block",
            () -> EntityType.Builder.of(AnimatedBlockEntity::new, MobCategory.CREATURE)
                    .sized(1.0F, 1.0F)
                    .build("animated_block"));

    private WoaEntities() {
    }
}
