package dev.fweigel.sulfurcubesplus.backport.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.fweigel.sulfurcubesplus.backport.SulfurCubeBackport;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import dev.fweigel.sulfurcubesplus.backport.SulfurCube;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.AbstractSkullBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class SulfurCubeRenderer extends AbstractCubeMobRenderer<SulfurCube, SulfurCubeRenderState, SulfurCubeModel> {
    private static final Identifier SULFUR_CUBE_LOCATION = SulfurCubeBackport.id("textures/entity/sulfur_cube/sulfur_cube_outer.png");
    private static final Identifier SULFUR_CUBE_SMALL_LOCATION = SulfurCubeBackport.id("textures/entity/sulfur_cube/sulfur_cube_outer_small.png");
    public static final BlockDisplayContext BLOCK_DISPLAY_CONTEXT = BlockDisplayContext.create();
    private static final float COUNTER_SKULL_SCALE = 0.84210527F;
    public static final CustomHeadLayer.Transforms CUSTOM_HEAD_TRANSFORMS = new CustomHeadLayer.Transforms(0.0F, 0.625F, 0.84210527F);
    private final SulfurCubeModel normalModel;
    private final SmallSulfurCubeModel smallModel;
    private final BlockModelResolver blockModelResolver;

    public SulfurCubeRenderer(EntityRendererProvider.Context context) {
        SulfurCubeModel normalModel = new SulfurCubeModel(context.bakeLayer(SulfurCubeBackportClient.SULFUR_CUBE));
        super(context, normalModel);
        this.normalModel = normalModel;
        this.smallModel = new SmallSulfurCubeModel(context.bakeLayer(SulfurCubeBackportClient.SULFUR_CUBE_SMALL));
        this.blockModelResolver = context.getBlockModelResolver();
        this.addLayer(new SulfurCubeInnerLayer(this, context.getModelSet()));
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache(), CUSTOM_HEAD_TRANSFORMS));
    }

    public void submit(SulfurCubeRenderState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        this.model = state.isBaby ? this.smallModel : this.normalModel;
        super.submit(state, poseStack, submitNodeCollector, camera);
    }

    protected void scale(SulfurCubeRenderState state, PoseStack poseStack) {
        this.downscaleSlightly(poseStack);
        super.scale(state, poseStack);
        float fuse = state.fuseRemainingTicks;
        if (fuse < 10.0F && fuse > 0.0F) {
            float s = 1.0F + SulfurCubeInnerLayer.getSwellAmount(fuse);
            poseStack.scale(s, s, s);
        }

        float vOffset = state.isBaby ? 1.24F : 0.98F;
        float extraDownscale = state.isBaby ? 1.0F : 0.5F;
        float onePixelUpIfVisible = (state.isInvisible ? 0.0F : 1.0F) / 16.0F;
        poseStack.scale(extraDownscale, extraDownscale, extraDownscale);
        poseStack.translate(-0.0F, vOffset - onePixelUpIfVisible, -0.0F);
    }

    public Identifier getTextureLocation(SulfurCubeRenderState state) {
        return state.isBaby ? SULFUR_CUBE_SMALL_LOCATION : SULFUR_CUBE_LOCATION;
    }

    public SulfurCubeRenderState createRenderState() {
        return new SulfurCubeRenderState();
    }

    public void extractRenderState(SulfurCube entity, SulfurCubeRenderState state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.fuseRemainingTicks = entity.isPrimed() ? entity.getFuse() - partialTicks + 1.0F : 0.0F;
        ItemStack containedBlock = entity.getBodyArmorItem();
        if (!containedBlock.isEmpty()) {
            if (containedBlock.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof AbstractSkullBlock skullBlock) {
                state.wornHeadType = skullBlock.getType();
                state.wornHeadProfile = containedBlock.get(DataComponents.PROFILE);
            } else {
                BlockItemStateProperties blockItemState = containedBlock.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
                BlockState blockState = blockItemState.apply(Block.byItem(containedBlock.getItem()).defaultBlockState());
                this.blockModelResolver.update(state.containedBlock, blockState, BLOCK_DISPLAY_CONTEXT);
            }
        }
    }

    protected void applySizeAndSquish(SulfurCubeRenderState state, PoseStack poseStack) {
        float size = state.size;
        float ss = state.containedBlock.isEmpty() ? state.squish / (size * 0.5F + 1.0F) : 0.0F;
        float w = 1.0F / (ss + 1.0F);
        poseStack.scale(w * size, 1.0F / w * size, w * size);
    }
}
