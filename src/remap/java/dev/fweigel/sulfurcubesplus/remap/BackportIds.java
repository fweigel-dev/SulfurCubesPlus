package dev.fweigel.sulfurcubesplus.remap;

import java.util.Set;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

public final class BackportIds {

    private static final Set<String> PATHS = Set.of(
            "sulfur_cube", "sulfur_cube_bucket", "sulfur_cube_spawn_egg", "sulfur_cube_content",
            "sulfur_cube_goo", "bounciness", "friction_modifier", "air_drag_modifier");

    private BackportIds() {}

    public static Identifier remap(Identifier id) {
        if (id != null && id.getNamespace().equals("sulfurcubesplus") && PATHS.contains(id.getPath())) {
            return Identifier.withDefaultNamespace(id.getPath());
        }
        return id;
    }

    public static <T> ResourceKey<T> remap(ResourceKey<T> key) {
        if (key == null) {
            return null;
        }
        Identifier id = remap(key.identifier());
        return id == key.identifier() ? key : ResourceKey.create(key.registryKey(), id);
    }
}
