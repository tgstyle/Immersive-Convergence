package com.immersiveconvergence.core.config;

import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.multiblock.disassembly.DisassemblyMode;
import com.immersiveconvergence.core.util.ICLib;

import com.google.common.base.Enums;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.data.loading.DatagenModLoader;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod.EventBusSubscriber(modid = ICLib.MODID, bus = Mod.EventBusSubscriber.Bus.MOD) public class ICCommonConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec.IntValue MAX_RPM;
    public static final ForgeConfigSpec.DoubleValue MAX_HEAT;
    public static final ForgeConfigSpec.EnumValue<DisassemblyMode> DISASSEMBLY_MODE;
    public static final ForgeConfigSpec.IntValue LV_RATE;
    public static final ForgeConfigSpec.IntValue MV_RATE;
    public static final ForgeConfigSpec.IntValue HV_RATE;
    public static final ForgeConfigSpec.IntValue PIPE_TRANSFER_RATE;
    public static final ForgeConfigSpec.IntValue PIPE_PRESSURIZED_TRANSFER_RATE;
    public static final ForgeConfigSpec.BooleanValue PIPE_LAST_SERVED;
    public static final ForgeConfigSpec.IntValue BARREL_CREATIVE_OUTPUT_AMOUNT;
    public static final ForgeConfigSpec.IntValue BARREL_OPEN_TANK_SIZE;
    public static final ForgeConfigSpec.IntValue BARREL_OPEN_TRANSFER_SPEED;
    public static final ForgeConfigSpec.IntValue BARREL_STEEL_TANK_SIZE;
    public static final ForgeConfigSpec.IntValue BARREL_STEEL_TRANSFER_SPEED;
    public static final ForgeConfigSpec.IntValue BARREL_METAL_TANK_SIZE;
    public static final ForgeConfigSpec.IntValue BARREL_METAL_TRANSFER_SPEED;
    public static int pipeTransferRate = 100;
    public static int pipePressurizedTransferRate = 2500;
    public static boolean pipeLastServed = false;
    public static int lvRate = 2048;
    public static int mvRate = 8192;
    public static int hvRate = 32768;
    public static int maxRpm = 7200;
    public static double maxHeat = 2000.0;
    public static DisassemblyMode disassemblyMode = DisassemblyMode.PROCESS_QUEUE;
    public static int barrelCreativeOutputAmount = Integer.MAX_VALUE;
    public static int barrelOpenTankSize = 12000;
    public static int barrelOpenTransferSpeed = 1000;
    public static int barrelSteelTankSize = 24000;
    public static int barrelSteelTransferSpeed = 1000;
    public static int barrelMetalTankSize = 12000;
    public static int barrelMetalTransferSpeed = 40;

    static {
        BUILDER.comment("Mechanical system global settings").push("mechanical");
        MAX_RPM = BUILDER
                .comment("Global maximum rotational speed in RPM for all mechanical devices (turbines, alternators, etc.). Default 7200 RPM. Changing this affects speed_factor calculations in turbines.")
                .defineInRange("max_rpm", 7200, 1000, 50000);
        BUILDER.pop();

        BUILDER.comment("Heat system global settings").push("heat");
        MAX_HEAT = BUILDER
                .comment("Global maximum heat level for all heat-related devices. Default 2000.0")
                .defineInRange("max_heat", 2000.0, 100.0, 10000.0);
        BUILDER.pop();

        BUILDER.comment("Wire terminal settings").push("wires");
        LV_RATE = BUILDER
                .comment("The most energy per tick an Immersive Convergence low voltage terminal holds and passes on to the block it faces, in FE. Default 2048. A change needs a game restart.")
                .worldRestart()
                .defineInRange("lv_rate", 2048, 1, Integer.MAX_VALUE);
        MV_RATE = BUILDER
                .comment("The most energy per tick an Immersive Convergence medium voltage terminal holds and passes on to the block it faces, in FE. Default 8192. A change needs a game restart.")
                .worldRestart()
                .defineInRange("mv_rate", 8192, 1, Integer.MAX_VALUE);
        HV_RATE = BUILDER
                .comment("The most energy per tick an Immersive Convergence high voltage terminal holds and passes on to the block it faces, in FE. Default 32768. A change needs a game restart.")
                .worldRestart()
                .defineInRange("hv_rate", 32768, 1, Integer.MAX_VALUE);
        BUILDER.pop();

        BUILDER.comment("Fluid pipe settings").push("pipes");
        PIPE_TRANSFER_RATE = BUILDER
                .comment("How much a fluid pipe can move per operation, in mB. Default 100.")
                .defineInRange("transferRate", 100, 1, Integer.MAX_VALUE);
        PIPE_PRESSURIZED_TRANSFER_RATE = BUILDER
                .comment("How much a fluid pipe can move per operation while pressurized, in mB. Default 2500.")
                .defineInRange("pressurizedTransferRate", 2500, 1, Integer.MAX_VALUE);
        PIPE_LAST_SERVED = BUILDER
                .comment("Pipes remember the last path they served (cheaper) instead of round-robining every destination. Default false.")
                .define("lastServed", false);
        BUILDER.pop();

        BUILDER.comment("Multiblock settings shared by every machine built on Immersive Convergence, Immersive Engineering's and Immersive Petroleum's included").push("multiblocks");
        DISASSEMBLY_MODE = BUILDER
                .comment("How a machine comes apart. PROCESS_QUEUE breaks it down block by block over a few ticks and drops all its materials at the broken block; TEMPLATE_BLOCKS instantly reverts it to its placed blocks. Sneaking while breaking always uses TEMPLATE_BLOCKS.")
                .defineEnum("disassembly_mode", DisassemblyMode.PROCESS_QUEUE);
        BUILDER.pop();

        BUILDER.comment("Creative content settings").push("creative");
        BUILDER
                .comment("Whether the Creative Energy Source block is registered. AUTO registers it only when Immersive Engineering is not loaded, since Immersive Engineering has its own creative capacitor; TRUE always registers it and FALSE never does. With Immersive Technology or Immersive Fabrication loaded, FALSE works like AUTO. Read once at startup; a change needs a game restart.")
                .worldRestart()
                .defineEnum("energySource", RegistrationMode.AUTO);
        BUILDER.pop();

        BUILDER.comment("Tool settings").push("tools");
        BUILDER
                .comment("Off removes the Formation Tool and its recipes; tools in worlds are lost. Multiblocks then form only with the Engineer's Hammer, so without Immersive Engineering none can be formed. Only applies when Immersive Convergence runs without Immersive Technology and Immersive Fabrication; with either loaded it is always registered.")
                .worldRestart()
                .define("formation_tool_enable", true);
        BUILDER.pop();

        BUILDER.comment("Manual settings").push("manual");
        BUILDER
                .comment("Whether the Immersive Manual item is registered. AUTO registers it only when Immersive Engineering is not loaded, since Immersive Engineering has its own manual; TRUE always registers it and FALSE never does. With Immersive Technology or Immersive Fabrication loaded, FALSE works like AUTO. Read once at startup; a change needs a game restart.")
                .worldRestart()
                .defineEnum("registration", RegistrationMode.AUTO);
        BUILDER.pop();

        BUILDER.push("blocks").push("barrels");
        BUILDER
                .comment("Whether the Creative Barrel is registered. When false it is not registered at all, and a placed Creative Barrel and its fluid are removed when its chunk loads. Only applies when Immersive Convergence runs without Immersive Technology and Immersive Fabrication; with either loaded it is always registered. Read once at startup; a change needs a game restart.")
                .worldRestart()
                .define("barrel_creative_enable", true);
        BUILDER
                .comment("Whether the Open Barrel is registered. When false it is not registered at all, and a placed Open Barrel and its fluid are removed when its chunk loads. Only applies when Immersive Convergence runs without Immersive Technology and Immersive Fabrication; with either loaded it is always registered. Read once at startup; a change needs a game restart.")
                .worldRestart()
                .define("barrel_open_enable", true);
        BUILDER
                .comment("Whether the Steel Barrel is registered. When false it is not registered at all, and a placed Steel Barrel and its fluid are removed when its chunk loads. Only applies when Immersive Convergence runs without Immersive Technology and Immersive Fabrication; with either loaded it is always registered. Read once at startup; a change needs a game restart.")
                .worldRestart()
                .define("barrel_steel_enable", true);
        BUILDER
                .comment("Whether the Metal Barrel is registered. AUTO registers it only when Immersive Engineering is not loaded, since Immersive Engineering has its own metal barrel; TRUE always registers it and FALSE never does. When it is not registered, a placed Metal Barrel and its fluid are removed when its chunk loads. With Immersive Technology or Immersive Fabrication loaded, FALSE works like AUTO. Read once at startup; a change needs a game restart.")
                .worldRestart()
                .defineEnum("barrel_metal_registration", RegistrationMode.AUTO);
        BARREL_CREATIVE_OUTPUT_AMOUNT = BUILDER
                .comment("How much fluid the Creative Barrel offers each neighbor per tick. Default 2147483647.")
                .defineInRange("barrel_creative_outputAmount", Integer.MAX_VALUE, 1, Integer.MAX_VALUE);
        BARREL_OPEN_TANK_SIZE = BUILDER
                .comment("The capacity of the tank for the Open Barrel. Default 12000.")
                .defineInRange("barrel_open_tankSize", 12000, 1, Integer.MAX_VALUE);
        BARREL_OPEN_TRANSFER_SPEED = BUILDER
                .comment("How fast can the Open Barrel push fluids out, in mB. Default 1000.")
                .defineInRange("barrel_open_transferSpeed", 1000, 1, Integer.MAX_VALUE);
        BARREL_STEEL_TANK_SIZE = BUILDER
                .comment("The capacity of the tank for the Steel Barrel. Default 24000.")
                .defineInRange("barrel_steel_tankSize", 24000, 1, Integer.MAX_VALUE);
        BARREL_STEEL_TRANSFER_SPEED = BUILDER
                .comment("How fast can the Steel Barrel push fluids out, in mB. Default 1000.")
                .defineInRange("barrel_steel_transferSpeed", 1000, 1, Integer.MAX_VALUE);
        BARREL_METAL_TANK_SIZE = BUILDER
                .comment("The capacity of the tank for the Metal Barrel. Default 12000.")
                .defineInRange("barrel_metal_tankSize", 12000, 1, Integer.MAX_VALUE);
        BARREL_METAL_TRANSFER_SPEED = BUILDER
                .comment("How fast can the Metal Barrel push fluids out, in mB. Default 40.")
                .defineInRange("barrel_metal_transferSpeed", 40, 1, Integer.MAX_VALUE);
        BUILDER.pop(2);

        BUILDER.comment("Experimental settings").push("experimental");
        BUILDER
                .comment(
                        "EXPERIMENTAL. Run as though Immersive Engineering were not installed, even when it is.",
                        "Every Immersive Engineering path in Immersive Convergence and Immersive Technology gates off: no wires, no fittings, and none of the content built out of IE blocks or items. Immersive Petroleum gates off with it, because it cannot work without Immersive Engineering.",
                        "Immersive Technology has two template sets, and its recipes switch between them at load, dropping the old hand-made recipes and NBT text. Recipes that name IE items will have no valid ingredients, and anything already placed from IE blocks will not come back.",
                        "Turning this on means: I know what I am doing, and I can replace the needed recipes, and NBT data myself.",
                        "Read once at startup; a change needs a game restart.")
                .worldRestart()
                .define("disable_immersive_engineering", false);
        BUILDER.pop();
    }

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private static RegistrationMode mode(String path) {
        String value = ICMods.earlyValue(ICLib.MODID + "-common.toml", path, RegistrationMode.AUTO.name());
        return Enums.getIfPresent(RegistrationMode.class, value).or(RegistrationMode.AUTO);
    }

    private static boolean configured(String path) { return ICMods.earlyBoolean(ICLib.MODID + "-common.toml", path, true); }

    private static boolean registers(String path) {
        if (DatagenModLoader.isRunningDataGen()) {
            return true;
        }
        return switch (mode(path)) {
            case TRUE -> true;
            case FALSE -> ICMods.paired() && !ICMods.immersiveEngineering();
            case AUTO -> !ICMods.immersiveEngineering();
        };
    }

    public static boolean creativeEnergySourceEnabled() {
        return registers("creative.energySource");
    }

    public static boolean manualEnabled() {
        return registers("manual.registration");
    }

    public static boolean formationToolEnabled() { return DatagenModLoader.isRunningDataGen() || ICMods.paired() || configured("tools.formation_tool_enable"); }

    public static boolean metalBarrelEnabled() {
        return registers("blocks.barrels.barrel_metal_registration");
    }

    public static boolean barrelEnabled(String type) { return DatagenModLoader.isRunningDataGen() || ICMods.paired() || configured("blocks.barrels.barrel_" + type + "_enable"); }

    public static void logPairedOverrides() {
        if (!ICMods.paired()) { return; }
        if (!configured("blocks.barrels.barrel_creative_enable")) { logOverride("Creative Barrel", "barrel_creative_enable", "false"); }
        if (!configured("blocks.barrels.barrel_open_enable")) { logOverride("Open Barrel", "barrel_open_enable", "false"); }
        if (!configured("blocks.barrels.barrel_steel_enable")) { logOverride("Steel Barrel", "barrel_steel_enable", "false"); }
        if (!configured("tools.formation_tool_enable")) { logOverride("Formation Tool", "formation_tool_enable", "false"); }
        if (!ICMods.immersiveEngineering()) {
            if (mode("blocks.barrels.barrel_metal_registration") == RegistrationMode.FALSE) { logOverride("Metal Barrel", "barrel_metal_registration", "FALSE"); }
            if (mode("creative.energySource") == RegistrationMode.FALSE) { logOverride("Creative Energy Source", "creative.energySource", "FALSE"); }
            if (mode("manual.registration") == RegistrationMode.FALSE) { logOverride("Immersive Manual", "manual.registration", "FALSE"); }
        }
    }

    private static void logOverride(String name, String setting, String value) {
        ICLib.IC_LOGGER.warn("{} is required by {} and cannot be disabled; ignoring {}={} in the config.", name, ICMods.pairedNames(), setting, value);
    }

    @SubscribeEvent public static void onConfig(final ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPEC) {
            lvRate = LV_RATE.get();
            mvRate = MV_RATE.get();
            hvRate = HV_RATE.get();
            maxRpm = MAX_RPM.get();
            maxHeat = MAX_HEAT.get();
            disassemblyMode = DISASSEMBLY_MODE.get();
            pipeTransferRate = PIPE_TRANSFER_RATE.get();
            pipePressurizedTransferRate = PIPE_PRESSURIZED_TRANSFER_RATE.get();
            pipeLastServed = PIPE_LAST_SERVED.get();
            barrelCreativeOutputAmount = BARREL_CREATIVE_OUTPUT_AMOUNT.get();
            barrelOpenTankSize = BARREL_OPEN_TANK_SIZE.get();
            barrelOpenTransferSpeed = BARREL_OPEN_TRANSFER_SPEED.get();
            barrelSteelTankSize = BARREL_STEEL_TANK_SIZE.get();
            barrelSteelTransferSpeed = BARREL_STEEL_TRANSFER_SPEED.get();
            barrelMetalTankSize = BARREL_METAL_TANK_SIZE.get();
            barrelMetalTransferSpeed = BARREL_METAL_TRANSFER_SPEED.get();
        }
    }
}
