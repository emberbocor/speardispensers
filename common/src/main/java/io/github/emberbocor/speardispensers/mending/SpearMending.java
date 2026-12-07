package io.github.emberbocor.speardispensers.mending;

import java.util.ArrayList;
import java.util.List;

import io.github.emberbocor.speardispensers.mixin.ExperienceOrbAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Util;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentEffectComponents;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;

/** Experience orbs within two blocks of a dispenser repair its damaged Mending spears, as Mending does for a player. */
public final class SpearMending {
    private static final int RADIUS = 2;

    private SpearMending() {
    }

    public static void absorb(ServerLevel level, ExperienceOrb orb) {
        BlockPos center = orb.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-RADIUS, -RADIUS, -RADIUS), center.offset(RADIUS, RADIUS, RADIUS))) {
            if (level.getBlockState(pos).is(Blocks.DISPENSER) && level.getBlockEntity(pos) instanceof DispenserBlockEntity dispenser
                    && absorb(level, orb, dispenser)) {
                return;
            }
        }
    }

    /** Uses the orb one experience unit at a time; returns true once the orb is gone. */
    private static boolean absorb(ServerLevel level, ExperienceOrb orb, DispenserBlockEntity dispenser) {
        ExperienceOrbAccessor accessor = (ExperienceOrbAccessor) orb;
        int value = orb.getValue();
        while (true) {
            int left = repair(level, dispenser, value);
            if (left == value) {
                return false;
            }
            dispenser.setChanged();
            int count = accessor.speardispensers$getCount();
            if (left > 0 && count == 1) {
                accessor.speardispensers$setValue(left);
                return false;
            }
            if (left > 0) {
                level.addFreshEntity(new ExperienceOrb(level, orb.getX(), orb.getY(), orb.getZ(), left));
            }
            if (count == 1) {
                orb.discard();
                return true;
            }
            accessor.speardispensers$setCount(count - 1);
        }
    }

    /** {@code ExperienceOrb#repairPlayerItems} with the dispenser's spears instead of the player's equipment. */
    private static int repair(ServerLevel level, DispenserBlockEntity dispenser, int value) {
        List<ItemStack> spears = new ArrayList<>();
        for (int slot = 0; slot < dispenser.getContainerSize(); slot++) {
            ItemStack stack = dispenser.getItem(slot);
            if (stack.is(ItemTags.SPEARS) && stack.isDamaged() && EnchantmentHelper.has(stack, EnchantmentEffectComponents.REPAIR_WITH_XP)) {
                spears.add(stack);
            }
        }
        if (spears.isEmpty()) {
            return value;
        }
        ItemStack stack = Util.getRandom(spears, level.getRandom());
        int durability = EnchantmentHelper.modifyDurabilityToRepairFromXp(level, stack, value);
        int repaired = Math.min(durability, stack.getDamageValue());
        stack.setDamageValue(stack.getDamageValue() - repaired);
        if (repaired > 0) {
            int left = value - repaired * value / durability;
            if (left > 0) {
                return repair(level, dispenser, left);
            }
        }
        return 0;
    }
}
