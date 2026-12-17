/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.systems.modules.world;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.*;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.FindItemResult;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.meteorclient.utils.player.PlayerUtils;
import meteordevelopment.meteorclient.utils.player.Rotations;
import meteordevelopment.meteorclient.utils.world.BlockUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.block.AbstractFireBlock;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

import java.util.Set;

public class Flamethrower extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Double> distance = sgGeneral.add(new DoubleSetting.Builder()
        .name("distance")
        .description("The maximum distance the entity can be to be roasted.")
        .defaultValue(4)
        .range(0, 6)
        .build()
    );

    private final Setting<Boolean> antiBreak = sgGeneral.add(new BoolSetting.Builder()
        .name("anti-break")
        .description("Prevents flint and steel from being broken.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Boolean> putOutFire = sgGeneral.add(new BoolSetting.Builder()
        .name("put-out-fire")
        .description("Tries to put out the fire when an entity is low health, so the items don't burn.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Boolean> targetBabies = sgGeneral.add(new BoolSetting.Builder()
        .name("target-babies")
        .description("If checked babies will also be killed.")
        .defaultValue(false)
        .build()
    );

    private final Setting<Integer> tickInterval = sgGeneral.add(new IntSetting.Builder()
        .name("tick-interval")
        .description("The delay in ticks between setting entities on fire.")
        .defaultValue(5)
        .build()
    );

    private final Setting<Boolean> rotate = sgGeneral.add(new BoolSetting.Builder()
        .name("rotate")
        .description("Rotates server-side towards the fire being started.")
        .defaultValue(true)
        .build()
    );

    private final Setting<Set<EntityType<?>>> entities = sgGeneral.add(new EntityTypeListSetting.Builder()
        .name("entities")
        .description("Entities to cook.")
        .defaultValue(
            EntityType.PIG,
            EntityType.COW,
            EntityType.SHEEP,
            EntityType.CHICKEN,
            EntityType.RABBIT
        )
        .build()
    );

    private int ticks = 0;

    public Flamethrower() {
        super(Categories.World, "flamethrower", "Ignites every alive piece of food.");
    }

    @Override
    public void onDeactivate() {
        ticks = 0;
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        for (Entity entity : mc.world.getEntities()) {
            if (!isValidTarget(entity)) continue;

            if (doAction(entity)) return;
        }
    }

    private boolean doAction(Entity entity) {
        BlockPos feetPos = entity.getBlockPos();
        BlockPos groundPos = feetPos.down();
        BlockState feetState = mc.world.getBlockState(feetPos);

        // Put out nearby fire if the entity gets low enough on health
        if (putOutFire.get() && entity instanceof LivingEntity animal && animal.getHealth() < 2) {
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 0; y++) {
                    for (int z = -1; z <= 1; z++) {
                        BlockPos relativePos = feetPos.add(x, y, z);
                        if (mc.world.getBlockState(relativePos).getBlock() instanceof AbstractFireBlock) {
                            breakBlock(relativePos);
                            return true;
                        }
                    }
                }
            }
        }

        if (!entity.isOnFire() && getFireItem().found()) {
            // Remove grass/flowers in the way
            if (ticks >= tickInterval.get() - 1 && !(feetState.getBlock() instanceof AbstractFireBlock)) {
                if (BlockUtils.canBreak(feetPos, feetState) && BlockUtils.canInstaBreak(feetPos)) {
                    breakBlock(feetPos);
                    return true;
                }
            }

            // Ignite!
            if (ticks++ >= tickInterval.get() && AbstractFireBlock.canPlaceAt(mc.world, feetPos, Direction.DOWN)) {
                placeFire(feetPos, groundPos);
                ticks = 0;
                return true;
            }
        }
        return false;
    }

    private void breakBlock(BlockPos blockPos) {
        if (rotate.get()) {
            Rotations.rotate(Rotations.getYaw(blockPos), Rotations.getPitch(blockPos), -100, () -> BlockUtils.breakBlock(blockPos, true));
        } else {
            BlockUtils.breakBlock(blockPos, true);
        }
    }

    private void placeFire(BlockPos feetPos, BlockPos groundPos) {
        Vec3d point = Vec3d.ofBottomCenter(feetPos);
        if (rotate.get()) {
            Rotations.rotate(Rotations.getYaw(point), Rotations.getPitch(point), -100, () -> interact(point, groundPos));
        } else {
            interact(point, groundPos);
        }
    }

    private void interact(Vec3d point, BlockPos blockPos) {
        FindItemResult tool = getFireItem();
        if (!tool.found()) return;

        InvUtils.swap(tool.slot(), true);

        BlockUtils.interact(new BlockHitResult(point, Direction.UP, blockPos, false), tool.getHand(), false);

        InvUtils.swapBack();
    }

    private FindItemResult getFireItem() {
        return InvUtils.findInHotbar(stack -> {
            if (stack.isOf(Items.FLINT_AND_STEEL)) {
                return !antiBreak.get() || stack.getDamage() < stack.getMaxDamage() - 1;
            }
            return stack.isOf(Items.FIRE_CHARGE);
        });
    }

    private boolean isValidTarget(Entity entity) {
        if (!PlayerUtils.isWithin(entity, distance.get())) return false;
        if (entity.equals(mc.player) || entity.equals(mc.getCameraEntity())) return false;
        if (!(entity instanceof LivingEntity livingEntity)) return false;
        if (livingEntity.isDead() || !entity.isAlive()) return false;
        if (!entities.get().contains(entity.getType())) return false;
        if (entity.inPowderSnow || entity.isTouchingWaterOrRain() || entity.isFireImmune()) return false;
        return targetBabies.get() || !livingEntity.isBaby();
    }
}
