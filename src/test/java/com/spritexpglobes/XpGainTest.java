package com.spritexpglobes;

import java.util.ArrayList;
import java.util.List;
import net.runelite.api.Skill;
import net.runelite.api.events.StatChanged;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class XpGainTest
{
	private final SpriteXpGlobesPlugin plugin = new SpriteXpGlobesPlugin();

	@Test
	public void onlyXpGainsShowGlobes()
	{
		// Logging in, then a boost
		setXp(Skill.MAGIC, 1_000);
		setXp(Skill.MAGIC, 1_000);
		assertTrue(plugin.getGlobes().isEmpty());

		setXp(Skill.MAGIC, 1_001);
		assertEquals(1, plugin.getGlobes().size());
	}

	@Test
	public void globesOnScreenAreNeverReplaced()
	{
		final Skill[] skills = Skill.values();
		for (Skill skill : skills)
		{
			setXp(skill, 1_000);
		}
		for (Skill skill : skills)
		{
			setXp(skill, 1_100);
		}

		final List<XpGlobe> before = new ArrayList<>(plugin.getGlobes());
		assertEquals(skills.length, before.size());

		for (Skill skill : skills)
		{
			setXp(skill, 1_200);
		}

		assertEquals(skills.length, plugin.getGlobes().size());
		for (int i = 0; i < skills.length; i++)
		{
			assertSame(before.get(i), plugin.getGlobes().get(i));
		}
	}

	private void setXp(Skill skill, int xp)
	{
		plugin.onStatChanged(new StatChanged(skill, xp, 1, 1));
	}
}
