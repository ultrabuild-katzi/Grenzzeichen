package de.raphicraft.grenzzeichen.item.custom;

import de.raphicraft.grenzzeichen.block.entity.client.FuehrerstandItemModel;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class FuehrerstandItemRenderer extends GeoItemRenderer<FuehrerstandBlockItem> {
    private static final float ITEM_SCALE = 0.28f;

    public FuehrerstandItemRenderer(FuehrerstandItemModel<FuehrerstandBlockItem> model) {
        super(model);
    }

    @Override
    public void preRender(MatrixStack matrices, FuehrerstandBlockItem item, BakedGeoModel model,
                          VertexConsumerProvider buffers, VertexConsumer buffer, boolean isReRender,
                          float tickDelta, int light, int overlay, float red, float green, float blue, float alpha) {
        matrices.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
        super.preRender(matrices, item, model, buffers, buffer, isReRender,
                tickDelta, light, overlay, red, green, blue, alpha);
    }
}
