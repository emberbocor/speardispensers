package io.github.emberbocor.speardispensers.jab;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.math.Transformation;

import io.github.emberbocor.speardispensers.mixin.DisplayInvoker;
import io.github.emberbocor.speardispensers.mixin.ItemDisplayInvoker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;

/** A vanilla item display that pokes the spear out of the dispenser face and back. */
public final class SpearVisual {
    private static final int OUT_START = 2;
    private static final int OUT_TICKS = 2;
    private static final int BACK_START = OUT_START + OUT_TICKS + 1;
    private static final int BACK_TICKS = 3;
    private static final int LIFETIME = BACK_START + BACK_TICKS + 1;
    // The flat item model's tip points to +X +Y; half its diagonal is about 0.707 blocks.
    private static final float HALF_LENGTH = 0.707F;
    private static final float WIDTH = 1.25F;
    private static final float RETRACTED_LENGTH = 0.05F;
    private static final float EXTENDED_LENGTH = 1.25F;
    // Distances of the tip from the dispenser center.
    private static final float RETRACTED_TIP = 0.5F;
    private static final float EXTENDED_TIP = 1.75F;

    private SpearVisual() {
    }

    public static void spawn(ServerLevel level, BlockPos pos, Direction facing, ItemStack stack) {
        // Placed in the space in front so the spear takes that space's light.
        Spear spear = new Spear(level, facing, stack.copyWithCount(1));
        spear.setPos(Vec3.atCenterOf(pos.relative(facing)));
        level.addFreshEntity(spear);
    }

    private static Transformation transformation(Direction facing, float length, float tip) {
        Vector3f translation = new Vector3f(facing.getStepX(), facing.getStepY(), facing.getStepZ())
                .mul(tip - length * HALF_LENGTH - 1.0F);
        return new Transformation(translation, rotation(facing), new Vector3f(length, WIDTH, WIDTH),
                new Quaternionf().rotationZ((float) (-Math.PI / 4)));
    }

    private static Quaternionf rotation(Direction facing) {
        Quaternionf rotation = new Quaternionf();
        return switch (facing) {
            case EAST -> rotation;
            case WEST -> rotation.rotationY((float) Math.PI);
            case SOUTH -> rotation.rotationY((float) (-Math.PI / 2));
            case NORTH -> rotation.rotationY((float) (Math.PI / 2));
            case UP -> rotation.rotationZ((float) (Math.PI / 2));
            case DOWN -> rotation.rotationZ((float) (-Math.PI / 2));
        };
    }

    /** Removes itself after the animation. Never written to disk: a chunk unload or server stop drops it. */
    private static final class Spear extends Display.ItemDisplay {
        private final Direction facing;
        private int age;

        Spear(ServerLevel level, Direction facing, ItemStack stack) {
            super(EntityType.ITEM_DISPLAY, level);
            this.facing = facing;
            ((ItemDisplayInvoker) (Object) this).speardispensers$setItemStack(stack);
            ((ItemDisplayInvoker) (Object) this).speardispensers$setItemTransform(ItemDisplayContext.FIXED);
            ((DisplayInvoker) (Object) this).speardispensers$setTransformation(transformation(facing, RETRACTED_LENGTH, RETRACTED_TIP));
        }

        @Override
        public void tick() {
            super.tick();
            age++;
            if (age == OUT_START) {
                move(EXTENDED_LENGTH, EXTENDED_TIP, OUT_TICKS);
            } else if (age == BACK_START) {
                move(RETRACTED_LENGTH, RETRACTED_TIP, BACK_TICKS);
            } else if (age >= LIFETIME) {
                discard();
            }
        }

        private void move(float length, float tip, int ticks) {
            DisplayInvoker display = (DisplayInvoker) (Object) this;
            display.speardispensers$setTransformation(transformation(facing, length, tip));
            display.speardispensers$setTransformationInterpolationDuration(ticks);
            display.speardispensers$setTransformationInterpolationDelay(0);
        }

        @Override
        public boolean saveAsPassenger(ValueOutput output) {
            return false;
        }
    }
}
