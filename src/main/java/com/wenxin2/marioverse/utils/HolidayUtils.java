package com.wenxin2.marioverse.utils;

import com.wenxin2.marioverse.registries.ConfigRegistry;
import java.time.LocalDate;

public final class HolidayUtils {
    private HolidayUtils() {}

    public static boolean isChristmas() {
        LocalDate date = LocalDate.now();

        if (ConfigRegistry.FORCE_CHRISTMAS_HATS.get())
            return true;
        return !ConfigRegistry.DISABLE_CHRISTMAS_HATS.get() && ((date.getMonthValue() == 12 && date.getDayOfMonth() >= 24)
                || (date.getMonthValue() == 1 && date.getDayOfMonth() <= 6));
    }

    public static boolean isHalloween() {
        LocalDate date = LocalDate.now();

        if (ConfigRegistry.FORCE_MOB_MASKS.get())
            return true;
        return !ConfigRegistry.DISABLE_MOB_MASKS.get() && date.getMonthValue() == 10 && date.getDayOfMonth() >= 30;
    }

    public static boolean isNewYear() {
        LocalDate date = LocalDate.now();

        if (ConfigRegistry.FORCE_NEW_YEAR_FIREWORKS.get())
            return true;
        return !ConfigRegistry.DISABLE_NEW_YEAR_FIREWORKS.get() && ((date.getMonthValue() == 12 && date.getDayOfMonth() == 31)
                || (date.getMonthValue() == 1 && date.getDayOfMonth() == 1));
    }
}