package com.abel.aov;

import com.abel.aov.client.*;
import com.abel.aov.client.renderer.FlorentinoOrbRenderer;
import com.abel.aov.client.renderer.FlorentinoProjRenderer;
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
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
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
    }

    private void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;

        boolean holdingFlorentino = mc.player.getMainHandItem().getItem() instanceof FlorentinoSwordItem;
        boolean holdingMurad = mc.player.getMainHandItem().getItem() instanceof MuradSwordItem;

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
            return;
        }

        // Đếm ngược skill animation — không override animation đang chạy
        if (skillAnimationTicksRemaining > 0) {
            skillAnimationTicksRemaining--;
            return;
        }

        // Idle/run tự động theo hero đang cầm
        boolean isMoving = mc.player.input.getMoveVector().lengthSquared() > 0;
        ResourceLocation idleAnim = holdingMurad ? PlayerAnimationHandler.MURAD_IDLE : PlayerAnimationHandler.IDLE;
        ResourceLocation runAnim  = holdingMurad ? PlayerAnimationHandler.MURAD_RUN  : PlayerAnimationHandler.RUN;
        ResourceLocation targetAnim = isMoving ? runAnim : idleAnim;
        if (!targetAnim.equals(currentAnimation)) {
            currentAnimation = targetAnim;
            PlayerAnimationHandler.play(mc.player, targetAnim);
        }

        // Skill keys
        if (ModKeybinds.SKILL_1.consumeClick()) {
            if (SkillHudData.cd1 <= 0) {
                PacketDistributor.sendToServer(new SkillPacket(1, false));
                if (holdingFlorentino) {
                    // Florentino: play animation ngay client-side
                    currentAnimation = PlayerAnimationHandler.SKILL1;
                    PlayerAnimationHandler.play(mc.player, PlayerAnimationHandler.SKILL1);
                    skillAnimationTicksRemaining = 15;
                }
                // Murad: server gửi PlayAnimationPacket("skill1_1"/"skill1_2") về sau
            }
        }
        if (ModKeybinds.SKILL_2.consumeClick()) {
            if (SkillHudData.cd2 <= 0 && holdingFlorentino) {
                boolean moving = mc.player.input.getMoveVector().lengthSquared() > 0;
                PacketDistributor.sendToServer(new SkillPacket(2, moving));
            }
        }
        if (ModKeybinds.SKILL_3.consumeClick()) {
            if (SkillHudData.cd3 <= 0 && holdingFlorentino) {
                PacketDistributor.sendToServer(new SkillPacket(3, false));
                currentAnimation = PlayerAnimationHandler.SKILL3;
                PlayerAnimationHandler.play(mc.player, PlayerAnimationHandler.SKILL3);
                skillAnimationTicksRemaining = 10;
            }
        }
        if (skillAnimationTicksRemaining > 0) {
            skillAnimationTicksRemaining--;
            if (skillAnimationTicksRemaining == 0) {
                currentAnimation = null;
            }
            return;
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

    /**
     * Renders the fake GeckoLib Murad sword in world space at the right-arm bone position.
     * The real MuradSwordItem model has scale [0,0,0] in display.json (invisible in-hand),
     * so this handler provides the visible 3D model via PAL bone world position.
     *
     * Position notes (tune to match actual geo.json):
     *  - Offset (0, -10/16, 0) moves from right_arm shoulder pivot to ~hand grip area.
     *  - GeckoLib's preRender adds (0.5, 0.51, 0.5) centering — compensated below.
     *  - If the sword appears off, adjust the translate values until grip aligns with hand.
     */
    private void onRenderFakeSword(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        ItemStack mainHandStack = mc.player.getMainHandItem();
        if (!(mainHandStack.getItem() instanceof MuradSwordItem swordItem)) return;

        AbstractClientPlayer player = mc.player;
        AovPlayerAnimController controller = PlayerAnimationHandler.getController(player);
        if (controller == null) return;

        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        Vec3 cam = event.getCamera().getPosition();

        // Get right_arm bone world PoseStack (returns null when bone not in active animation)
        PoseStack bonePose = controller.getBoneWorldPositionPoseStack("right_arm", partialTick, cam);
        if (bonePose == null) return;

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();

        // Replace scene matrix with the bone's absolute camera-relative world transform.
        // The RenderLevelStageEvent poseStack is at camera-origin (identity), so this is safe.
        poseStack.last().pose().set(bonePose.last().pose());
        poseStack.last().normal().set(bonePose.last().normal());

        // Offset from shoulder pivot to hand grip along bone-local -Y axis.
        // Tune this value once the actual murad_sword.geo.json geometry is set up.
        poseStack.translate(0.0, -10.0 / 16.0, 0.0);

        // Compensate for GeoItemRenderer.preRender's centering offset (0.5, 0.51, 0.5)
        poseStack.translate(-0.5, -0.51, -0.5);

        // Retrieve the GeckoLib renderer registered for MuradSwordItem
        var ext = IClientItemExtensions.of(swordItem);
        if (!(ext.getCustomRenderer() instanceof MuradSwordRenderer renderer)) {
            poseStack.popPose();
            return;
        }

        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        int packedLight = mc.level.getLightEngine().getRawBrightness(player.blockPosition(), 0);

        renderer.renderByItem(mainHandStack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                poseStack, bufferSource, packedLight, OverlayTexture.NO_OVERLAY);
        bufferSource.endBatch();

        poseStack.popPose();
    }
}