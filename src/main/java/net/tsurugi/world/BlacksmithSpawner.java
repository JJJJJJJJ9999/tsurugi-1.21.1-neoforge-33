package net.tsurugi.world;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.npc.Villager;
import net.tsurugi.ModEntities;
import net.tsurugi.entity.ShinkaiBlacksmith;

/**
 * Shinkai the blacksmith turns up rarely in villages. Every villager near a player is rolled once (and remembered
 * on the villager): a small chance that Shinkai appears beside them, never when another is within 128 blocks.
 */
public final class BlacksmithSpawner {
    private static final String ROLLED = "TsurugiRolled";
    private static final float CHANCE = 0.015F;

    private BlacksmithSpawner() {}

    public static void tick(ServerLevel sl) {
        if (sl.getGameTime() % 200 != 11) return;
        for (ServerPlayer p : sl.players()) {
            List<Villager> list = sl.getEntitiesOfClass(Villager.class, p.getBoundingBox().inflate(40.0));
            for (Villager v : list) {
                if (v.isBaby() || v.getPersistentData().getBoolean(ROLLED)) continue;
                v.getPersistentData().putBoolean(ROLLED, true);
                if (sl.random.nextFloat() >= CHANCE) continue;
                if (!sl.getEntitiesOfClass(ShinkaiBlacksmith.class, v.getBoundingBox().inflate(128.0)).isEmpty()) continue;
                ShinkaiBlacksmith b = ModEntities.BLACKSMITH.get().create(sl);
                if (b == null) continue;
                BlockPos at = v.blockPosition();
                for (int i = 0; i < 8; i++) {
                    BlockPos q = at.offset(sl.random.nextInt(7) - 3, 0, sl.random.nextInt(7) - 3);
                    if (sl.getBlockState(q).isAir() && sl.getBlockState(q.above()).isAir() && sl.getBlockState(q.below()).isSolid()) {
                        at = q;
                        break;
                    }
                }
                b.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, sl.random.nextFloat() * 360.0F, 0.0F);
                b.setPersistenceRequired();
                sl.addFreshEntity(b);
            }
        }
    }
}
