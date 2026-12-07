package net.bandit.hyrule_terrors.helper;

import mod.azure.azurelib.common.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.common.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.world.entity.Entity;

/** Animation command dispatcher for Master Kohga (6 animations on a clean full-body controller). */
public class MasterKohgaAnimationDispatcher {

    private static final String CTRL = "base_controller";

    private static final AzCommand IDLE = AzCommand.create(CTRL, "idle", AzPlayBehaviors.LOOP);

    private static final AzCommand WALK = AzCommand.create(CTRL, "walk", AzPlayBehaviors.LOOP);

    private static final AzCommand FLOAT = AzCommand.create(CTRL, "float", AzPlayBehaviors.LOOP);

    private static final AzCommand CAST = AzCommand.create(CTRL, "cast", AzPlayBehaviors.PLAY_ONCE);

    private static final AzCommand TAUNT = AzCommand.create(CTRL, "taunt", AzPlayBehaviors.LOOP);

    private static final AzCommand STUN = AzCommand.create(CTRL, "stun", AzPlayBehaviors.LOOP);

    private final Entity entity;

    public MasterKohgaAnimationDispatcher(Entity entity) {
        this.entity = entity;
    }

    public void idle() {
        IDLE.sendForEntity(entity);
    }

    public void walk() {
        WALK.sendForEntity(entity);
    }

    public void levitate() {
        FLOAT.sendForEntity(entity);
    }

    public void cast() {
        CAST.sendForEntity(entity);
    }

    public void taunt() {
        TAUNT.sendForEntity(entity);
    }

    public void stun() {
        STUN.sendForEntity(entity);
    }
}
