package io.github.emberbocor.speardispensers.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.world.entity.Display;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

@Mixin(Display.ItemDisplay.class)
public interface ItemDisplayInvoker {
    @Invoker("setItemStack")
    void speardispensers$setItemStack(ItemStack stack);

    @Invoker("setItemTransform")
    void speardispensers$setItemTransform(ItemDisplayContext context);
}
