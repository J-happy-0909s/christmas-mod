package com.example.christmas;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(ChristmasMod.ID)
public class ChristmasMod {
    public static final String ID = "christmas";

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);

    public static final RegistryObject<Block> STOCKING = BLOCKS.register("stocking", () -> new StockingBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(0.5F)
                    .sound(SoundType.WOOL).noCollission().noOcclusion()));

    public static final RegistryObject<Block> FESTIVE_LEAVES = BLOCKS.register("festive_leaves",
            () -> new FestiveLeavesBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.2F)
                    .sound(SoundType.GRASS).noOcclusion()
                    .lightLevel(state -> state.getValue(FestiveLeavesBlock.DECOR) == Decor.LIGHTS ? 12 : 0)));
    public static final RegistryObject<Block> SAPLING = BLOCKS.register("christmas_sapling",
            () -> new ChristmasSaplingBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT)
                    .noCollission().randomTicks().instabreak().sound(SoundType.GRASS)));
    public static final RegistryObject<Block> TREE_STAR = BLOCKS.register("tree_star",
            () -> new TreeStarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).instabreak()
                    .sound(SoundType.AMETHYST).noCollission().noOcclusion().lightLevel(state -> 14)));

    public static final RegistryObject<Item> FESTIVE_LEAVES_ITEM = blockItem("festive_leaves", FESTIVE_LEAVES);
    public static final RegistryObject<Item> SAPLING_ITEM = blockItem("christmas_sapling", SAPLING);
    public static final RegistryObject<Item> TREE_STAR_ITEM = blockItem("tree_star", TREE_STAR);
    public static final RegistryObject<Item> RED_BAUBLE = ornamentItem("red_bauble", Decor.RED);
    public static final RegistryObject<Item> GOLD_BAUBLE = ornamentItem("gold_bauble", Decor.GOLD);
    public static final RegistryObject<Item> BLUE_BAUBLE = ornamentItem("blue_bauble", Decor.BLUE);
    public static final RegistryObject<Item> STRING_LIGHTS = ITEMS.register("string_lights",
            () -> new StringLightsItem(12, true, new Item.Properties()));
    public static final RegistryObject<Item> SHORT_LIGHTS = ITEMS.register("short_string_lights",
            () -> new StringLightsItem(6, false, new Item.Properties()));
    public static final RegistryObject<Item> LONG_LIGHTS = ITEMS.register("long_string_lights",
            () -> new StringLightsItem(24, false, new Item.Properties()));

    public static final RegistryObject<Block> HANGING_RED = hanging("hanging_red_bauble", RED_BAUBLE);
    public static final RegistryObject<Block> HANGING_GOLD = hanging("hanging_gold_bauble", GOLD_BAUBLE);
    public static final RegistryObject<Block> HANGING_BLUE = hanging("hanging_blue_bauble", BLUE_BAUBLE);

    public static final RegistryObject<Block> MINI_TREE = BLOCKS.register("mini_tree",
            () -> new MiniTreeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.3F)
                    .sound(SoundType.GRASS).noOcclusion()
                    .lightLevel(state -> state.getValue(MiniTreeBlock.DECOR) == Decor.LIGHTS ? 12 : 0)));
    public static final RegistryObject<Item> MINI_TREE_ITEM = ITEMS.register("mini_tree",
            () -> new DoubleHighBlockItem(MINI_TREE.get(), new Item.Properties()));

    public static final RegistryObject<EntityType<StringLightsEntity>> LIGHTS_ENTITY = ENTITIES.register("string_lights",
            () -> EntityType.Builder.<StringLightsEntity>of(StringLightsEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(8).updateInterval(20).build("christmas:string_lights"));

    public static final RegistryObject<Item> STOCKING_ITEM = ITEMS.register("stocking",
            () -> new BlockItem(STOCKING.get(), new Item.Properties()));
    public static final RegistryObject<Item> GIFT_BOX = ITEMS.register("gift_box",
            () -> new GiftBoxItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> HOT_COCOA = ITEMS.register("hot_cocoa",
            () -> new HotCocoaItem(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Item> BIG_SNOWBALL_ITEM = ITEMS.register("big_snowball",
            () -> new BigSnowballItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SLEIGH_BELL = ITEMS.register("sleigh_bell",
            () -> new SleighBellItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<EntityType<BigSnowball>> SNOWBALL_ENTITY = ENTITIES.register("big_snowball",
            () -> EntityType.Builder.<BigSnowball>of(BigSnowball::new, MobCategory.MISC)
                    .sized(0.45F, 0.43F).clientTrackingRange(8).updateInterval(2).build("christmas:big_snowball"));
    public static final RegistryObject<EntityType<SantaSleigh>> SANTA_ENTITY = ENTITIES.register("santa_sleigh",
            () -> EntityType.Builder.<SantaSleigh>of(SantaSleigh::new, MobCategory.MISC)
                    .sized(2.0F, 2.0F).clientTrackingRange(12).updateInterval(2).build("christmas:santa_sleigh"));

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.christmas"))
            .icon(() -> new ItemStack(GIFT_BOX.get()))
            .displayItems((params, output) -> {
                output.accept(GIFT_BOX.get());
                output.accept(STOCKING_ITEM.get());
                output.accept(HOT_COCOA.get());
                output.accept(SAPLING_ITEM.get());
                output.accept(FESTIVE_LEAVES_ITEM.get());
                output.accept(TREE_STAR_ITEM.get());
                output.accept(RED_BAUBLE.get());
                output.accept(GOLD_BAUBLE.get());
                output.accept(BLUE_BAUBLE.get());
                output.accept(SHORT_LIGHTS.get());
                output.accept(STRING_LIGHTS.get());
                output.accept(LONG_LIGHTS.get());
                output.accept(MINI_TREE_ITEM.get());
                output.accept(BIG_SNOWBALL_ITEM.get());
                output.accept(SLEIGH_BELL.get());
            })
            .build());

    private static RegistryObject<Item> blockItem(String name, RegistryObject<Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private static RegistryObject<Item> ornamentItem(String name, Decor decor) {
        return ITEMS.register(name, () -> new OrnamentItem(decor, new Item.Properties()));
    }

    private static RegistryObject<Block> hanging(String name, RegistryObject<Item> item) {
        return BLOCKS.register(name, () -> new HangingBaubleBlock(item,
                BlockBehaviour.Properties.of().instabreak().sound(SoundType.GLASS).noCollission()
                        .noOcclusion().lightLevel(state -> 8)));
    }

    public static Block hangingBauble(Decor decor) {
        return switch (decor) {
            case RED -> HANGING_RED.get();
            case GOLD -> HANGING_GOLD.get();
            default -> HANGING_BLUE.get();
        };
    }

    public static Item ornament(Decor decor) {
        return switch (decor) {
            case RED -> RED_BAUBLE.get();
            case GOLD -> GOLD_BAUBLE.get();
            case BLUE -> BLUE_BAUBLE.get();
            default -> STRING_LIGHTS.get();
        };
    }

    public ChristmasMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        ENTITIES.register(bus);
    }
}
