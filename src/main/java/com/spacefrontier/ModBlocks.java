package com.spacefrontier;

import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SpaceFrontier.MODID);
    public static final DeferredRegister.Items BLOCK_ITEMS = DeferredRegister.createItems(SpaceFrontier.MODID);

    private static DeferredBlock<Block> block(String name, BlockBehaviour.Properties props) {
        DeferredBlock<Block> b = BLOCKS.registerSimpleBlock(name, props);
        BLOCK_ITEMS.registerSimpleBlockItem(name, b);
        return b;
    }

    private static BlockBehaviour.Properties rock(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(1.5F, 6.0F)
                .requiresCorrectToolForDrops().sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties ore(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(3.0F, 3.0F)
                .requiresCorrectToolForDrops().sound(SoundType.STONE);
    }

    private static BlockBehaviour.Properties dust(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(0.5F).sound(SoundType.SAND);
    }

    private static BlockBehaviour.Properties metal(MapColor color) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(4.0F, 8.0F)
                .requiresCorrectToolForDrops().sound(SoundType.METAL);
    }

    // Planet surfaces
    public static final DeferredBlock<Block> MOON_STONE = block("moon_stone", rock(MapColor.COLOR_GRAY));
    public static final DeferredBlock<Block> MOON_DUST = block("moon_dust", dust(MapColor.COLOR_LIGHT_GRAY));
    public static final DeferredBlock<Block> MARS_ROCK = block("mars_rock", rock(MapColor.COLOR_RED));
    public static final DeferredBlock<Block> MARS_DUST = block("mars_dust", dust(MapColor.COLOR_ORANGE));

    // Ores
    public static final DeferredBlock<Block> TITANIUM_ORE = block("titanium_ore", ore(MapColor.STONE));
    public static final DeferredBlock<Block> MOON_TITANIUM_ORE = block("moon_titanium_ore", ore(MapColor.COLOR_GRAY));
    public static final DeferredBlock<Block> MARS_TITANIUM_ORE = block("mars_titanium_ore", ore(MapColor.COLOR_RED));
    public static final DeferredBlock<Block> MOON_FUEL_ORE = block("moon_fuel_ore",
            ore(MapColor.COLOR_GRAY).lightLevel(state -> 6));
    public static final DeferredBlock<Block> MARS_FUEL_ORE = block("mars_fuel_ore",
            ore(MapColor.COLOR_RED).lightLevel(state -> 6));

    // Wreckage
    public static final DeferredBlock<Block> ISS_HULL = block("iss_hull", metal(MapColor.SNOW));
    public static final DeferredBlock<Block> ISS_PANEL = block("iss_panel", metal(MapColor.COLOR_BLUE));
    public static final DeferredBlock<Block> SCORCHED_HULL = block("scorched_hull", metal(MapColor.COLOR_BLACK));
    public static final DeferredBlock<Block> ROCKET_PLATING = block("rocket_plating", metal(MapColor.SNOW));
    public static final DeferredBlock<Block> METEORITE = block("meteorite",
            rock(MapColor.COLOR_BLACK).strength(4.0F, 8.0F).lightLevel(state -> 3));

    // Rocket launch platform: a 3x3 area of these is needed to launch a rocket
    public static final DeferredBlock<Block> LAUNCH_PAD = block("launch_pad", metal(MapColor.COLOR_GRAY).strength(5.0F, 12.0F));

    // Door (the item is registered separately because a door is two blocks high)
    public static final DeferredBlock<DoorBlock> SPACE_DOOR = BLOCKS.registerBlock("space_door",
            props -> new DoorBlock(BlockSetType.COPPER, props),
            BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops().sound(SoundType.METAL).noOcclusion()
                    .pushReaction(PushReaction.DESTROY));
    public static final DeferredItem<DoubleHighBlockItem> SPACE_DOOR_ITEM = BLOCK_ITEMS.registerItem("space_door",
            props -> new DoubleHighBlockItem(SPACE_DOOR.get(), props));
}
