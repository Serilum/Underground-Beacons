package com.serilum.undergroundbeacons.mixin;

import com.serilum.undergroundbeacons.data.StoppedBeam;
import net.minecraft.client.renderer.blockentity.state.BeaconRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = BeaconRenderState.class, priority = 1001)
public class BeaconRenderStateMixin implements StoppedBeam {
	@Unique private boolean undergroundBeacons$isStopped = false;

	@Override
	public boolean undergroundBeacons$isStopped() {
		return undergroundBeacons$isStopped;
	}

	@Override
	public void undergroundBeacons$setStopped(boolean isStopped) {
		undergroundBeacons$isStopped = isStopped;
	}
}
