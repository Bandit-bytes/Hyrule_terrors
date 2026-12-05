package net.bandit.hyrule_terrors.mixin;

import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(HorseModel.class)
public interface HorseModelAccessor {

    @Accessor("headParts")
    ModelPart hyruleTerrors$getHeadParts();

    @Accessor("body")
    ModelPart hyruleTerrors$getBody();
}
