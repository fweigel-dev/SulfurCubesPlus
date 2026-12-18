package dev.fweigel.sulfurcubesplus.remap.mixin;

import dev.fweigel.sulfurcubesplus.remap.BackportIds;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "net.minecraftforge.registries.NamespacedWrapper")
public abstract class NamespacedWrapperMixin<T> {

    @ModifyVariable(method = "get(Lnet/minecraft/resources/Identifier;)Ljava/util/Optional;", at = @At("HEAD"), argsOnly = true, require = 0)
    private Identifier sulfurcubesplus$getById(Identifier id) {
        return BackportIds.remap(id);
    }

    @ModifyVariable(method = "get(Lnet/minecraft/resources/ResourceKey;)Ljava/util/Optional;", at = @At("HEAD"), argsOnly = true, require = 0)
    private ResourceKey<T> sulfurcubesplus$getByKey(ResourceKey<T> key) {
        return BackportIds.remap(key);
    }

    @ModifyVariable(method = "containsKey(Lnet/minecraft/resources/Identifier;)Z", at = @At("HEAD"), argsOnly = true, require = 0)
    private Identifier sulfurcubesplus$containsId(Identifier id) {
        return BackportIds.remap(id);
    }

    @ModifyVariable(method = "containsKey(Lnet/minecraft/resources/ResourceKey;)Z", at = @At("HEAD"), argsOnly = true, require = 0)
    private ResourceKey<T> sulfurcubesplus$containsKey(ResourceKey<T> key) {
        return BackportIds.remap(key);
    }

    @ModifyVariable(method = "getValue(Lnet/minecraft/resources/Identifier;)Ljava/lang/Object;", at = @At("HEAD"), argsOnly = true, require = 0)
    private Identifier sulfurcubesplus$getValueById(Identifier id) {
        return BackportIds.remap(id);
    }

    @ModifyVariable(method = "getOptional(Lnet/minecraft/resources/Identifier;)Ljava/util/Optional;", at = @At("HEAD"), argsOnly = true, require = 0)
    private Identifier sulfurcubesplus$getOptionalById(Identifier id) {
        return BackportIds.remap(id);
    }

    @ModifyVariable(method = "getValue(Lnet/minecraft/resources/ResourceKey;)Ljava/lang/Object;", at = @At("HEAD"), argsOnly = true, require = 0)
    private ResourceKey<T> sulfurcubesplus$getValueByKey(ResourceKey<T> key) {
        return BackportIds.remap(key);
    }
}
