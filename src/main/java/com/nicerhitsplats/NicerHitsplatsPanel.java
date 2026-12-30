package com.nicerhitsplats;

import com.nicerhitsplats.PreviewBox.Hit;
import com.nicerhitsplats.PreviewBox.Scene;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.inject.Inject;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import net.runelite.api.HitsplatID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

/**
 * Presets, and a preview that follows the settings as they change.
 */
class NicerHitsplatsPanel extends PluginPanel
{
	private static final int FRAME_MILLIS = 33;
	private static final int HELP_WIDTH = 155;

	private static final List<Scene> YOUR_HITS = Arrays.asList(
		scene("Melee", hit(HitsplatID.DAMAGE_ME, 27, AttackStyle.MELEE)),
		scene("Ranged", hit(HitsplatID.DAMAGE_ME, 31, AttackStyle.RANGED)),
		scene("Magic", hit(HitsplatID.DAMAGE_ME, 22, AttackStyle.MAGIC)),
		scene("Special attack", new Hit(HitsplatID.DAMAGE_ME, 41, AttackStyle.MELEE, true, false)),
		scene("Max hit", hit(HitsplatID.DAMAGE_MAX_ME, 48, AttackStyle.MELEE)));
	private static final List<Scene> HELPERS = Arrays.asList(
		scene("Several at once", hit(HitsplatID.DAMAGE_ME, 24, AttackStyle.RANGED), hit(HitsplatID.BLOCK_ME, 0, null),
			hit(HitsplatID.DAMAGE_ME, 3, AttackStyle.THRALL), hit(HitsplatID.DAMAGE_ME, 17, AttackStyle.CANNON)),
		scene("Cannon", hit(HitsplatID.DAMAGE_ME, 17, AttackStyle.CANNON)),
		scene("Thrall", hit(HitsplatID.DAMAGE_ME, 3, AttackStyle.THRALL)),
		scene("Another player", new Hit(HitsplatID.DAMAGE_OTHER, 19, AttackStyle.MAGIC, false, true)));
	private static final List<Scene> ON_YOU = Arrays.asList(
		new Scene("Damage to you", true, Collections.singletonList(hit(HitsplatID.DAMAGE_ME, 12, null))),
		new Scene("Miss", true, Collections.singletonList(hit(HitsplatID.BLOCK_ME, 0, null))),
		new Scene("Heal", true, Collections.singletonList(hit(HitsplatID.HEAL, 18, null))),
		new Scene("Poison", true, Collections.singletonList(hit(HitsplatID.POISON, 6, null))),
		new Scene("Burn", true, Collections.singletonList(hit(HitsplatID.BURN, 5, null))));

	private final ConfigManager configManager;
	private final Timer timer = new Timer(FRAME_MILLIS, e -> repaint());
	private final JButton undo = new JButton("Undo preset");
	/**
	 * The settings as they were before the first preset was tried.
	 */
	private final Map<String, String> before = new HashMap<>();

	@Inject
	NicerHitsplatsPanel(NicerHitsplatsConfig config, ConfigManager configManager, SplatPainter painter)
	{
		this.configManager = configManager;

		JLabel title = new JLabel("Nicer Hitsplats");
		title.setFont(FontManager.getRunescapeBoldFont());
		title.setForeground(ColorScheme.BRAND_ORANGE);
		add(title);

		JPanel presets = new JPanel(new GridLayout(0, 2, 4, 4));
		presets.setBackground(ColorScheme.DARK_GRAY_COLOR);
		for (Preset preset : Preset.values())
		{
			JButton button = new JButton(preset.getLabel());
			button.setToolTipText(preset.getDescription());
			button.setFocusPainted(false);
			button.setFont(FontManager.getRunescapeFont());
			button.setMargin(new Insets(2, 2, 2, 2));
			button.addActionListener(e -> apply(preset));
			presets.add(button);
		}
		add(presets);

		undo.setToolTipText("Go back to your settings from before you tried a preset");
		undo.setFocusPainted(false);
		undo.setFont(FontManager.getRunescapeFont());
		undo.setEnabled(false);
		undo.addActionListener(e -> undo());
		add(undo);

		add(new PreviewBox(painter, config, YOUR_HITS));
		add(new PreviewBox(painter, config, HELPERS));
		add(new PreviewBox(painter, config, ON_YOU));

		// Labels only wrap when told how wide to be
		JLabel help = new JLabel("<html><body style='width: " + HELP_WIDTH + "px'>The preview follows every change you "
			+ "make in this plugin's settings, which are in the plugin list. Presets don't change colours or what is "
			+ "shown.</body></html>");
		help.setFont(FontManager.getRunescapeSmallFont());
		help.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		add(help);
	}

	private void apply(Preset preset)
	{
		preset.getSettings().forEach((key, value) ->
		{
			if (!undo.isEnabled())
			{
				before.put(key, configManager.getConfiguration(NicerHitsplatsConfig.GROUP, key));
			}
			configManager.setConfiguration(NicerHitsplatsConfig.GROUP, key, value);
		});
		undo.setEnabled(true);
	}

	private void undo()
	{
		before.forEach((key, value) ->
		{
			if (value == null)
			{
				configManager.unsetConfiguration(NicerHitsplatsConfig.GROUP, key);
			}
			else
			{
				configManager.setConfiguration(NicerHitsplatsConfig.GROUP, key, value);
			}
		});
		before.clear();
		undo.setEnabled(false);
	}

	/**
	 * Only animates while it is open.
	 */
	@Override
	public void onActivate()
	{
		timer.start();
	}

	@Override
	public void onDeactivate()
	{
		stop();
	}

	void stop()
	{
		timer.stop();
	}

	private static Scene scene(String label, Hit... hits)
	{
		return new Scene(label, false, Arrays.asList(hits));
	}

	private static Hit hit(int type, int amount, AttackStyle style)
	{
		return new Hit(type, amount, style, false, false);
	}
}
