package com.abel.aov;

import com.abel.aov.client.SkillHudData;
import com.abel.aov.entity.ModEntities;
import com.abel.aov.event.AovEventHandler;
import com.abel.aov.hero.HeroRegistry;
import com.abel.aov.item.armor.FlorentinoArmorMaterial;
import com.abel.aov.item.armor.MuradArmorMaterial;
import com.abel.aov.shop.ModShopItems;
import com.abel.aov.shop.ShopHandler;
import com.abel.aov.skill.PlayerSkillData;
import com.abel.aov.skill.SkillHandler;
import com.abel.aov.skill.SkillSetRegistry;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;


// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(AovMod.MODID)
public class AovMod {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "aov";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    // Create a Deferred Register to hold Blocks which will all be registered under the "examplemod" namespace
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    // Create a Deferred Register to hold Items which will all be registered under the "examplemod" namespace
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    // Create a Deferred Register to hold CreativeModeTabs which will all be registered under the "examplemod" namespace
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // Creates a new Block with the id "examplemod:example_block", combining the namespace and path
    public static final DeferredBlock<Block> EXAMPLE_BLOCK = BLOCKS.registerSimpleBlock("example_block", BlockBehaviour.Properties.of().mapColor(MapColor.STONE));
    // Creates a new BlockItem with the id "examplemod:example_block", combining the namespace and path
    public static final DeferredItem<BlockItem> EXAMPLE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("example_block", EXAMPLE_BLOCK);

    // Creates a new food item with the id "examplemod:example_id", nutrition 1 and saturation 2
    public static final DeferredItem<Item> EXAMPLE_ITEM = ITEMS.registerSimpleItem("example_item", new Item.Properties().food(new FoodProperties.Builder()
            .alwaysEdible().nutrition(1).saturationModifier(2f).build()));

    // Creates a creative tab with the id "examplemod:example_tab" for the example item, that is placed after the combat tab
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EXAMPLE_TAB = CREATIVE_MODE_TABS.register("example_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.examplemod")) //The language key for the title of your CreativeModeTab
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> EXAMPLE_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(EXAMPLE_ITEM.get());
                output.accept(ModItems.FLORENTINO_BLADE.get());
                output.accept(ModItems.FLORENTINO_SPHRE.get());
                output.accept(ModItems.FLORENTINO_HILT.get());
                output.accept(ModItems.FLORENTINO_SWORD.get());
                output.accept(ModItems.FLORENTINO_HELMET.get());
                output.accept(ModItems.FLORENTINO_CHESTPLATE.get());
                output.accept(ModItems.FLORENTINO_LEGGINGS.get());
                output.accept(ModItems.FLORENTINO_BOOTS.get());
                output.accept(ModItems.MURAD_SWORD.get());
                output.accept(ModItems.MURAD_HELMET.get());
                output.accept(ModItems.MURAD_CHESTPLATE.get());
                output.accept(ModItems.MURAD_LEGGINGS.get());
                output.accept(ModItems.MURAD_BOOTS.get());// Add the example item to the tab. For your own tabs, this method is preferred over the event
                output.accept(ModShopItems.NANH_FENRIR.get());
                output.accept(ModShopItems.GOD_SWORD.get());
                output.accept(ModShopItems.THE_DEATH_SCYTHE.get());
                output.accept(ModShopItems.LOVING_LONGINUS.get());
                output.accept(ModShopItems.LOST_SHIELD.get());
                output.accept(ModShopItems.DEMON_SWORD.get());
                output.accept(ModShopItems.ARMOR_OF_AGONY.get());
                output.accept(ModShopItems.ICY_CLOAK.get());
                output.accept(ModShopItems.COMPLEX_SWORD.get());
                output.accept(ModShopItems.SWORD_SHIELD.get());
                output.accept(ModShopItems.LEGENDARY_SHIELD.get());
                output.accept(ModShopItems.MURAMASA_SWORD.get());
                output.accept(ModShopItems.STORM_TWIN_BLADES.get());
            }).build());

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public AovMod(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerPayloads);

        // Register the Deferred Register to the mod event bus so blocks get registered
        BLOCKS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so items get registered
        ITEMS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (ExampleMod) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        modContainer.registerConfig(ModConfig.Type.SERVER, AovSkillConfig.CONFIG_SPEC, "aov-skills.toml");

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        //here
        ModItems.ITEMS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        AovEventHandler.register();
        FlorentinoArmorMaterial.ARMOR_MATERIALS.register(modEventBus);
        MuradArmorMaterial.ARMOR_MATERIALS.register(modEventBus);
        ModSounds.SOUNDS.register(modEventBus);
        HeroRegistry.registerAll();
        SkillSetRegistry.registerAll();
        ModShopItems.ITEMS.register(modEventBus);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("HELLO FROM COMMON SETUP");
    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(EXAMPLE_BLOCK_ITEM);

        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
        LOGGER.info("HELLO from server starting");
    }
    private void registerPayloads(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event) {
        final var registrar = event.registrar("1");

        // LockTargetPacket: client → server
        registrar.playToServer(
                com.abel.aov.network.LockTargetPacket.TYPE,
                com.abel.aov.network.LockTargetPacket.STREAM_CODEC,
                (packet, context) -> {
                    context.enqueueWork(() -> {
                        net.minecraft.server.level.ServerPlayer player =
                                (net.minecraft.server.level.ServerPlayer) context.player();
                        packet.targetUUID().ifPresentOrElse(
                                uuid -> com.abel.aov.skill.LockTargetData.setTarget(player, uuid),
                                () -> com.abel.aov.skill.LockTargetData.clearTarget(player)
                        );
                    });
                }
        );

        // SyncLockTargetPacket: server → client
        // Handler ở client được đăng ký trong DirectionalPayloadHandler
        registrar.playToClient(
                com.abel.aov.network.SyncLockTargetPacket.TYPE,
                com.abel.aov.network.SyncLockTargetPacket.STREAM_CODEC,
                (packet, context) -> {
                    context.enqueueWork(() -> {
                        com.abel.aov.client.LockTargetRenderer.lockedTargetUUID =
                                packet.targetUUID().orElse(null);
                    });
                }
        );

        registrar.playToServer(
                com.abel.aov.network.AttackPacket.TYPE,
                com.abel.aov.network.AttackPacket.STREAM_CODEC,
                (packet, context) -> {
                    context.enqueueWork(() -> {
                        net.minecraft.server.level.ServerPlayer player =
                                (net.minecraft.server.level.ServerPlayer) context.player();
                        PlayerSkillData.setNextAttackMoving(player, packet.isMoving());

                        // Nếu đang enhanced → trigger enhanced attack ngay
                        if (PlayerSkillData.isEnhanced(player)) {
                            com.abel.aov.skill.SkillHandler.triggerEnhancedAttack(player);
                        }
                    });
                }
        );

        registrar.playToClient(
                com.abel.aov.network.PlayAnimationPacket.TYPE,
                com.abel.aov.network.PlayAnimationPacket.STREAM_CODEC,
                (packet, context) -> {
                    context.enqueueWork(() -> {
                        Minecraft mc = Minecraft.getInstance();
                        if (mc.player == null) return;
                        // If the animation is already playing (client predicted), just refresh
                        // the timer to avoid restarting it mid-playback.
                        if (packet.animationId().equals(
                                com.abel.aov.client.ClientAnimationHandler.currentAnimation)) {
                            com.abel.aov.client.ClientAnimationHandler.skillAnimationTicksRemaining = 15;
                        } else {
                            com.abel.aov.client.ClientAnimationHandler.currentAnimation = packet.animationId();
                            com.abel.aov.client.ClientAnimationHandler.skillAnimationTicksRemaining = 15;
                            com.abel.aov.client.PlayerAnimationHandler.play(
                                    mc.player, packet.animationId());
                        }
                    });
                }
        );

        registrar.playToClient(
                com.abel.aov.network.SyncSkillDataPacket.TYPE,
                com.abel.aov.network.SyncSkillDataPacket.STREAM_CODEC,
                (packet, context) -> {
                    context.enqueueWork(() -> {
                        SkillHudData.cd1 = packet.cd1();
                        SkillHudData.cd2 = packet.cd2();
                        SkillHudData.cd3 = packet.cd3();
                        SkillHudData.superEnhancedTicks = packet.superEnhancedTicks();
                        SkillHudData.superEnhancedMax = packet.superEnhancedMax();
                        SkillHudData.isEnhanced = packet.isEnhanced();
                        SkillHudData.isSuperEnhanced = packet.isSuperEnhanced();
                        SkillHudData.muradStackCount = packet.muradStackCount();
                        SkillHudData.muradSkill3Unlocked = packet.muradSkill3Unlocked();
                        SkillHudData.muradWindowTicks = packet.muradWindowTicks();
                        SkillHudData.muradWindowMax = packet.muradWindowMax();
                        SkillHudData.muradUnlockTicks = packet.muradUnlockTicks();
                    });
                }
        );

        registrar.playToServer(
                com.abel.aov.network.SkillPacket.TYPE,
                com.abel.aov.network.SkillPacket.STREAM_CODEC,
                (packet, context) -> {
                    context.enqueueWork(() -> {
                        net.minecraft.server.level.ServerPlayer player =
                                (net.minecraft.server.level.ServerPlayer) context.player();

                        // Lấy hero đang active
                        String heroId = com.abel.aov.hero.HeroSystem.getActiveHero(player);
                        if (heroId == null) return; // không có hero active

                        com.abel.aov.skill.SkillSet skillSet =
                                com.abel.aov.skill.SkillSetRegistry.get(heroId);
                        if (skillSet == null) return;

                        switch (packet.skillId()) {
                            case 1 -> skillSet.useSkill1(player);
                            case 2 -> skillSet.useSkill2(player, packet.isMoving());
                            case 3 -> skillSet.useSkill3(player);
                            case 99 -> com.abel.aov.shop.PassiveHandler.activateShield(player); // thêm dòng này
                        }
                    });
                }
        );

        registrar.playToClient(
                com.abel.aov.network.SyncHeroStatsPacket.TYPE,
                com.abel.aov.network.SyncHeroStatsPacket.STREAM_CODEC,
                (packet, context) -> {
                    context.enqueueWork(() -> {
                        com.abel.aov.client.HeroUIData.physicalDamage = packet.physicalDamage();
                        com.abel.aov.client.HeroUIData.magicDamage = packet.magicDamage();
                        com.abel.aov.client.HeroUIData.armor = packet.armor();
                        com.abel.aov.client.HeroUIData.magicResist = packet.magicResist();
                        com.abel.aov.client.HeroUIData.critRate = packet.critRate();
                        com.abel.aov.client.HeroUIData.critDamage = packet.critDamage();
                        com.abel.aov.client.HeroUIData.lifesteal = packet.lifesteal();
                        com.abel.aov.client.HeroUIData.cooldownReduction = packet.cooldownReduction();
                        com.abel.aov.client.HeroUIData.movementSpeed = packet.movementSpeed();
                        com.abel.aov.client.HeroUIData.heroId = packet.heroId();
                    });
                }
        );

        registrar.playToServer(
                com.abel.aov.network.ShopActionPacket.TYPE,
                com.abel.aov.network.ShopActionPacket.STREAM_CODEC,
                (packet, context) -> {
                    context.enqueueWork(() -> {
                        net.minecraft.server.level.ServerPlayer player =
                                (net.minecraft.server.level.ServerPlayer) context.player();
                        ShopHandler.handle(player, packet);
                    });
                }
        );
        registrar.playToClient(
                com.abel.aov.network.SyncEquipmentPacket.TYPE,
                com.abel.aov.network.SyncEquipmentPacket.STREAM_CODEC,
                (packet, context) -> {
                    context.enqueueWork(() -> {
                        com.abel.aov.client.HeroUIData.equippedItemIds = packet.itemIds();
                    });
                }
        );
    }
}
