package dev.fweigel.sulfurcubesplus.backport.client;

import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.entity.state.SlimeRenderState;

public class SulfurCubeRenderState extends SlimeRenderState {
    public BlockModelRenderState containedBlock = new BlockModelRenderState();
    public float fuseRemainingTicks;
}
