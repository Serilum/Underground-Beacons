package com.serilum.undergroundbeacons.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.serilum.undergroundbeacons.util.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import java.util.List;

@Mixin(value = BeaconRenderer.class, priority = 1001)
public class BeaconRendererMixin {
	@ModifyConstant(method = "render(Lnet/minecraft/world/level/block/entity/BeaconBlockEntity;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;II)V", constant = @Constant(intValue = 1024))
	public int render_lastSectionHeight(int lastSectionHeight, BeaconBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
		if (!Util.hasStoppedBeam(blockEntity)) {
			return lastSectionHeight;
		}

		List<BeaconBlockEntity.BeaconBeamSection> beamSections = blockEntity.getBeamSections();
		return beamSections.get(beamSections.size() - 1).getHeight();
	}
}
