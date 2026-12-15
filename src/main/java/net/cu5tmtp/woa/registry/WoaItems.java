package net.cu5tmtp.woa.registry;

import net.cu5tmtp.woa.WandOfAwakening;
import net.cu5tmtp.woa.item.WandOfAwakeningItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class WoaItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, WandOfAwakening.MOD_ID);

    public static final RegistryObject<Item> WAND_OF_AWAKENING = ITEMS.register("wand_of_awakening",
            () -> new WandOfAwakeningItem(new Item.Properties().stacksTo(1)));

    private WoaItems() {
    }
}
