package net.bandit.hyrule_terrors.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class SoundRegistry {

    public static final DeferredRegister<SoundEvent> SOUNDS =
        DeferredRegister.create(HyruleTerrorsMod.MOD_ID, Registries.SOUND_EVENT);

    public static final RegistrySupplier<SoundEvent> BLOOD_MOON_RISE = register("ambient.blood_moon_rise");

    public static final RegistrySupplier<SoundEvent> FAIRY_UPGRADE = register("ambient.fairy_upgrade");

    public static final RegistrySupplier<SoundEvent> FAIRY_CATCH = register("ambient.fairy_catch");

    public static final RegistrySupplier<SoundEvent> FAIRY_REVIVE = register("ambient.fairy_revive");

    public static final RegistrySupplier<SoundEvent> HINOX_EYE_CRIT = register("entity.hinox.eye_crit");

    public static final RegistrySupplier<SoundEvent> MUSIC_DISC_GREAT_FAIRY = register(
        "music_disc.great_fairy_fountain"
    );

    public static final RegistrySupplier<SoundEvent> COOKING_JINGLE = register("block.cooking_pot.jingle");

    public static final RegistrySupplier<SoundEvent> COOKING_SUCCESS = register("block.cooking_pot.success");

    public static final RegistrySupplier<SoundEvent> COOKING_DUBIOUS = register("block.cooking_pot.dubious");

    private SoundRegistry() {}

    private static RegistrySupplier<SoundEvent> register(String name) {
        ResourceLocation id = HyruleTerrorsMod.modResource(name);
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    public static void register() {
        SOUNDS.register();
    }
}
