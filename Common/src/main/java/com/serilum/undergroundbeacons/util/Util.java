package com.serilum.undergroundbeacons.util;

import net.minecraft.core.BlockPos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.entity.BeaconBeamOwner;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;

public class Util {
	public static void addUndergroundBeam(Level level, BlockPos beaconPos, List<BeaconBeamOwner.Section> beamSections) {
		int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE, beaconPos.getX(), beaconPos.getZ());
		BlockPos.MutableBlockPos checkPos = beaconPos.mutable();
		BeaconBeamOwner.Section lastSection = null;

		for (int y = beaconPos.getY(); y <= surfaceY; y++) {
			BlockState checkState = level.getBlockState(checkPos.setY(y));
			if (checkState.getBlock() instanceof BeaconBeamBlock beaconBeamBlock) {
				lastSection = addBeamColour(beamSections, lastSection, beaconBeamBlock.getColor().getTextureDiffuseColor());
			}
			else if (lastSection != null) {
				lastSection.increaseHeight();
			}
		}
	}

	public static BeaconBeamOwner.Section addBeamColour(List<BeaconBeamOwner.Section> beamSections, BeaconBeamOwner.Section lastSection, int colour) {
		if (beamSections.size() <= 1) {
			return addBeamSection(beamSections, colour);
		}

		if (lastSection.getColor() == colour) {
			lastSection.increaseHeight();
			return lastSection;
		}

		return addBeamSection(beamSections, ARGB.average(lastSection.getColor(), colour));
	}

	public static BeaconBeamOwner.Section addBeamSection(List<BeaconBeamOwner.Section> beamSections, int colour) {
		BeaconBeamOwner.Section beamSection = new BeaconBeamOwner.Section(colour);
		beamSections.add(beamSection);
		return beamSection;
	}
}
