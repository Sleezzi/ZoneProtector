package fr.sleezzi.zoneprotector.selection;

import fr.sleezzi.zoneprotector.ZoneProtector;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

import java.util.function.Function;

public class SelectionTool {

    public static final Item WAND_ITEM = registerItem(
            "zone-selector",
            Item::new,
            new Item.Settings().maxCount(1)
    );

    public static boolean isWand(ItemStack stack) {
        return stack != null && stack.getItem() == WAND_ITEM;
    }

    private static Item registerItem(String name, Function<Item.Settings, Item> itemFactory, Item.Settings settings) {
        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(ZoneProtector.MOD_ID, name));
        Item item = itemFactory.apply(settings.registryKey(itemKey));
        Registry.register(Registries.ITEM, itemKey, item);
        return item;
    }
    public static void initialize() {}
}