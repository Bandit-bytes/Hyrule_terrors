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

    public static final RegistrySupplier<SoundEvent> MUSIC_DISC_MASTER_KOHGA = register("music_disc.master_kohga");

    public static final RegistrySupplier<SoundEvent> COOKING_JINGLE = register("block.cooking_pot.jingle");

    public static final RegistrySupplier<SoundEvent> COOKING_SUCCESS = register("block.cooking_pot.success");

    public static final RegistrySupplier<SoundEvent> COOKING_DUBIOUS = register("block.cooking_pot.dubious");

    public static final RegistrySupplier<SoundEvent> GUARDIAN_AWAKEN = register("entity.guardian_stalker.awaken");

    public static final RegistrySupplier<SoundEvent> GUARDIAN_LOCK = register("entity.guardian_stalker.lock");

    public static final RegistrySupplier<SoundEvent> GUARDIAN_LASER = register("entity.guardian_stalker.laser");

    public static final RegistrySupplier<SoundEvent> GUARDIAN_PARRY = register("entity.guardian_stalker.parry");

    public static final RegistrySupplier<SoundEvent> GUARDIAN_LEG_BREAK = register("entity.guardian_stalker.leg_break");

    public static final RegistrySupplier<SoundEvent> ANCIENT_ARROW_HIT = register("entity.ancient_arrow.hit");

    public static final RegistrySupplier<SoundEvent> ANCIENT_WHISTLE = register("item.ancient_whistle.call");

    public static final RegistrySupplier<SoundEvent> NAVI_HEY_LISTEN = register("entity.navi.hey_listen");

    public static final RegistrySupplier<SoundEvent> NAVI_CHIME = register("entity.navi.chime");

    public static final RegistrySupplier<SoundEvent> OCARINA_D4 = register("item.ocarina.d4");

    public static final RegistrySupplier<SoundEvent> OCARINA_F4 = register("item.ocarina.f4");

    public static final RegistrySupplier<SoundEvent> OCARINA_A4 = register("item.ocarina.a4");

    public static final RegistrySupplier<SoundEvent> OCARINA_B4 = register("item.ocarina.b4");

    public static final RegistrySupplier<SoundEvent> OCARINA_D5 = register("item.ocarina.d5");

    public static final RegistrySupplier<SoundEvent> OCARINA_CONFIRM = register("item.ocarina.confirm");

    public static final RegistrySupplier<SoundEvent> OCARINA_ZELDAS_LULLABY = register("item.ocarina.zeldas_lullaby");

    public static final RegistrySupplier<SoundEvent> OCARINA_SUNS_SONG = register("item.ocarina.suns_song");

    public static final RegistrySupplier<SoundEvent> OCARINA_SONG_OF_STORMS = register("item.ocarina.song_of_storms");

    public static final RegistrySupplier<SoundEvent> OCARINA_SONG_OF_SOARING = register("item.ocarina.song_of_soaring");

    private SoundRegistry() {}

    private static RegistrySupplier<SoundEvent> register(String name) {
        ResourceLocation id = HyruleTerrorsMod.modResource(name);
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    public static void register() {
        SOUNDS.register();
    }
}
