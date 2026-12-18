package dev.fweigel.sulfurcubesplus.backport;

import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class SulfurCubeBucketItem extends MobBucketItem {

    public static final DefaultDispenseItemBehavior DISPENSE_BEHAVIOR = new DefaultDispenseItemBehavior() {
        @Override
        public ItemStack execute(BlockSource source, ItemStack dispensed) {
            BlockPos target = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
            SulfurCubeBucketItem bucket = (SulfurCubeBucketItem) dispensed.getItem();
            bucket.release(null, source.level(), dispensed, target);
            return this.consumeWithRemainder(source, dispensed, new ItemStack(Items.BUCKET));
        }
    };

    public SulfurCubeBucketItem(Properties properties) {
        super(SulfurCubeBackport.SULFUR_CUBE, Fluids.EMPTY, SulfurCubeBackport.BUCKET_EMPTY_SULFUR_CUBE, properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);
        BlockHitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hitResult.getType() != HitResult.Type.BLOCK) {
            return InteractionResult.PASS;
        }
        BlockPos pos = hitResult.getBlockPos();
        Direction direction = hitResult.getDirection();
        BlockPos placePos = pos.relative(direction);
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(placePos, direction, itemStack)) {
            return InteractionResult.FAIL;
        }
        this.release(player, level, itemStack, placePos);
        player.awardStat(Stats.ITEM_USED.get(this));
        ItemStack emptyResult = ItemUtils.createFilledResult(itemStack, player, BucketItem.getEmptySuccessItem(itemStack, player));
        return InteractionResult.SUCCESS.heldItemTransformedTo(emptyResult);
    }

    private void release(Player player, Level level, ItemStack itemStack, BlockPos pos) {
        this.playEmptySound(player, level, pos);
        this.checkExtraContent(player, level, itemStack, pos);
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag tooltipFlag) {
        SulfurCubeContent content = itemStack.get(SulfurCubeBackport.SULFUR_CUBE_CONTENT);
        if (content != null) {
            content.addToTooltip(context, builder, tooltipFlag, itemStack);
        }
    }
}
