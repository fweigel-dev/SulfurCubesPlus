package dev.fweigel.sulfurcubesplus.backport.mixin;

import dev.fweigel.sulfurcubesplus.backport.EquipSulfurCubeDispenseBehavior;
import dev.fweigel.sulfurcubesplus.backport.SulfurCubeBackport;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DispenserBlock.class)
public abstract class DispenserBlockMixin {

    @Inject(method = "getDispenseMethod", at = @At("RETURN"), cancellable = true)
    private void sulfurcubesplus$equipSulfurCube(Level level, ItemStack itemStack, CallbackInfoReturnable<DispenseItemBehavior> cir) {
        DispenseItemBehavior behavior = cir.getReturnValue();
        if (behavior != DispenseItemBehavior.NOOP && itemStack.is(SulfurCubeBackport.SULFUR_CUBE_SWALLOWABLE)) {
            cir.setReturnValue(new EquipSulfurCubeDispenseBehavior(behavior));
        }
    }
}
