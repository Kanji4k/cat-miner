package com.lanvexplayz.catminer;

import java.util.HashMap;
import java.util.Map;

/** Tracks, per player, when the current punching animation started and when the last swing happened. */
public final class CatAnimations {
	private static final class Anim {
		float start;
		float lastPunch;
	}

	private static final Map<Integer, Anim> ANIMS = new HashMap<>();

	private CatAnimations() {
	}

	/**
	 * Updates the animation for a player.
	 *
	 * @return elapsed ticks since the animation started, or -1 if the cat should not be shown
	 */
	public static float update(int entityId, boolean swinging, boolean hidden, float now) {
		if (ANIMS.size() > 512) {
			ANIMS.clear();
		}

		Anim anim = ANIMS.get(entityId);

		if (swinging && !hidden) {
			if (anim == null || now < anim.lastPunch || now - anim.lastPunch > CatConfig.holdTicks) {
				anim = new Anim();
				anim.start = now;
				ANIMS.put(entityId, anim);
			}

			anim.lastPunch = now;
		}

		if (anim == null || hidden) {
			return -1.0f;
		}

		if (now < anim.lastPunch || now - anim.lastPunch > CatConfig.holdTicks) {
			ANIMS.remove(entityId);
			return -1.0f;
		}

		return Math.max(0.0f, now - anim.start);
	}
}
