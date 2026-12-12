package com.immersiveconvergence.core;

import com.immersiveconvergence.api.ICMods;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.spongepowered.asm.service.MixinService;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public class ICIEMixinPlugin extends ICMixinPlugin {
    private static final Logger LOGGER = LogManager.getLogger("ImmersiveConvergence/Mixin");
    private static final String LOGIC = "blusunrize.immersiveengineering.common.blocks.multiblocks.logic.";
    private static final String LOGIC_DESC = "Lblusunrize/immersiveengineering/common/blocks/multiblocks/logic/";
    private static final String CRAFTING = "blusunrize/immersiveengineering/api/crafting/";
    private static final String LEVEL = "Lnet/minecraft/world/level/Level;";
    private static final String STACK = "Lnet/minecraft/world/item/ItemStack;";
    private static final String FLUID = "Lnet/neoforged/neoforge/fluids/FluidStack;";
    private static final String HOLDER = "Lnet/minecraft/world/item/crafting/RecipeHolder;";
    private static final String CONTEXT = "Lblusunrize/immersiveengineering/api/multiblocks/blocks/env/IMultiblockContext;";
    private static final String COLLISION = "(" + CONTEXT + "Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/Entity;)V";
    private static final String FLUID_ACTION = "net/neoforged/neoforge/fluids/capability/IFluidHandler$FluidAction";
    private static final String RELOAD_OWNER = CRAFTING + "cache/CachedRecipeList";
    private static final Map<String, RecipeScan> RECIPE_SCANS = Map.of(
            LOGIC + "arcfurnace.ArcFurnaceLogic", new RecipeScan("enqueueProcesses", "(" + LOGIC_DESC + "arcfurnace/ArcFurnaceLogic$State;" + LEVEL + ")V", CRAFTING + "ArcFurnaceRecipe", "findRecipe", "(" + LEVEL + STACK + "Lnet/minecraft/core/NonNullList;)" + HOLDER),
            LOGIC + "SqueezerLogic", new RecipeScan("enqueueProcesses", "(" + LOGIC_DESC + "SqueezerLogic$State;" + LEVEL + ")V", CRAFTING + "SqueezerRecipe", "findRecipe", "(" + LEVEL + STACK + ")" + HOLDER),
            LOGIC + "FermenterLogic", new RecipeScan("enqueueNewProcesses", "(" + CONTEXT + ")Z", CRAFTING + "FermenterRecipe", "findRecipe", "(" + LEVEL + STACK + ")" + HOLDER),
            LOGIC + "RefineryLogic", new RecipeScan("tryEnqueueProcess", "(" + LOGIC_DESC + "RefineryLogic$State;" + LEVEL + ")V", CRAFTING + "RefineryRecipe", "findRecipe", "(" + LEVEL + FLUID + FLUID + STACK + ")" + HOLDER),
            LOGIC + "MetalPressLogic", new RecipeScan("onEntityCollision", COLLISION, CRAFTING + "MetalPressRecipe", "findRecipe", "(" + STACK + STACK + LEVEL + ")" + HOLDER),
            LOGIC + "bottling_machine.BottlingMachineLogic", new RecipeScan("onEntityCollision", COLLISION, CRAFTING + "BottlingMachineRecipe", "findRecipe", "(" + LEVEL + FLUID + "[" + STACK + ")" + HOLDER),
            LOGIC + "AlloySmelterLogic$State", new RecipeScan("getRecipeForInput", "()L" + CRAFTING + "AlloyRecipe;", "java/util/function/Supplier", "get", "()Ljava/lang/Object;"),
            "blusunrize.immersiveengineering.common.blocks.metal.ClocheBlockEntity", new RecipeScan("tickServer", "()V", "java/util/function/Supplier", "get", "()Ljava/lang/Object;"));

    public ICIEMixinPlugin() { super(ICMods.IMMERSIVE_ENGINEERING); }

    @Override public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (!super.shouldApplyMixin(targetClassName, mixinClassName)) { return false; }
        String mixin = mixinClassName.substring(mixinClassName.lastIndexOf('.') + 1);
        boolean apply = switch (mixin) {
            case "AbstractSplitModelMixin" -> withNode(targetClassName, node -> lacksMethod(node, "useAmbientOcclusion"));
            case "BakedBasicSplitModelMixin" -> withNode(targetClassName, node -> lacksMethod(node, "applyTransform"));
            case "BakedDynamicSplitModelMixin" -> withNode(targetClassName, ICIEMixinPlugin::dynamicSplitModelUnfixed);
            case "PolygonUtilsMixin" -> withNode(targetClassName, ICIEMixinPlugin::polygonUtilsUnfixed);
            case "ArrayFluidHandlerMixin" -> withNode(targetClassName, ICIEMixinPlugin::arrayFluidHandlerUnfixed);
            case "LogicStateRecipeMemoMixin" -> rescansEveryTick(targetClassName.substring(0, targetClassName.lastIndexOf('$')));
            case "ArcFurnaceLogicMixin", "SqueezerLogicMixin", "FermenterLogicMixin", "RefineryLogicMixin", "MetalPressLogicMixin", "BottlingMachineLogicMixin", "AlloySmelterLogicStateMixin", "ClocheBlockEntityMixin" -> rescansEveryTick(targetClassName);
            default -> true;
        };
        if (!apply) { LOGGER.info("Skipping {} on {}: Immersive Engineering already carries {}", mixin, targetClassName, fixOf(mixin)); }
        return apply;
    }

    private static String fixOf(String mixin) {
        return switch (mixin) {
            case "AbstractSplitModelMixin", "BakedBasicSplitModelMixin", "BakedDynamicSplitModelMixin", "PolygonUtilsMixin" -> "the split model fix (IE PR #6427)";
            case "ArrayFluidHandlerMixin" -> "the SIMULATE afterTransfer fix, or changed its fill and drain";
            default -> "an idle recipe rescan fix, or changed the lookup";
        };
    }

    private static ClassNode load(String targetClassName) {
        try { return MixinService.getService().getBytecodeProvider().getClassNode(targetClassName); }
        catch (Throwable t) {
            LOGGER.warn("Could not read {} to check for an Immersive Engineering fix; leaving it alone", targetClassName, t);
            return null;
        }
    }

    private static boolean withNode(String targetClassName, Predicate<ClassNode> check) {
        ClassNode node = load(targetClassName);
        return node != null && check.test(node);
    }

    private static boolean lacksMethod(ClassNode node, String name) { return node.methods.stream().noneMatch(m -> m.name.equals(name)); }

    private static boolean dynamicSplitModelUnfixed(ClassNode node) {
        MethodNode ctor = node.methods.stream().filter(m -> m.name.equals("<init>")).findFirst().orElse(null);
        if (ctor == null) { return false; }
        boolean sawMaximumSize = false;
        boolean sawExpireAfterAccess = false;
        for (AbstractInsnNode insn : ctor.instructions) {
            if (insn instanceof FieldInsnNode field && field.getOpcode() == Opcodes.GETSTATIC && field.name.equals("WEAK_INSTANCES")) { return false; }
            if (insn instanceof MethodInsnNode call && call.owner.equals("com/google/common/cache/CacheBuilder")) {
                if (call.name.equals("maximumSize")) { sawMaximumSize = true; }
                else if (call.name.equals("expireAfterAccess")) { sawExpireAfterAccess = true; }
            }
        }
        return sawMaximumSize && sawExpireAfterAccess;
    }

    private static boolean polygonUtilsUnfixed(ClassNode node) {
        if (node.methods.stream().anyMatch(m -> m.name.equals("bakeSplitLighting"))) { return false; }
        MethodNode method = node.methods.stream()
                .filter(m -> m.name.equals("toBakedQuad") && m.desc.startsWith("(Lmalte0811/modelsplitter/model/Polygon;"))
                .findFirst().orElse(null);
        if (method == null) { return false; }
        AbstractInsnNode lastReal = null;
        for (AbstractInsnNode insn : method.instructions) {
            if (insn instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKESTATIC && call.name.equals("toBakedQuad") && call.desc.contains("ZZ)")) { return lastReal != null && lastReal.getOpcode() == Opcodes.ICONST_1; }
            if (insn.getOpcode() >= 0) { lastReal = insn; }
        }
        return false;
    }

    private static boolean arrayFluidHandlerUnfixed(ClassNode node) {
        List<MethodNode> transfers = node.methods.stream().filter(m -> (m.name.equals("fill") || m.name.equals("drain")) && m.desc.contains("L" + FLUID_ACTION + ";")).toList();
        return transfers.size() == 3 && transfers.stream().allMatch(m -> calls(m, "java/lang/Runnable", "run", "()V") == 1) && transfers.stream().anyMatch(ICIEMixinPlugin::ignoresFluidAction);
    }

    private static boolean ignoresFluidAction(MethodNode method) {
        for (AbstractInsnNode insn : method.instructions) {
            if (insn instanceof MethodInsnNode call && call.owner.equals(FLUID_ACTION)) { return false; }
            if (insn instanceof FieldInsnNode field && field.owner.equals(FLUID_ACTION)) { return false; }
        }
        return true;
    }

    private static int calls(MethodNode method, String owner, String name, String desc) {
        int count = 0;
        for (AbstractInsnNode insn : method.instructions) { if (insn instanceof MethodInsnNode call && call.owner.equals(owner) && call.name.equals(name) && call.desc.equals(desc)) { count++; } }
        return count;
    }

    private static boolean rescansEveryTick(String className) {
        RecipeScan scan = RECIPE_SCANS.get(className);
        return scan != null && withNode(className, scan::unfixed);
    }

    private record RecipeScan(String method, String desc, String owner, String name, String callDesc) {
        private boolean unfixed(ClassNode node) {
            if (node.methods.stream().anyMatch(m -> calls(m, RELOAD_OWNER, "getReloadCount", "()I") > 0)) { return false; }
            return node.methods.stream().anyMatch(m -> m.name.equals(method) && m.desc.equals(desc) && calls(m, owner, name, callDesc) == 1);
        }
    }
}
