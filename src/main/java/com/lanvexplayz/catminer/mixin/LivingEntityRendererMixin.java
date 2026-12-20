package com.lanvexplayz.catminer.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import com.lanvexplayz.catminer.CatAnimations;
import com.lanvexplayz.catminer.CatConfig;
import com.lanvexplayz.catminer.CatState;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
	private static final Identifier CATMINER$FRONT = Identifier.fromNamespaceAndPath("catminer", "textures/entity/cat_miner.png");
	private static final Identifier CATMINER$BACK = Identifier.fromNamespaceAndPath("catminer", "textures/entity/cat_miner_back.png");

	private static final int FRAMES = 127;
	private static final int COLUMNS = 6;
	private static final float SHEET_W = 1920.0f;
	private static final float SHEET_H = 3740.0f;
	private static final float FRAME_W = 320.0f;
	private static final float FRAME_H = 170.0f;
	private static final float WIDTH = 4.205273f;
	private static final float HEIGHT = 2.2341797f;
	private static final float HALF = 2.1026366f;

	/** Works out (once per frame, per player) whether the cat should replace the player. Any held item counts. */
	@Inject(
			method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
			at = @At("TAIL")
	)
	private void catminer$extract(LivingEntity entity, LivingEntityRenderState state, float partialTick, CallbackInfo ci) {
		CatState cat = (CatState) state;

		if (!(entity instanceof Player player)) {
			cat.catminer$set(false, 0.0f);
			return;
		}

		boolean hidden = !CatConfig.enabled
				|| player.isSpectator()
				|| player.isInvisible()
				|| (CatConfig.who == CatConfig.Who.ONLY_ME && player != Minecraft.getInstance().player)
				|| (CatConfig.trigger == CatConfig.Trigger.EMPTY_HAND && !player.getMainHandItem().isEmpty());
		float elapsed = CatAnimations.update(player.getId(), player.swinging, hidden, state.ageInTicks);
		cat.catminer$set(elapsed >= 0.0f, Math.max(elapsed, 0.0f));
	}

	/** Replaces the whole player render with the flat punching cat while swinging. */
	@Inject(
			method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/CameraRenderState;)V",
			at = @At("HEAD"),
			cancellable = true
	)
	private void catminer$submit(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
		CatState cat = (CatState) state;

		if (!cat.catminer$isActive()) {
			return;
		}

		ci.cancel();

		float seconds = cat.catminer$getElapsed() / 20.0f;
		int frame = (int) (seconds * 30.0f * CatConfig.speed) % FRAMES;
		float u0 = (frame % COLUMNS) * FRAME_W / SHEET_W;
		float u1 = u0 + FRAME_W / SHEET_W;
		float v0 = (frame / COLUMNS) * FRAME_H / SHEET_H;
		float v1 = v0 + FRAME_H / SHEET_H;
		int light = state.lightCoords;

		poseStack.pushPose();
		poseStack.mulPose(Axis.YP.rotationDegrees(-state.bodyRot));
		poseStack.scale(CatConfig.scale, CatConfig.scale, CatConfig.scale);

		RenderType front = RenderTypes.entityCutoutNoCull(CATMINER$FRONT);
		RenderType back = RenderTypes.entityCutoutNoCull(CATMINER$BACK);

		collector.submitCustomGeometry(poseStack, front, (pose, consumer) ->
				catminer$quad(consumer, pose, -HALF, HALF, 0.006f, u0, u1, v0, v1, light, 1.0f));
		collector.submitCustomGeometry(poseStack, back, (pose, consumer) ->
				catminer$quad(consumer, pose, HALF, -HALF, -0.006f, u0, u1, v0, v1, light, -1.0f));

		poseStack.popPose();
	}

	private static void catminer$quad(VertexConsumer consumer, PoseStack.Pose pose, float xl, float xr, float z,
			float u0, float u1, float v0, float v1, int light, float nz) {
		catminer$vertex(consumer, pose, xl, 0.0f, z, u0, v1, light, nz);
		catminer$vertex(consumer, pose, xr, 0.0f, z, u1, v1, light, nz);
		catminer$vertex(consumer, pose, xr, HEIGHT, z, u1, v0, light, nz);
		catminer$vertex(consumer, pose, xl, HEIGHT, z, u0, v0, light, nz);
	}

	private static void catminer$vertex(VertexConsumer consumer, PoseStack.Pose pose, float x, float y, float z,
			float u, float v, int light, float nz) {
		consumer.addVertex(pose, x, y, z)
				.setColor(255, 255, 255, 255)
				.setUv(u, v)
				.setOverlay(OverlayTexture.NO_OVERLAY)
				.setLight(light)
				.setNormal(pose, 0.0f, 0.0f, nz);
	}
}
