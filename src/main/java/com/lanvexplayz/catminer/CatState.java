package com.lanvexplayz.catminer;

/** Duck interface injected into LivingEntityRenderState to carry the cat animation data. */
public interface CatState {
	boolean catminer$isActive();

	float catminer$getElapsed();

	void catminer$set(boolean active, float elapsedTicks);
}
