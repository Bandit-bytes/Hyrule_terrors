package net.bandit.hyrule_terrors.util;

import java.util.function.BooleanSupplier;

public final class TooltipHelper {

    private static BooleanSupplier shiftDown = () -> false;

    private TooltipHelper() {}

    public static void setShiftSupplier(BooleanSupplier supplier) {
        shiftDown = supplier;
    }

    public static boolean hasShiftDown() {
        return shiftDown.getAsBoolean();
    }
}
