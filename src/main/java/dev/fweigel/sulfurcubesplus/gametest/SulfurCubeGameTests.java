package dev.fweigel.sulfurcubesplus.gametest;

import dev.fweigel.sulfurcubesplus.SulfurCubesPlus;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class SulfurCubeGameTests {

    private SulfurCubeGameTests() {}

    public static void register(BiConsumer<Identifier, Consumer<GameTestHelper>> registrar) {
        BiConsumer<String, Consumer<GameTestHelper>> tests =
                (name, test) -> registrar.accept(Identifier.fromNamespaceAndPath(SulfurCubesPlus.MOD_ID, name), test);
        VanillaBehaviorTests.register(tests);
        FeatureTests.register(tests);
        VersionTests.register(tests);
    }
}
