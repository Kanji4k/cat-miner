package com.lanvexplayz.catminer.mixin;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

import com.lanvexplayz.catminer.CatState;

@Mixin(LivingEntityRenderState.class)
public class LivingEntityRenderStateMixin implements CatState {
	private boolean catminer$active;
	private float catminer$elapsed;

	@Override
	public boolean catminer$isActive() {
		return this.catminer$active;
	}

	@Override
	public float catminer$getElapsed() {
		return this.catminer$elapsed;
	}

	@Override
	public void catminer$set(boolean active, float elapsedTicks) {
		this.catminer$active = active;
		this.catminer$elapsed = elapsedTicks;
	}
}
