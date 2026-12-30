package com.serilum.undergroundbeacons.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.serilum.undergroundbeacons.data.StoppedBeam;
import com.serilum.undergroundbeacons.util.Util;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BeaconRenderer.class, priority = 1001)
public class BeaconRendererMixin {
	@Inject(method = "extract", at = @At(value = "TAIL"))
	private static void extract(BlockEntity blockEntity, BeaconRenderState state, float partialTicks, Vec3 cameraPosition, CallbackInfo ci) {
		((StoppedBeam)state).undergroundBeacons$setStopped(Util.hasStoppedBeam(blockEntity));
	}

	@ModifyConstant(method = "submit(Lnet/minecraft/client/renderer/blockentity/state/BeaconRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", constant = @Constant(intValue = 2048))
	public int submit_lastSectionHeight(int lastSectionHeight, BeaconRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
		if (!((StoppedBeam)state).undergroundBeacons$isStopped()) {
			return lastSectionHeight;
		}

		return state.sections.get(state.sections.size() - 1).height();
	}
}
