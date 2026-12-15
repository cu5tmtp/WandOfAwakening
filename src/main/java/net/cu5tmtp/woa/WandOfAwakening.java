package net.cu5tmtp.woa;

import net.cu5tmtp.woa.config.WoaConfig;
import net.cu5tmtp.woa.entity.AnimatedBlockEntity;
import net.cu5tmtp.woa.registry.WoaEntities;
import net.cu5tmtp.woa.registry.WoaItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@SuppressWarnings("removal")
@Mod(WandOfAwakening.MOD_ID)
public class WandOfAwakening {
    public static final String MOD_ID = "woa";

    public WandOfAwakening() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        WoaItems.ITEMS.register(modEventBus);
        WoaEntities.ENTITY_TYPES.register(modEventBus);

        modEventBus.addListener(this::registerAttributes);
        modEventBus.addListener(this::addCreative);

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, WoaConfig.SPEC);
        modEventBus.addListener(WoaConfig::onLoad);
        modEventBus.addListener(WoaConfig::onReload);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(WoaEntities.ANIMATED_BLOCK.get(), AnimatedBlockEntity.createAttributes().build());
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(WoaItems.WAND_OF_AWAKENING);
        }
    }
}
