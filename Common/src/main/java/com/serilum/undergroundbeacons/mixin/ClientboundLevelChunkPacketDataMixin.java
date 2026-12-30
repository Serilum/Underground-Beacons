package com.serilum.undergroundbeacons.mixin;

import com.serilum.undergroundbeacons.util.Util;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(value = ClientboundLevelChunkPacketData.class, priority = 1001)
public class ClientboundLevelChunkPacketDataMixin {
	@Shadow private @Final Map<Heightmap.Types, long[]> heightmaps;

	@Inject(method = "<init>(Lnet/minecraft/world/level/chunk/LevelChunk;)V", at = @At(value = "TAIL"))
	public void ClientboundLevelChunkPacketData(LevelChunk levelChunk, CallbackInfo ci) {
		Util.lowerHeightsAboveBeacons(levelChunk, this.heightmaps.get(Heightmap.Types.WORLD_SURFACE));
	}
}
