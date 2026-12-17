package com.immersiveconvergence.data;

import com.immersiveconvergence.api.client.ConfigurableSidesModel;
import com.immersiveconvergence.core.util.ICLib;

import com.google.common.base.Preconditions;
import com.google.gson.JsonObject;
import javax.annotation.Nonnull;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.CustomLoaderBuilder;
import net.neoforged.neoforge.client.model.generators.ModelBuilder;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ICSideConfigBuilder<T extends ModelBuilder<T>> extends CustomLoaderBuilder<T> {
    private ConfigurableSidesModel.Type type;
    private ResourceLocation baseName;

    protected ICSideConfigBuilder(T parent, ExistingFileHelper existingFileHelper) { super(ICLib.rl("conf_sides"), parent, existingFileHelper, false); }

    public static <T extends ModelBuilder<T>> ICSideConfigBuilder<T> begin(@Nonnull T parent, @Nonnull ExistingFileHelper existingFileHelper) { return new ICSideConfigBuilder<>(parent, existingFileHelper); }

    public ICSideConfigBuilder<T> type(ConfigurableSidesModel.Type type) {
        Preconditions.checkNotNull(type);
        Preconditions.checkState(this.type == null);
        this.type = type;
        return this;
    }

    public ICSideConfigBuilder<T> baseName(ResourceLocation baseName) {
        Preconditions.checkNotNull(baseName);
        Preconditions.checkState(this.baseName == null);
        this.baseName = baseName;
        return this;
    }

    @Override @Nonnull public JsonObject toJson(@Nonnull JsonObject json) {
        json = super.toJson(json);
        if (type != null) { json.addProperty("type", type.getName()); }
        if (baseName != null) { json.addProperty("base_name", baseName.toString()); }
        return json;
    }
}
