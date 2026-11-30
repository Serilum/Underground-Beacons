package com.serilum.undergroundbeacons.util;

import com.serilum.undergroundbeacons.mixin.BeaconBeamSectionInvoker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Arrays;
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
				lastSection = addBeamColour(beamSections, lastSection, beaconBeamBlock.getColor().getTextureDiffuseColors());
			}
			else if (lastSection != null) {
				((BeaconBeamSectionInvoker)lastSection).invokeIncreaseHeight();
			}
		}
	}

	public static BeaconBlockEntity.BeaconBeamSection addBeamColour(List<BeaconBlockEntity.BeaconBeamSection> beamSections, BeaconBlockEntity.BeaconBeamSection lastSection, float[] colour) {
		if (beamSections.size() <= 1) {
			return addBeamSection(beamSections, colour);
		}

		if (Arrays.equals(lastSection.getColor(), colour)) {
			((BeaconBeamSectionInvoker)lastSection).invokeIncreaseHeight();
			return lastSection;
		}

		return addBeamSection(beamSections, getAverageColour(lastSection.getColor(), colour));
	}

	public static BeaconBlockEntity.BeaconBeamSection addBeamSection(List<BeaconBlockEntity.BeaconBeamSection> beamSections, float[] colour) {
		BeaconBlockEntity.BeaconBeamSection beamSection = new BeaconBlockEntity.BeaconBeamSection(colour);
		beamSections.add(beamSection);
		return beamSection;
	}

	public static float[] getAverageColour(float[] firstColour, float[] secondColour) {
		return new float[]{(firstColour[0] + secondColour[0]) / 2.0F, (firstColour[1] + secondColour[1]) / 2.0F, (firstColour[2] + secondColour[2]) / 2.0F};
	}
}
