package com.abel.aov.entity;

import com.abel.aov.AovMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, AovMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<FlorentinoProjEntity>> FLORENTINO_PROJ =
            ENTITY_TYPES.register("florentino_proj", () ->
                    EntityType.Builder.<FlorentinoProjEntity>of(FlorentinoProjEntity::new, MobCategory.MISC)
                            .sized(0.4f, 0.4f)
                            .clientTrackingRange(8)
                            .build("florentino_proj")
            );

    public static final DeferredHolder<EntityType<?>, EntityType<FlorentinoOrbEntity>> FLORENTINO_ORB =
            ENTITY_TYPES.register("florentino_orb", () ->
                    EntityType.Builder.<FlorentinoOrbEntity>of(FlorentinoOrbEntity::new, MobCategory.MISC)
                            .sized(0.6f, 0.6f)
                            .clientTrackingRange(8)
                            .build("florentino_orb")
            );
}