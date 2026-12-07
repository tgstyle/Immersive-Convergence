package com.immersiveconvergence.api.block;

import com.immersiveconvergence.api.bridge.ICBridges;
import com.immersiveconvergence.api.client.IICOBJModelCallback;
import com.immersiveconvergence.api.ICMods;
import com.immersiveconvergence.api.multiblock.ICBlockInterfaces;

import com.immersiveconvergence.api.ICLib;
import com.google.common.collect.Sets;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Explosion;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.property.ExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import javax.annotation.Nonnull;
import java.util.*;


@SuppressWarnings({"rawtypes", "unused"}) public class ICBlockBase<E extends Enum<E> & ICBlockBase.IBlockEnum> extends Block implements ICBlockInterfaces.IMetaBlock {
    protected static IProperty[] tempProperties;
    protected static IUnlistedProperty[] tempUnlistedProperties;
    public final String name;
    public final BlockContext context;
    public final PropertyEnum<E> property;
    public final IProperty[] additionalProperties;
    public final IUnlistedProperty[] additionalUnlistedProperties;
    public final E[] enumValues;
    boolean[] isMetaHidden;
    boolean[] hasFlavour;
    protected Set<BlockRenderLayer> renderLayers = Sets.newHashSet(BlockRenderLayer.SOLID);
    protected Set[] metaRenderLayers;
    protected Map<Integer, Integer> metaLightOpacities = new HashMap<>();
    protected Map<Integer, Float> metaHardness = new HashMap<>();
    protected Map<Integer, Float> metaResistances = new HashMap<>();
    protected boolean[] canHammerHarvest;
    protected boolean[] metaNotNormalBlock;
    private volatile IdentityHashMap<IBlockState, Integer> metaCache;

    public ICBlockBase(BlockContext context, String name, Material material, PropertyEnum<E> mainProperty, Class<? extends ItemBlock> itemBlock, Object... additionalProperties) {
        super(setTempProperties(material, mainProperty, additionalProperties));
        this.context = context;
        this.name = name;
        this.property = mainProperty;
        this.enumValues = mainProperty.getValueClass().getEnumConstants();
        this.isMetaHidden = new boolean[this.enumValues.length];
        this.hasFlavour = new boolean[this.enumValues.length];
        this.metaRenderLayers = new Set[this.enumValues.length];
        this.canHammerHarvest = new boolean[this.enumValues.length];

        ArrayList<IProperty> propList = new ArrayList<>();
        ArrayList<IUnlistedProperty> unlistedPropList = new ArrayList<>();
        for (Object o : additionalProperties) {
            if (o instanceof IProperty) { propList.add((IProperty)o); }
            if (o instanceof IProperty[]) { propList.addAll(Arrays.asList((IProperty[])o)); }
            if (o instanceof IUnlistedProperty) { unlistedPropList.add((IUnlistedProperty)o); }
            if (o instanceof IUnlistedProperty[]) { unlistedPropList.addAll(Arrays.asList((IUnlistedProperty[])o)); }
        }
        if (unlistedPropList.contains(IICOBJModelCallback.PROPERTY) && ICMods.immersiveEngineering()) { unlistedPropList.add(ICBridges.tile().objCallbackProperty()); }
        this.additionalProperties = propList.toArray(new IProperty[0]);
        this.additionalUnlistedProperties = unlistedPropList.toArray(new IUnlistedProperty[0]);
        this.setDefaultState(getInitDefaultState());
        String registryName = createRegistryName();
        this.setTranslationKey(registryName.replace(':', '.'));
        this.setCreativeTab(context.creativeTab);
        this.adjustSound();
        context.registeredBlocks.add(this);
        try {
            context.registeredItems.add(itemBlock.getConstructor(Block.class).newInstance(this));
        } catch (Exception e) {
            context.logger.error("ICBlockBase constructor for {} failed to register itemBlock", name, e);
        }
        lightOpacity = 255;
    }

    @Override @Nonnull public String getBlockName() { return this.name; }

    @Override @Nonnull public Enum<?>[] getMetaEnums() { return enumValues; }

    @Override @Nonnull public IBlockState getInventoryState(int meta) { return getStateFromMeta(meta); }

    @Override @Nonnull public PropertyEnum<E> getMetaProperty() { return this.property; }

    @Override public boolean useCustomStateMapper() { return false; }

    @Override @Nonnull public String getCustomStateMapping(int meta, boolean itemBlock) { return ""; }

    @Override public boolean appendPropertiesToState() { return true; }

    public String getTranslationKey(ItemStack stack) {
        String subName = getStateFromMeta(stack.getItemDamage()).getValue(property).toString().toLowerCase(Locale.US);
        return super.getTranslationKey() + "." + subName;
    }

    protected static Material setTempProperties(Material material, PropertyEnum<?> property, Object... additionalProperties) {
        ArrayList<IProperty> propList = new ArrayList<>();
        ArrayList<IUnlistedProperty> unlistedPropList = new ArrayList<>();
        propList.add(property);
        for (Object o : additionalProperties) {
            if (o instanceof IProperty) { propList.add((IProperty)o); }
            if (o instanceof IProperty[]) { propList.addAll(Arrays.asList((IProperty[])o)); }
            if (o instanceof IUnlistedProperty) { unlistedPropList.add((IUnlistedProperty)o); }
            if (o instanceof IUnlistedProperty[]) { unlistedPropList.addAll(Arrays.asList((IUnlistedProperty[])o)); }
        }
        if (unlistedPropList.contains(IICOBJModelCallback.PROPERTY) && ICMods.immersiveEngineering()) { unlistedPropList.add(ICBridges.tile().objCallbackProperty()); }
        tempProperties = propList.toArray(new IProperty[0]);
        tempUnlistedProperties = unlistedPropList.toArray(new IUnlistedProperty[0]);
        return material;
    }

    protected static Object[] combineProperties(Object[] currentProperties) {
        Object[] array = new Object[currentProperties.length + 2];
        System.arraycopy(currentProperties, 0, array, 0, currentProperties.length);
        array[currentProperties.length] = ICProperties.FACING_HORIZONTAL;
        array[currentProperties.length + 1] = ICProperties.MULTIBLOCKSLAVE;
        return array;
    }

    public boolean hasFlavour(ItemStack stack) {
        int meta = stack.getItemDamage();
        if (meta < 0 || meta >= this.hasFlavour.length) { return false; }
        return this.hasFlavour[meta];
    }

    public void setMetaBlockLayer(int meta, BlockRenderLayer... layer) { this.metaRenderLayers[Math.max(0, Math.min(meta, this.metaRenderLayers.length - 1))] = Sets.newHashSet(layer); }

    @Override public boolean canRenderInLayer(@Nonnull IBlockState state, @Nonnull BlockRenderLayer layer) {
        int meta = this.getMetaFromState(state);
        if (meta >= 0 && meta < metaRenderLayers.length && metaRenderLayers[meta] != null) { return metaRenderLayers[meta].contains(layer); }
        return renderLayers.contains(layer);
    }

    @Override public int getLightOpacity(@Nonnull IBlockState state, @Nonnull IBlockAccess w, @Nonnull BlockPos pos) {
        Integer opacity = metaLightOpacities.get(getMetaFromState(state));
        if (opacity != null) { return opacity; }
        return super.getLightOpacity(state, w, pos);
    }

    @SuppressWarnings("deprecation") @Override public float getBlockHardness(@Nonnull IBlockState state, @Nonnull World world, @Nonnull BlockPos pos) {
        Float hardness = metaHardness.get(getMetaFromState(state));
        if (hardness != null) { return hardness; }
        return super.getBlockHardness(state, world, pos);
    }

    public ICBlockBase<E> setMetaExplosionResistance(int meta, float resistance) {
        metaResistances.put(meta, resistance);
        return this;
    }

    @Override public float getExplosionResistance(@Nonnull World world, @Nonnull BlockPos pos, Entity exploder, @Nonnull Explosion explosion) {
        Float resistance = metaResistances.get(getMetaFromState(world.getBlockState(pos)));
        if (resistance != null) { return resistance; }
        return super.getExplosionResistance(world, pos, exploder, explosion);
    }

    public void setAllNotNormalBlock() {
        if (metaNotNormalBlock == null) { metaNotNormalBlock = new boolean[this.enumValues.length]; }
        Arrays.fill(metaNotNormalBlock, true);
    }

    protected boolean normalBlockCheck(IBlockState state) {
        if (metaNotNormalBlock == null) { return true; }
        int meta = getMetaFromState(state);
        return (meta < 0 || meta >= metaNotNormalBlock.length) || !metaNotNormalBlock[meta];
    }

    @SuppressWarnings("deprecation") @Override public boolean isFullBlock(@Nonnull IBlockState state) { return normalBlockCheck(state); }

    @SuppressWarnings("deprecation") @Override public boolean isFullCube(@Nonnull IBlockState state) { return normalBlockCheck(state); }

    @SuppressWarnings("deprecation") @Override public boolean isOpaqueCube(@Nonnull IBlockState state) { return normalBlockCheck(state); }

    @SuppressWarnings("deprecation") @Override public boolean causesSuffocation(@Nonnull IBlockState state) { return normalBlockCheck(state); }

    @Override public boolean isNormalCube(@Nonnull IBlockState state, @Nonnull IBlockAccess world, @Nonnull BlockPos pos) { return normalBlockCheck(state); }

    protected BlockStateContainer createNotTempBlockState() {
        IProperty[] array = new IProperty[1 + this.additionalProperties.length];
        array[0] = this.property;
        System.arraycopy(this.additionalProperties, 0, array, 1, this.additionalProperties.length);
        if (this.additionalUnlistedProperties.length > 0) { return new ExtendedBlockState(this, array, additionalUnlistedProperties); }
        return new BlockStateContainer(this, array);
    }

    @SuppressWarnings("unchecked") protected IBlockState getInitDefaultState() {
        IBlockState state = this.blockState.getBaseState().withProperty(this.property, this.property.getAllowedValues().iterator().next());
        for (IProperty additionalProperty : this.additionalProperties)
            if (additionalProperty != null && !additionalProperty.getAllowedValues().isEmpty()) { state = applyProperty(state, additionalProperty, additionalProperty.getAllowedValues().iterator().next()); }
        return state;
    }

    @SuppressWarnings("unchecked") protected <V extends Comparable<V>> IBlockState applyProperty(IBlockState in, IProperty<V> prop, Object val) { return in.withProperty(prop, (V)val); }

    public void onITBlockPlacedBy(World world, BlockPos pos, IBlockState state, EnumFacing side, float hitX, float hitY, float hitZ, EntityLivingBase placer, ItemStack stack) {}

    public boolean canITBlockBePlaced(World world, BlockPos pos, IBlockState newState, EnumFacing side, float hitX, float hitY, float hitZ, EntityPlayer player, ItemStack stack) { return true; }

    @Override @Nonnull protected BlockStateContainer createBlockState() {
        if (this.property != null) { return createNotTempBlockState(); }
        if (tempUnlistedProperties.length > 0) { return new ExtendedBlockState(this, tempProperties, tempUnlistedProperties); }
        return new BlockStateContainer(this, tempProperties);
    }

    @Override public int getMetaFromState(@Nonnull IBlockState state) {
        IdentityHashMap<IBlockState, Integer> cache = metaCache;
        if (cache == null) {
            cache = new IdentityHashMap<>();
            for (IBlockState s : getBlockState().getValidStates()) { cache.put(s, s.getValue(this.property).getMeta()); }
            metaCache = cache;
        }
        Integer meta = cache.get(state);
        if (meta != null) { return meta; }
        if (!this.equals(state.getBlock())) { return 0; }
        return state.getValue(this.property).getMeta();
    }

    protected E fromMeta(int meta) {
        if (meta < 0 || meta >= enumValues.length || !property.getAllowedValues().contains(enumValues[meta])) { return property.getAllowedValues().iterator().next(); }
        return enumValues[meta];
    }

    @SuppressWarnings("deprecation") @Override @Nonnull public IBlockState getStateFromMeta(int meta) { return this.getDefaultState().withProperty(this.property, fromMeta(meta)); }

    @Override public int damageDropped(@Nonnull IBlockState state) { return getMetaFromState(state); }

    @SideOnly(Side.CLIENT) @Override public void getSubBlocks(@Nonnull CreativeTabs tab, @Nonnull NonNullList<ItemStack> list) {
        for (E type : this.enumValues)
            if (type.listForCreative() && !this.isMetaHidden[type.getMeta()]) { list.add(new ItemStack(this, 1, type.getMeta())); }
    }

    void adjustSound() {
        if (this.material == Material.ANVIL) { this.blockSoundType = SoundType.ANVIL; }
        else if (this.material == Material.CARPET || this.material == Material.CLOTH) { this.blockSoundType = SoundType.CLOTH; }
        else if (this.material == Material.GLASS || this.material == Material.ICE) { this.blockSoundType = SoundType.GLASS; }
        else if (this.material == Material.GRASS || this.material == Material.TNT || this.material == Material.PLANTS || this.material == Material.VINE) { this.blockSoundType = SoundType.PLANT; }
        else if (this.material == Material.GROUND) { this.blockSoundType = SoundType.GROUND; }
        else if (this.material == Material.IRON) { this.blockSoundType = SoundType.METAL; }
        else if (this.material == Material.SAND) { this.blockSoundType = SoundType.SAND; }
        else if (this.material == Material.SNOW) { this.blockSoundType = SoundType.SNOW; }
        else if (this.material == Material.ROCK) { this.blockSoundType = SoundType.STONE; }
        else if (this.material == Material.WOOD || this.material == Material.CACTUS) { this.blockSoundType = SoundType.WOOD; }
    }

    @SuppressWarnings("deprecation") @Override public boolean eventReceived(@Nonnull IBlockState state, @Nonnull World worldIn, @Nonnull BlockPos pos, int eventID, int eventParam) {
        if (worldIn.isRemote && eventID == 255) {
            worldIn.notifyBlockUpdate(pos, state, state, 3);
            return true;
        }
        return super.eventReceived(state, worldIn, pos, eventID, eventParam);
    }

    public boolean allowHammerHarvest(IBlockState blockState) {
        int meta = getMetaFromState(blockState);
        if (meta >= 0 && meta < canHammerHarvest.length) { return canHammerHarvest[meta]; }
        return false;
    }

    public boolean allowWirecutterHarvest() { return false; }

    @Override public boolean isToolEffective(@Nonnull String type, @Nonnull IBlockState state) {
        if (allowHammerHarvest(state) && type.equals(ICLib.TOOL_HAMMER)) { return true; }
        if (allowWirecutterHarvest() && type.equals(ICLib.TOOL_WIRECUTTER)) { return true; }
        return super.isToolEffective(type, state);
    }

    public String createRegistryName() { return context.modid + ":" + name; }

    public interface IBlockEnum extends IStringSerializable {
        default int getMeta() { return ((Enum<?>)this).ordinal(); }
        default boolean listForCreative() { return true; }
        @Override @Nonnull default String getName() { return ((Enum<?>)this).name().toLowerCase(Locale.ROOT); }
    }

    @SideOnly(Side.CLIENT) @Override @Nullable public StateMapperBase getCustomMapper() { return null; }
}
