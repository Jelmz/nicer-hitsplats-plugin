package com.nicerhitsplats;

import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;
import net.runelite.client.config.ConfigItem;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import org.junit.Test;

public class PresetTest
{
	@Test
	public void everySettingExistsAndHasTheRightType()
	{
		Map<String, Class<?>> settings = Arrays.stream(NicerHitsplatsConfig.class.getMethods())
			.filter(m -> m.isAnnotationPresent(ConfigItem.class))
			.collect(Collectors.toMap(m -> m.getAnnotation(ConfigItem.class).keyName(), m -> m.getReturnType()));

		for (Preset preset : Preset.values())
		{
			preset.getSettings().forEach((key, value) ->
			{
				Class<?> type = settings.get(key);
				assertNotNull(key, type);
				Class<?> given = value instanceof Integer ? int.class : value instanceof Boolean ? boolean.class : value.getClass();
				assertEquals(key, type, given);
			});
		}
	}
}
