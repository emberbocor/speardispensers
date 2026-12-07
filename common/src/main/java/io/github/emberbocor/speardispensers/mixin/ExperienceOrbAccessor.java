package io.github.emberbocor.speardispensers.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.world.entity.ExperienceOrb;

@Mixin(ExperienceOrb.class)
public interface ExperienceOrbAccessor {
    @Accessor("count")
    int speardispensers$getCount();

    @Accessor("count")
    void speardispensers$setCount(int count);

    @Invoker("setValue")
    void speardispensers$setValue(int value);
}
