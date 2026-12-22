package com.immersiveconvergence.core.config;

import com.immersiveconvergence.ImmersiveConvergence;
import com.immersiveconvergence.api.ICMods;

import net.minecraftforge.common.config.Config;

@SuppressWarnings("unused") @Config(modid = ImmersiveConvergence.MODID, name = "immersiveconvergence_common") public class ICCommonConfig {
    public static Multiblocks multiblocks = new Multiblocks();
    public static Mechanical mechanical = new Mechanical();
    public static Heat heat = new Heat();
    public static Wires wires = new Wires();
    public static Pipes pipes = new Pipes();
    public static Petroleum petroleum = new Petroleum();
    public static Experimental experimental = new Experimental();
    public static Creative creative = new Creative();
    public static Manual manual = new Manual();
    public static Tools tools = new Tools();
    public static Blocks blocks;

    public enum DisassemblyMode { PROCESS_QUEUE, TEMPLATE_BLOCKS }

    public enum RegistrationMode {
        AUTO, TRUE, FALSE;

        public boolean registers() {
            switch (this) {
                case TRUE: { return true; }
                case FALSE: { return ICMods.paired() && !ICMods.immersiveEngineering(); }
                default: { return !ICMods.immersiveEngineering(); }
            }
        }
    }

    public static boolean formationToolEnabled() { return ICMods.paired() || tools.formationTool_enable; }

    public static class Blocks {
        public static Barrels barrels = new Barrels();

        public static class Barrels {
            @Config.Comment({"Whether the Creative Barrel is registered. When false it is not registered at all, and a placed Creative Barrel and its fluid are removed when its chunk loads. Only applies when Immersive Convergence runs without Immersive Technology and Immersive Fabrication; with either loaded it is always registered. [Default=true]"}) @Config.RequiresMcRestart public boolean barrel_creative_enable = true;
            @Config.Comment({"Whether the Open Barrel is registered. When false it is not registered at all, and a placed Open Barrel and its fluid are removed when its chunk loads. Only applies when Immersive Convergence runs without Immersive Technology and Immersive Fabrication; with either loaded it is always registered. [Default=true]"}) @Config.RequiresMcRestart public boolean barrel_open_enable = true;
            @Config.Comment({"Whether the Steel Barrel is registered. When false it is not registered at all, and a placed Steel Barrel and its fluid are removed when its chunk loads. Only applies when Immersive Convergence runs without Immersive Technology and Immersive Fabrication; with either loaded it is always registered. [Default=true]"}) @Config.RequiresMcRestart public boolean barrel_steel_enable = true;
            @Config.Comment({"Whether the Metal Barrel is registered. AUTO registers it only when Immersive Engineering is not loaded, since Immersive Engineering has its own metal barrel; TRUE always registers it and FALSE never does. When it is not registered, a placed Metal Barrel and its fluid are removed when its chunk loads. With Immersive Technology or Immersive Fabrication loaded, FALSE works like AUTO. [Default=AUTO]"}) @Config.RequiresMcRestart public RegistrationMode barrel_metal_registration = RegistrationMode.AUTO;
            @Config.Comment({"How much fluid the Creative Barrel offers each neighbor per tick [Default=2147483647]"}) public int barrel_creative_outputAmount = Integer.MAX_VALUE;
            @Config.Comment({"The capacity of the tank for the Open Barrel [Default=12000]"}) public int barrel_open_tankSize = 12000;
            @Config.Comment({"How fast can the Open Barrel push fluids out, in mB [Default=1000]"}) public int barrel_open_transferSpeed = 1000;
            @Config.Comment({"The capacity of the tank for the Steel Barrel [Default=24000]"}) public int barrel_steel_tankSize = 24000;
            @Config.Comment({"How fast can the Steel Barrel push fluids out, in mB [Default=1000]"}) public int barrel_steel_transferSpeed = 1000;
            @Config.Comment({"The capacity of the tank for the Metal Barrel [Default=12000]"}) public int barrel_metal_tankSize = 12000;
            @Config.Comment({"How fast can the Metal Barrel push fluids out, in mB [Default=40]"}) public int barrel_metal_transferSpeed = 40;
        }
    }

    public static class Creative {
        @Config.Comment("Whether the Creative Energy Source block is registered. AUTO registers it only when Immersive Engineering is not loaded, since Immersive Engineering has its own creative capacitor; TRUE always registers it and FALSE never does. With Immersive Technology or Immersive Fabrication loaded, FALSE works like AUTO. [Default=AUTO]") @Config.RequiresMcRestart public RegistrationMode energySource = RegistrationMode.AUTO;
    }

    public static class Tools {
        @Config.Comment("Off removes the Formation Tool and its recipes; tools in worlds are lost. Multiblocks then form only with the Engineer's Hammer, so without Immersive Engineering none can be formed. Only applies when Immersive Convergence runs without Immersive Technology and Immersive Fabrication; with either loaded it is always registered. [Default=true]") @Config.RequiresMcRestart public boolean formationTool_enable = true;
    }

    public static class Manual {
        @Config.Comment("Whether the Immersive Manual item is registered. AUTO registers it only when Immersive Engineering is not loaded, since Immersive Engineering has its own manual; TRUE always registers it and FALSE never does. With Immersive Technology or Immersive Fabrication loaded, FALSE works like AUTO. [Default=AUTO]") @Config.RequiresMcRestart public RegistrationMode registration = RegistrationMode.AUTO;
    }

    public static class Experimental {
        @Config.Comment({
                "EXPERIMENTAL. Run as though Immersive Engineering were not installed, even when it is.",
                "Every Immersive Engineering path in Immersive Convergence and Immersive Technology gates off: no wires, no conveyors, no fittings, no IE multiblock templates, and none of the content built out of IE blocks or items. Immersive Petroleum gates off with it, because it cannot work without Immersive Engineering.",
                "Recipes that name IE items will have no valid ingredients, multiblocks whose templates are built from IE blocks cannot be assembled, and anything already placed from them will not come back.",
                "Turning this on means: I know what I am doing, and I can replace the needed recipes, and NBT data myself.",
                "[Default=false]"})
        @Config.RequiresMcRestart public boolean disableImmersiveEngineering = false;
    }

    public static class Multiblocks {
        @Config.Comment("How a machine comes apart. PROCESS_QUEUE breaks it down block by block over a few ticks and drops all its materials at the broken block; TEMPLATE_BLOCKS instantly reverts it to the blocks it was built from. Sneak-breaking always uses TEMPLATE_BLOCKS. Applies to Immersive Engineering, Immersive Petroleum and Immersive Technology multiblocks alike [Default=PROCESS_QUEUE]") public DisassemblyMode disassemblyMode = DisassemblyMode.PROCESS_QUEUE;
    }

    public static class Mechanical {
        @Config.Comment("The maximum rotational speed any mechanical device can reach, in RPM [Default=7200]") public int maxRpm = 7200;
    }

    public static class Heat {
        @Config.Comment("The maximum heat level any heat device can provide or require [Default=2000.0]") public double maxHeat = 2000.0;
    }

    public static class Wires {
        @Config.Comment("The most energy per tick an Immersive Convergence low voltage terminal holds and passes on to the block it faces, in IF [Default=2048]") @Config.RangeInt(min = 1) @Config.RequiresMcRestart public int lvRate = 2048;
        @Config.Comment("The most energy per tick an Immersive Convergence medium voltage terminal holds and passes on to the block it faces, in IF [Default=8192]") @Config.RangeInt(min = 1) @Config.RequiresMcRestart public int mvRate = 8192;
        @Config.Comment("The most energy per tick an Immersive Convergence high voltage terminal holds and passes on to the block it faces, in IF [Default=32768]") @Config.RangeInt(min = 1) @Config.RequiresMcRestart public int hvRate = 32768;
    }

    public static class Pipes {
        @Config.Comment("How much a fluid pipe can move per operation, in mB [Default=100]") @Config.RangeInt(min = 1) public int transferRate = 100;
        @Config.Comment("How much a fluid pipe can move per operation while pressurized, in mB [Default=2500]") @Config.RangeInt(min = 1) public int pressurizedTransferRate = 2500;
        @Config.Comment("Pipes remember the last path they served (cheaper) instead of round-robining every destination [Default=false]") public boolean lastServed = false;
    }

    public static class Petroleum {
        @Config.Comment("Energy buffer of a pumpjack whose reservoir declares no power tier, in IF [Default=16000]") @Config.RangeInt(min = 1) @Config.RequiresMcRestart public int defaultCapacity = 16000;
        @Config.Comment("Energy a pumpjack whose reservoir declares no power tier consumes per tick, in IF [Default=1024]") @Config.RangeInt(min = 1) @Config.RequiresMcRestart public int defaultUsage = 1024;
        @Config.Comment("How fast a reservoir that declares no pump speed is pumped, in mB/tick [Default=25]") @Config.RangeInt(min = 1) @Config.RequiresMcRestart public int defaultPumpSpeed = 25;
        @Config.Comment("Draw the reservoir's power tier in the pumpjack JEI page [Default=true]") public boolean jeiDrawPowerTier = true;
        @Config.Comment("Draw the reservoir's spawn weight in the pumpjack JEI page [Default=true]") public boolean jeiDrawSpawnWeight = true;
    }

}
