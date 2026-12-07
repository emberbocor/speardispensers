package io.github.emberbocor.speardispensers.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.mojang.math.Transformation;

import net.minecraft.world.entity.Display;

@Mixin(Display.class)
public interface DisplayInvoker {
    @Invoker("setTransformation")
    void speardispensers$setTransformation(Transformation transformation);

    @Invoker("setTransformationInterpolationDuration")
    void speardispensers$setTransformationInterpolationDuration(int duration);

    @Invoker("setTransformationInterpolationDelay")
    void speardispensers$setTransformationInterpolationDelay(int delay);
}
