package vegas.tensor.backend.mixins;

import net.minecraft.src.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vegas.tensor.backend.MixinPriority;
import vegas.tensor.misc.imp.Globals;

/**
 * @author Hoosiers
 * @since 12-30-2026
 */

@Mixin(value = RenderBlocks.class, priority = MixinPriority.VALUE)
public abstract class RenderBlocksMixin implements Globals {

    @Shadow
    private IBlockAccess blockAccess;

    @Shadow
    private int field_31087_g;

    @Shadow
    private int field_31086_h;

    @Shadow
    private int field_31085_i;

    @Shadow
    private int field_31084_j;

    @Shadow
    public abstract boolean renderStandardBlock(Block block, int x, int y, int z);

    @Shadow
    protected abstract void func_31076_a(double sX, double eX, double sY, double eY, double sZ, double eZ, float brightness, double flag);

    @Shadow
    protected abstract void func_31081_b(double sX, double eX, double sY, double eY, double sZ, double eZ, float brightness, double flag);

    @Shadow
    private int field_31083_k;

    @Shadow
    private int field_31082_l;

    @Shadow
    protected abstract void func_31077_c(double sX, double eX, double sY, double eY, double sZ, double eZ, float brightness, double flag);

    @Shadow
    private int overrideBlockTexture;

    @Inject(method = "func_31080_c", at = @At("HEAD"), cancellable = true)
    private void tensor_onFunc_31008_c(Block block, int x, int y, int z, boolean flag, CallbackInfoReturnable<Boolean> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.isAntiJitterEnabled()) {
            int blockMetadata = this.blockAccess.getBlockMetadata(x, y, z);
            int pistonExtended = BlockPistonExtension.func_31050_c(blockMetadata);

            double brightness = block.getBlockBrightness(this.blockAccess, x, y, z);

            switch (pistonExtended) {
                case 0:
                    this.field_31087_g = 3;
                    this.field_31086_h = 3;
                    this.field_31085_i = 3;
                    this.field_31084_j = 3;

                    block.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.25F, 1.0F);

                    this.renderStandardBlock(block, x, y, z);

                    this.func_31076_a(x + 0.375D, x + 0.625D, y + 0.25D, y + 0.25D + (flag ? 1.00D : 0.50D), z + 0.625D, z + 0.625D, (float) (brightness * 0.80D), flag ? 16.00D : 8.00D);
                    this.func_31076_a(x + 0.625D, x + 0.375D, y + 0.25D, y + 0.25D + (flag ? 1.00D : 0.50D), z + 0.375D, z + 0.375D, (float) (brightness * 0.80D), flag ? 16.00D : 8.00D);
                    this.func_31076_a(x + 0.375D, x + 0.375D, y + 0.25D, y + 0.25D + (flag ? 1.00D : 0.50D), z + 0.375D, z + 0.625D, (float) (brightness * 0.60D), flag ? 16.00D : 8.00D);
                    this.func_31076_a(x + 0.625D, x + 0.625D, y + 0.25D, y + 0.25D + (flag ? 1.00D : 0.50D), z + 0.625D, z + 0.375D, (float) (brightness * 0.60D), flag ? 16.00D : 8.00D);
                    break;

                case 1:
                    block.setBlockBounds(0.0F, 0.75F, 0.0F, 1.0F, 1.0F, 1.0F);

                    this.renderStandardBlock(block, x, y, z);

                    double offsetY = y - 0.25D + 1.0D - (flag ? 1.00D : 0.50D);

                    this.func_31076_a(x + 0.375D, x + 0.625D, offsetY, y - 0.25D + 1.0D, z + 0.625D, z + 0.625D, (float) (brightness * 0.80D), flag ? 16.00D : 8.00D);
                    this.func_31076_a(x + 0.625D, x + 0.375D, offsetY, y - 0.25D + 1.0D, z + 0.375D, z + 0.375D, (float) (brightness * 0.80D), flag ? 16.00D : 8.00D);
                    this.func_31076_a(x + 0.375D, x + 0.375D, offsetY, y - 0.25D + 1.0D, z + 0.375D, z + 0.625D, (float) (brightness * 0.60D), flag ? 16.00D : 8.00D);
                    this.func_31076_a(x + 0.625D, x + 0.625D, offsetY, y - 0.25D + 1.0D, z + 0.625D, z + 0.375D, (float) (brightness * 0.60D), flag ? 16.00D : 8.00D);
                    break;

                case 2:
                    this.field_31085_i = 1;
                    this.field_31084_j = 2;

                    block.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 0.25F);

                    this.renderStandardBlock(block, x, y, z);

                    this.func_31081_b(x + 0.375D, x + 0.375D, y + 0.625D, y + 0.375D, z + 0.25D, z + 0.25D + (flag ? 1.00D : 0.50D), (float) (brightness * 0.60D), flag ? 16.00D : 8.00D);
                    this.func_31081_b(x + 0.625D, x + 0.625D, y + 0.375D, y + 0.625D, z + 0.25D, z + 0.25D + (flag ? 1.00D : 0.50D), (float) (brightness * 0.60D), flag ? 16.00D : 8.00D);
                    this.func_31081_b(x + 0.375D, x + 0.625D, y + 0.375D, y + 0.375D, z + 0.25D, z + 0.25D + (flag ? 1.00D : 0.50D), (float) (brightness * 0.50D), flag ? 16.00D : 8.00D);
                    this.func_31081_b(x + 0.625D, x + 0.375D, y + 0.625D, y + 0.625D, z + 0.25D, z + 0.25D + (flag ? 1.00D : 0.50D), (float) brightness, flag ? 16.00D : 8.00D);
                    break;

                case 3:
                    this.field_31085_i = 2;
                    this.field_31084_j = 1;
                    this.field_31083_k = 3;
                    this.field_31082_l = 3;

                    block.setBlockBounds(0.0F, 0.0F, 0.75F, 1.0F, 1.0F, 1.0F);

                    this.renderStandardBlock(block, x, y, z);

                    this.func_31081_b(x + 0.375D, x + 0.375D, y + 0.625D, y + 0.375D, z - 0.25D + 1.0D - (flag ? 1.00D : 0.50D), z - 0.25D + 1.0D, (float) (brightness * 0.60D), flag ? 16.00D : 8.00D);
                    this.func_31081_b(x + 0.625D, x + 0.625D, y + 0.375D, y + 0.625D, z - 0.25D + 1.0D - (flag ? 1.00D : 0.50D), z - 0.25D + 1.0D, (float) (brightness * 0.60D), flag ? 16.00D : 8.00D);
                    this.func_31081_b(x + 0.375D, x + 0.625D, y + 0.375D, y + 0.375D, z - 0.25D + 1.0D - (flag ? 1.00D : 0.50D), z - 0.25D + 1.0D, (float) (brightness * 0.50D), flag ? 16.00D : 8.00D);
                    this.func_31081_b(x + 0.625D, x + 0.375D, y + 0.625D, y + 0.625D, z - 0.25D + 1.0D - (flag ? 1.00D : 0.50D), z - 0.25D + 1.0D, (float) brightness, flag ? 16.00D : 8.00D);
                    break;

                case 4:
                    this.field_31087_g = 1;
                    this.field_31086_h = 2;
                    this.field_31083_k = 2;
                    this.field_31082_l = 1;

                    block.setBlockBounds(0.0F, 0.0F, 0.0F, 0.25F, 1.0F, 1.0F);

                    this.renderStandardBlock(block, x, y, z);

                    this.func_31077_c(x + 0.25D, x + 0.25D + (flag ? 1.00D : 0.50D), y + 0.375D, y + 0.375D, z + 0.625D, z + 0.375D, (float) (brightness * 0.50D), flag ? 16.00D : 8.00D);
                    this.func_31077_c(x + 0.25D, x + 0.25D + (flag ? 1.00D : 0.50D), y + 0.625D, y + 0.625D, z + 0.375D, z + 0.625D, (float) brightness, flag ? 16.00D : 8.00D);
                    this.func_31077_c(x + 0.25D, x + 0.25D + (flag ? 1.00D : 0.50D), y + 0.375D, y + 0.625D, z + 0.375D, z + 0.375D, (float) (brightness * 0.60D), flag ? 16.00D : 8.00D);
                    this.func_31077_c(x + 0.25D, x + 0.25D + (flag ? 1.00D : 0.50D), y + 0.625D, y + 0.375D, z + 0.625D, z + 0.625D, (float) (brightness * 0.60D), flag ? 16.00D : 8.00D);
                    break;

                case 5:
                    this.field_31087_g = 2;
                    this.field_31086_h = 1;
                    this.field_31083_k = 1;
                    this.field_31082_l = 2;

                    block.setBlockBounds(0.75F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);

                    this.renderStandardBlock(block, x, y, z);

                    double offsetX = x - 0.25D + 1.0D - (flag ? 1.00D : 0.50D);

                    this.func_31077_c(offsetX, x - 0.25D + 1.0D, y + 0.375D, y + 0.375D, z + 0.625D, z + 0.375D, (float) (brightness * 0.50D), flag ? 16.00D : 8.00D);
                    this.func_31077_c(offsetX, x - 0.25D + 1.0D, y + 0.625D, y + 0.625D, z + 0.375D, z + 0.625D, (float) brightness, flag ? 16.00D : 8.00D);
                    this.func_31077_c(offsetX, x - 0.25D + 1.0D, y + 0.375D, y + 0.625D, z + 0.375D, z + 0.375D, (float) (brightness * 0.60D), flag ? 16.00D : 8.00D);
                    this.func_31077_c(offsetX, x - 0.25D + 1.0D, y + 0.625D, y + 0.375D, z + 0.625D, z + 0.625D, (float) (brightness * 0.60D), flag ? 16.00D : 8.00D);
                    break;
            }

            this.field_31087_g = 0;
            this.field_31086_h = 0;
            this.field_31085_i = 0;
            this.field_31084_j = 0;
            this.field_31083_k = 0;
            this.field_31082_l = 0;

            block.setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);

            cir.setReturnValue(true);
        }
    }

    @Inject(method = "renderBlockFire", at = @At("HEAD"), cancellable = true)
    private void tensor_onRenderBlockFire(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.isAntiJitterEnabled()) {
            int texture = block.getBlockTextureFromSide(0);

            if (this.overrideBlockTexture >= 0) {
                texture = this.overrideBlockTexture;
            }

            float brightness = block.getBlockBrightness(this.blockAccess, x, y, z);

            Tessellator.instance.setColorOpaque_F(brightness, brightness, brightness);

            double textureU = ((texture & 15) << 4) / 256.0D;
            double textureU2 = (((texture & 15) << 4) + 15.99D) / 256.0D;

            double textureV = (texture & 240) / 256.0D;
            double textureV2 = ((texture & 240) + 15.99D) / 256.0D;

            if (!this.blockAccess.isBlockNormalCube(x, y - 1, z) && !Block.fire.canBlockCatchFire(this.blockAccess, x, y - 1, z)) {
                if ((x + y + z & 1) == 1) {
                    textureU = ((texture & 15) << 4) / 256.0D;
                    textureU2 = (((texture & 15) << 4) + 15.99D) / 256.0D;

                    textureV = ((texture & 240) + 16) / 256.0D;
                    textureV2 = ((texture & 240) + 31.99D) / 256.0D;
                }

                if ((x / 2 + y / 2 + z / 2 & 1) == 1) {
                    double prevTextureU2 = textureU2;

                    textureU2 = textureU;
                    textureU = prevTextureU2;
                }

                if (Block.fire.canBlockCatchFire(this.blockAccess, x - 1, y, z)) {
                    Tessellator.instance.addVertexWithUV(x + 0.20D, y + 1.4625D, z + 1, textureU2, textureV);
                    Tessellator.instance.addVertexWithUV(x, y + 0.0625D, z + 1, textureU2, textureV2);
                    Tessellator.instance.addVertexWithUV(x, y + 0.0625D, z, textureU, textureV2);
                    Tessellator.instance.addVertexWithUV(x + 0.20D, y + 1.4625D, z, textureU, textureV);
                    Tessellator.instance.addVertexWithUV(x + 0.20D, y + 1.4625D, z, textureU, textureV);
                    Tessellator.instance.addVertexWithUV(x, y + 0.0625D, z, textureU, textureV2);
                    Tessellator.instance.addVertexWithUV(x, y + 0.0625D, z + 1, textureU2, textureV2);
                    Tessellator.instance.addVertexWithUV(x + 0.20D, y + 1.4625D, z + 1, textureU2, textureV);
                }

                if (Block.fire.canBlockCatchFire(this.blockAccess, x + 1, y, z)) {
                    Tessellator.instance.addVertexWithUV(x + 0.80D, y + 1.4625D, z, textureU, textureV);
                    Tessellator.instance.addVertexWithUV(x + 1, y + 0.0625D, z, textureU, textureV2);
                    Tessellator.instance.addVertexWithUV(x + 1, y + 0.0625D, z + 1, textureU2, textureV2);
                    Tessellator.instance.addVertexWithUV(x + 0.80D, y + 1.4625D, z + 1, textureU2, textureV);
                    Tessellator.instance.addVertexWithUV(x + 0.80D, y + 1.4625D, z + 1, textureU2, textureV);
                    Tessellator.instance.addVertexWithUV(x + 1, y + 0.0625D, z + 1, textureU2, textureV2);
                    Tessellator.instance.addVertexWithUV(x + 1, y + 0.0625D, z, textureU, textureV2);
                    Tessellator.instance.addVertexWithUV(x + 0.80D, y + 1.4625D, z, textureU, textureV);
                }

                if (Block.fire.canBlockCatchFire(this.blockAccess, x, y, z - 1)) {
                    Tessellator.instance.addVertexWithUV(x, y + 1.4625D, z + 0.20D, textureU2, textureV);
                    Tessellator.instance.addVertexWithUV(x, y + 0.0625D, z, textureU2, textureV2);
                    Tessellator.instance.addVertexWithUV(x + 1, y + 0.0625D, z, textureU, textureV2);
                    Tessellator.instance.addVertexWithUV(x + 1, y + 1.4625D, z + 0.20D, textureU, textureV);
                    Tessellator.instance.addVertexWithUV(x + 1, y + 1.4625D, z + 0.20D, textureU, textureV);
                    Tessellator.instance.addVertexWithUV(x + 1, y + 0.0625D, z, textureU, textureV2);
                    Tessellator.instance.addVertexWithUV(x, y + 0.0625D, z, textureU2, textureV2);
                    Tessellator.instance.addVertexWithUV(x, y + 1.4625D, z + 0.20D, textureU2, textureV);
                }

                if (Block.fire.canBlockCatchFire(this.blockAccess, x, y, z + 1)) {
                    Tessellator.instance.addVertexWithUV(x + 1, y + 1.4625D, z + 0.80D, textureU, textureV);
                    Tessellator.instance.addVertexWithUV(x + 1, y + 0.0625D, z + 1, textureU, textureV2);
                    Tessellator.instance.addVertexWithUV(x, y + 0.0625D, z + 1, textureU2, textureV2);
                    Tessellator.instance.addVertexWithUV(x, y + 1.4625D, z + 0.80D, textureU2, textureV);
                    Tessellator.instance.addVertexWithUV(x, y + 1.4625D, z + 0.80D, textureU2, textureV);
                    Tessellator.instance.addVertexWithUV(x, y + 0.0625D, z + 1, textureU2, textureV2);
                    Tessellator.instance.addVertexWithUV(x + 1, y + 0.0625D, z + 1, textureU, textureV2);
                    Tessellator.instance.addVertexWithUV(x + 1, y + 1.4625D, z + 0.80D, textureU, textureV);
                }

                if (Block.fire.canBlockCatchFire(this.blockAccess, x, y + 1, z)) {
                    double vertexX = x + 1.0D;
                    double vertexX2 = x + 1.0D;

                    double vertexZ = z + 1.0D;
                    double vertexZ2 = z + 1.0D;

                    textureU = ((texture & 15) << 4) / 256.0D;
                    textureU2 = (((texture & 15) << 4) + 15.99D) / 256.0D;

                    textureV = (texture & 240) / 256.0D;
                    textureV2 = ((texture & 240) + 15.99D) / 256.0D;

                    ++y;

                    if ((x + y + z & 1) == 0) {
                        Tessellator.instance.addVertexWithUV(x, y - 0.20D, z, textureU2, textureV);
                        Tessellator.instance.addVertexWithUV(vertexX, y, z, textureU2, textureV2);
                        Tessellator.instance.addVertexWithUV(vertexX, y, z + 1, textureU, textureV2);
                        Tessellator.instance.addVertexWithUV(x, y - 0.20D, z + 1, textureU, textureV);

                        textureU = ((texture & 15) << 4) / 256.0D;
                        textureU2 = (((texture & 15) << 4) + 15.99D) / 256.0D;

                        textureV = ((texture & 240) + 16) / 256.0D;
                        textureV2 = ((texture & 240) + 31.99D) / 256.0D;

                        Tessellator.instance.addVertexWithUV(vertexX2, y - 0.20D, z + 1, textureU2, textureV);
                        Tessellator.instance.addVertexWithUV(x, y, z + 1, textureU2, textureV2);
                        Tessellator.instance.addVertexWithUV(x, y, z, textureU, textureV2);
                        Tessellator.instance.addVertexWithUV(vertexX2, y - 0.20D, z, textureU, textureV);

                    } else {
                        Tessellator.instance.addVertexWithUV(x, y - 0.20D, vertexZ2, textureU2, textureV);
                        Tessellator.instance.addVertexWithUV(x, y, z, textureU2, textureV2);
                        Tessellator.instance.addVertexWithUV(x + 1, y, z, textureU, textureV2);
                        Tessellator.instance.addVertexWithUV(x + 1, y - 0.20D, vertexZ2, textureU, textureV);

                        textureU = ((texture & 15) << 4) / 256.0D;
                        textureU2 = (((texture & 15) << 4) + 15.99D) / 256.0D;

                        textureV = ((texture & 240) + 16) / 256.0D;
                        textureV2 = ((texture & 240) + 31.99D) / 256.0D;

                        Tessellator.instance.addVertexWithUV(x + 1, y - 0.20D, z, textureU2, textureV);
                        Tessellator.instance.addVertexWithUV(x + 1, y, vertexZ, textureU2, textureV2);
                        Tessellator.instance.addVertexWithUV(x, y, vertexZ, textureU, textureV2);
                        Tessellator.instance.addVertexWithUV(x, y - 0.20D, z, textureU, textureV);
                    }
                }

            } else {
                double vertexX = x + 0.70D;
                double vertexX2 = x + 0.30D;
                double vertexX3 = x + 0.20D;
                double vertexX4 = x + 0.80D;

                double vertexZ = z + 0.70D;
                double vertexZ2 = z + 0.30D;
                double vertexZ3 = z + 0.20D;
                double vertexZ4 = z + 0.80D;

                Tessellator.instance.addVertexWithUV(vertexX3, y + 1.40D, z + 1, textureU2, textureV);
                Tessellator.instance.addVertexWithUV(vertexX, y, z + 1, textureU2, textureV2);
                Tessellator.instance.addVertexWithUV(vertexX, y, z, textureU, textureV2);
                Tessellator.instance.addVertexWithUV(vertexX3, y + 1.40D, z, textureU, textureV);
                Tessellator.instance.addVertexWithUV(vertexX4, y + 1.40D, z, textureU2, textureV);
                Tessellator.instance.addVertexWithUV(vertexX2, y, z, textureU2, textureV2);
                Tessellator.instance.addVertexWithUV(vertexX2, y, z + 1, textureU, textureV2);
                Tessellator.instance.addVertexWithUV(vertexX4, y + 1.40D, z + 1, textureU, textureV);

                textureU = ((texture & 15) << 4) / 256.0D;
                textureU2 = (((texture & 15) << 4) + 15.99D) / 256.0D;

                textureV = ((texture & 240) + 16) / 256.0D;
                textureV2 = ((texture & 240) + 31.99D) / 256.0D;

                Tessellator.instance.addVertexWithUV(x + 1, y + 1.40D, vertexZ4, textureU2, textureV);
                Tessellator.instance.addVertexWithUV(x + 1, y, vertexZ2, textureU2, textureV2);
                Tessellator.instance.addVertexWithUV(x, y, vertexZ2, textureU, textureV2);
                Tessellator.instance.addVertexWithUV(x, y + 1.40D, vertexZ4, textureU, textureV);
                Tessellator.instance.addVertexWithUV(x, y + 1.40D, vertexZ3, textureU2, textureV);
                Tessellator.instance.addVertexWithUV(x, y, vertexZ, textureU2, textureV2);
                Tessellator.instance.addVertexWithUV(x + 1, y, vertexZ, textureU, textureV2);
                Tessellator.instance.addVertexWithUV(x + 1, y + 1.40D, vertexZ3, textureU, textureV);

                vertexX = x;
                vertexX2 = x + 1.0D;
                vertexX3 = x + 0.10D;
                vertexX4 = x + 0.90D;

                vertexZ = z;
                vertexZ2 = z + 1.0D;
                vertexZ3 = z + 0.10D;
                vertexZ4 = z + 0.90D;

                Tessellator.instance.addVertexWithUV(vertexX3, y + 1.40D, z, textureU, textureV);
                Tessellator.instance.addVertexWithUV(vertexX, y, z, textureU, textureV2);
                Tessellator.instance.addVertexWithUV(vertexX, y, z + 1, textureU2, textureV2);
                Tessellator.instance.addVertexWithUV(vertexX3, y + 1.40D, z + 1, textureU2, textureV);
                Tessellator.instance.addVertexWithUV(vertexX4, y + 1.40D, z + 1, textureU, textureV);
                Tessellator.instance.addVertexWithUV(vertexX2, y, z + 1, textureU, textureV2);
                Tessellator.instance.addVertexWithUV(vertexX2, y, z, textureU2, textureV2);
                Tessellator.instance.addVertexWithUV(vertexX4, y + 1.40D, z, textureU2, textureV);

                textureU = ((texture & 15) << 4) / 256.0D;
                textureU2 = (((texture & 15) << 4) + 15.99D) / 256.0D;

                textureV = (texture & 240) / 256.0D;
                textureV2 = ((texture & 240) + 15.99D) / 256.0D;

                Tessellator.instance.addVertexWithUV(x, y + 1.40D, vertexZ4, textureU, textureV);
                Tessellator.instance.addVertexWithUV(x, y, vertexZ2, textureU, textureV2);
                Tessellator.instance.addVertexWithUV(x + 1, y, vertexZ2, textureU2, textureV2);
                Tessellator.instance.addVertexWithUV(x + 1, y + 1.40D, vertexZ4, textureU2, textureV);
                Tessellator.instance.addVertexWithUV(x + 1, y + 1.40D, vertexZ3, textureU, textureV);
                Tessellator.instance.addVertexWithUV(x + 1, y, vertexZ, textureU, textureV2);
                Tessellator.instance.addVertexWithUV(x, y, vertexZ, textureU2, textureV2);
                Tessellator.instance.addVertexWithUV(x, y + 1.40D, vertexZ3, textureU2, textureV);
            }

            cir.setReturnValue(true);
        }
    }

    @Inject(method = "renderBlockLadder", at = @At("HEAD"), cancellable = true)
    private void tensor_onRenderBlockLadder(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        if (this.failsNullCheck()) {
            return;
        }

        if (this.isAntiJitterEnabled()) {
            int texture = block.getBlockTextureFromSide(0);

            if (this.overrideBlockTexture >= 0) {
                texture = this.overrideBlockTexture;
            }

            int blockMetadata = this.blockAccess.getBlockMetadata(x, y, z);

            float brightness = block.getBlockBrightness(this.blockAccess, x, y, z);

            Tessellator.instance.setColorOpaque_F(brightness, brightness, brightness);

            if (blockMetadata == 5) {
                Tessellator.instance.addVertexWithUV(x + 0.05D, y + 1.0D, z + 1.0D, ((texture & 15) << 4) / 256.00D, (texture & 240) / 256.00D);
                Tessellator.instance.addVertexWithUV(x + 0.05D, y, z + 1.0D, ((texture & 15) << 4) / 256.00D, ((texture & 240) + 15.99D) / 256.00D);
                Tessellator.instance.addVertexWithUV(x + 0.05D, y, z, (((texture & 15) << 4) + 15.99D) / 256.00D, ((texture & 240) + 15.99D) / 256.00D);
                Tessellator.instance.addVertexWithUV(x + 0.05D, y + 1.0D, z, (((texture & 15) << 4) + 15.99D) / 256.00D, (texture & 240) / 256.00D);
            }

            if (blockMetadata == 4) {
                Tessellator.instance.addVertexWithUV(x + 0.95D, y, z + 1.0D, (((texture & 15) << 4) + 15.99D) / 256.00D, ((texture & 240) + 15.99D) / 256.00D);
                Tessellator.instance.addVertexWithUV(x + 0.95D, y + 1.0D, z + 1.0D, (((texture & 15) << 4) + 15.99D) / 256.00D, (texture & 240) / 256.00D);
                Tessellator.instance.addVertexWithUV(x + 0.95D, y + 1.0D, z, ((texture & 15) << 4) / 256.00D, (texture & 240) / 256.00D);
                Tessellator.instance.addVertexWithUV(x + 0.95D, y, z, ((texture & 15) << 4) / 256.00D, ((texture & 240) + 15.99D) / 256.00D);
            }

            if (blockMetadata == 3) {
                Tessellator.instance.addVertexWithUV(x + 1.0D, y, z + 0.05D, (((texture & 15) << 4) + 15.99D) / 256.00D, ((texture & 240) + 15.99D) / 256.00D);
                Tessellator.instance.addVertexWithUV(x + 1.0D, y + 1.0D, z + 0.05D, (((texture & 15) << 4) + 15.99D) / 256.00D, (texture & 240) / 256.00D);
                Tessellator.instance.addVertexWithUV(x, y + 1.0D, z + 0.05D, ((texture & 15) << 4) / 256.00D, (texture & 240) / 256.00D);
                Tessellator.instance.addVertexWithUV(x, y, z + 0.05D, ((texture & 15) << 4) / 256.00D, ((texture & 240) + 15.99D) / 256.00D);
            }

            if (blockMetadata == 2) {
                Tessellator.instance.addVertexWithUV(x + 1.0D, y + 1.0D, z + 0.95D, ((texture & 15) << 4) / 256.00D, (texture & 240) / 256.00D);
                Tessellator.instance.addVertexWithUV(x + 1.0D, y, z + 0.95D, ((texture & 15) << 4) / 256.00D, ((texture & 240) + 15.99D) / 256.00D);
                Tessellator.instance.addVertexWithUV(x, y, z + 0.95D, (((texture & 15) << 4) + 15.99D) / 256.00D, ((texture & 240) + 15.99D) / 256.00D);
                Tessellator.instance.addVertexWithUV(x, y + 1.0D, z + 0.95D, (((texture & 15) << 4) + 15.99D) / 256.00D, (texture & 240) / 256.00D);
            }

            cir.setReturnValue(true);
        }
    }
}
