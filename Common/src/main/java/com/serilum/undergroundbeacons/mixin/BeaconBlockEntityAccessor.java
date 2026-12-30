package com.serilum.undergroundbeacons.mixin;

import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(value = BeaconBlockEntity.class, priority = 1001)
public interface BeaconBlockEntityAccessor {
	@Accessor List<BeaconBlockEntity.BeaconBeamSection> getCheckingBeamSections();
	@Accessor int getLastCheckY();
}
