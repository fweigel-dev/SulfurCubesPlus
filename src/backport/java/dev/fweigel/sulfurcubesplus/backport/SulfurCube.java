package dev.fweigel.sulfurcubesplus.backport;

import com.google.common.annotations.VisibleForTesting;
import it.unimi.dsi.fastutil.doubles.DoubleDoubleImmutablePair;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Shearable;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentLocationBasedEffect;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PowderSnowBlock;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class SulfurCube extends AbstractCubeMob implements Bucketable, Shearable {
    public static final int SPLIT_COUNT = 2;
    public static final int MAX_SIZE = 2;
    public static final int MIN_SIZE = 1;
    public static final int PICKUP_TIMER_DURATION = 100;
    public static final double PUSH_DISTANCE_THRESHOLD = 1.3F;
    private int pickupTimer = 0;
    private int pushSoundCooldown = 0;
    private boolean floatsInLiquids = false;
    private static final double MAX_PLAYER_PUSH_SPEED = 0.5;
    private static final float PLAYER_PUSH_SPEED_SCALE_MULTIPLIER = 0.3F;
    private static final float VEHICLE_PUSH_SPEED_SCALE_MULTIPLIER = 0.16F;
    private static final float VERTICAL_PUSH_MULTIPLIER = 0.3F;
    private Optional<SulfurCubeArchetype.ExplosionData> explosionData = Optional.empty();
    private SulfurCubeArchetype.KnockbackModifiers knockbackModifier = SulfurCubeArchetype.DEFAULT_KNOCKBACK_MODIFIERS;
    private SulfurCubeArchetype.SoundSettings soundSettings = SulfurCubeArchetype.DEFAULT_SOUND_SETTINGS;
    private int fuse = -1;
    private ItemStack lastBodyItem = ItemStack.EMPTY;
    private @Nullable DamageSource knockbackSource;
    private float knockbackDamage;
    private final List<SulfurCubeArchetype.ContactDamage> contactDamages = new ArrayList<>();
    private static final EntityDataAccessor<Integer> MAX_FUSE = SynchedEntityData.defineId(SulfurCube.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> FROM_BUCKET = SynchedEntityData.defineId(SulfurCube.class, EntityDataSerializers.BOOLEAN);
    private static final boolean DEFAULT_FROM_BUCKET = false;
    private static final float HORIZONTAL_HIT_ANGLE_SCALE = 1.6F;
    private static final float VERTICAL_HIT_ANGLE_SCALE = 0.5F;
    private static final float VERTICAL_POSITION_ANGLE_SCALE = 0.8F;
    private static final float EXTRA_KNOCKBACK_DAMPENING = 0.25F;
    private final Set<EnchantmentLocationBasedEffect> activeLocationDependentEffects = new HashSet<>();
    private static final ExplosionDamageCalculator USED_PORTAL_DAMAGE_CALCULATOR = new ExplosionDamageCalculator() {
        @Override
        public boolean shouldBlockExplode(Explosion explosion, BlockGetter level, BlockPos pos, BlockState state, float power) {
            return state.is(Blocks.NETHER_PORTAL) ? false : super.shouldBlockExplode(explosion, level, pos, state, power);
        }
    };
    private static final Predicate<ItemEntity> ALLOWED_ITEMS = e -> !e.hasPickUpDelay() && e.isAlive() && isSwallowableItem(e.getItem());

    public SulfurCube(EntityType<? extends SulfurCube> type, Level level) {
        super(type, level);
        this.lookControl = new SulfurCube.SulfurCubeLookControl();
        this.moveControl = new SulfurCube.SulfurCubeMobMoveControl<>(this);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder entityData) {
        super.defineSynchedData(entityData);
        entityData.define(FROM_BUCKET, false);
        entityData.define(MAX_FUSE, -1);
    }

    @Override
    protected void addBehaviourGoals() {
        this.goalSelector
            .addGoal(
                2,
                new SulfurCube.SulfurCubeTemptGoal(
                    this, 1.0, itemStack -> this.isBaby() ? itemStack.is(SulfurCubeBackport.SULFUR_CUBE_FOOD) : isSwallowableItem(itemStack), false, 1.0
                )
            );
        this.goalSelector.addGoal(3, new SulfurCube.SulfurCubeSearchForItemsGoal(this));
    }

    @Override
    public boolean fromBucket() {
        return this.entityData.get(FROM_BUCKET);
    }

    public int getFuse() {
        return this.fuse;
    }

    public boolean isPrimed() {
        return this.getFuse() >= 0;
    }

    private void setFuse(int fuse) {
        this.fuse = fuse;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        if (MAX_FUSE.equals(accessor)) {
            this.setFuse(this.entityData.get(MAX_FUSE));
        }

        super.onSyncedDataUpdated(accessor);
    }

    @Override
    public void setFromBucket(boolean fromBucket) {
        this.entityData.set(FROM_BUCKET, fromBucket);
    }

    @Override
    public SoundEvent getPickupSound() {
        return SulfurCubeBackport.BUCKET_FILL_SULFUR_CUBE;
    }

    @Override
    public void saveToBucketTag(ItemStack bucket) {
        Bucketable.saveDefaultDataToBucketTag(this, bucket);
        bucket.copyFrom(SulfurCubeBackport.SULFUR_CUBE_CONTENT, this);
        CustomData.update(DataComponents.BUCKET_ENTITY_DATA, bucket, tag -> {
            tag.putInt("age", this.getAge());
            tag.putBoolean("age_locked", this.isAgeLocked());
        });
    }

    @Override
    public boolean canBreatheUnderwater() {
        return this.hasBodyItem() || super.canBreatheUnderwater();
    }

    @Override
    public void travel(Vec3 input) {
        if (this.shouldTravelInFluid(this.level().getFluidState(this.blockPosition()))) {
            super.travel(input);
            if (this.hasBodyItem() && this.floatsInLiquids) {
                float vibeAmount = 0.2F * Mth.sin(this.tickCount * 0.4F);
                double immersion = this.getFluidHeight(this.isInWater() ? FluidTags.WATER : FluidTags.LAVA) - this.getFluidJumpThreshold() + vibeAmount;
                if (immersion > 0.0) {
                    this.addDeltaMovement(new Vec3(0.0, Math.min(1.0, immersion) * 0.04F, 0.0));
                }
            }
        } else if (this.isFallFlying()) {
            super.travel(input);
        } else {
            this.travelInAir(input);
        }
    }

    private void travelInAir(Vec3 input) {
        BlockPos posBelow = this.getBlockPosBelowThatAffectsMyMovement();
        float blockFriction = this.onGround()
            ? computeModifiedFriction(
                this.level().getBlockState(posBelow).getBlock().getFriction(), (float)this.getAttributeValue(SulfurCubeBackport.FRICTION_MODIFIER)
            )
            : 1.0F;
        this.moveRelative(this.onGround() ? this.getSpeed() * (0.21600002F / (blockFriction * blockFriction * blockFriction)) : this.getFlyingSpeed(), input);
        if (this.onClimbable()) {
            this.resetFallDistance();
            Vec3 delta = this.getDeltaMovement();
            this.setDeltaMovement(Mth.clamp(delta.x, -0.15F, 0.15F), Math.max(delta.y, -0.15F), Mth.clamp(delta.z, -0.15F, 0.15F));
        }
        this.move(MoverType.SELF, this.getDeltaMovement());
        Vec3 movement = this.getDeltaMovement();
        if ((this.horizontalCollision || this.jumping) && (this.onClimbable() || this.wasInPowderSnow && PowderSnowBlock.canEntityWalkOnPowderSnow(this))) {
            movement = new Vec3(movement.x, 0.2, movement.z);
        }

        double movementY = movement.y;
        MobEffectInstance levitationEffect = this.getEffect(MobEffects.LEVITATION);
        if (levitationEffect != null) {
            movementY += (0.05 * (levitationEffect.getAmplifier() + 1) - movement.y) * 0.2;
        } else if (!this.level().isClientSide() || this.level().hasChunkAt(posBelow)) {
            movementY -= this.getEffectiveGravity();
        } else if (this.getY() > this.level().getMinY()) {
            movementY = -0.1;
        } else {
            movementY = 0.0;
        }

        if (this.shouldDiscardFriction()) {
            this.setDeltaMovement(movement.x, movementY, movement.z);
        } else {
            float entityAirDragModifier = (float)this.getAttributeValue(SulfurCubeBackport.AIR_DRAG_MODIFIER);
            float airDrag = computeModifiedFriction(0.91F, entityAirDragModifier);
            float friction = blockFriction * airDrag;
            float verticalFriction = this.omnidirectionalAirMover() ? airDrag : computeModifiedFriction(0.98F, entityAirDragModifier);
            this.setDeltaMovement(movement.x * friction, movementY * verticalFriction, movement.z * friction);
        }
    }

    private float getAirDrag() {
        return computeModifiedFriction(this.omnidirectionalAirMover() ? 0.91F : 0.98F, (float)this.getAttributeValue(SulfurCubeBackport.AIR_DRAG_MODIFIER));
    }

    private static float computeModifiedFriction(float friction, float modifier) {
        return 1.0F - (1.0F - friction) * modifier;
    }

    @Override
    public void move(MoverType moverType, Vec3 delta) {
        Vec3 currentMovement = this.getDeltaMovement();
        Vec3 startPos = this.position();
        super.move(moverType, delta);
        if (this.noPhysics || !this.isEffectiveAi()) {
            return;
        }

        double restitution = this.isSuppressingBounce() ? 0.0 : this.getAttributeValue(SulfurCubeBackport.BOUNCINESS);
        if (restitution <= 0.0) {
            return;
        }

        Vec3 movement = this.position().subtract(startPos);
        boolean xCollision = !Mth.equal(delta.x, movement.x);
        boolean zCollision = !Mth.equal(delta.z, movement.z);
        boolean verticalCollision = Math.abs(delta.y) > 0.0 && this.verticalCollision;
        if (!xCollision && !zCollision && !verticalCollision) {
            return;
        }

        Vec3 vanillaMovement = this.getDeltaMovement();
        Vec3 movementAfterBounce = vanillaMovement;
        if (xCollision) {
            movementAfterBounce = movementAfterBounce.with(Direction.Axis.X, -currentMovement.x * restitution);
        }

        if (zCollision) {
            movementAfterBounce = movementAfterBounce.with(Direction.Axis.Z, -currentMovement.z * restitution);
        }

        if (verticalCollision) {
            double verticalRestitution = restitution;
            if (this.verticalCollisionBelow && -currentMovement.y <= this.getEffectiveGravity()) {
                verticalRestitution = 0.0;
            }

            if (verticalRestitution > 0.0) {
                double portionWithMovement = movement.y / currentMovement.y;
                double gravityCompensation = portionWithMovement * this.getEffectiveGravity();
                double effectiveDrag = Mth.lerp(portionWithMovement, 1.0, this.getAirDrag());
                double bouncedY = (gravityCompensation - currentMovement.y) * effectiveDrag * verticalRestitution;
                if (!this.verticalCollisionBelow || bouncedY > vanillaMovement.y) {
                    movementAfterBounce = movementAfterBounce.with(Direction.Axis.Y, bouncedY);
                }
            }
        }

        this.needsSync = true;
        this.setDeltaMovement(movementAfterBounce);
    }

    @Override
    public double getFluidJumpThreshold() {
        return this.getBbHeight() * 0.2;
    }

    @Override
    public void loadFromBucketTag(CompoundTag tag) {
        Bucketable.loadDefaultDataFromBucketTag(this, tag);
        this.setAge(tag.getIntOr("age", 0));
        this.setAgeLocked(tag.getBooleanOr("age_locked", false));
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(SulfurCubeBackport.SULFUR_CUBE_BUCKET);
    }

    @Override
    protected void addTargetingGoals() {
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return 1.0F;
    }

    @Override
    protected boolean canDealDamage() {
        return false;
    }

    public static boolean checkSulfurCubeSpawnRules(
        EntityType<SulfurCube> type, LevelAccessor level, EntitySpawnReason spawnReason, BlockPos pos, RandomSource random
    ) {
        return true;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return super.requiresCustomPersistence() || this.hasBodyItem() || this.fromBucket();
    }

    @Override
    public boolean canBeLeashed() {
        return this.hasBodyItem();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (this.hasBodyItem()) {
            if (this.canExplode() && !this.isPrimed()) {
                Entity sourceEntity = source.getDirectEntity();
                if (source.is(DamageTypeTags.IS_FIRE) || sourceEntity instanceof AbstractArrow projectile && projectile.isOnFire()) {
                    this.primeTime(false);
                } else if (source.is(DamageTypeTags.IS_EXPLOSION)) {
                    this.primeTime(true);
                }
            }

            if (source.is(SulfurCubeBackport.SULFUR_CUBE_WITH_BLOCK_IMMUNE_TO)) {
                if (!source.is(DamageTypeTags.NO_KNOCKBACK)) {
                    this.dealDefaultKnockback(source, damage);
                }

                return true;
            }
        }

        this.knockbackSource = source;
        this.knockbackDamage = damage;
        try {
            return super.hurtServer(level, source, damage);
        } finally {
            this.knockbackSource = null;
        }
    }

    private void dealDefaultKnockback(DamageSource source, float damage) {
        double xd = 0.0;
        double zd = 0.0;
        if (source.getDirectEntity() instanceof Projectile projectile) {
            DoubleDoubleImmutablePair knockbackDirection = projectile.calculateHorizontalHurtKnockbackDirection(this, source);
            xd = -knockbackDirection.leftDouble();
            zd = -knockbackDirection.rightDouble();
        } else if (source.getSourcePosition() != null) {
            xd = source.getSourcePosition().x() - this.getX();
            zd = source.getSourcePosition().z() - this.getZ();
        }

        this.knockbackSource = source;
        this.knockbackDamage = damage;
        this.knockback(0.4F, xd, zd);
    }

    public boolean hasBodyItem() {
        return !this.getItemBySlot(EquipmentSlot.BODY).isEmpty();
    }

    public boolean canExplode() {
        return this.explosionData.isPresent() && this.isAlive() && !this.isPrimed();
    }

    @VisibleForTesting
    public List<SulfurCubeArchetype> matchingArchetypes(ItemStack stack) {
        return this.level()
            .registryAccess()
            .lookupOrThrow(SulfurCubeBackport.ARCHETYPE_REGISTRY)
            .stream()
            .filter(arch -> stack.is(arch.items()))
            .collect(Collectors.toCollection(ArrayList::new));
    }

    @Override
    public void tick() {
        this.tickFuse();
        this.primeWhenOnPoweredPosition();
        super.tick();
        if (!this.level().isClientSide() && !this.isRemoved()) {
            this.detectBodyItemChange();
        }
    }

    private void tickFuse() {
        if (this.fuse > 0) {
            this.fuse--;
        }

        if (!this.explosionData.isEmpty()) {
            if (this.fuse == 0) {
                this.dropLeash();
                this.dead = true;
                if (this.level() instanceof ServerLevel level) {
                    if (level.getGameRules().get(GameRules.TNT_EXPLODES)) {
                        Level.ExplosionInteraction explosionInteraction = level.getGameRules().get(GameRules.MOB_GRIEFING)
                            ? Level.ExplosionInteraction.TNT
                            : Level.ExplosionInteraction.NONE;
                        level.explode(
                            this,
                            Explosion.getDefaultDamageSource(this.level(), this),
                            this.getPortalCooldown() > 0 ? USED_PORTAL_DAMAGE_CALCULATOR : null,
                            this.getX(),
                            this.getY(0.0625),
                            this.getZ(),
                            this.explosionData.get().power(),
                            this.explosionData.get().causesFire(),
                            explosionInteraction
                        );
                    }

                    this.triggerOnDeathMobEffects(level, Entity.RemovalReason.KILLED);
                }

                this.discard();
            }
        }
    }

    private void primeWhenOnPoweredPosition() {
        if (this.level() instanceof ServerLevel level && this.canExplode()) {
            BlockPos here = BlockPos.containing(this.position());
            if (getBestOwnOrNeighbourSignal(level, here) != 0) {
                this.primeTime(false);
            }
        }
    }

    private static int getBestOwnOrNeighbourSignal(ServerLevel level, BlockPos pos) {
        BlockState blockState = level.getBlockState(pos);
        return Math.max(level.getBestNeighborSignal(pos), blockState.isSignalSource() ? blockState.getSignal(level, pos, Direction.UP) : 0);
    }

    public boolean primeTime(boolean imminent) {
        if (!this.explosionData.isEmpty()
            && this.isAlive()
            && this.level() instanceof ServerLevel serverLevel
            && serverLevel.getGameRules().get(GameRules.TNT_EXPLODES)
            && !this.isPrimed()) {
            int fuse = this.explosionData.get().fuse();
            int fuseTime = imminent ? this.getRandom().nextInt(Math.max(1, fuse / 4)) + fuse / 8 : fuse;
            this.setInvulnerable(true);
            this.setFuse(fuseTime);
            this.entityData.set(MAX_FUSE, fuseTime);
            this.makeSound(SoundEvents.TNT_PRIMED);
            this.gameEvent(GameEvent.PRIME_FUSE);
            return true;
        } else {
            return false;
        }
    }

    @Override
    protected void onChangedBlock(ServerLevel level, BlockPos pos) {
        super.onChangedBlock(level, pos);
        ItemStack item = this.getItemBySlot(EquipmentSlot.BODY);
        List<SulfurCubeArchetype> currentArchetypes = this.matchingArchetypes(item);
        EnchantedItemInUse itemInUse = new EnchantedItemInUse(item, EquipmentSlot.BODY, this);

        for (SulfurCubeArchetype archetype : currentArchetypes) {
            for (ConditionalEffect<EnchantmentLocationBasedEffect> effect : archetype.locationBasedEffects()) {
                boolean active = this.activeLocationDependentEffects.contains(effect.effect());
                LootContext context = this.getContext(level, active);
                if (effect.matches(context)) {
                    effect.effect().onChangedBlock(level, 1, itemInUse, this, this.position(), !active);
                    if (!active) {
                        this.activeLocationDependentEffects.add(effect.effect());
                    }
                } else if (active) {
                    effect.effect().onDeactivated(itemInUse, this, this.position(), 1);
                    this.activeLocationDependentEffects.remove(effect.effect());
                }
            }
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (this.pickupTimer > 0) {
            this.pickupTimer--;
        }

        if (this.pushSoundCooldown > 0) {
            this.pushSoundCooldown--;
        }
    }

    private void detectBodyItemChange() {
        ItemStack previous = this.lastBodyItem;
        ItemStack current = this.getItemBySlot(EquipmentSlot.BODY);
        if (this.equipmentHasChanged(previous, current)) {
            this.lastBodyItem = current.copy();
            if (!current.isEmpty()) {
                this.goalSelector.getAvailableGoals().stream().filter(WrappedGoal::isRunning).forEach(WrappedGoal::stop);
                this.removeAllGoals(g -> true);
                this.setSpeed(0.0F);
            } else {
                this.registerGoals();
            }

            List<SulfurCubeArchetype> previousArchetypes = this.matchingArchetypes(previous);
            List<SulfurCubeArchetype> currentArchetypes = this.matchingArchetypes(current);

            for (SulfurCubeArchetype archetype : previousArchetypes) {
                for (SulfurCubeArchetype.AttributeEntry mod : archetype.attributeModifiers()) {
                    AttributeInstance attr = this.getAttribute(mod.attribute());
                    if (attr != null) {
                        attr.removeModifier(mod.modifier());
                    }
                }
            }

            this.floatsInLiquids = false;
            this.explosionData = Optional.empty();
            this.contactDamages.clear();
            this.knockbackModifier = SulfurCubeArchetype.DEFAULT_KNOCKBACK_MODIFIERS;
            this.soundSettings = SulfurCubeArchetype.DEFAULT_SOUND_SETTINGS;

            for (SulfurCubeArchetype archetype : currentArchetypes) {
                if (archetype.buoyant()) {
                    this.floatsInLiquids = true;
                }

                if (archetype.explosion().isPresent()) {
                    this.explosionData = archetype.explosion();
                }

                if (archetype.contactDamage().isPresent()) {
                    this.contactDamages.add(archetype.contactDamage().get());
                }

                this.knockbackModifier = archetype.knockbackModifiers();
                this.soundSettings = archetype.soundSettings();

                for (SulfurCubeArchetype.AttributeEntry mod : archetype.attributeModifiers()) {
                    AttributeInstance attr = this.getAttribute(mod.attribute());
                    if (attr != null) {
                        attr.addOrUpdateTransientModifier(mod.modifier());
                    }
                }
            }

            EnchantedItemInUse previousItemInUse = new EnchantedItemInUse(previous, EquipmentSlot.BODY, this);

            for (EnchantmentLocationBasedEffect effect : this.activeLocationDependentEffects) {
                effect.onDeactivated(previousItemInUse, this, this.position(), 1);
            }

            this.activeLocationDependentEffects.clear();
            EnchantedItemInUse currentItemInUse = new EnchantedItemInUse(current, EquipmentSlot.BODY, this);
            ServerLevel serverLevel = (ServerLevel)this.level();
            List<ConditionalEffect<EnchantmentLocationBasedEffect>> newEffects = currentArchetypes.stream()
                .filter(a -> !previousArchetypes.contains(a))
                .flatMap(a -> a.locationBasedEffects().stream())
                .toList();
            if (!newEffects.isEmpty()) {
                LootContext context = this.getContext(serverLevel, false);

                for (ConditionalEffect<EnchantmentLocationBasedEffect> effect : newEffects) {
                    if (effect.matches(context)) {
                        effect.effect().onChangedBlock(serverLevel, 1, currentItemInUse, this, this.position(), true);
                        this.activeLocationDependentEffects.add(effect.effect());
                    }
                }
            }
        }
    }

    private LootContext getContext(ServerLevel serverLevel, boolean active) {
        LootParams params = new LootParams.Builder(serverLevel)
            .withParameter(LootContextParams.THIS_ENTITY, this)
            .withParameter(LootContextParams.ENCHANTMENT_LEVEL, 1)
            .withParameter(LootContextParams.ORIGIN, this.position())
            .withParameter(LootContextParams.ENCHANTMENT_ACTIVE, active)
            .create(LootContextParamSets.ENCHANTED_LOCATION);
        return new LootContext.Builder(params).create(Optional.empty());
    }

    @Override
    public float maxUpStep() {
        return this.hasBodyItem() ? 0.0F : super.maxUpStep();
    }

    protected boolean omnidirectionalAirMover() {
        return this.hasBodyItem();
    }

    @Override
    public boolean canFreeze() {
        return this.hasBodyItem() ? false : super.canFreeze();
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);
        if (this.isBaby()) {
            if (this.isFood(heldItem) && this.canAgeUp()) {
                int age = this.getAge();
                this.usePlayerItem(player, hand, heldItem);
                this.ageUp(getSpeedUpSecondsWhenFeeding(-age), true);
                this.playEatingSound();
                return InteractionResult.SUCCESS;
            } else {
                return super.mobInteract(player, hand);
            }
        } else {
            if (this.isPrimed()) {
                return InteractionResult.PASS;
            }

            if (!this.canExplode() || !heldItem.is(Items.FLINT_AND_STEEL) && !heldItem.is(Items.FIRE_CHARGE)) {
                if (heldItem.is(Items.SHEARS) && this.readyForShearing()) {
                    if (this.level() instanceof ServerLevel level) {
                        ItemStack itemStackToShear = this.getItemBySlot(EquipmentSlot.BODY);
                        this.shear(level, SoundSource.PLAYERS, heldItem);
                        this.gameEvent(GameEvent.SHEAR, player);
                        heldItem.hurtAndBreak(1, player, hand.asEquipmentSlot());
                        CriteriaTriggers.PLAYER_SHEARED_EQUIPMENT.trigger((ServerPlayer)player, itemStackToShear, this);
                    }

                    return InteractionResult.SUCCESS;
                } else if (isSwallowableItem(heldItem)) {
                    boolean itWorked = this.equipItem(heldItem);
                    if (itWorked) {
                        heldItem.consume(1, player);
                        this.gameEvent(GameEvent.ENTITY_INTERACT);
                    }

                    return itWorked ? InteractionResult.SUCCESS_SERVER : InteractionResult.PASS;
                } else {
                    return this.bucketMobPickup(player, hand).orElse(super.mobInteract(player, hand));
                }
            } else if (this.level() instanceof ServerLevel serverLevel && !serverLevel.getGameRules().get(GameRules.TNT_EXPLODES)) {
                player.sendOverlayMessage(Component.translatable("block.minecraft.tnt.disabled"));
                return InteractionResult.PASS;
            } else {
                this.primeTime(false);
                if (heldItem.is(Items.FLINT_AND_STEEL)) {
                    this.level().playSound(null, this.blockPosition(), SoundEvents.FLINTANDSTEEL_USE, player.getSoundSource(), 1.0F, this.level().getRandom().nextFloat() * 0.4F + 0.8F);
                    heldItem.hurtAndBreak(1, player, hand.asEquipmentSlot());
                } else {
                    this.level().playSound(null, this.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
                    heldItem.consume(1, player);
                }

                player.awardStat(Stats.ITEM_USED.get(heldItem.getItem()));
                return InteractionResult.SUCCESS_SERVER;
            }
        }
    }

    public boolean equipItem(ItemStack heldItem) {
        if (!this.isBaby() && !this.isPrimed()) {
            if (this.hasBodyItem()) {
                Item swallowedItem = this.getItemBySlot(EquipmentSlot.BODY).getItem();
                if (heldItem.is(swallowedItem)) {
                    return false;
                }

                Vec3 equipmentSpawnOffset = this.getAttachments().getAverage(EntityAttachment.PASSENGER);
                if (this.level() instanceof ServerLevel serverLevel) {
                    this.spawnAtLocation(serverLevel, this.getItemBySlot(EquipmentSlot.BODY), equipmentSpawnOffset);
                }
            }

            if (!this.level().isClientSide()) {
                ItemStack swallowedItem = this.getItemBySlot(EquipmentSlot.BODY);
                this.setItemSlotAndDropWhenKilled(EquipmentSlot.BODY, heldItem.copyWithCount(1));
                if (!swallowedItem.isEmpty()) {
                    this.lastBodyItem = swallowedItem;
                    this.detectBodyItemChange();
                }
            }

            this.playSound(this.getAbsorbSound());
            return true;
        } else {
            return false;
        }
    }

    private void applyContactDamage(Entity entity) {
        if (this.level() instanceof ServerLevel serverLevel) {
            for (SulfurCubeArchetype.ContactDamage damage : this.contactDamages) {
                Entity damageSource = !damage.attributeToSource() && !(entity instanceof Player) ? null : this;
                entity.hurtServer(serverLevel, new DamageSource(damage.damageType(), damageSource), damage.amount().sample(this.getRandom()));
            }
        }
    }

    protected void playEatingSound() {
        this.makeSound(SulfurCubeBackport.SULFUR_CUBE_SMALL_EAT);
    }

    public boolean canBePickedUpWithBucket(ItemStack itemStack) {
        return itemStack.getItem() == Items.BUCKET;
    }

    private Optional<InteractionResult> bucketMobPickup(Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        if (this.canBePickedUpWithBucket(itemStack) && this.isAlive()) {
            this.playSound(this.getPickupSound(), 1.0F, 1.0F);
            ItemStack bucket = this.getBucketItemStack();
            this.saveToBucketTag(bucket);
            ItemStack result = ItemUtils.createFilledResult(itemStack, player, bucket, false);
            player.setItemInHand(hand, result);
            if (!this.level().isClientSide() && player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.FILLED_BUCKET.trigger(serverPlayer, bucket);
            }

            this.dropLeash();
            this.discard();
            return Optional.of(InteractionResult.SUCCESS);
        } else {
            return Optional.empty();
        }
    }

    @Override
    public SoundSource getSoundSource() {
        return SoundSource.NEUTRAL;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isTiny() ? SulfurCubeBackport.SULFUR_CUBE_SMALL_HURT : SulfurCubeBackport.SULFUR_CUBE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return this.isTiny() ? SulfurCubeBackport.SULFUR_CUBE_SMALL_DEATH : SulfurCubeBackport.SULFUR_CUBE_DEATH;
    }

    @Override
    protected SoundEvent getSquishSound() {
        if (this.isTiny()) {
            return SulfurCubeBackport.SULFUR_CUBE_SMALL_SQUISH;
        } else {
            return this.hasBodyItem() ? SulfurCubeBackport.SULFUR_CUBE_BOUNCE : SulfurCubeBackport.SULFUR_CUBE_SQUISH;
        }
    }

    @Override
    protected SoundEvent getJumpSound() {
        return this.isTiny() ? SulfurCubeBackport.SULFUR_CUBE_SMALL_JUMP : SulfurCubeBackport.SULFUR_CUBE_JUMP;
    }

    private SoundEvent getAbsorbSound() {
        return SulfurCubeBackport.SULFUR_CUBE_ABSORB;
    }

    private SoundEvent getEjectSound() {
        return SulfurCubeBackport.SULFUR_CUBE_EJECT;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState blockState) {
        if (!this.hasBodyItem()) {
            super.playStepSound(pos, blockState);
        }
    }

    @Override
    protected @Nullable ParticleOptions getParticleType() {
        return SulfurCubeBackport.SULFUR_CUBE_GOO;
    }

    public static AttributeSupplier.Builder createSulfurCubeAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.TEMPT_RANGE, 8.0)
            .add(SulfurCubeBackport.BOUNCINESS)
            .add(SulfurCubeBackport.AIR_DRAG_MODIFIER)
            .add(SulfurCubeBackport.FRICTION_MODIFIER);
    }

    @Override
    public void shear(ServerLevel level, SoundSource soundSource, ItemStack tool) {
        Vec3 equipmentSpawnOffset = this.getAttachments().getAverage(EntityAttachment.PASSENGER);
        ItemStack itemStackToShear = this.getItemBySlot(EquipmentSlot.BODY);
        this.setItemSlot(EquipmentSlot.BODY, ItemStack.EMPTY);
        if (this.spawnAtLocation(level, itemStackToShear, equipmentSpawnOffset) != null) {
            this.playSound(this.getEjectSound());
            this.pickupTimer = 100;
        }
    }

    @Override
    public boolean readyForShearing() {
        return this.hasBodyItem() && !this.isPrimed();
    }

    @Override
    public boolean canPickUpLoot() {
        return !this.hasBodyItem();
    }

    private static boolean isSwallowableItem(ItemStack itemStack) {
        return itemStack.is(SulfurCubeBackport.SULFUR_CUBE_SWALLOWABLE);
    }

    @Override
    public boolean canUseSlot(EquipmentSlot slot) {
        return slot != EquipmentSlot.BODY ? super.canUseSlot(slot) : this.isAlive() && !this.isBaby();
    }

    @Override
    protected boolean canDispenserEquipIntoSlot(EquipmentSlot slot) {
        return slot == EquipmentSlot.BODY;
    }

    @Override
    public boolean canHoldItem(ItemStack itemStack) {
        ItemStack heldItemStack = this.getItemBySlot(EquipmentSlot.BODY);
        return heldItemStack.isEmpty() && isSwallowableItem(itemStack) && !this.isBaby();
    }

    @Override
    protected void pickUpItem(ServerLevel level, ItemEntity entity) {
        ItemStack itemStack = entity.getItem();
        if (this.canHoldItem(itemStack) && this.pickupTimer <= 0) {
            this.onItemPickup(entity);
            this.setItemSlot(EquipmentSlot.BODY, itemStack.split(1));
            this.playSound(this.getAbsorbSound());
            this.setGuaranteedDrop(EquipmentSlot.BODY);
            this.take(entity, 1);
        }
    }

    @Override
    protected int getBaseExperienceReward(ServerLevel level) {
        return this.isBaby() ? 0 : 1 + this.random.nextInt(2);
    }

    @Override
    protected int getSplitCount() {
        return this.isPrimed() ? 0 : 2;
    }

    @Override
    protected void setSpawnSize(ServerLevelAccessor level, DifficultyInstance difficulty) {
        if (this.isBaby()) {
            this.setSize(1, true);
        } else {
            this.setSize(2, true);
        }
    }

    @Override
    public void setSize(int size, boolean updateHealth) {
        super.setSize(size, updateHealth);
        if (updateHealth && size == 1 && !this.isBaby()) {
            this.setBaby(true);
        }
    }

    @Override
    protected void setUpSplitCube(AbstractCubeMob cubeMob, int halfSize, float xd, float zd) {
        super.setUpSplitCube(cubeMob, halfSize, xd, zd);
        cubeMob.setBaby(true);
    }

    @Override
    public @Nullable AbstractCubeMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        SulfurCube sulfurCube = SulfurCubeBackport.SULFUR_CUBE.create(level, EntitySpawnReason.BREEDING);
        if (sulfurCube != null) {
            sulfurCube.setSize(1, true);
        }

        return sulfurCube;
    }

    private boolean isFood(ItemStack itemStack) {
        return itemStack.is(SulfurCubeBackport.SULFUR_CUBE_FOOD);
    }

    @Override
    protected void ageBoundaryReached() {
        super.ageBoundaryReached();
        if (!this.isBaby()) {
            this.setSize(2, true);
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("pickup_timer", this.pickupTimer);
        output.putBoolean("from_bucket", this.fromBucket());
        output.putInt("fuse", this.getFuse());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        this.pickupTimer = input.getIntOr("pickup_timer", 0);
        this.setFromBucket(input.getBooleanOr("from_bucket", false));
        this.setFuse(input.getIntOr("fuse", -1));
        this.entityData.set(MAX_FUSE, this.getFuse());
        super.readAdditionalSaveData(input);
    }

    @Override
    protected void doPush(Entity entity) {
        super.doPush(entity);
        this.applyContactDamage(entity);
    }

    @Override
    public void playerTouch(Player player) {
        super.playerTouch(player);
        this.playerPush(player);
    }

    private void playerPush(Player player) {
        if (this.hasBodyItem()) {
            Entity pusher = player.isPassenger() ? player.getRootVehicle() : player;
            Vec3 cubeToPusher = this.position().subtract(pusher.position());
            double pusherFeetPosition = pusher.getY();
            double sulfurCubeBottomPosition = this.getY();
            double sulfurCubeTopPosition = sulfurCubeBottomPosition + this.getBbHeight();
            double pusherTopPosition = pusherFeetPosition + pusher.getBbHeight();
            if (cubeToPusher.horizontalDistance() < 1.3F && pusherFeetPosition <= sulfurCubeTopPosition && pusherTopPosition > sulfurCubeBottomPosition) {
                double knockback = Math.max(0.0, 1.0 - this.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                Vec3 pushDirection = cubeToPusher.horizontal().normalize().scale(knockback);
                float pushSpeedScale = player.isPassenger() ? 0.16F : 0.3F;
                double playerSpeed = player.getKnownSpeed().length() * 2.0 * pushSpeedScale;
                playerSpeed = Math.clamp(playerSpeed, 0.0, 0.5);
                Vec3 pushVelocity = new Vec3(pushDirection.x, this.onGround() ? knockback * 0.3F : 0.0, pushDirection.z).scale(playerSpeed);
                this.needsSync = true;
                this.soundSettings.pushSound().ifPresent(pushSound -> {
                    float pushSoundThreshold = this.soundSettings.pushSoundImpulseThreshold();
                    if (pushVelocity.lengthSqr() > pushSoundThreshold * pushSoundThreshold && this.pushSoundCooldown <= 0) {
                        this.pushSoundCooldown = (int)(this.soundSettings.pushSoundCooldown() * 20.0F);
                        this.playSound(pushSound.value());
                    }
                });
                this.addDeltaMovement(pushVelocity);
                this.applyContactDamage(player);
            }
        }
    }

    private static Vec2 rotate(Vec2 vec, double angleRadians) {
        float cosine = Mth.cos(angleRadians);
        float sine = Mth.sin(angleRadians);
        return new Vec2(vec.x * cosine - vec.y * sine, vec.y * cosine + vec.x * sine);
    }

    private Vec2 applyHorizontalHitAngleScale(
        float horizontalAngleScale, Vec2 originalAngle, Vec3 attackerPosition, Vec3 attackerAimDirection, Vec3 targetCenter
    ) {
        Vec3 attackerToTarget = targetCenter.subtract(attackerPosition).normalize();
        float angleDiff = (float)Math.atan2(
            attackerAimDirection.x * attackerToTarget.z - attackerAimDirection.z * attackerToTarget.x,
            attackerAimDirection.x * attackerToTarget.x + attackerAimDirection.z * attackerToTarget.z
        );
        return rotate(originalAngle, angleDiff * horizontalAngleScale);
    }

    private Vec2 applyVerticalHitAnglePowerTransfer(
        float verticalHitAngleScale,
        float horizontalPower,
        float verticalPower,
        Vec3 attackerPosition,
        Vec3 attackerAimDirection,
        Vec3 targetCenteredPosition,
        float targetHeight
    ) {
        float targetHalfHeight = 0.5F * targetHeight;
        Vec3 targetTopPos = targetCenteredPosition.add(0.0, targetHalfHeight, 0.0);
        Vec3 tagetBottomPos = targetCenteredPosition.add(0.0, -targetHalfHeight, 0.0);
        Vec3 attackerToTargetTop = targetTopPos.subtract(attackerPosition).normalize();
        Vec3 attackerToTargetBottom = tagetBottomPos.subtract(attackerPosition).normalize();
        float verticalHitAngleFactor = (float)Mth.clampedMap(attackerAimDirection.y, attackerToTargetTop.y, attackerToTargetBottom.y, -1.0, 1.0);
        float transferredPowerRatio = Math.abs(verticalHitAngleFactor * verticalHitAngleScale);
        if (verticalHitAngleFactor < 0.0F) {
            transferredPowerRatio = -transferredPowerRatio;
        }

        float px = horizontalPower * (1.0F - transferredPowerRatio);
        float py = verticalPower * (1.0F + transferredPowerRatio);
        return new Vec2(px, py);
    }

    private Vec2 applyVerticalPositionAnglePowerRotation(
        float verticalPositionAngleScale,
        float horizontalPower,
        float verticalPower,
        float originalHorizontalPower,
        float originalVerticalPower,
        Vec3 attackerFeetPosition,
        Vec3 targetFeetPosition
    ) {
        Vec3 attackerFeetToTargetFeet = targetFeetPosition.subtract(attackerFeetPosition);
        float verticalPositionAngle = (float)Math.atan2(-attackerFeetToTargetFeet.y, attackerFeetToTargetFeet.horizontalDistance());
        Vec2 powerBeforeRotation = new Vec2(horizontalPower, verticalPower);
        Vec2 rotatedPower = rotate(powerBeforeRotation, -verticalPositionAngle * verticalPositionAngleScale);
        float horizontalRatio = originalHorizontalPower > 0.0F ? Mth.abs(rotatedPower.x) / originalHorizontalPower : 0.0F;
        float verticalRatio = originalVerticalPower > 0.0F ? Mth.abs(rotatedPower.y) / originalVerticalPower : 0.0F;
        float maxRatio = Math.max(horizontalRatio, verticalRatio);
        if (maxRatio > 1.0F) {
            rotatedPower = rotatedPower.scale(1.0F / maxRatio);
        }

        return rotatedPower;
    }

    @Override
    public void knockback(double power, double xd, double zd) {
        DamageSource source = this.knockbackSource;
        float damage = this.knockbackDamage;
        boolean comesFromEffect = false;
        if (source != null && source.getEntity() != null && this.hasBodyItem()) {
            float horizontalHitAngleScale = 1.6F;
            float verticalHitAngleScale = 0.5F;
            float verticalPositionAngleScale = 0.8F;
            float horizontalPower = this.knockbackModifier.horizontalPower();
            float verticalPower = this.knockbackModifier.verticalPower();
            float originalHorizontalPower = horizontalPower;
            float originalVerticalPower = verticalPower;
            Vec2 originalAngle = new Vec2((float)xd, (float)zd);
            Vec2 newAngle = this.applyHorizontalHitAngleScale(
                1.6F, originalAngle, source.getEntity().getEyePosition(), source.getEntity().getLookAngle().normalize(), this.getBoundingBox().getCenter()
            );
            Vec2 newPower = this.applyVerticalHitAnglePowerTransfer(
                0.5F,
                horizontalPower,
                verticalPower,
                source.getEntity().getEyePosition(),
                source.getEntity().getLookAngle().normalize(),
                this.getBoundingBox().getCenter(),
                this.getBbHeight()
            );
            horizontalPower = newPower.x;
            verticalPower = newPower.y;
            newPower = this.applyVerticalPositionAnglePowerRotation(
                0.8F, horizontalPower, verticalPower, originalHorizontalPower, originalVerticalPower, source.getEntity().position(), this.position()
            );
            horizontalPower = newPower.x;
            verticalPower = newPower.y;
            xd = newAngle.x;
            zd = newAngle.y;
            float powerMultiplier = Mth.sqrt(damage) * (comesFromEffect ? (float)power * 0.25F : 1.0F);
            horizontalPower *= powerMultiplier;
            verticalPower *= powerMultiplier;
            double knockBackResistance = this.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
            horizontalPower *= (float)(1.0 - knockBackResistance);
            verticalPower *= (float)(1.0 - knockBackResistance);
            this.needsSync = true;
            horizontalPower *= 0.4F;
            horizontalPower = Math.clamp(horizontalPower, -128.0F, 128.0F);
            verticalPower = Math.clamp(verticalPower, -128.0F, 128.0F);
            Vec3 horizontalKnockback = new Vec3(xd, 0.0, zd).normalize().scale(horizontalPower);
            this.addDeltaMovement(new Vec3(-horizontalKnockback.x, verticalPower * 1.2, -horizontalKnockback.z));
            this.soundSettings.hitSound().ifPresent(sound -> this.playSound(sound.value()));
        } else {
            super.knockback(power, xd, zd);
        }
    }

    @Override
    public <T> @Nullable T get(DataComponentType<? extends T> type) {
        return type == SulfurCubeBackport.SULFUR_CUBE_CONTENT
            ? castComponentValue((DataComponentType<T>)type, getSulfurCubeContent(this.getBodyArmorItem()))
            : super.get(type);
    }

    @Override
    protected void applyImplicitComponents(DataComponentGetter components) {
        this.applyImplicitComponentIfPresent(components, SulfurCubeBackport.SULFUR_CUBE_CONTENT);
        super.applyImplicitComponents(components);
    }

    @Override
    protected <T> boolean applyImplicitComponent(DataComponentType<T> type, T value) {
        if (type == SulfurCubeBackport.SULFUR_CUBE_CONTENT) {
            this.setSulfurCubeContent(castComponentValue(SulfurCubeBackport.SULFUR_CUBE_CONTENT, value));
            return true;
        } else {
            return super.applyImplicitComponent(type, value);
        }
    }

    private static @Nullable SulfurCubeContent getSulfurCubeContent(ItemStack itemStack) {
        return itemStack.isEmpty() ? null : SulfurCubeContent.ofNonEmpty(itemStack);
    }

    private void setSulfurCubeContent(SulfurCubeContent sulfurCubeContent) {
        this.setItemSlotAndDropWhenKilled(EquipmentSlot.BODY, sulfurCubeContent.absorbedBlockItemStack().create());
    }

    @Override
    public Vec3 getLeashOffset() {
        return new Vec3(0.0, this.getBbHeight() / 2.0F, 0.0);
    }

    @Override
    protected void setCubeMobHealth(int actualSize) {
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(4 * actualSize);
    }


    private static float wrapDegrees90(float angle) {
        float normalizedAngle = angle % 90.0F;
        if (normalizedAngle >= 45.0F) {
            normalizedAngle -= 90.0F;
        }

        if (normalizedAngle < -45.0F) {
            normalizedAngle += 90.0F;
        }

        return normalizedAngle;
    }

    private class SulfurCubeLookControl extends LookControl {
        private SulfurCubeLookControl() {
            super(SulfurCube.this);
        }

        @Override
        public void tick() {
            if (!SulfurCube.this.hasBodyItem()) {
                super.tick();
            } else {
                float closeAngle = wrapDegrees90(SulfurCube.this.getYRot());
                SulfurCube.this.setYRot(SulfurCube.this.getYRot() - closeAngle);
                SulfurCube.this.setYHeadRot(SulfurCube.this.getYRot());
            }
        }
    }

    protected static class SulfurCubeMobMoveControl<T extends SulfurCube> extends AbstractCubeMob.CubeMobMoveControl<T> {
        public SulfurCubeMobMoveControl(T cubeMob) {
            super(cubeMob);
        }

        @Override
        public void tick() {
            if (!this.cubeMob.hasBodyItem()) {
                super.tick();
            }
        }
    }

    private class SulfurCubeSearchForItemsGoal extends Goal {
        private final SulfurCube sulfurCube;
        private @Nullable ItemEntity targetItem;

        public SulfurCubeSearchForItemsGoal(SulfurCube sulfurCube) {
            this.setFlags(EnumSet.of(Goal.Flag.LOOK));
            this.sulfurCube = sulfurCube;
        }

        @Override
        public boolean canUse() {
            if (!this.sulfurCube.isBaby() && this.sulfurCube.pickupTimer <= 0) {
                this.targetItem = this.sulfurCube
                    .level()
                    .getEntitiesOfClass(ItemEntity.class, this.sulfurCube.getBoundingBox().inflate(8.0, 8.0, 8.0), SulfurCube.ALLOWED_ITEMS)
                    .stream()
                    .min(Comparator.comparingDouble(this.sulfurCube::distanceToSqr))
                    .orElse(null);
                return this.targetItem != null;
            } else {
                return false;
            }
        }

        @Override
        public void tick() {
            SulfurCube.this.lookAt(this.targetItem, 10.0F, 10.0F);
            if (SulfurCube.this.getMoveControl() instanceof AbstractCubeMob.CubeMobMoveControl cubeMobMoveControl) {
                cubeMobMoveControl.setDirection(SulfurCube.this.getYRot(), true);
            }
        }
    }

    private static class SulfurCubeTemptGoal extends TemptGoal.ForNonPathfinders {
        public SulfurCubeTemptGoal(Mob mob, double speedModifier, Predicate<ItemStack> items, boolean canScare, double stopDistance) {
            super(mob, speedModifier, items, canScare, stopDistance);
            this.setFlags(EnumSet.of(Goal.Flag.LOOK));
        }

        @Override
        protected void stopNavigation() {
            if (this.mob.getMoveControl() instanceof AbstractCubeMob.CubeMobMoveControl cubeMobMoveControl) {
                cubeMobMoveControl.setWantedMovement(0.0);
            }
        }

        @Override
        protected void navigateTowards(Player player) {
            this.mob.lookAt(player, 10.0F, 10.0F);
            if (this.mob.getMoveControl() instanceof AbstractCubeMob.CubeMobMoveControl cubeMobMoveControl) {
                cubeMobMoveControl.setDirection(this.mob.getYRot(), true);
            }
        }
    }
}
