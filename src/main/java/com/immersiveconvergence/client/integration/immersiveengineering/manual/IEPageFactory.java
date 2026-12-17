package com.immersiveconvergence.client.integration.immersiveengineering.manual;

import com.immersiveconvergence.api.manual.ICManualMultiblock;
import com.immersiveconvergence.api.manual.ICManualMultiblocks;
import com.immersiveconvergence.core.integration.immersiveengineering.IEMultiblockBridge;
import com.immersiveconvergence.core.integration.immersiveengineering.manual.IEPage;
import com.immersiveconvergence.core.manual.compile.CompiledPage;
import com.immersiveconvergence.core.manual.registry.ICMultiblockAdapter;

import blusunrize.immersiveengineering.api.multiblocks.MultiblockHandler;
import blusunrize.immersiveengineering.client.manual.ManualElementMultiblock;
import blusunrize.lib.manual.ManualElementCrafting;
import blusunrize.lib.manual.ManualElementItem;
import blusunrize.lib.manual.ManualElementTable;
import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.utils.ManualRecipeRef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;

import java.util.List;
import javax.annotation.Nullable;

public final class IEPageFactory {
    private IEPageFactory() {}

    @Nullable public static IEPage build(ManualInstance manual, CompiledPage page, List<String> warnings) {
        return switch (page.kind()) {
            case TEXT -> new IEPage(page.text(), null);
            case CRAFTING -> crafting(manual, page, warnings);
            case SMELTING -> smelting(manual, page, warnings);
            case TABLE -> new IEPage(page.text(), new ManualElementTable(manual, components(page.rows()), true));
            case IMAGE -> new IEPage(page.text(), new IEImagePage(manual, ResourceLocation.parse(page.ids().getFirst()), page.drawW(), page.drawH()));
            case MULTIBLOCK -> multiblock(manual, page, warnings);
            case CODE -> null;
        };
    }

    private static Component[][] components(String[][] rows) {
        Component[][] result = new Component[rows.length][];
        for (int i = 0; i < rows.length; i++) {
            result[i] = new Component[rows[i].length];
            for (int j = 0; j < rows[i].length; j++) { result[i][j] = Component.literal(rows[i][j]); }
        }
        return result;
    }

    private static IEPage crafting(ManualInstance manual, CompiledPage page, List<String> warnings) {
        String id = page.ids().getFirst();
        ClientLevel level = Minecraft.getInstance().level;
        ItemStack output = ItemStack.EMPTY;
        if (level != null) {
            Recipe<?> recipe = level.getRecipeManager().byKey(ResourceLocation.parse(id)).map(RecipeHolder::value).orElse(null);
            output = recipe == null ? ItemStack.EMPTY : recipe.getResultItem(level.registryAccess());
        }
        if (output.isEmpty()) {
            warnings.add("unknown crafting recipe " + id);
            return missing(page.text(), id);
        }
        return new IEPage(page.text(), new ManualElementCrafting(manual, new ManualRecipeRef[][] {{new ManualRecipeRef(output)}}));
    }

    private static IEPage smelting(ManualInstance manual, CompiledPage page, List<String> warnings) {
        String id = page.ids().getFirst();
        ClientLevel level = Minecraft.getInstance().level;
        ResourceLocation itemId = ResourceLocation.parse(id);
        Item item = BuiltInRegistries.ITEM.containsKey(itemId) ? BuiltInRegistries.ITEM.get(itemId) : null;
        if (level != null && item != null) {
            for (RecipeHolder<SmeltingRecipe> holder : level.getRecipeManager().getAllRecipesFor(RecipeType.SMELTING)) {
                SmeltingRecipe recipe = holder.value();
                ItemStack output = recipe.getResultItem(level.registryAccess());
                ItemStack[] inputs = recipe.getIngredients().isEmpty() ? new ItemStack[0] : recipe.getIngredients().getFirst().getItems();
                if (output.getItem() == item && inputs.length > 0) { return new IEPage(page.text(), new ManualElementItem(manual, inputs[0], output)); }
            }
        }
        warnings.add("unknown smelting output " + id);
        return missing(page.text(), id);
    }

    private static IEPage missing(String text, String id) {
        String note = I18n.get("manual.widget.recipe.missing", id);
        return new IEPage(text.isEmpty() ? note : text + "<br>" + note, null);
    }

    @Nullable private static IEPage multiblock(ManualInstance manual, CompiledPage page, List<String> warnings) {
        String id = page.ids().getFirst();
        ICManualMultiblock multiblock = ICManualMultiblocks.get(id);
        if (multiblock == null) {
            warnings.add("unknown multiblock " + id);
            return null;
        }
        MultiblockHandler.IMultiblock adapted = multiblock instanceof ICMultiblockAdapter.Adapted wrapper ? IEMultiblockBridge.adapt(wrapper.wrapped()) : new IEManualMultiblock(id, multiblock);
        return new IEPage("", new ManualElementMultiblock(manual, adapted));
    }
}
