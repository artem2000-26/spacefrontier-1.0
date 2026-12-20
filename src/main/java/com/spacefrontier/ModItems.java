package com.spacefrontier;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SpaceFrontier.MODID);

    public static final DeferredItem<Item> RAW_TITANIUM = ITEMS.registerSimpleItem("raw_titanium", new Item.Properties());
    public static final DeferredItem<Item> TITANIUM_INGOT = ITEMS.registerSimpleItem("titanium_ingot", new Item.Properties());
    public static final DeferredItem<Item> FUEL_CRYSTAL = ITEMS.registerSimpleItem("fuel_crystal", new Item.Properties());
    public static final DeferredItem<Item> ROCKET_FUEL = ITEMS.registerSimpleItem("rocket_fuel", new Item.Properties());
    public static final DeferredItem<Item> ISS_FRAGMENT = ITEMS.registerSimpleItem("iss_fragment", new Item.Properties());
    public static final DeferredItem<Item> ROCKET_SCRAP = ITEMS.registerSimpleItem("rocket_scrap", new Item.Properties());
    public static final DeferredItem<Item> ROCKET_ENGINE = ITEMS.registerSimpleItem("rocket_engine", new Item.Properties());

    // Canned food: carrots restore 3 hunger points, meat restores 4
    public static final DeferredItem<Item> CARROT_CAN = ITEMS.registerSimpleItem("carrot_can",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(3).saturationModifier(0.6F).build()));
    public static final DeferredItem<Item> MEAT_CAN = ITEMS.registerSimpleItem("meat_can",
            new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.8F).build()));

    public static final DeferredItem<Item> MOON_ROCKET = ITEMS.register("moon_rocket",
            () -> new RocketItem(new Item.Properties().stacksTo(1), ModDimensions.MOON, 3));
    public static final DeferredItem<Item> MARS_ROCKET = ITEMS.register("mars_rocket",
            () -> new RocketItem(new Item.Properties().stacksTo(1), ModDimensions.MARS, 6));

    public static final DeferredItem<Item> SPACE_HELMET = ITEMS.register("space_helmet",
            () -> new ArmorItem(ModArmorMaterials.SPACE_SUIT, ArmorItem.Type.HELMET,
                    new Item.Properties().durability(ArmorItem.Type.HELMET.getDurability(30))));
    public static final DeferredItem<Item> SPACE_CHESTPLATE = ITEMS.register("space_chestplate",
            () -> new ArmorItem(ModArmorMaterials.SPACE_SUIT, ArmorItem.Type.CHESTPLATE,
                    new Item.Properties().durability(ArmorItem.Type.CHESTPLATE.getDurability(30))));
    public static final DeferredItem<Item> SPACE_LEGGINGS = ITEMS.register("space_leggings",
            () -> new ArmorItem(ModArmorMaterials.SPACE_SUIT, ArmorItem.Type.LEGGINGS,
                    new Item.Properties().durability(ArmorItem.Type.LEGGINGS.getDurability(30))));
    public static final DeferredItem<Item> SPACE_BOOTS = ITEMS.register("space_boots",
            () -> new ArmorItem(ModArmorMaterials.SPACE_SUIT, ArmorItem.Type.BOOTS,
                    new Item.Properties().durability(ArmorItem.Type.BOOTS.getDurability(30))));
}
