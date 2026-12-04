package net.bandit.hyrule_terrors.entity.mobs;

import dev.architectury.registry.registries.RegistrySupplier;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.registry.ItemRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import org.joml.Vector3f;

import java.util.Locale;

/**
 * Iconic Zelda Fairy color variants (Pink Healing, Blue, Yellow, Green, Purple).
 */
public enum FairyVariant {

    PINK(
        0, "pink", HyruleTerrorsMod.modResource("textures/entity/fairy.png"), new Vector3f(
            1.0F,
            0.55F,
            0.82F
        ), ChatFormatting.LIGHT_PURPLE
    ),
    BLUE(
        1, "blue", HyruleTerrorsMod.modResource("textures/entity/fairy_blue.png"), new Vector3f(
            0.38F,
            0.84F,
            1.0F
        ), ChatFormatting.AQUA
    ),
    YELLOW(
        2, "yellow", HyruleTerrorsMod.modResource("textures/entity/fairy_yellow.png"), new Vector3f(
            1.0F,
            0.88F,
            0.32F
        ), ChatFormatting.YELLOW
    ),
    GREEN(
        3, "green", HyruleTerrorsMod.modResource("textures/entity/fairy_green.png"), new Vector3f(
            0.42F,
            0.96F,
            0.56F
        ), ChatFormatting.GREEN
    ),
    PURPLE(
        4, "purple", HyruleTerrorsMod.modResource("textures/entity/fairy_purple.png"), new Vector3f(
            0.76F,
            0.44F,
            1.0F
        ), ChatFormatting.DARK_PURPLE
    );

    private static final FairyVariant[] VALUES = values();

    private final int id;

    private final String serializedName;

    private final ResourceLocation texture;

    private final Vector3f particleColor;

    private final ChatFormatting chatColor;

    FairyVariant(
        int id,
        String serializedName,
        ResourceLocation texture,
        Vector3f particleColor,
        ChatFormatting chatColor
    ) {
        this.id = id;
        this.serializedName = serializedName;
        this.texture = texture;
        this.particleColor = particleColor;
        this.chatColor = chatColor;
    }

    public int id() {
        return this.id;
    }

    public String serializedName() {
        return this.serializedName;
    }

    public ResourceLocation texture() {
        return this.texture;
    }

    public DustParticleOptions dustParticle(float scale) {
        return new DustParticleOptions(this.particleColor, scale);
    }

    public ChatFormatting chatColor() {
        return this.chatColor;
    }

    public RegistrySupplier<Item> bottledItem() {
        return switch (this) {
            case PINK -> ItemRegistry.BOTTLED_FAIRY;
            case BLUE -> ItemRegistry.BOTTLED_BLUE_FAIRY;
            case YELLOW -> ItemRegistry.BOTTLED_YELLOW_FAIRY;
            case GREEN -> ItemRegistry.BOTTLED_GREEN_FAIRY;
            case PURPLE -> ItemRegistry.BOTTLED_PURPLE_FAIRY;
        };
    }

    public static FairyVariant byId(int id) {
        if (id < 0 || id >= VALUES.length) {
            return PINK;
        }
        return VALUES[id];
    }

    public static FairyVariant byName(String name) {
        if (name == null || name.isBlank()) {
            return PINK;
        }
        String norm = name.toLowerCase(Locale.ROOT).trim();
        for (FairyVariant variant : VALUES) {
            if (variant.serializedName.equals(norm)) {
                return variant;
            }
        }
        return PINK;
    }

    /**
     * Weighted natural spawn distribution: keeps classic Pink iconic while giving lively Zelda color variety.
     */
    public static FairyVariant randomWeighted(RandomSource random) {
        int roll = random.nextInt(100);
        if (roll < 36) {
            return PINK;
        }
        if (roll < 56) {
            return BLUE;
        }
        if (roll < 74) {
            return YELLOW;
        }
        if (roll < 88) {
            return GREEN;
        }
        return PURPLE;
    }
}
