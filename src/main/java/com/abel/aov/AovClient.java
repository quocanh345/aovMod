package com.abel.aov;

import com.abel.aov.client.*;
import com.abel.aov.client.renderer.FlorentinoOrbRenderer;
import com.abel.aov.client.renderer.FlorentinoProjRenderer;
import com.abel.aov.entity.ModEntities;
import com.abel.aov.item.FlorentinoSwordItem;
import com.abel.aov.network.AttackPacket;
import com.abel.aov.network.LockTargetPacket;
import com.abel.aov.network.SkillPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.Optional;

import static com.abel.aov.client.ClientAnimationHandler.currentAnimation;
import static com.abel.aov.client.ClientAnimationHandler.skillAnimationTicksRemaining;

@Mod(value = AovMod.MODID, dist = Dist.CLIENT)
public class AovClient {
    public static boolean isFrozen = false;


    public AovClient(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::onRegisterBindings);
        modEventBus.addListener(this::onRegisterRenderers);
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
        NeoForge.EVENT_BUS.addListener(this::onAttackKey);
        NeoForge.EVENT_BUS.addListener(this::onLeftClick);
        NeoForge.EVENT_BUS.addListener(this::onLeftClickBlock);
        NeoForge.EVENT_BUS.addListener(this::onRightClickRaycast);
        NeoForge.EVENT_BUS.addListener(this::onRightClickEntity);
        NeoForge.EVENT_BUS.addListener(LockTargetRenderer::onRenderLevel);
        modContainer.registerExtensionPoint(
                net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,
                net.neoforged.neoforge.client.gui.ConfigurationScreen::new
        );
        NeoForge.EVENT_BUS.addListener(this::onRenderHud);
        modEventBus.addListener(this::onClientSetup);
        NeoForge.EVENT_BUS.addListener(this::onLeftClickBlockEnhanced);
        NeoForge.EVENT_BUS.addListener(this::onLeftClickAttack);
        NeoForge.EVENT_BUS.addListener(this::onRightClickItem);

    }

    private void onRegisterBindings(RegisterKeyMappingsEvent event) {
        event.register(ModKeybinds.SKILL_1);
        event.register(ModKeybinds.SKILL_2);
        event.register(ModKeybinds.SKILL_3);
        event.register(ModKeybinds.OPEN_UI);
        event.register(ModKeybinds.ACTIVE_ITEM);
    }

    private void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(
                ModEntities.FLORENTINO_PROJ.get(), FlorentinoProjRenderer::new);
        event.registerEntityRenderer(
                ModEntities.FLORENTINO_ORB.get(), FlorentinoOrbRenderer::new);
    }

    private void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;

        if (isFrozen) {
            ModKeybinds.SKILL_1.consumeClick();
            ModKeybinds.SKILL_2.consumeClick();
            ModKeybinds.SKILL_3.consumeClick();
            return;
        }

        if (!(mc.player.getMainHandItem().getItem() instanceof FlorentinoSwordItem)) {
            ModKeybinds.SKILL_1.consumeClick();
            ModKeybinds.SKILL_2.consumeClick();
            ModKeybinds.SKILL_3.consumeClick();
            if (currentAnimation != null) {
                PlayerAnimationHandler.stop(mc.player);
                currentAnimation = null;
            }
            return;
        }

        // Đếm ngược skill animation
        if (skillAnimationTicksRemaining > 0) {
            skillAnimationTicksRemaining--;
            return; // Không override animation đang chạy
        }

// Idle/run tự động
        boolean isMoving = mc.player.input.getMoveVector().lengthSquared() > 0;
        ResourceLocation targetAnim = isMoving ? PlayerAnimationHandler.RUN : PlayerAnimationHandler.IDLE;
        if (!targetAnim.equals(currentAnimation)) {
            currentAnimation = targetAnim;
            PlayerAnimationHandler.play(mc.player, targetAnim);
        }

// Skill keys
        if (ModKeybinds.SKILL_1.consumeClick()) {
            if (SkillHudData.cd1 <= 0) {
                PacketDistributor.sendToServer(new SkillPacket(1, false));
                currentAnimation = PlayerAnimationHandler.SKILL1;
                PlayerAnimationHandler.play(mc.player, PlayerAnimationHandler.SKILL1);
                skillAnimationTicksRemaining = 15; // 0.75s = 15 ticks
            }
        }
        if (ModKeybinds.SKILL_2.consumeClick()) {
            if (SkillHudData.cd2 <= 0) {
                boolean moving = mc.player.input.getMoveVector().lengthSquared() > 0;
                PacketDistributor.sendToServer(new SkillPacket(2, moving));
                // Không play animation ở đây nữa — server sẽ gửi về nếu có target
            }
        }
        if (ModKeybinds.SKILL_3.consumeClick()) {
            if (SkillHudData.cd3 <= 0) {
                PacketDistributor.sendToServer(new SkillPacket(3, false));
                currentAnimation = PlayerAnimationHandler.SKILL3;
                PlayerAnimationHandler.play(mc.player, PlayerAnimationHandler.SKILL3);
                skillAnimationTicksRemaining = 10; // 0.5s = 10 ticks
            }
        }
        if (skillAnimationTicksRemaining > 0) {
            skillAnimationTicksRemaining--;
            if (skillAnimationTicksRemaining == 0) {
                currentAnimation = null; // Cho idle/run tiếp quản
            }
            return;
        }
        // Play/stop nhạc theo super enhanced state
        if (SkillHudData.isSuperEnhanced) {
            playSkill3Music();
        } else {
            stopSkill3Music();
        }

        if (ModKeybinds.OPEN_UI.consumeClick()) {
            Minecraft.getInstance().setScreen(new HeroUIScreen());
        }

        if (ModKeybinds.ACTIVE_ITEM.consumeClick()) {
            PacketDistributor.sendToServer(new SkillPacket(99, false)); // dùng skillId 99 cho active item
        }
    }

    private void onLeftClick(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickEmpty event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (!(mc.player.getMainHandItem().getItem() instanceof FlorentinoSwordItem)) return;
        if (LockTargetRenderer.lockedTargetUUID == null) return;

        // Đang enhanced + có locked target → gửi packet trigger enhanced attack
        boolean isMoving = mc.player.input.getMoveVector().lengthSquared() > 0;
        PacketDistributor.sendToServer(new AttackPacket(isMoving));
    }

    // Chuột phải vào entity — chỉ lock LivingEntity
    private void onRightClickEntity(PlayerInteractEvent.EntityInteract event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (!(mc.player.getMainHandItem().getItem() instanceof FlorentinoSwordItem)) return;

        net.minecraft.world.entity.Entity target = event.getTarget();

        if (target instanceof LivingEntity && target != mc.player) {
            // Lock target (override target cũ nếu có)
            PacketDistributor.sendToServer(
                    new LockTargetPacket(Optional.of(target.getUUID())));
        }

        // Chặn interact thông thường
        event.setCanceled(true);
    }

    private void onAttackKey(net.neoforged.neoforge.event.entity.player.AttackEntityEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (!(mc.player.getMainHandItem().getItem() instanceof FlorentinoSwordItem)) return;

        boolean isMoving = mc.player.input.getMoveVector().lengthSquared() > 0;
        PacketDistributor.sendToServer(new AttackPacket(isMoving));
    }

    // Chuột phải vào không khí — unlock
    private void onRightClickRaycast(net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (!event.isUseItem()) return; // chỉ xử lý chuột phải
        if (!(mc.player.getMainHandItem().getItem() instanceof FlorentinoSwordItem)) return;

        // Raycast tầm 50 block theo hướng nhìn
        double range = 50.0;
        net.minecraft.world.phys.Vec3 eyePos = mc.player.getEyePosition();
        net.minecraft.world.phys.Vec3 lookVec = mc.player.getLookAngle();
        net.minecraft.world.phys.Vec3 endPos = eyePos.add(lookVec.scale(range));

        // Tìm entity bị nhìn vào
        net.minecraft.world.entity.Entity target = null;
        double closestDist = range * range;

        for (net.minecraft.world.entity.Entity entity : mc.level.entitiesForRendering()) {
            if (entity == mc.player) continue;
            if (!(entity instanceof LivingEntity)) continue;

            net.minecraft.world.phys.AABB box = entity.getBoundingBox().inflate(0.3);
            java.util.Optional<net.minecraft.world.phys.Vec3> hit = box.clip(eyePos, endPos);

            if (hit.isPresent()) {
                double dist = eyePos.distanceToSqr(hit.get());
                if (dist < closestDist) {
                    closestDist = dist;
                    target = entity;
                }
            }
        }

        if (target != null) {
            // Lock target
            PacketDistributor.sendToServer(
                    new LockTargetPacket(Optional.of(target.getUUID())));
        } else {
            // Click vào không khí → unlock
            PacketDistributor.sendToServer(new LockTargetPacket(Optional.empty()));
        }

        event.setCanceled(true); // cancel interact thông thường
    }

    private void onLeftClickBlock(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (!(mc.player.getMainHandItem().getItem() instanceof FlorentinoSwordItem)) return;
        if (LockTargetRenderer.lockedTargetUUID == null) return;
        if (!mc.player.isUsingItem()) {
            boolean isMoving = mc.player.input.getMoveVector().lengthSquared() > 0;
            PacketDistributor.sendToServer(new AttackPacket(isMoving));
        }
    }

    private void onRenderHud(net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Post event) {
        // Chỉ render sau hotbar layer
        if (event.getName().equals(net.neoforged.neoforge.client.gui.VanillaGuiLayers.HOTBAR)) {
            SkillHudRenderer.onRenderHud(event);
        }
    }

    private void onClientSetup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        // Không dùng enqueueWork — chạy trực tiếp sau khi mod layer đã load xong
        PlayerAnimationHandler.registerFactory();
    }

    private void onLeftClickBlockEnhanced(PlayerInteractEvent.LeftClickBlock event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (!(mc.player.getMainHandItem().getItem() instanceof FlorentinoSwordItem)) return;
        if (!SkillHudData.isEnhanced) return;
        if (LockTargetRenderer.lockedTargetUUID == null) return;

        currentAnimation = PlayerAnimationHandler.ENHANCED;
        PlayerAnimationHandler.play(mc.player, PlayerAnimationHandler.ENHANCED);
        skillAnimationTicksRemaining = 10;
    }

    private net.minecraft.client.resources.sounds.SimpleSoundInstance currentMusic = null;

    private void playSkill3Music() {
        Minecraft mc = Minecraft.getInstance();
        if (currentMusic != null) return;

        AovMod.LOGGER.info("Playing skill3 music, isSuperEnhanced={}", SkillHudData.isSuperEnhanced);

        currentMusic = net.minecraft.client.resources.sounds.SimpleSoundInstance.forMusic(
                ModSounds.SKILL3_THEME.get()
        );
        mc.getSoundManager().play(currentMusic);
    }

    private void stopSkill3Music() {
        if (currentMusic == null) return;
        Minecraft.getInstance().getSoundManager().stop(currentMusic);
        currentMusic = null;
    }

    private void onLeftClickAttack(net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (!event.isAttack()) return; // chỉ xử lý left click
        if (!(mc.player.getMainHandItem().getItem() instanceof FlorentinoSwordItem)) return;
        if (!SkillHudData.isEnhanced) return;
        if (LockTargetRenderer.lockedTargetUUID == null) return;

        boolean isMoving = mc.player.input.getMoveVector().lengthSquared() > 0;
        PacketDistributor.sendToServer(new AttackPacket(isMoving));
        event.setCanceled(true);
    }

    private void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (!(mc.player.getMainHandItem().getItem() instanceof com.abel.aov.shop.ShopItem)) return;

        // Gửi packet equip lên server
        String itemId = net.minecraft.core.registries.BuiltInRegistries.ITEM
                .getKey(mc.player.getMainHandItem().getItem()).toString();
        PacketDistributor.sendToServer(
                new com.abel.aov.network.ShopActionPacket("equip_from_hand", itemId, -1));

        event.setCanceled(true);
    }
}