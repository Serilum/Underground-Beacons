package com.serilum.undergroundbeacons.data;

import net.minecraft.world.level.block.Block;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Variables {
	public static Map<String, Map<Block, Boolean>> cachedBlockLists = new ConcurrentHashMap<>();
}
