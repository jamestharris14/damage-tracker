package com.damagestyletracker;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class DamageStyleTrackerPluginTest
{
	@SuppressWarnings("unchecked")
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(DamageStyleTrackerPlugin.class);
		RuneLite.main(args);
	}
}
