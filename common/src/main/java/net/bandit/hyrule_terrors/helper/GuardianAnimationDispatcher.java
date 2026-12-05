package net.bandit.hyrule_terrors.helper;

import mod.azure.azurelib.common.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.common.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.world.entity.Entity;

/** Animation command dispatcher for the Guardian Stalker (8 animations on a single full-body controller). */
public class GuardianAnimationDispatcher {

    private static final String CTRL = "base_controller";

    private static final AzCommand IDLE = AzCommand.create(CTRL, "idle", AzPlayBehaviors.LOOP);

    private static final AzCommand WALK = AzCommand.create(CTRL, "walk", AzPlayBehaviors.LOOP);

    private static final AzCommand DORMANT = AzCommand.create(CTRL, "dormant", AzPlayBehaviors.LOOP);

    private static final AzCommand AWAKEN = AzCommand.create(CTRL, "awaken", AzPlayBehaviors.PLAY_ONCE);

    private static final AzCommand TARGET_LOCK = AzCommand.create(CTRL, "target_lock", AzPlayBehaviors.LOOP);

    private static final AzCommand LASER_FIRE = AzCommand.create(CTRL, "laser_fire", AzPlayBehaviors.PLAY_ONCE);

    private static final AzCommand EYE_STUN = AzCommand.create(CTRL, "eye_stun", AzPlayBehaviors.PLAY_ONCE);

    private static final AzCommand DEATH = AzCommand.create(CTRL, "death", AzPlayBehaviors.HOLD_ON_LAST_FRAME);

    private final Entity entity;

    public GuardianAnimationDispatcher(Entity entity) {
        this.entity = entity;
    }

    public void idle() {
        IDLE.sendForEntity(entity);
    }

    public void walk() {
        WALK.sendForEntity(entity);
    }

    public void dormant() {
        DORMANT.sendForEntity(entity);
    }

    public void awaken() {
        AWAKEN.sendForEntity(entity);
    }

    public void targetLock() {
        TARGET_LOCK.sendForEntity(entity);
    }

    public void laserFire() {
        LASER_FIRE.sendForEntity(entity);
    }

    public void eyeStun() {
        EYE_STUN.sendForEntity(entity);
    }

    public void death() {
        DEATH.sendForEntity(entity);
    }
}
