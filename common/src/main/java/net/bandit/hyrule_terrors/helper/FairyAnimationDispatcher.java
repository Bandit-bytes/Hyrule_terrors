package net.bandit.hyrule_terrors.helper;

import mod.azure.azurelib.common.animation.dispatch.command.AzCommand;
import mod.azure.azurelib.common.animation.play_behavior.AzPlayBehaviors;
import net.minecraft.world.entity.Entity;

public class FairyAnimationDispatcher {

    private static final AzCommand FLUTTER = AzCommand.create(
        "base_controller",
        "flutter",
        AzPlayBehaviors.LOOP
    );

    private final Entity entity;

    public FairyAnimationDispatcher(Entity entity) {
        this.entity = entity;
    }

    public void flutter() {
        FLUTTER.sendForEntity(entity);
    }
}
