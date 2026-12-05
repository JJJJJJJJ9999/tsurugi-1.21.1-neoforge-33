package net.tsurugi;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.tsurugi.entity.EnemyTsurugi;
import net.tsurugi.entity.RokuharaSoldier;
import net.tsurugi.entity.ShinkaiBlacksmith;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, TsurugiMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<RokuharaSoldier>> SOLDIER = ENTITIES.register("rokuhara_soldier",
            () -> EntityType.Builder.of(RokuharaSoldier::new, MobCategory.MONSTER).sized(0.6F, 1.95F).clientTrackingRange(10).build("rokuhara_soldier"));
    public static final DeferredHolder<EntityType<?>, EntityType<EnemyTsurugi>> ENEMY = ENTITIES.register("enemy_tsurugi",
            () -> EntityType.Builder.of(EnemyTsurugi::new, MobCategory.MONSTER).sized(0.72F, 2.34F).clientTrackingRange(12).build("enemy_tsurugi"));
    public static final DeferredHolder<EntityType<?>, EntityType<ShinkaiBlacksmith>> BLACKSMITH = ENTITIES.register("shinkai_blacksmith",
            () -> EntityType.Builder.of(ShinkaiBlacksmith::new, MobCategory.MONSTER).sized(0.7F, 2.1F).clientTrackingRange(10).build("shinkai_blacksmith"));

    private ModEntities() {}
}
