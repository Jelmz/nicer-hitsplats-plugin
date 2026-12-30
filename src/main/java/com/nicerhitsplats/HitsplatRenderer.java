package com.nicerhitsplats;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Actor;
import net.runelite.api.BufferProvider;
import net.runelite.api.Client;
import net.runelite.api.Hitsplat;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.client.callback.RenderCallbackManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Swaps the game's hitsplats for our own.
 * <p>
 * The API can't turn hitsplats off, only everything above an actor at once, including health bars and overhead
 * prayers. So we remove them from the frame instead. The game draws, in order: the scene, the
 * {@link OverlayLayer#ABOVE_SCENE} overlays, everything above actors, the {@link OverlayLayer#UNDER_WIDGETS} overlays.
 * {@link Before} copies the pixels where hitsplats are about to go, and {@link After} puts them back.
 * <p>
 * Everything here runs on the client thread.
 */
@Singleton
class HitsplatRenderer
{
	static final long NANOS_PER_CYCLE = 20_000_000L;

	/**
	 * Half the size of an original hitsplat, which gets wider with the number in it.
	 */
	private static final int HALF_HEIGHT = 13;
	private static final int MIN_HALF_WIDTH = 13;
	private static final int HALF_DIGIT_WIDTH = 4;

	private final Client client;
	private final NicerHitsplatsConfig config;
	private final SplatPainter painter;
	private final RenderCallbackManager renderCallbackManager;

	private final Map<Actor, ActorSplats> actors = new HashMap<>();
	private final List<PixelPatch> patches = new ArrayList<>();
	private final List<Target> targets = new ArrayList<>();

	@Inject
	HitsplatRenderer(Client client, NicerHitsplatsConfig config, SplatPainter painter,
		RenderCallbackManager renderCallbackManager)
	{
		this.client = client;
		this.config = config;
		this.painter = painter;
		this.renderCallbackManager = renderCallbackManager;
	}

	void add(Actor actor, Hitsplat hitsplat, Cause cause)
	{
		int cycle = client.getGameCycle();
		int end = hitsplat.getDisappearsOnGameCycle();
		if (end > cycle)
		{
			int shownFor = Math.max(1, (end - cycle) * config.duration() / 100);
			actors.computeIfAbsent(actor, a -> new ActorSplats()).add(
				new Splat(hitsplat.getHitsplatType(), hitsplat.getAmount(), cause, hitsplat.isOthers(), end,
					cycle + shownFor, System.nanoTime(), shownFor * NANOS_PER_CYCLE),
				cycle);
		}
	}

	void remove(Actor actor)
	{
		actors.remove(actor);
	}

	void removeExpired()
	{
		int cycle = client.getGameCycle();
		actors.values().removeIf(splats -> splats.isFinished(cycle));
	}

	void clear()
	{
		actors.clear();
		patches.clear();
		targets.clear();
	}

	private void before(Graphics2D graphics)
	{
		patches.clear();
		targets.clear();

		int cycle = client.getGameCycle();
		int margin = config.eraseMargin();
		BufferProvider buffer = client.getBufferProvider();

		for (Map.Entry<Actor, ActorSplats> entry : actors.entrySet())
		{
			Actor actor = entry.getKey();
			ActorSplats splats = entry.getValue();
			if (splats.isFinished(cycle))
			{
				continue;
			}

			// Another plugin, such as Entity Hider, may have hidden everything above this actor
			boolean hidden = !renderCallbackManager.addEntity(actor, true);
			if (hidden && !config.showWhenHidden())
			{
				continue;
			}

			Point middle = actor.getCanvasTextLocation(graphics, "", actor.getLogicalHeight() / 2);
			if (middle == null)
			{
				continue;
			}

			targets.add(new Target(splats, middle.getX(), middle.getY(), actor instanceof Player));
			if (hidden)
			{
				// The game won't draw its hitsplats, so there is nothing to put back
				continue;
			}

			for (int slot = 0; slot < ActorSplats.SLOTS; slot++)
			{
				Splat splat = splats.get(slot, cycle);
				if (splat != null)
				{
					patches.add(new PixelPatch(buffer.getPixels(), buffer.getWidth(), buffer.getHeight(),
						originalBounds(splat, slot, middle, margin)));
				}
			}
		}
	}

	private static Rectangle originalBounds(Splat splat, int slot, Point middle, int margin)
	{
		int digits = Integer.toString(splat.getAmount()).length();
		int halfWidth = Math.max(MIN_HALF_WIDTH, digits * HALF_DIGIT_WIDTH + 6) + margin;
		int halfHeight = HALF_HEIGHT + margin;
		return new Rectangle(
			middle.getX() + ActorSplats.OFFSET_X[slot] - halfWidth,
			middle.getY() + ActorSplats.OFFSET_Y[slot] - halfHeight,
			halfWidth * 2,
			halfHeight * 2);
	}

	private void after(Graphics2D graphics)
	{
		BufferProvider buffer = client.getBufferProvider();
		for (PixelPatch patch : patches)
		{
			patch.restore(buffer.getPixels(), buffer.getWidth(), buffer.getHeight());
		}

		int cycle = client.getGameCycle();
		long nanos = System.nanoTime();
		for (Target target : targets)
		{
			for (int slot = 0; slot < ActorSplats.SLOTS; slot++)
			{
				Splat splat = target.splats.getShown(slot, cycle);
				if (splat != null)
				{
					painter.paint(graphics, splat, slot, target.x, target.y, target.player, nanos);
				}
			}
		}

		// Never put this frame's pixels back into a later one
		patches.clear();
		targets.clear();
	}

	private static class Target
	{
		private final ActorSplats splats;
		private final int x;
		private final int y;
		private final boolean player;

		private Target(ActorSplats splats, int x, int y, boolean player)
		{
			this.splats = splats;
			this.x = x;
			this.y = y;
			this.player = player;
		}
	}

	/**
	 * Runs last in its layer, so that the copied pixels include what other plugins drew on the scene.
	 */
	@Singleton
	static class Before extends Overlay
	{
		private final HitsplatRenderer renderer;

		@Inject
		Before(HitsplatRenderer renderer)
		{
			this.renderer = renderer;
			setPosition(OverlayPosition.DYNAMIC);
			setLayer(OverlayLayer.ABOVE_SCENE);
			setPriority(Float.MAX_VALUE);
		}

		@Override
		public Dimension render(Graphics2D graphics)
		{
			renderer.before(graphics);
			return null;
		}
	}

	/**
	 * Runs first in its layer, so that it doesn't erase what other plugins draw there.
	 */
	@Singleton
	static class After extends Overlay
	{
		private final HitsplatRenderer renderer;

		@Inject
		After(HitsplatRenderer renderer)
		{
			this.renderer = renderer;
			setPosition(OverlayPosition.DYNAMIC);
			setLayer(OverlayLayer.UNDER_WIDGETS);
			setPriority(-Float.MAX_VALUE);
		}

		@Override
		public Dimension render(Graphics2D graphics)
		{
			renderer.after(graphics);
			return null;
		}
	}
}
