package io.github.emberbocor.speardispensers.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.emberbocor.speardispensers.mending.SpearMending;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;

@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMixin {
    // Same once-a-second cadence as the vanilla orb merge scan.
    @Inject(method = "tick", at = @At("TAIL"))
    private void speardispensers$mendSpears(CallbackInfo ci) {
        ExperienceOrb orb = (ExperienceOrb) (Object) this;
        if (orb.tickCount % 20 == 1 && !orb.isRemoved() && orb.level() instanceof ServerLevel level) {
            SpearMending.absorb(level, orb);
        }
    }
}
