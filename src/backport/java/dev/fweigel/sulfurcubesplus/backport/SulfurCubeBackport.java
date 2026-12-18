package dev.fweigel.sulfurcubesplus.backport;

import dev.fweigel.sulfurcubesplus.SulfurCubesPlus;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.CustomData;

public final class SulfurCubeBackport {

    public interface Registrar {
        <T> void register(ResourceKey<? extends Registry<T>> registry, Consumer<BiConsumer<Identifier, T>> entries);
    }

    public static final ResourceKey<Registry<SulfurCubeArchetype>> ARCHETYPE_REGISTRY =
            ResourceKey.createRegistryKey(id("sulfur_cube_archetype"));

    public static final TagKey<Item> SULFUR_CUBE_SWALLOWABLE = TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace("sulfur_cube_swallowable"));
    public static final TagKey<Item> SULFUR_CUBE_FOOD = TagKey.create(Registries.ITEM, Identifier.withDefaultNamespace("sulfur_cube_food"));
    public static final TagKey<DamageType> SULFUR_CUBE_WITH_BLOCK_IMMUNE_TO =
            TagKey.create(Registries.DAMAGE_TYPE, Identifier.withDefaultNamespace("sulfur_cube_with_block_immune_to"));

    public static final ResourceKey<Attribute> BOUNCINESS_KEY = ResourceKey.create(Registries.ATTRIBUTE, id("bounciness"));
    public static final ResourceKey<Attribute> FRICTION_MODIFIER_KEY = ResourceKey.create(Registries.ATTRIBUTE, id("friction_modifier"));
    public static final ResourceKey<Attribute> AIR_DRAG_MODIFIER_KEY = ResourceKey.create(Registries.ATTRIBUTE, id("air_drag_modifier"));
    public static Holder<Attribute> BOUNCINESS;
    public static Holder<Attribute> FRICTION_MODIFIER;
    public static Holder<Attribute> AIR_DRAG_MODIFIER;

    public static EntityType<SulfurCube> SULFUR_CUBE;
    public static Item SULFUR_CUBE_BUCKET;
    public static Item SULFUR_CUBE_SPAWN_EGG;
    public static SimpleParticleType SULFUR_CUBE_GOO;
    public static DataComponentType<SulfurCubeContent> SULFUR_CUBE_CONTENT;
    private static final List<SoundEvent> SOUNDS = new ArrayList<>();
    public static final SoundEvent BUCKET_EMPTY_SULFUR_CUBE = sound("item.bucket.empty_sulfur_cube");
    public static final SoundEvent BUCKET_FILL_SULFUR_CUBE = sound("item.bucket.fill_sulfur_cube");
    public static final SoundEvent SULFUR_CUBE_ABSORB = sound("entity.sulfur_cube.absorb");
    public static final SoundEvent SULFUR_CUBE_BOUNCE = sound("entity.sulfur_cube.bounce");
    public static final SoundEvent SULFUR_CUBE_DEATH = sound("entity.sulfur_cube.death");
    public static final SoundEvent SULFUR_CUBE_EJECT = sound("entity.sulfur_cube.eject");
    public static final SoundEvent SULFUR_CUBE_HURT = sound("entity.sulfur_cube.hurt");
    public static final SoundEvent SULFUR_CUBE_JUMP = sound("entity.sulfur_cube.jump");
    public static final SoundEvent SULFUR_CUBE_SQUISH = sound("entity.sulfur_cube.squish");
    public static final SoundEvent SULFUR_CUBE_SMALL_DEATH = sound("entity.small_sulfur_cube.death");
    public static final SoundEvent SULFUR_CUBE_SMALL_HURT = sound("entity.small_sulfur_cube.hurt");
    public static final SoundEvent SULFUR_CUBE_SMALL_JUMP = sound("entity.small_sulfur_cube.jump");
    public static final SoundEvent SULFUR_CUBE_SMALL_SQUISH = sound("entity.small_sulfur_cube.squish");
    public static final SoundEvent SULFUR_CUBE_SMALL_EAT = sound("entity.small_sulfur_cube.eat");
    public static final Holder<SoundEvent> SULFUR_CUBE_REGULAR_HIT = Holder.direct(sound("entity.sulfur_cube.regular.hit"));
    public static final Holder<SoundEvent> SULFUR_CUBE_REGULAR_PUSH = Holder.direct(sound("entity.sulfur_cube.regular.push"));
    public static final Holder<SoundEvent> SULFUR_CUBE_BOUNCY_HIT = Holder.direct(sound("entity.sulfur_cube.bouncy.hit"));
    public static final Holder<SoundEvent> SULFUR_CUBE_BOUNCY_PUSH = Holder.direct(sound("entity.sulfur_cube.bouncy.push"));
    public static final Holder<SoundEvent> SULFUR_CUBE_SLOW_BOUNCY_HIT = Holder.direct(sound("entity.sulfur_cube.slow_bouncy.hit"));
    public static final Holder<SoundEvent> SULFUR_CUBE_SLOW_BOUNCY_PUSH = Holder.direct(sound("entity.sulfur_cube.slow_bouncy.push"));
    public static final Holder<SoundEvent> SULFUR_CUBE_SLOW_FLAT_HIT = Holder.direct(sound("entity.sulfur_cube.slow_flat.hit"));
    public static final Holder<SoundEvent> SULFUR_CUBE_SLOW_FLAT_PUSH = Holder.direct(sound("entity.sulfur_cube.slow_flat.push"));
    public static final Holder<SoundEvent> SULFUR_CUBE_FAST_FLAT_HIT = Holder.direct(sound("entity.sulfur_cube.fast_flat.hit"));
    public static final Holder<SoundEvent> SULFUR_CUBE_FAST_FLAT_PUSH = Holder.direct(sound("entity.sulfur_cube.fast_flat.push"));
    public static final Holder<SoundEvent> SULFUR_CUBE_LIGHT_HIT = Holder.direct(sound("entity.sulfur_cube.light.hit"));
    public static final Holder<SoundEvent> SULFUR_CUBE_LIGHT_PUSH = Holder.direct(sound("entity.sulfur_cube.light.push"));
    public static final Holder<SoundEvent> SULFUR_CUBE_FAST_SLIDING_HIT = Holder.direct(sound("entity.sulfur_cube.fast_sliding.hit"));
    public static final Holder<SoundEvent> SULFUR_CUBE_FAST_SLIDING_PUSH = Holder.direct(sound("entity.sulfur_cube.fast_sliding.push"));
    public static final Holder<SoundEvent> SULFUR_CUBE_SLOW_SLIDING_HIT = Holder.direct(sound("entity.sulfur_cube.slow_sliding.hit"));
    public static final Holder<SoundEvent> SULFUR_CUBE_SLOW_SLIDING_PUSH = Holder.direct(sound("entity.sulfur_cube.slow_sliding.push"));
    public static final Holder<SoundEvent> SULFUR_CUBE_STICKY_HIT = Holder.direct(sound("entity.sulfur_cube.sticky.hit"));
    public static final Holder<SoundEvent> SULFUR_CUBE_STICKY_PUSH = Holder.direct(sound("entity.sulfur_cube.sticky.push"));
    public static final Holder<SoundEvent> SULFUR_CUBE_HIGH_RESISTANCE_HIT = Holder.direct(sound("entity.sulfur_cube.high_resistance.hit"));
    public static final Holder<SoundEvent> SULFUR_CUBE_HIGH_RESISTANCE_PUSH = Holder.direct(sound("entity.sulfur_cube.high_resistance.push"));
    public static final Holder<SoundEvent> SULFUR_CUBE_EXPLOSIVE_HIT = Holder.direct(sound("entity.sulfur_cube.explosive.hit"));
    public static final Holder<SoundEvent> SULFUR_CUBE_EXPLOSIVE_PUSH = Holder.direct(sound("entity.sulfur_cube.explosive.push"));
    public static final Holder<SoundEvent> SULFUR_CUBE_HOT_HIT = Holder.direct(sound("entity.sulfur_cube.hot.hit"));
    public static final Holder<SoundEvent> SULFUR_CUBE_HOT_PUSH = Holder.direct(sound("entity.sulfur_cube.hot.push"));

    private SulfurCubeBackport() {}

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(SulfurCubesPlus.MOD_ID, path);
    }

    public static void register(Registrar registrar) {
        registrar.register(Registries.SOUND_EVENT, entries -> SOUNDS.forEach(event -> entries.accept(event.location(), event)));
        registrar.register(Registries.PARTICLE_TYPE, entries -> {
            SULFUR_CUBE_GOO = new SimpleParticleType(false) {};
            entries.accept(id("sulfur_cube_goo"), (ParticleType<?>) SULFUR_CUBE_GOO);
        });
        registrar.register(Registries.ATTRIBUTE, entries -> {
            entries.accept(BOUNCINESS_KEY.identifier(),
                    new RangedAttribute("attribute.name.bounciness", 0.0, 0.0, 1.0).setSyncable(true));
            entries.accept(FRICTION_MODIFIER_KEY.identifier(),
                    new RangedAttribute("attribute.name.friction_modifier", 1.0, 0.0, 2048.0).setSyncable(true));
            entries.accept(AIR_DRAG_MODIFIER_KEY.identifier(),
                    new RangedAttribute("attribute.name.air_drag_modifier", 1.0, 0.0, 2048.0).setSyncable(true));
        });
        registrar.register(Registries.DATA_COMPONENT_TYPE, entries -> {
            SULFUR_CUBE_CONTENT = DataComponentType.<SulfurCubeContent>builder()
                    .persistent(SulfurCubeContent.CODEC)
                    .networkSynchronized(SulfurCubeContent.STREAM_CODEC)
                    .cacheEncoding()
                    .build();
            entries.accept(id("sulfur_cube_content"), (DataComponentType<?>) SULFUR_CUBE_CONTENT);
        });
        registrar.register(Registries.ENTITY_TYPE, entries -> entries.accept(id("sulfur_cube"), (EntityType<?>) sulfurCube()));
        registrar.register(Registries.ITEM, entries -> {
            sulfurCube();
            ResourceKey<Item> bucketKey = ResourceKey.create(Registries.ITEM, id("sulfur_cube_bucket"));
            SULFUR_CUBE_BUCKET = new SulfurCubeBucketItem(new Item.Properties().stacksTo(1).component(DataComponents.BUCKET_ENTITY_DATA, CustomData.EMPTY).setId(bucketKey));
            entries.accept(bucketKey.identifier(), SULFUR_CUBE_BUCKET);
            ResourceKey<Item> eggKey = ResourceKey.create(Registries.ITEM, id("sulfur_cube_spawn_egg"));
            SULFUR_CUBE_SPAWN_EGG = new SpawnEggItem(new Item.Properties().spawnEgg(sulfurCube()).setId(eggKey));
            entries.accept(eggKey.identifier(), SULFUR_CUBE_SPAWN_EGG);
        });
    }

    private static EntityType<SulfurCube> sulfurCube() {
        if (SULFUR_CUBE == null) {
            SULFUR_CUBE = EntityType.Builder.<SulfurCube>of(SulfurCube::new, MobCategory.MONSTER)
                    .sized(0.49F, 0.49F)
                    .eyeHeight(0.175F)
                    .spawnDimensionsScale(2.0F)
                    .clientTrackingRange(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id("sulfur_cube")));
        }
        return SULFUR_CUBE;
    }

    public static void bindAttributes() {
        BOUNCINESS = BuiltInRegistries.ATTRIBUTE.getOrThrow(BOUNCINESS_KEY);
        FRICTION_MODIFIER = BuiltInRegistries.ATTRIBUTE.getOrThrow(FRICTION_MODIFIER_KEY);
        AIR_DRAG_MODIFIER = BuiltInRegistries.ATTRIBUTE.getOrThrow(AIR_DRAG_MODIFIER_KEY);
    }

    private static SoundEvent sound(String path) {
        SoundEvent event = SoundEvent.createVariableRangeEvent(id(path));
        SOUNDS.add(event);
        return event;
    }
}
