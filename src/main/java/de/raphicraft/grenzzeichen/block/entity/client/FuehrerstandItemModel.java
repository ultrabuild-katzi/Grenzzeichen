package de.raphicraft.grenzzeichen.block.entity.client;

import de.raphicraft.grenzzeichen.item.custom.FuehrerstandBlockItem;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;

public class FuehrerstandItemModel<T extends GeoAnimatable> extends GeoModel<T> {
    private static final Identifier FALLBACK_MODEL = new Identifier("grenzzeichen", "geo/fuehrerstand.geo.json");
    private static final Identifier FALLBACK_TEXTURE = new Identifier("grenzzeichen", "textures/block/fuehrerstand.png");
    private static final Identifier ANIMATION = new Identifier("grenzzeichen", "animations/default2.json");

    @Override
    public Identifier getModelResource(GeoAnimatable animatable) {
        return animatable instanceof FuehrerstandBlockItem item ? item.modelResource() : FALLBACK_MODEL;
    }

    @Override
    public Identifier getTextureResource(GeoAnimatable animatable) {
        return animatable instanceof FuehrerstandBlockItem item ? item.textureResource() : FALLBACK_TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(GeoAnimatable animatable) {
        return ANIMATION;
    }
}
