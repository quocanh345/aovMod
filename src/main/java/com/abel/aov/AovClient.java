package com.abel.aov;

import com.abel.aov.client.*;
import com.abel.aov.client.renderer.FlorentinoOrbRenderer;
import com.abel.aov.client.renderer.FlorentinoProjRenderer;
import com.abel.aov.client.renderer.MuradRingRenderer;
import com.abel.aov.client.renderer.MuradSlashRenderer;
import com.abel.aov.client.renderer.MuradSwordRenderer;
import com.abel.aov.entity.ModEntities;
import com.abel.aov.item.FlorentinoSwordItem;
import com.abel.aov.item.MuradSwordItem;
import com.abel.aov.network.AttackPacket;
import com.abel.aov.network.LockTargetPacket;
import com.abel.aov.network.SkillPacket;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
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
        NeoForge.EVENT_BUS.addListener(this::onRenderFakeSword);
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
        event.registerEntityRenderer(
                ModEntities.MURAD_RING.get(), MuradRingRenderer::new);
        event.registerEntityRenderer(
                ModEntities.MURAD_SLASH.get(), MuradSlashRenderer::new);
    }

    private void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;

        boolean holdingFlorentino = mc.player.getMainHandItem().getItem() instanceof FlorentinoSwordItem;
        boolean holdingMurad = mc.player.getMainHandItem().getItem() instanceof MuradSwordItem;

        // Suppress vanilla arm-swing animation for all heroes — PAL handles all animations.
        if ((holdingFlorentino || holdingMurad) && mc.player.swinging) {
            mc.player.swinging = false;
        }

        if (isFrozen) {
            ModKeybinds.SKILL_1.consumeClick();
            ModKeybinds.SKILL_2.consumeClick();
            ModKeybinds.SKILL_3.consumeClick();
            return;
        }

        if (!holdingFlorentino && !holdingMurad) {
            ModKeybinds.SKILL_1.consumeClick();
            ModKeybinds.SKILL_2.consumeClick();
            ModKeybinds.SKILL_3.consumeClick();
            if (currentAnimation != null) {
                PlayerAnimationHandler.stop(mc.player);
                currentAnimation = null;
            }
            ClientAnimationHandler.muradSkillPhase = 0;
            return;
        }

        // Reset Murad local phase when skill is on cooldown (server reset the phase).
        if (holdingMurad && SkillHudData.cd1 > 0) {
            ClientAnimationHandler.muradSkillPhase = 0;
        }

        // ── Skill keys: processed BEFORE countdown to avoid input delay ──────────
        // Skill activations override any currently-playing animation immediately.
        if (ModKeybinds.SKILL_1.consumeClick()) {
            if (SkillHudData.cd1 <= 0) {
                PacketDistributor.sendToServer(new SkillPacket(1, false));
                if (holdingFlorentino) {
                    currentAnimation = PlayerAnimationHandler.SKILL1;
                    PlayerAnimationHandler.play(mc.player, PlayerAnimationHandler.SKILL1);
                    skillAnimationTicksRemaining = 15;
                } else if (holdingMurad) {
                    // Play immediately based on local phase — don't wait for server round-trip.
                    ResourceLocation anim = muradSkill1AnimForPhase(ClientAnimationHandler.muradSkillPhase);
                    if (anim != null) {
                        currentAnimation = anim;
                        PlayerAnimationHandler.play(mc.player, anim);
                        skillAnimationTicksRemaining = 15;
                    }
                    ClientAnimationHandler.muradSkillPhase = (ClientAnimationHandler.muradSkillPhase + 1) % 3;
                }
            }
        }
        if (ModKeybinds.SKILL_2.consumeClick()) {
            if (SkillHudData.cd2 <= 0) {
                boolean moving = mc.player.input.getMoveVector().lengthSquared() > 0;
                if (holdingFlorentino || holdingMurad) {
                    PacketDistributor.sendToServer(new SkillPacket(2, moving));
                }
            }
        }
        if (ModKeybinds.SKILL_3.consumeClick()) {
            if (SkillHudData.cd3 <= 0) {
                if (holdingFlorentino) {
                    PacketDistributor.sendToServer(new SkillPacket(3, false));
                    currentAnimation = PlayerAnimationHandler.SKILL3;
                    PlayerAnimationHandler.play(mc.player, PlayerAnimationHandler.SKILL3);
                    skillAnimationTicksRemaining = 10;
                } else if (holdingMurad && SkillHudData.muradSkill3Unlocked) {
                    PacketDistributor.sendToServer(new SkillPacket(3, false));
                }
            }
        }

        // ── Animation countdown: only prevents idle/run from overriding ──────────
        if (skillAnimationTicksRemaining > 0) {
            skillAnimationTicksRemaining--;
            if (skillAnimationTicksRemaining == 0) currentAnimation = null;
            return;
        }

        // ── Idle/run auto-play ────────────────────────────────────────────────────
        boolean isMoving = mc.player.input.getMoveVector().lengthSquared() > 0;
        ResourceLocation idleAnim = holdingMurad ? PlayerAnimationHandler.MURAD_IDLE : PlayerAnimationHandler.IDLE;
        ResourceLocation runAnim  = holdingMurad ? PlayerAnimationHandler.MURAD_RUN  : PlayerAnimationHandler.RUN;
        ResourceLocation targetAnim = isMoving ? runAnim : idleAnim;
        if (!targetAnim.equals(currentAnimation)) {
            currentAnimation = targetAnim;
            PlayerAnimationHandler.play(mc.player, targetAnim);
        }

        // ── Drive idle/run for other players visible to this client ─────────────
        if (mc.level != null) {
            for (AbstractClientPlayer p : mc.level.players()) {
                if (p == mc.player) continue;
                var pItem = p.getMainHandItem().getItem();
                boolean pFlorentino = pItem instanceof FlorentinoSwordItem;
                boolean pMurad = pItem instanceof MuradSwordItem;
                if (!pFlorentino && !pMurad) {
                    ClientAnimationHandler.otherPlayerAnims.remove(p.getUUID());
                    continue;
                }
                boolean pMoving = p.getDeltaMovement().horizontalDistanceSqr() > 0.001;
                ResourceLocation pTarget = pMoving
                        ? (pMurad ? PlayerAnimationHandler.MURAD_RUN : PlayerAnimationHandler.RUN)
                        : (pMurad ? PlayerAnimationHandler.MURAD_IDLE : PlayerAnimationHandler.IDLE);
                ResourceLocation prev = ClientAnimationHandler.otherPlayerAnims.get(p.getUUID());
                if (!pTarget.equals(prev)) {
                    ClientAnimationHandler.otherPlayerAnims.put(p.getUUID(), pTarget);
                    PlayerAnimationHandler.play(p, pTarget);
                }
            }
        }

        // Nhạc super enhanced — chỉ Florentino
        if (holdingFlorentino) {
            if (SkillHudData.isSuperEnhanced) {
                playSkill3Music();
            } else {
                stopSkill3Music();
            }
        }

        if (ModKeybinds.OPEN_UI.consumeClick()) {
            Minecraft.getInstance().setScreen(new HeroUIScreen());
        }

        if (ModKeybinds.ACTIVE_ITEM.consumeClick()) {
            PacketDistributor.sendToServer(new SkillPacket(99, false));
        }
    }

    private static ResourceLocation muradSkill1AnimForPhase(int phase) {
        return switch (phase) {
            case 0 -> PlayerAnimationHandler.MURAD_SKILL1_1;
            case 1 -> PlayerAnimationHandler.MURAD_SKILL1_2;
            default -> null; // phase 2: no animation
        };
    }

    private void onLeftClick(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickEmpty event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (!isHoldingHeroSword(mc)) return;
        if (LockTargetRenderer.lockedTargetUUID == null) return;

        boolean isMoving = mc.player.input.getMoveVector().lengthSquared() > 0;
        PacketDistributor.sendToServer(new AttackPacket(isMoving));
    }

    // Chuột phải vào entity — chỉ lock LivingEntity
    private void onRightClickEntity(PlayerInteractEvent.EntityInteract event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (!isHoldingHeroSword(mc)) return;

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
        if (!isHoldingHeroSword(mc)) return;

        boolean isMoving = mc.player.input.getMoveVector().lengthSquared() > 0;
        PacketDistributor.sendToServer(new AttackPacket(isMoving));
    }

    // Chuột phải vào không khí — unlock
    private void onRightClickRaycast(net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (!event.isUseItem()) return; // chỉ xử lý chuột phải
        if (!isHoldingHeroSword(mc)) return;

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
        if (!isHoldingHeroSword(mc)) return;
        // Always prevent block breaking when holding any hero sword.
        event.setCanceled(true);
        if (LockTargetRenderer.lockedTargetUUID != null && !mc.player.isUsingItem()) {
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

    private static boolean isHoldingHeroSword(Minecraft mc) {
        var item = mc.player.getMainHandItem().getItem();
        return item instanceof FlorentinoSwordItem || item instanceof MuradSwordItem;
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

    private MuradSwordRenderer swordRenderer;
    private MuradSwordRenderer getOrCreateSwordRenderer() {
        if (swordRenderer == null) swordRenderer = new MuradSwordRenderer();
        return swordRenderer;
    }

    private void onRenderFakeSword(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        if (mc.options.getCameraType() == net.minecraft.client.CameraType.FIRST_PERSON) return;

        ItemStack mainHandStack = mc.player.getMainHandItem();
        if (!(mainHandStack.getItem() instanceof MuradSwordItem)) return;

        AovPlayerAnimController controller = PlayerAnimationHandler.getController(mc.player);
        if (controller == null) return;

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Vec3 cam = event.getCamera().getPosition();

        PoseStack bonePose = controller.getSwordWorldPositionPoseStack(partialTick, cam);
        if (bonePose == null) return;

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        poseStack.last().pose().set(bonePose.last().pose());
        poseStack.last().normal().set(bonePose.last().normal());
        poseStack.translate(-0.5, -0.51, -0.5);

        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        getOrCreateSwordRenderer().renderByItem(mainHandStack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                poseStack, bufferSource, net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY);
        bufferSource.endBatch();
        poseStack.popPose();
    }
}