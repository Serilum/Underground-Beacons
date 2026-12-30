package com.serilum.undergroundbeacons.mixin;

import com.serilum.undergroundbeacons.util.Util;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LevelChunk.class, priority = 1001)
public class LevelChunkMixin {
	@Inject(method = "replaceWithPacketData(IILnet/minecraft/network/protocol/game/ClientboundLevelChunkPacketData;)V", at = @At(value = "TAIL"))
	public void replaceWithPacketData(int chunkX, int chunkZ, ClientboundLevelChunkPacketData chunkData, CallbackInfo ci) {
		Util.restoreHeightsAboveBeacons((LevelChunk)(Object)this);
	}
}
