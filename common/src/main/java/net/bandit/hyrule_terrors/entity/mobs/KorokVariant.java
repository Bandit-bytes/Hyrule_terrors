package net.bandit.hyrule_terrors.entity.mobs;

import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.registry.EntityRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;

import java.util.function.Supplier;

public enum KorokVariant {

    MAPLE(0, "korok_maple", true, false, () -> EntityRegistry.KOROK_MAPLE.get()),
    HEART(1, "korok_heart", false, false, () -> EntityRegistry.KOROK_HEART.get()),
    TALL(2, "korok_tall", false, false, () -> EntityRegistry.KOROK_TALL.get()),
    BACKPACK(3, "korok_backpack", false, true, () -> EntityRegistry.KOROK_BACKPACK.get());

    private static final KorokVariant[] WILD_VARIANTS = { MAPLE, HEART, TALL };

    private final int id;

    private final String name;

    private final boolean hasFlyAnim;

    private final boolean hasStruggleAnim;

    private final Supplier<EntityType<KorokEntity>> entityType;

    private final ResourceLocation modelLocation;

    private final ResourceLocation animationLocation;

    private final ResourceLocation textureLocation;

    KorokVariant(
        int id,
        String name,
        boolean hasFlyAnim,
        boolean hasStruggleAnim,
        Supplier<EntityType<KorokEntity>> entityType
    ) {
        this.id = id;
        this.name = name;
        this.hasFlyAnim = hasFlyAnim;
        this.hasStruggleAnim = hasStruggleAnim;
        this.entityType = entityType;
        this.modelLocation = HyruleTerrorsMod.modResource("geo/entity/" + name + ".geo.json");
        this.animationLocation = HyruleTerrorsMod.modResource("animations/entity/" + name + ".animation.json");
        this.textureLocation = HyruleTerrorsMod.modResource("textures/entity/" + name + ".png");
    }

    public int id() {
        return id;
    }

    public String variantName() {
        return name;
    }

    public boolean hasFlyAnim() {
        return hasFlyAnim;
    }

    public boolean hasStruggleAnim() {
        return hasStruggleAnim;
    }

    public EntityType<KorokEntity> entityType() {
        return entityType.get();
    }

    public ResourceLocation modelLocation() {
        return modelLocation;
    }

    public ResourceLocation animationLocation() {
        return animationLocation;
    }

    public ResourceLocation textureLocation() {
        return textureLocation;
    }

    public static KorokVariant randomWild(RandomSource random) {
        return WILD_VARIANTS[random.nextInt(WILD_VARIANTS.length)];
    }

    public static KorokVariant byId(int id) {
        KorokVariant[] values = values();
        return id >= 0 && id < values.length ? values[id] : MAPLE;
    }
}
