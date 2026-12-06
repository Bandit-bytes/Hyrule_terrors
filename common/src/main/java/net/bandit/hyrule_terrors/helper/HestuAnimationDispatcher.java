package net.bandit.hyrule_terrors.helper;

import mod.azure.azurelib.common.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.common.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.world.entity.Entity;

public class HestuAnimationDispatcher {

    private static final String CTRL = "base_controller";

    private static final AzCommand IDLE = AzCommand.create(CTRL, "idle", AzPlayBehaviors.LOOP);

    private static final AzCommand WALK = AzCommand.create(CTRL, "walk", AzPlayBehaviors.LOOP);

    private static final AzCommand DANCE = AzCommand.create(CTRL, "dance", AzPlayBehaviors.LOOP);

    private static final AzCommand WAVE = AzCommand.create(CTRL, "wave", AzPlayBehaviors.PLAY_ONCE);

    private final Entity entity;

    public HestuAnimationDispatcher(Entity entity) {
        this.entity = entity;
    }

    public void idle() {
        IDLE.sendForEntity(entity);
    }

    public void walk() {
        WALK.sendForEntity(entity);
    }

    public void dance() {
        DANCE.sendForEntity(entity);
    }

    public void wave() {
        WAVE.sendForEntity(entity);
    }
}
