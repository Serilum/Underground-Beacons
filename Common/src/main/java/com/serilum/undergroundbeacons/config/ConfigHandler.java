package com.serilum.undergroundbeacons.config;

import com.natamus.collective.config.DuskConfig;
import com.serilum.undergroundbeacons.util.Reference;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class ConfigHandler extends DuskConfig {
	public static HashMap<String, List<String>> configMetaData = new HashMap<>();

	@Entry(registry = "block", sync = true) public static String blocksThatStopTheBeam = "minecraft:obsidian";
	@Entry(registry = "block", sync = true) public static String blocksThatStopTheBeacon = "";

	public static void initConfig() {
		configMetaData.put("blocksThatStopTheBeam", Arrays.asList(
			"Blocks where the beam ends, while the beacon below keeps working. Only works for blocks that fully block light, except bedrock."
		));
		configMetaData.put("blocksThatStopTheBeacon", Arrays.asList(
			"Blocks that turn off the beacon below them. Only works for blocks that fully block light, except bedrock."
		));

		DuskConfig.init(Reference.NAME, Reference.MOD_ID, ConfigHandler.class);
	}
}
