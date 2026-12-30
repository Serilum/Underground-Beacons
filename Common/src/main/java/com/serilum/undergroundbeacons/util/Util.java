package com.serilum.undergroundbeacons.util;

import com.natamus.collective.functions.BlockFunctions;
import com.natamus.collective.functions.ConfigFunctions;
import com.serilum.undergroundbeacons.config.ConfigHandler;
import com.serilum.undergroundbeacons.data.BeamData;
import com.serilum.undergroundbeacons.data.CoveredBeacon;
import com.serilum.undergroundbeacons.data.Variables;
import com.serilum.undergroundbeacons.mixin.BeaconBeamSectionInvoker;
import com.serilum.undergroundbeacons.mixin.BeaconBlockEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.LightEngine;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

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
			else if (stopsVanillaBeam(level, checkPos) && isBeaconStoppingBlock(level, checkState)) {
				beamSections.clear();
				return;
			}
			else if (stopsVanillaBeam(level, checkPos) && isBeamStoppingBlock(level, checkState)) {
				return;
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


	public static int getLastBeamY(Level level, BeaconBlockEntity beaconBlockEntity, int surfaceY) {
		BeamData beamData = ((CoveredBeacon)beaconBlockEntity).undergroundBeacons$getBeamData();
		BlockPos beaconPos = beaconBlockEntity.getBlockPos();

		boolean isNewScan = ((BeaconBlockEntityAccessor)beaconBlockEntity).getLastCheckY() < beaconPos.getY();
		if (isNewScan) {
			beamData.beamTopY = getBeamTopY(level, beaconPos, surfaceY);
		}

		return Math.min(surfaceY, beamData.beamTopY);
	}

	public static int getBeamTopY(Level level, BlockPos beaconPos, int surfaceY) {
		BlockPos.MutableBlockPos checkPos = beaconPos.mutable();

		for (int y = beaconPos.getY() + 1; y <= surfaceY; y++) {
			BlockState checkState = level.getBlockState(checkPos.setY(y));
			if (!stopsVanillaBeam(level, checkPos)) {
				continue;
			}

			if (isBeaconStoppingBlock(level, checkState)) {
				return Integer.MAX_VALUE;
			}
			if (isBeamStoppingBlock(level, checkState)) {
				return y - 1;
			}
		}

		return Integer.MAX_VALUE;
	}

	public static boolean hasStoppedBeam(BlockEntity blockEntity) {
		return blockEntity instanceof CoveredBeacon coveredBeacon && coveredBeacon.undergroundBeacons$getBeamData().beamTopY != Integer.MAX_VALUE;
	}


	public static void showBeamToClientsWithoutMod(ServerLevel serverLevel, BeaconBlockEntity beaconBlockEntity) {
		BlockPos beaconPos = beaconBlockEntity.getBlockPos();
		LevelChunk levelChunk = serverLevel.getChunkAt(beaconPos);
		BeamData beamData = ((CoveredBeacon)beaconBlockEntity).undergroundBeacons$getBeamData();

		boolean isFirstCheck = beamData.blocksAbove == null;
		List<BlockState> blocksAbove = getBlocksAbove(levelChunk, beaconPos);
		if (!blocksAbove.equals(beamData.blocksAbove)) {
			beamData.blocksAbove = blocksAbove;
			beamData.blocksAboveChanged = true;
		}

		if (!isFirstCheck) {
			if (serverLevel.getGameTime() % 80L != 60L || beaconBlockEntity.getBeamSections().isEmpty()) {
				return;
			}
		}

		boolean isCovered = isCovered(levelChunk, beaconPos);
		if (isCovered != beamData.isCovered || (isCovered && beamData.blocksAboveChanged)) {
			sendChunkWithBeams(serverLevel, levelChunk);
		}
		beamData.blocksAboveChanged = false;
	}

	public static void sendChunkWithBeams(ServerLevel serverLevel, LevelChunk levelChunk) {
		for (BlockEntity blockEntity : levelChunk.getBlockEntities().values()) {
			if (blockEntity instanceof CoveredBeacon coveredBeacon) {
				BeamData beamData = coveredBeacon.undergroundBeacons$getBeamData();
				beamData.blocksAbove = getBlocksAbove(levelChunk, blockEntity.getBlockPos());
				beamData.blocksAboveChanged = false;
				beamData.isCovered = isCovered(levelChunk, blockEntity.getBlockPos());
			}
		}

		ClientboundLevelChunkWithLightPacket chunkPacket = new ClientboundLevelChunkWithLightPacket(levelChunk, serverLevel.getLightEngine(), null, null);
		for (ServerPlayer serverPlayer : serverLevel.getChunkSource().chunkMap.getPlayers(levelChunk.getPos(), false)) {
			if (!serverLevel.getServer().isSingleplayerOwner(serverPlayer.getGameProfile())) {
				serverPlayer.connection.send(chunkPacket);
			}
		}
	}

	public static void lowerHeightsAboveBeacons(LevelChunk levelChunk, long[] surfaceHeights) {
		for (BlockEntity blockEntity : levelChunk.getBlockEntities().values()) {
			if (!(blockEntity instanceof BeaconBlockEntity)) {
				continue;
			}

			BlockPos beaconPos = blockEntity.getBlockPos();
			if (!isCovered(levelChunk, beaconPos)) {
				continue;
			}

			BlockPos visibleBeamPos = beaconPos;
			while (!stopsVanillaBeam(levelChunk, visibleBeamPos.above())) {
				visibleBeamPos = visibleBeamPos.above();
			}

			SimpleBitStorage heightStorage = new SimpleBitStorage(Mth.ceillog2(levelChunk.getHeight() + 1), 256, surfaceHeights);
			int columnIndex = SectionPos.sectionRelative(beaconPos.getX()) + SectionPos.sectionRelative(beaconPos.getZ()) * 16;
			heightStorage.set(columnIndex, visibleBeamPos.getY() - levelChunk.getMinBuildHeight());
		}
	}

	public static void restoreHeightsAboveBeacons(LevelChunk levelChunk) {
		for (BlockEntity blockEntity : levelChunk.getBlockEntities().values()) {
			if (blockEntity instanceof BeaconBlockEntity) {
				Heightmap.primeHeightmaps(levelChunk, Set.of(Heightmap.Types.WORLD_SURFACE));
				return;
			}
		}
	}

	public static List<BlockState> getBlocksAbove(LevelChunk levelChunk, BlockPos beaconPos) {
		int surfaceY = levelChunk.getHeight(Heightmap.Types.WORLD_SURFACE, beaconPos.getX(), beaconPos.getZ());
		BlockPos.MutableBlockPos checkPos = beaconPos.mutable();
		List<BlockState> blocksAbove = new ArrayList<>();

		for (int y = beaconPos.getY() + 1; y <= surfaceY; y++) {
			blocksAbove.add(levelChunk.getBlockState(checkPos.setY(y)));
		}

		return blocksAbove;
	}

	public static boolean isCovered(LevelChunk levelChunk, BlockPos beaconPos) {
		int surfaceY = levelChunk.getHeight(Heightmap.Types.WORLD_SURFACE, beaconPos.getX(), beaconPos.getZ());
		BlockPos.MutableBlockPos checkPos = beaconPos.mutable();
		boolean isCovered = false;

		for (int y = beaconPos.getY() + 1; y <= surfaceY; y++) {
			BlockState checkState = levelChunk.getBlockState(checkPos.setY(y));
			if (checkState.is(Blocks.BEACON)) {
				return false;
			}

			if (stopsVanillaBeam(levelChunk, checkPos)) {
				if (isBeamStoppingBlock(levelChunk.getLevel(), checkState) || isBeaconStoppingBlock(levelChunk.getLevel(), checkState)) {
					return false;
				}
				isCovered = true;
			}
		}

		return isCovered;
	}

	public static boolean isBeamStoppingBlock(Level level, BlockState blockState) {
		return isInBlockList(level, blockState, ConfigHandler.blocksThatStopTheBeam);
	}

	public static boolean isBeaconStoppingBlock(Level level, BlockState blockState) {
		return isInBlockList(level, blockState, ConfigHandler.blocksThatStopTheBeacon);
	}

	public static boolean isInBlockList(Level level, BlockState blockState, String blockList) {
		Map<Block, Boolean> cachedBlocks = Variables.cachedBlockLists.computeIfAbsent(blockList, (list) -> new ConcurrentHashMap<>());
		return cachedBlocks.computeIfAbsent(blockState.getBlock(), (block) -> ConfigFunctions.isInIdList(blockList, BlockFunctions.getBlockId(level, block)));
	}

	public static boolean stopsVanillaBeam(BlockGetter blockGetter, BlockPos blockPos) {
		BlockState blockState = blockGetter.getBlockState(blockPos);
		if (blockState.getBlock() instanceof BeaconBeamBlock || blockState.is(Blocks.BEDROCK)) {
			return false;
		}

		return blockState.getLightBlock(blockGetter, blockPos) >= LightEngine.MAX_LEVEL;
	}
}
