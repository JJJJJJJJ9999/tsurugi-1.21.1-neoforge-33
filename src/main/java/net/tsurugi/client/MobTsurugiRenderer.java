package net.tsurugi.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.tsurugi.TsurugiMod;

/** One renderer for the three humanoid mobs: skin, optional Tsurugi armour layer, size, rifle pose. */
public class MobTsurugiRenderer<T extends Mob> extends HumanoidMobRenderer<T, HumanoidModel<T>> {
    private final ResourceLocation texture;
    private final float size;
    private final boolean rifle;

    /** armour: 0 none, 1 red, 2 yellow. */
    public MobTsurugiRenderer(EntityRendererProvider.Context ctx, String tex, float size, int armour, boolean rifle) {
        super(ctx, new HumanoidModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
        this.texture = ResourceLocation.fromNamespaceAndPath(TsurugiMod.MOD_ID, "textures/entity/"+tex+".png");
        this.size = size;
        this.rifle = rifle;
        if (armour > 0) addLayer(new MobArmorLayer<>(this, ctx.getModelSet(), armour == 2));
    }

    @Override
    public ResourceLocation getTextureLocation(T mob) {
        return texture;
    }

    @Override
    protected void scale(T mob, PoseStack ps, float partial) {
        ps.scale(size, size, size);
    }

    @Override
    public void render(T mob, float yaw, float partial, PoseStack ps, MultiBufferSource buffers, int light) {
        model.rightArmPose = rifle && mob.isAggressive() ? HumanoidModel.ArmPose.BOW_AND_ARROW : HumanoidModel.ArmPose.EMPTY;
        super.render(mob, yaw, partial, ps, buffers, light);
    }
}
