package net.bandit.hyrule_terrors.helper;

import mod.azure.azurelib.common.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.common.animation.play_behavior.AzPlayBehaviors;
import net.bandit.hyrule_terrors.entity.mobs.KorokEntity;
import net.bandit.hyrule_terrors.entity.mobs.KorokVariant;

public class KorokAnimationDispatcher {

    private static final String CTRL = "base_controller";

    private static final AzCommand IDLE = AzCommand.create(CTRL, "idle", AzPlayBehaviors.LOOP);

    private static final AzCommand WALK = AzCommand.create(CTRL, "walk", AzPlayBehaviors.LOOP);

    private static final AzCommand CHEER = AzCommand.create(CTRL, "cheer", AzPlayBehaviors.LOOP);

    private static final AzCommand HIDE = AzCommand.create(CTRL, "hide", AzPlayBehaviors.LOOP);

    private static final AzCommand FLY = AzCommand.create(CTRL, "fly", AzPlayBehaviors.LOOP);

    private static final AzCommand STRUGGLE = AzCommand.create(CTRL, "struggle", AzPlayBehaviors.LOOP);

    private final KorokEntity entity;

    public KorokAnimationDispatcher(KorokEntity entity) {
        this.entity = entity;
    }

    public void idle() {
        IDLE.sendForEntity(entity);
    }

    public void walk() {
        WALK.sendForEntity(entity);
    }

    public void cheer() {
        CHEER.sendForEntity(entity);
    }

    public void hide() {
        HIDE.sendForEntity(entity);
    }

    public void fly() {
        KorokVariant variant = entity.getVariant();
        (variant.hasFlyAnim() ? FLY : IDLE).sendForEntity(entity);
    }

    public void struggle() {
        KorokVariant variant = entity.getVariant();
        (variant.hasStruggleAnim() ? STRUGGLE : IDLE).sendForEntity(entity);
    }
}
