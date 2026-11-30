package com.serilum.undergroundbeacons.util;

import com.serilum.undergroundbeacons.mixin.BeaconBeamSectionInvoker;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;

public class Util {
	public static void addUndergroundBeam(Level level, BlockPos beaconPos, List<BeaconBlockEntity.BeaconBeamSection> beamSections) {
		int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE, beaconPos.getX(), beaconPos.getZ());
		BlockPos.MutableBlockPos checkPos = beaconPos.mutable();
		BeaconBlockEntity.BeaconBeamSection lastSection = null;

		for (int y = beaconPos.getY(); y <= surfaceY; y++) {
			checkPos.setY(y);
			BlockState checkState = level.getBlockState(checkPos);
			if (checkState.getBlock() instanceof BeaconBeamBlock beaconBeamBlock) {
				lastSection = addBeamColour(beamSections, lastSection, beaconBeamBlock.getColor().getTextureDiffuseColor());
			}
			else if (lastSection != null) {
				((BeaconBeamSectionInvoker)lastSection).invokeIncreaseHeight();
			}
		}
	}

	public static BeaconBlockEntity.BeaconBeamSection addBeamColour(List<BeaconBlockEntity.BeaconBeamSection> beamSections, BeaconBlockEntity.BeaconBeamSection lastSection, int colour) {
		if (beamSections.size() <= 1) {
			return addBeamSection(beamSections, colour);
		}

		if (lastSection.getColor() == colour) {
			((BeaconBeamSectionInvoker)lastSection).invokeIncreaseHeight();
			return lastSection;
		}

		return addBeamSection(beamSections, FastColor.ARGB32.average(lastSection.getColor(), colour));
	}

	public static BeaconBlockEntity.BeaconBeamSection addBeamSection(List<BeaconBlockEntity.BeaconBeamSection> beamSections, int colour) {
		BeaconBlockEntity.BeaconBeamSection beamSection = new BeaconBlockEntity.BeaconBeamSection(colour);
		beamSections.add(beamSection);
		return beamSection;
	}
}
