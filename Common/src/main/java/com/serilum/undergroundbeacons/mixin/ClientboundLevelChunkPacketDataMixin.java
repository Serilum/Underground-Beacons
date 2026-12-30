package com.serilum.undergroundbeacons.mixin;

import com.serilum.undergroundbeacons.util.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientboundLevelChunkPacketData.class, priority = 1001)
public class ClientboundLevelChunkPacketDataMixin {
	@Shadow private @Final CompoundTag heightmaps;

	@Inject(method = "<init>(Lnet/minecraft/world/level/chunk/LevelChunk;)V", at = @At(value = "TAIL"))
	public void ClientboundLevelChunkPacketData(LevelChunk levelChunk, CallbackInfo ci) {
		String surfaceKey = Heightmap.Types.WORLD_SURFACE.getSerializationKey();
		long[] surfaceHeights = this.heightmaps.getLongArray(surfaceKey).clone();

		Util.lowerHeightsAboveBeacons(levelChunk, surfaceHeights);
		this.heightmaps.putLongArray(surfaceKey, surfaceHeights);
	}
}
