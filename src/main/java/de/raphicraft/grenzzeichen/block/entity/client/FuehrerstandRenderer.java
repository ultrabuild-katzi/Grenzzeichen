package de.raphicraft.grenzzeichen.block.entity.client;

import de.raphicraft.grenzzeichen.block.entity.FuehrerstandEntity;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr146Entity;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr143Entity;
import de.raphicraft.grenzzeichen.block.entity.FuehrerstandBr442Entity;
import de.raphicraft.grenzzeichen.block.entity.RegionalCabEntity;
import de.raphicraft.grenzzeichen.block.settings.Br146Layout;
import net.minecraft.client.MinecraftClient;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.Direction;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import org.joml.Vector3i;

public class FuehrerstandRenderer extends GeoBlockRenderer<FuehrerstandEntity> {
    public FuehrerstandRenderer(BlockEntityRendererFactory.Context context) {
        super(new FuehrerstandModel<>());
        addRenderLayer(new SafeAutoGlowLayer<>(this));
        addRenderLayer(new GeoRenderLayer<FuehrerstandEntity>(this) {
            @Override
            public void render(MatrixStack matrices, FuehrerstandEntity entity, BakedGeoModel model,
                               RenderLayer type, VertexConsumerProvider buffers, VertexConsumer buffer,
                               float tickDelta, int light, int overlay) {
                if (entity instanceof FuehrerstandBr146Entity cab) {
                    if (cab instanceof RegionalCabEntity regional) RegionalCabDisplays.render(regional, model, matrices, buffers);
                    else if (cab instanceof FuehrerstandBr442Entity) Br442Displays.render(cab, matrices, buffers);
                    else if (!(cab instanceof FuehrerstandBr143Entity)) Br146Displays.render(cab, matrices, buffers);
                    var state = cab.getCachedState();
                    for (int seat = Br146Layout.DRIVER; seat <= Br146Layout.SECOND; seat <<= 1) {
                        if ((cab.getAttachedSeats() & seat) == 0) continue;
                        var block = Br146Layout.seatBlock(state, seat);
                        if (block == null) continue;
                        matrices.push();
                        // GeckoLib has already centered and rotated the cab; baked chair models start at a block corner.
                        matrices.translate(Br146Layout.seatX(state, seat) - .5, 0, Br146Layout.seatZ(state) - .5);
                        MinecraftClient.getInstance().getBlockRenderManager().renderBlockAsEntity(
                                block.getDefaultState().with(Properties.HORIZONTAL_FACING, Direction.SOUTH),
                                matrices, buffers, light, overlay);
                        matrices.pop();
                    }
                }
            }
        });
    }

    @Override
    public void preRender(MatrixStack matrices, FuehrerstandEntity entity, BakedGeoModel model,
                          VertexConsumerProvider buffers, VertexConsumer buffer, boolean isReRender,
                          float tickDelta, int light, int overlay, float red, float green, float blue, float alpha) {
        super.preRender(matrices, entity, model, buffers, buffer, isReRender, tickDelta,
                light, overlay, red, green, blue, alpha);
        if (entity instanceof FuehrerstandBr146Entity cab) {
            var offset = Br146Layout.modelOffset(cab.getCachedState(), cab.getModelOffset());
            matrices.translate(offset.x, offset.y, offset.z);
        }
    }

    @Override
    public boolean rendersOutsideBoundingBox(FuehrerstandEntity cab) {
        return cab instanceof FuehrerstandBr146Entity || super.rendersOutsideBoundingBox(cab);
    }

    @Override
    public int getRenderDistance() {
        return 512;
    }

}