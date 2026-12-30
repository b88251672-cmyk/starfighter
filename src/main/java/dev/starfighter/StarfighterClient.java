package dev.starfighter;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.phys.Vec3;

public class StarfighterClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        LevelRenderEvents.COLLECT_SUBMITS.register(StarfighterClient::submit);
    }

    /** Elytra gliding is synced by vanilla, so no server or networking is needed. */
    public static boolean isShip(Entity entity) {
        return entity instanceof AbstractClientPlayer player
                && player.isFallFlying()
                && !player.isInvisible();
    }

    /** A rocket boosting a glider travels with them, so a rocket close by means boost. */
    private static boolean isBoosting(Minecraft mc, AbstractClientPlayer player) {
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof FireworkRocketEntity && entity.distanceToSqr(player) < 16.0) {
                return true;
            }
        }
        return false;
    }

    private static void submit(LevelRenderContext context) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;

        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        Vec3 camera = context.levelState().cameraRenderState.pos;

        for (AbstractClientPlayer player : mc.level.players()) {
            if (!isShip(player)) continue;
            // Don't draw your own ship into your face in first person.
            if (player == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson()) continue;

            Vec3 pos = player.getPosition(partial);
            PoseStack pose = new PoseStack();
            pose.translate(pos.x - camera.x, pos.y + 0.3 - camera.y, pos.z - camera.z);
                        pose.mulPose(new org.joml.Matrix4f().rotateY((float) Math.toRadians(-player.getViewYRot(partial))));
            pose.mulPose(new org.joml.Matrix4f().rotateX((float) Math.toRadians(player.getViewXRot(partial))));

            boolean boost = isBoosting(mc, player);
            context.submitNodeCollector().submitCustomGeometry(pose, RenderTypes.debugQuads(),
                    (p, buffer) -> ShipModel.draw(p, buffer, boost));
        }
    }
}
