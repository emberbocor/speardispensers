package io.github.emberbocor.speardispensers.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import io.github.emberbocor.speardispensers.jab.SpearJab;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(DispenserBlock.class)
public abstract class DispenserBlockMixin {
    // A jab replaces the whole dispense: no item thrown, no click, no smoke. Injected before getItem because Forge moves
    // the item into a container in front (dropperInsertHook) right after it.
    @Inject(method = "dispenseFrom", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/entity/DispenserBlockEntity;getItem(I)Lnet/minecraft/world/item/ItemStack;"),
            locals = LocalCapture.CAPTURE_FAILHARD, cancellable = true)
    private void speardispensers$jab(ServerLevel level, BlockState state, BlockPos pos, CallbackInfo ci,
            BlockEntityType<? extends DispenserBlockEntity> type, DispenserBlockEntity dispenser, BlockSource source, int slot) {
        ItemStack stack = dispenser.getItem(slot);
        if (SpearJab.jab(source, stack)) {
            dispenser.setItem(slot, stack);
            ci.cancel();
        }
    }
}
