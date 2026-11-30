package com.serilum.undergroundbeacons.mixin;

import com.serilum.undergroundbeacons.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = BeaconBlockEntity.class, priority = 1001)
public class BeaconBlockEntityMixin {
	@ModifyVariable(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getLightBlock(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)I"), ordinal = 1)
	private static BlockState tick_blockState(BlockState blockState, Level level, BlockPos pos, BlockState state, BeaconBlockEntity blockEntity) {
		return Blocks.BEDROCK.defaultBlockState();
	}

	@Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getGameTime()J"))
	private static void tick_getGameTime(Level level, BlockPos pos, BlockState state, BeaconBlockEntity blockEntity, CallbackInfo ci) {
		List<BeaconBlockEntity.BeaconBeamSection> checkingBeamSections = ((BeaconBlockEntityAccessor)blockEntity).getCheckingBeamSections();
		if (checkingBeamSections.isEmpty()) {
			Util.addUndergroundBeam(level, pos, checkingBeamSections);
		}
	}
}
