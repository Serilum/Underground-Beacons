package com.serilum.undergroundbeacons.mixin;

import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = BeaconBlockEntity.BeaconBeamSection.class, priority = 1001)
public interface BeaconBeamSectionInvoker {
	@Invoker("increaseHeight")
	void invokeIncreaseHeight();
}
