package com.nicerhitsplats;

import com.google.inject.Provides;
import java.awt.image.BufferedImage;
import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.PlayerDespawned;
import net.runelite.api.events.ProjectileMoved;
import net.runelite.api.events.StatChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "Nicer Hitsplats",
	description = "Replaces the damage numbers with clean, animated ones",
	tags = {"hitsplat", "damage", "numbers", "combat", "hit"}
)
public class NicerHitsplatsPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private NicerHitsplatsConfig config;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private HitsplatRenderer renderer;

	@Inject
	private AttackTracker attacks;

	@Inject
	private HitsplatRenderer.Before before;

	@Inject
	private HitsplatRenderer.After after;

	private NicerHitsplatsPanel panel;
	private NavigationButton navigationButton;

	@Override
	protected void startUp()
	{
		overlayManager.add(before);
		overlayManager.add(after);
		clientThread.invoke(() -> attacks.onSpecialEnergy(client.getVarpValue(VarPlayerID.SA_ENERGY)));

		PixelShape shape = HitIcon.SWORD.getShape();
		BufferedImage icon = new BufferedImage(shape.getWidth(), shape.getHeight(), BufferedImage.TYPE_INT_ARGB);
		HitIcon.SWORD.paint(icon, 0, 0, 1, config.meleeColour());
		panel = injector.getInstance(NicerHitsplatsPanel.class);
		navigationButton = NavigationButton.builder()
			.tooltip("Nicer Hitsplats")
			.icon(icon)
			.priority(20)
			.panel(panel)
			.build();
		if (config.sidePanel())
		{
			clientToolbar.addNavigation(navigationButton);
		}
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(before);
		overlayManager.remove(after);
		clientToolbar.removeNavigation(navigationButton);
		panel.stop();
		panel = null;
		navigationButton = null;
		clientThread.invoke(() ->
		{
			renderer.clear();
			attacks.clear();
		});
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied event)
	{
		renderer.add(event.getActor(), event.getHitsplat(), attacks.causeOf(event.getActor(), event.getHitsplat()));
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		attacks.onAnimation(event.getActor());
	}

	@Subscribe
	public void onProjectileMoved(ProjectileMoved event)
	{
		attacks.onProjectile(event.getProjectile());
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		if (event.getVarpId() == VarPlayerID.SA_ENERGY)
		{
			attacks.onSpecialEnergy(event.getValue());
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (event.getGroup().equals(NicerHitsplatsConfig.GROUP) && event.getKey().equals("sidePanel"))
		{
			SwingUtilities.invokeLater(() ->
			{
				if (navigationButton == null)
				{
					return;
				}
				if (config.sidePanel())
				{
					clientToolbar.addNavigation(navigationButton);
				}
				else
				{
					clientToolbar.removeNavigation(navigationButton);
				}
			});
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		attacks.onExperience(event.getSkill(), event.getXp());
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		renderer.remove(event.getNpc());
	}

	@Subscribe
	public void onPlayerDespawned(PlayerDespawned event)
	{
		renderer.remove(event.getPlayer());
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		renderer.removeExpired();
		attacks.removeOld();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGIN_SCREEN || event.getGameState() == GameState.HOPPING)
		{
			renderer.clear();
			attacks.clear();
		}
	}

	@Provides
	NicerHitsplatsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(NicerHitsplatsConfig.class);
	}
}
