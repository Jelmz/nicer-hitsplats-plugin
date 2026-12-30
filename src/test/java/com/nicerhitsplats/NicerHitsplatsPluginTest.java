package com.nicerhitsplats;

import java.util.ArrayList;
import java.util.List;
import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;
import net.runelite.client.plugins.Plugin;

public class NicerHitsplatsPluginTest
{
	/**
	 * What RuneMod's own launcher loads. Only there when started with the runWithRuneMod task.
	 */
	private static final String[] RUNEMOD = {"com.debugrm.DebugRMPlugin", "com.runemod.RuneModPlugin"};

	@SuppressWarnings("unchecked")
	public static void main(String[] args) throws Exception
	{
		List<Class<? extends Plugin>> plugins = new ArrayList<>();
		for (String name : RUNEMOD)
		{
			try
			{
				plugins.add(Class.forName(name).asSubclass(Plugin.class));
			}
			catch (ClassNotFoundException e)
			{
				// Running without RuneMod
			}
		}
		plugins.add(NicerHitsplatsPlugin.class);

		ExternalPluginManager.loadBuiltin(plugins.toArray(new Class[0]));
		RuneLite.main(args);
	}
}
