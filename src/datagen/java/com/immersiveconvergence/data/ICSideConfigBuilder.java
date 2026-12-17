package com.immersiveconvergence.data;

import com.immersiveconvergence.api.client.ConfigurableSidesModel;
import com.immersiveconvergence.core.util.ICLib;

import com.google.common.base.Preconditions;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.model.generators.CustomLoaderBuilder;
import net.minecraftforge.client.model.generators.ModelBuilder;
import net.minecraftforge.common.data.ExistingFileHelper;

public class ICSideConfigBuilder<T extends ModelBuilder<T>> extends CustomLoaderBuilder<T> {
    public static <T extends ModelBuilder<T>> ICSideConfigBuilder<T> begin(T parent, ExistingFileHelper existingFileHelper) { return new ICSideConfigBuilder<>(parent, existingFileHelper); }

    protected ICSideConfigBuilder(T parent, ExistingFileHelper existingFileHelper) { super(ICLib.rl("conf_sides"), parent, existingFileHelper); }

    private ConfigurableSidesModel.Type type;
    private ResourceLocation baseName;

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

    @Override public JsonObject toJson(JsonObject json) {
        json = super.toJson(json);
        json.addProperty("type", type.getName());
        json.addProperty("base_name", baseName.toString());
        return json;
    }
}
