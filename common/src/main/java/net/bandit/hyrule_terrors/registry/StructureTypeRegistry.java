package net.bandit.hyrule_terrors.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.world.DrySurfaceJigsawStructure;
import net.bandit.hyrule_terrors.world.NetherFloorJigsawStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;

public final class StructureTypeRegistry {

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(
        HyruleTerrorsMod.MOD_ID,
        Registries.STRUCTURE_TYPE
    );

    public static final RegistrySupplier<StructureType<DrySurfaceJigsawStructure>> DRY_JIGSAW =
        STRUCTURE_TYPES.register("dry_jigsaw", () -> () -> DrySurfaceJigsawStructure.CODEC);

    public static final RegistrySupplier<StructureType<NetherFloorJigsawStructure>> NETHER_FLOOR_JIGSAW =
        STRUCTURE_TYPES.register("nether_floor_jigsaw", () -> () -> NetherFloorJigsawStructure.CODEC);

    private StructureTypeRegistry() {}

    public static void register() {
        STRUCTURE_TYPES.register();
    }
}
