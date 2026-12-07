package io.github.emberbocor.speardispensers.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import io.github.emberbocor.speardispensers.jab.SpearJab;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.world.item.ItemStack;

@Mixin(DefaultDispenseItemBehavior.class)
public abstract class DefaultDispenseItemBehaviorMixin {
    // A jab replaces the whole default dispense: no item thrown, no click, no smoke.
    @Inject(method = "dispense", at = @At("HEAD"), cancellable = true)
    private void speardispensers$jab(BlockSource source, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        if (SpearJab.jab(source, stack, (DefaultDispenseItemBehavior) (Object) this)) {
            cir.setReturnValue(stack);
        }
    }
}
