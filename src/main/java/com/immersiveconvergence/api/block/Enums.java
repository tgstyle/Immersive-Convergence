package com.immersiveconvergence.api.block;

import com.immersiveconvergence.core.util.ICLib;

import java.util.Locale;
import javax.annotation.Nonnull;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

public class Enums {
    public enum IOSideConfig implements StringRepresentable {
        NONE("none"),
        INPUT("in"),
        OUTPUT("out");

        public static final Enums.IOSideConfig[] VALUES = values();
        final String texture;

        IOSideConfig(String texture) { this.texture = texture; }

        @Nonnull public String getSerializedName() { return this.toString().toLowerCase(Locale.ENGLISH); }

        public String getTextureName() { return this.texture; }

        public Component getTextComponent() { return Component.translatable(ICLib.DESC_INFO + "blockSide.io." + getSerializedName()); }

        public static Enums.IOSideConfig next(Enums.IOSideConfig current) { return current == INPUT ? OUTPUT : (current == OUTPUT ? NONE : INPUT); }
    }
}
