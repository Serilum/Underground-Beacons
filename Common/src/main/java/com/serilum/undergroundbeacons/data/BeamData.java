package com.serilum.undergroundbeacons.data;

import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

public class BeamData {
	public int beamTopY = Integer.MAX_VALUE;

	public List<BlockState> blocksAbove = null;
	public boolean blocksAboveChanged = false;
	public boolean isCovered = false;
}
