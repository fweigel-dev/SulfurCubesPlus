package dev.fweigel.sulfurcubesplus.backport;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;

public record EquipSulfurCubeDispenseBehavior(DispenseItemBehavior fallback) implements DispenseItemBehavior {

    @Override
    public ItemStack dispense(BlockSource source, ItemStack dispensed) {
        if (dispensed.is(SulfurCubeBackport.SULFUR_CUBE_SWALLOWABLE)) {
            ServerLevel level = source.level();
            Direction facing = source.state().getValue(DispenserBlock.FACING);
            BlockPos pos = source.pos().relative(facing);

            for (SulfurCube entity : level.getEntitiesOfClass(SulfurCube.class, new AABB(pos))) {
                if (entity.equipItem(dispensed)) {
                    dispensed.shrink(1);
                    level.levelEvent(1000, source.pos(), 0);
                    level.levelEvent(2000, source.pos(), facing.get3DDataValue());
                    return dispensed;
                }
            }
        }

        return this.fallback.dispense(source, dispensed);
    }
}
