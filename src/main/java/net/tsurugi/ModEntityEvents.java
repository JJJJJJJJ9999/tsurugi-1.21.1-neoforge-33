package net.tsurugi;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.tsurugi.entity.EnemyTsurugi;
import net.tsurugi.entity.RokuharaSoldier;
import net.tsurugi.entity.ShinkaiBlacksmith;

@EventBusSubscriber(modid = TsurugiMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class ModEntityEvents {
    private ModEntityEvents() {}

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent e) {
        e.put(ModEntities.SOLDIER.get(), RokuharaSoldier.attributes().build());
        e.put(ModEntities.ENEMY.get(), EnemyTsurugi.attributes().build());
        e.put(ModEntities.BLACKSMITH.get(), ShinkaiBlacksmith.attributes().build());
    }
}
