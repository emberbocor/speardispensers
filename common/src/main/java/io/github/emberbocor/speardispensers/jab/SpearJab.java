package io.github.emberbocor.speardispensers.jab;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.jetbrains.annotations.Nullable;

import io.github.emberbocor.speardispensers.mixin.LivingEntityAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class SpearJab {
    private static final PiercingWeapon NO_COMPONENT = new PiercingWeapon(true, false, Optional.empty(), Optional.empty());

    private SpearJab() {
    }

    /** Jabs with a spear that has the vanilla default dispense behavior; the spear stays in the dispenser. */
    public static boolean jab(BlockSource source, ItemStack stack) {
        Holder<List<DispenseBehavior>> behaviors = stack.get(DataComponents.DISPENSE_BEHAVIOR);
        if (!source.state().is(Blocks.DISPENSER) || !stack.is(ItemTags.SPEARS) || behaviors == null
                || !behaviors.is(DispenseBehaviorIds.DEFAULT)) {
            return false;
        }
        ServerLevel level = source.level();
        BlockPos pos = source.pos();
        Direction facing = source.state().getValue(DispenserBlock.FACING);
        SpearFakePlayer player = SpearFakePlayer.get(level);
        Vec3 face = Vec3.atCenterOf(pos).relative(facing, 0.5);
        player.snapTo(face.x, face.y, face.z, facing.getAxis().isHorizontal() ? facing.toYRot() : 0.0F,
                facing == Direction.UP ? -90.0F : facing == Direction.DOWN ? 90.0F : 0.0F);
        PiercingWeapon weapon = stack.getOrDefault(DataComponents.PIERCING_WEAPON, NO_COMPONENT);
        SpearVisual.spawn(level, pos, facing, stack);
        LivingEntity target = findTarget(level, pos, facing, player);
        if (target != null && attack(player, stack, target, weapon, facing)) {
            weapon.makeHitSound(player);
        }
        weapon.makeSound(player);
        return true;
    }

    /** The nearest target in the first space in front, then the second when the first has no collision. */
    @Nullable
    private static LivingEntity findTarget(ServerLevel level, BlockPos pos, Direction facing, Player player) {
        Vec3 center = Vec3.atCenterOf(pos);
        for (int distance = 1; distance <= 2; distance++) {
            BlockPos space = pos.relative(facing, distance);
            LivingEntity target = level.getEntitiesOfClass(LivingEntity.class, new AABB(space), entity -> canTarget(player, entity))
                    .stream()
                    .min(Comparator.comparingDouble(entity -> entity.getBoundingBox().distanceToSqr(center)))
                    .orElse(null);
            if (target != null || !level.getBlockState(space).getCollisionShape(level, space).isEmpty()) {
                return target;
            }
        }
        return null;
    }

    private static boolean canTarget(Player player, LivingEntity entity) {
        return !(entity instanceof ArmorStand) && !entity.isSpectator() && PiercingWeapon.canHitEntity(player, entity);
    }

    /** The vanilla jab of a fully charged attack with the spear in the main hand. */
    private static boolean attack(SpearFakePlayer player, ItemStack stack, LivingEntity target, PiercingWeapon weapon,
            Direction facing) {
        LivingEntityAccessor accessor = (LivingEntityAccessor) (Object) player;
        Holder<SoundEvent> breakSound = stack.get(DataComponents.BREAK_SOUND);
        player.setItemSlot(EquipmentSlot.MAINHAND, stack);
        accessor.speardispensers$detectEquipmentUpdates();
        accessor.speardispensers$setAttackStrengthTicker((int) Math.ceil(player.getCurrentItemAttackStrengthDelay()));
        player.getAdvancements().clearTriggers();
        // Vanilla knockback is horizontal along the attacker's yaw, so up and down jabs push nothing sideways.
        boolean hit = player.stabAttack(EquipmentSlot.MAINHAND, target, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE),
                true, weapon.dealsKnockback() && facing.getAxis().isHorizontal(), weapon.dismounts());
        player.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        accessor.speardispensers$detectEquipmentUpdates();
        if (stack.isEmpty() && breakSound != null) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(), breakSound, player.getSoundSource(),
                    0.8F, 0.8F + player.getRandom().nextFloat() * 0.4F);
        }
        return hit;
    }
}
