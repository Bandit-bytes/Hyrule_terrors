package net.bandit.hyrule_terrors.helper;

import mod.azure.azurelib.common.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.common.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.world.entity.Entity;

/** Animation command dispatcher for the Hinox boss (11 animations on a single clean full-body controller). */
public class HinoxAnimationDispatcher {

    private static final String CTRL = "base_controller";

    private static final AzCommand IDLE = AzCommand.create(CTRL, "idle", AzPlayBehaviors.LOOP);

    private static final AzCommand WALK = AzCommand.create(CTRL, "walk", AzPlayBehaviors.LOOP);

    private static final AzCommand SLEEP = AzCommand.create(CTRL, "sleep", AzPlayBehaviors.LOOP);

    private static final AzCommand WAKE_UP = AzCommand.create(CTRL, "wake_up", AzPlayBehaviors.PLAY_ONCE);

    private static final AzCommand HAND_SLAM = AzCommand.create(CTRL, "hand_slam", AzPlayBehaviors.PLAY_ONCE);

    private static final AzCommand CLAP_SMASH = AzCommand.create(CTRL, "clap_smash", AzPlayBehaviors.PLAY_ONCE);

    private static final AzCommand STOMP = AzCommand.create(CTRL, "stomp", AzPlayBehaviors.PLAY_ONCE);

    private static final AzCommand BELLY_FLOP = AzCommand.create(CTRL, "belly_flop", AzPlayBehaviors.PLAY_ONCE);

    private static final AzCommand THROW = AzCommand.create(CTRL, "throw", AzPlayBehaviors.PLAY_ONCE);

    private static final AzCommand EYE_STUN = AzCommand.create(CTRL, "eye_stun", AzPlayBehaviors.PLAY_ONCE);

    private static final AzCommand DEATH = AzCommand.create(CTRL, "death", AzPlayBehaviors.HOLD_ON_LAST_FRAME);

    private final Entity entity;

    public HinoxAnimationDispatcher(Entity entity) {
        this.entity = entity;
    }

    public void idle() {
        IDLE.sendForEntity(entity);
    }

    public void walk() {
        WALK.sendForEntity(entity);
    }

    public void sleep() {
        SLEEP.sendForEntity(entity);
    }

    public void wakeUp() {
        WAKE_UP.sendForEntity(entity);
    }

    public void handSlam() {
        HAND_SLAM.sendForEntity(entity);
    }

    public void clapSmash() {
        CLAP_SMASH.sendForEntity(entity);
    }

    public void stomp() {
        STOMP.sendForEntity(entity);
    }

    public void bellyFlop() {
        BELLY_FLOP.sendForEntity(entity);
    }

    public void throwBoulder() {
        THROW.sendForEntity(entity);
    }

    public void eyeStun() {
        EYE_STUN.sendForEntity(entity);
    }

    public void death() {
        DEATH.sendForEntity(entity);
    }
}
