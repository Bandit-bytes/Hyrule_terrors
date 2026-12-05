package net.bandit.hyrule_terrors.horse;

import dev.architectury.networking.NetworkManager;
import net.bandit.hyrule_terrors.HyruleTerrorsMod;
import net.bandit.hyrule_terrors.item.item.AncientHorseArmorItem;
import net.bandit.hyrule_terrors.registry.SoundRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Handles Breath of the Wild Ancient Horse Armor mechanics:
 * <ul>
 * <li><b>Ancient Bridle:</b> Transient speed (+22%), jump (+18%), step height (+0.5), and safe fall (+4.0) boosts while
 * equipped, plus subtle electric-cyan gallop trail sparks.</li>
 * <li><b>Ancient Saddle Whistle:</b> Persistently binds a tamed Ancient-armored horse to its rider so pressing the
 * configurable whistle keybind plays the whistle call and warps the steed right beside the player in a burst of Sheikah
 * cyan energy (even from unloaded chunks or across dimensions).</li>
 * </ul>
 */
public final class AncientHorseManager {

    private static final ResourceLocation SPEED_MOD_ID = HyruleTerrorsMod.modResource("ancient_bridle_speed");

    private static final ResourceLocation JUMP_MOD_ID = HyruleTerrorsMod.modResource("ancient_bridle_jump");

    private static final ResourceLocation STEP_MOD_ID = HyruleTerrorsMod.modResource("ancient_bridle_step");

    private static final ResourceLocation FALL_MOD_ID = HyruleTerrorsMod.modResource("ancient_bridle_safe_fall");

    private static final long SUMMON_COOLDOWN_TICKS = 60L;

    private static final Map<UUID, Long> LAST_SUMMON_TICK = new HashMap<>();

    private AncientHorseManager() {}

    public static void init() {
        NetworkManager.registerReceiver(
            NetworkManager.Side.C2S,
            SummonAncientHorsePacket.TYPE,
            SummonAncientHorsePacket.STREAM_CODEC,
            (packet, context) -> context.queue(() -> {
                if (context.getPlayer() instanceof ServerPlayer serverPlayer) {
                    handleSummonRequest(serverPlayer);
                }
            })
        );
    }

    public static boolean isWearingAncientArmor(AbstractHorse horse) {
        return horse instanceof Horse && horse.getBodyArmorItem().getItem() instanceof AncientHorseArmorItem;
    }

    /** Called every tick from {@link net.bandit.hyrule_terrors.mixin.AbstractHorseAncientMixin}. */
    public static void tickHorse(AbstractHorse horse) {
        boolean ancient = isWearingAncientArmor(horse);

        if (horse.level().isClientSide) {
            if (
                ancient && horse.isAlive() && horse.onGround() && horse.getDeltaMovement()
                    .horizontalDistanceSqr() > 0.045D
            ) {
                if (horse.tickCount % 3 == 0) {
                    double ox = (horse.getRandom().nextDouble() - 0.5D) * 0.7D;
                    double oz = (horse.getRandom().nextDouble() - 0.5D) * 0.7D;
                    horse.level()
                        .addParticle(
                            horse.getRandom().nextBoolean()
                                ? ParticleTypes.SOUL_FIRE_FLAME
                                : ParticleTypes.ELECTRIC_SPARK,
                            horse.getX() + ox,
                            horse.getY() + 0.15D,
                            horse.getZ() + oz,
                            0.0D,
                            0.03D,
                            0.0D
                        );
                }
            }
            return;
        }

        // 1. Apply or remove transient Ancient Bridle attributes
        syncModifier(
            horse.getAttribute(Attributes.MOVEMENT_SPEED),
            SPEED_MOD_ID,
            0.22D,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
            ancient
        );
        syncModifier(
            horse.getAttribute(Attributes.JUMP_STRENGTH),
            JUMP_MOD_ID,
            0.18D,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
            ancient
        );
        syncModifier(
            horse.getAttribute(Attributes.STEP_HEIGHT),
            STEP_MOD_ID,
            0.5D,
            AttributeModifier.Operation.ADD_VALUE,
            ancient
        );
        syncModifier(
            horse.getAttribute(Attributes.SAFE_FALL_DISTANCE),
            FALL_MOD_ID,
            4.0D,
            AttributeModifier.Operation.ADD_VALUE,
            ancient
        );

        if (!ancient || !horse.isAlive() || !horse.isTamed()) {
            return;
        }

        if (!(horse.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        MinecraftServer server = serverLevel.getServer();
        AncientHorseSavedData data = AncientHorseSavedData.get(server);

        // 2. Bind when ridden by a player, or when its owner equips Ancient Horse Armor
        if (horse.getControllingPassenger() instanceof ServerPlayer rider) {
            boolean newlyBound = data.bindOrUpdate(
                rider.getUUID(),
                horse.getUUID(),
                serverLevel.dimension(),
                horse.blockPosition()
            );
            if (newlyBound) {
                rider.displayClientMessage(
                    Component.translatable(
                        "message.hyrule_terrors.ancient_horse_bound",
                        Component.keybind("key.hyrule_terrors.summon_ancient_horse").withStyle(ChatFormatting.WHITE)
                    ).withStyle(ChatFormatting.AQUA),
                    true
                );
                spawnSheikahBurst(serverLevel, horse.position().add(0.0D, 1.0D, 0.0D), false);
            }
        } else if (horse.tickCount % 40 == 0) {
            UUID ownerUuid = horse.getOwnerUUID();
            if (ownerUuid != null) {
                AncientHorseSavedData.BoundHorse existing = data.getBoundHorse(ownerUuid);
                if (existing == null) {
                    boolean newlyBound = data.bindOrUpdate(
                        ownerUuid,
                        horse.getUUID(),
                        serverLevel.dimension(),
                        horse.blockPosition()
                    );
                    if (newlyBound) {
                        ServerPlayer owner = server.getPlayerList().getPlayer(ownerUuid);
                        if (owner != null) {
                            owner.displayClientMessage(
                                Component.translatable(
                                    "message.hyrule_terrors.ancient_horse_bound",
                                    Component.keybind("key.hyrule_terrors.summon_ancient_horse")
                                        .withStyle(ChatFormatting.WHITE)
                                ).withStyle(ChatFormatting.AQUA),
                                true
                            );
                        }
                    }
                } else {
                    data.updateHorsePosition(horse.getUUID(), serverLevel.dimension(), horse.blockPosition());
                }
            }
        }
    }

    private static void syncModifier(
        @Nullable AttributeInstance attr,
        ResourceLocation id,
        double amount,
        AttributeModifier.Operation op,
        boolean shouldHave
    ) {
        if (attr == null) {
            return;
        }
        boolean has = attr.hasModifier(id);
        if (shouldHave && !has) {
            attr.addTransientModifier(new AttributeModifier(id, amount, op));
        } else if (!shouldHave && has) {
            attr.removeModifier(id);
        }
    }

    public static void handleSummonRequest(ServerPlayer player) {
        if (player.isSpectator() || !player.isAlive()) {
            return;
        }
        ServerLevel destLevel = player.serverLevel();
        long now = destLevel.getGameTime();
        Long last = LAST_SUMMON_TICK.get(player.getUUID());
        if (last != null && now - last < SUMMON_COOLDOWN_TICKS) {
            return;
        }

        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        AncientHorseSavedData data = AncientHorseSavedData.get(server);
        AncientHorseSavedData.BoundHorse bound = data.getBoundHorse(player.getUUID());
        if (bound == null) {
            player.displayClientMessage(
                Component.translatable("message.hyrule_terrors.ancient_horse_none").withStyle(ChatFormatting.GRAY),
                true
            );
            return;
        }

        // If already riding this exact bound steed, nothing to warp
        if (player.getVehicle() != null && player.getVehicle().getUUID().equals(bound.horseUuid)) {
            return;
        }

        // Play the whistle call immediately!
        destLevel.playSound(
            null,
            player.getX(),
            player.getY() + 1.0D,
            player.getZ(),
            SoundRegistry.ANCIENT_WHISTLE.get(),
            SoundSource.PLAYERS,
            1.25F,
            0.98F + destLevel.random.nextFloat() * 0.04F
        );
        LAST_SUMMON_TICK.put(player.getUUID(), now);

        Horse horse = locateBoundHorse(server, bound);
        if (horse == null || !horse.isAlive()) {
            player.displayClientMessage(
                Component.translatable("message.hyrule_terrors.ancient_horse_missing").withStyle(ChatFormatting.RED),
                true
            );
            data.clearPlayer(player.getUUID());
            return;
        }

        if (!isWearingAncientArmor(horse)) {
            player.displayClientMessage(
                Component.translatable("message.hyrule_terrors.ancient_horse_no_armor").withStyle(ChatFormatting.GOLD),
                true
            );
            data.clearPlayer(player.getUUID());
            return;
        }

        Vec3 dest = findSafeLandingSpot(destLevel, player);
        if (dest == null) {
            player.displayClientMessage(
                Component.translatable("message.hyrule_terrors.ancient_horse_blocked").withStyle(ChatFormatting.GOLD),
                true
            );
            return;
        }

        // Departure Sheikah warp particles (no extra pew sound — pure whistle!)
        if (horse.level() instanceof ServerLevel originLevel) {
            spawnSheikahBurst(originLevel, horse.position().add(0.0D, 1.0D, 0.0D), true);
        }

        if (horse.isVehicle()) {
            horse.ejectPassengers();
        }
        if (horse.isLeashed()) {
            horse.dropLeash(true, true);
        }
        horse.setDeltaMovement(Vec3.ZERO);
        horse.fallDistance = 0.0F;

        float arrivalYaw = player.getYRot();
        boolean warped = horse.teleportTo(destLevel, dest.x, dest.y, dest.z, Set.of(), arrivalYaw, 0.0F);
        if (!warped && horse.level() == destLevel) {
            horse.moveTo(dest.x, dest.y, dest.z, arrivalYaw, 0.0F);
        }

        Entity arrived = destLevel.getEntity(bound.horseUuid);
        Vec3 arrivalPos = arrived != null ? arrived.position() : dest;
        spawnSheikahBurst(destLevel, arrivalPos.add(0.0D, 1.0D, 0.0D), true);

        data.bindOrUpdate(player.getUUID(), bound.horseUuid, destLevel.dimension(), BlockPos.containing(arrivalPos));

        player.displayClientMessage(
            Component.translatable("message.hyrule_terrors.ancient_horse_summoned")
                .withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
            true
        );
    }

    @Nullable
    private static Horse locateBoundHorse(MinecraftServer server, AncientHorseSavedData.BoundHorse bound) {
        ServerLevel savedLevel = server.getLevel(bound.dimension);
        if (savedLevel != null) {
            Entity e = savedLevel.getEntity(bound.horseUuid);
            if (e instanceof Horse h) {
                return h;
            }
            savedLevel.getChunk(bound.lastPos.getX() >> 4, bound.lastPos.getZ() >> 4);
            e = savedLevel.getEntity(bound.horseUuid);
            if (e instanceof Horse h) {
                return h;
            }
        }
        for (ServerLevel lvl : server.getAllLevels()) {
            if (lvl == savedLevel) {
                continue;
            }
            Entity e = lvl.getEntity(bound.horseUuid);
            if (e instanceof Horse h) {
                return h;
            }
        }
        return null;
    }

    @Nullable
    private static Vec3 findSafeLandingSpot(ServerLevel level, ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 flatForward = new Vec3(look.x, 0.0D, look.z);
        if (flatForward.lengthSqr() < 1.0E-4D) {
            flatForward = new Vec3(0.0D, 0.0D, 1.0D);
        } else {
            flatForward = flatForward.normalize();
        }
        Vec3 right = new Vec3(-flatForward.z, 0.0D, flatForward.x);

        Vec3[] candidates = {
            player.position().add(flatForward.scale(2.5D)),
            player.position().add(flatForward.scale(2.2D)).add(right.scale(1.6D)),
            player.position().add(flatForward.scale(2.2D)).add(right.scale(-1.6D)),
            player.position().add(right.scale(2.2D)),
            player.position().add(right.scale(-2.2D)),
            player.position().add(flatForward.scale(-2.4D)),
            player.position().add(flatForward.scale(3.5D)),
            player.position()
        };

        for (Vec3 cand : candidates) {
            BlockPos base = BlockPos.containing(cand.x, Math.floor(player.getY()), cand.z);
            for (int dy = 2; dy >= -3; dy--) {
                BlockPos feet = base.offset(0, dy, 0);
                if (isSafeHorseSpot(level, feet)) {
                    return new Vec3(feet.getX() + 0.5D, feet.getY(), feet.getZ() + 0.5D);
                }
            }
        }
        return null;
    }

    private static boolean isSafeHorseSpot(ServerLevel level, BlockPos feet) {
        BlockPos below = feet.below();
        BlockState floor = level.getBlockState(below);
        if (!floor.isSolidRender(level, below) && floor.getCollisionShape(level, below).isEmpty()) {
            return false;
        }
        if (level.getFluidState(below).is(Fluids.LAVA) || level.getFluidState(feet).is(Fluids.LAVA)) {
            return false;
        }
        for (int dy = 0; dy <= 1; dy++) {
            BlockPos p = feet.above(dy);
            BlockState st = level.getBlockState(p);
            if (!st.getCollisionShape(level, p).isEmpty() || level.getFluidState(p).is(Fluids.LAVA)) {
                return false;
            }
        }
        return true;
    }

    private static void spawnSheikahBurst(ServerLevel level, Vec3 pos, boolean flash) {
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, pos.x, pos.y, pos.z, 34, 0.75D, 0.9D, 0.75D, 0.08D);
        level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 22, 0.65D, 0.85D, 0.65D, 0.09D);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y, pos.z, 28, 0.8D, 0.75D, 0.8D, 0.16D);
        if (flash) {
            level.sendParticles(ParticleTypes.FLASH, pos.x, pos.y, pos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }
}
