package com.immersiveconvergence.client.integration.immersiveengineering;

import com.immersiveconvergence.api.manual.ICManualMultiblock;
import com.immersiveconvergence.api.manual.ICManualMultiblocks;
import com.immersiveconvergence.core.integration.immersiveengineering.IEManualBridge;
import com.immersiveconvergence.core.integration.immersiveengineering.IEMultiblockBridge;
import com.immersiveconvergence.core.integration.immersiveengineering.manual.IEManualMultiblock;
import com.immersiveconvergence.core.manual.compile.CompiledPage;
import com.immersiveconvergence.core.manual.registry.ICMultiblockAdapter;

import blusunrize.immersiveengineering.api.ManualPageMultiblock;
import blusunrize.immersiveengineering.api.MultiblockHandler;
import blusunrize.lib.manual.IManualPage;
import blusunrize.lib.manual.ManualInstance;
import blusunrize.lib.manual.ManualPages;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.oredict.OreDictionary;

import java.util.List;
import java.util.Map;

@SideOnly(Side.CLIENT)
public final class IEPageFactory {
    private IEPageFactory() {}

    public static IManualPage build(ManualInstance manual, CompiledPage page, List<String> warnings) {
        switch (page.kind()) {
            case TEXT: return new ManualPages.Text(manual, page.text());
            case CRAFTING: return crafting(manual, page, warnings);
            case SMELTING: return smelting(manual, page, warnings);
            case TABLE: return new ManualPages.Table(manual, page.text(), page.rows(), true);
            case IMAGE: return new IEImagePage(manual, page.text(), new ResourceLocation(page.ids().get(0)), page.drawW(), page.drawH());
            case MULTIBLOCK: return multiblock(manual, page, warnings);
            case CODE: return IEManualBridge.build(manual, page.source());
            default: return null;
        }
    }

    private static IManualPage crafting(ManualInstance manual, CompiledPage page, List<String> warnings) {
        String id = page.ids().get(0);
        IRecipe recipe = CraftingManager.REGISTRY.getObject(new ResourceLocation(id));
        ItemStack output = recipe == null ? ItemStack.EMPTY : recipe.getRecipeOutput();
        if (output.isEmpty()) {
            warnings.add("unknown crafting recipe " + id);
            return missing(manual, page.text(), id);
        }
        return new ManualPages.Crafting(manual, page.text(), output);
    }

    private static IManualPage smelting(ManualInstance manual, CompiledPage page, List<String> warnings) {
        String id = page.ids().get(0);
        Item item = Item.REGISTRY.getObject(new ResourceLocation(id));
        if (item != null) {
            for (Map.Entry<ItemStack, ItemStack> entry : FurnaceRecipes.instance().getSmeltingList().entrySet()) {
                if (entry.getValue().getItem() == item) { return new ManualPages.ItemDisplay(manual, page.text(), input(entry.getKey()), entry.getValue()); }
            }
        }
        warnings.add("unknown smelting output " + id);
        return missing(manual, page.text(), id);
    }

    private static ItemStack input(ItemStack key) {
        return key.getMetadata() == OreDictionary.WILDCARD_VALUE ? new ItemStack(key.getItem(), 1, 0) : key;
    }

    private static IManualPage missing(ManualInstance manual, String text, String id) {
        String note = I18n.format("manual.widget.recipe.missing", id);
        return new ManualPages.Text(manual, text.isEmpty() ? note : text + "<br>" + note);
    }

    private static IManualPage multiblock(ManualInstance manual, CompiledPage page, List<String> warnings) {
        String id = page.ids().get(0);
        ICManualMultiblock multiblock = ICManualMultiblocks.get(id);
        if (multiblock == null) {
            warnings.add("unknown multiblock " + id);
            return null;
        }
        MultiblockHandler.IMultiblock adapted = multiblock instanceof ICMultiblockAdapter.Adapted
                ? IEMultiblockBridge.adapt(((ICMultiblockAdapter.Adapted)multiblock).wrapped())
                : new IEManualMultiblock(id, multiblock);
        return new ManualPageMultiblock(manual, "", adapted);
    }
}
