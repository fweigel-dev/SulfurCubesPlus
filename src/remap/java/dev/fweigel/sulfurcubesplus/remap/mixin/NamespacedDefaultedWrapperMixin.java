package dev.fweigel.sulfurcubesplus.remap.mixin;

import dev.fweigel.sulfurcubesplus.remap.BackportIds;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "net.minecraftforge.registries.NamespacedDefaultedWrapper")
public abstract class NamespacedDefaultedWrapperMixin {

    @ModifyVariable(method = "getValue(Lnet/minecraft/resources/Identifier;)Ljava/lang/Object;", at = @At("HEAD"), argsOnly = true, require = 0)
    private Identifier sulfurcubesplus$getValueById(Identifier id) {
        return BackportIds.remap(id);
    }
}
