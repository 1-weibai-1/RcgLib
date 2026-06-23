/*
 * BluSunrize
 * Copyright (c) 2017
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package net.weibai.rcglib.api.multiblocks;

import net.weibai.rcglib.api.multiblocks.ClientMultiblocks.MultiblockManualData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * @author BluSunrize - 27.04.2015
 * <br>
 * The handler for IE multiblocks. TO handle custom structures, create a class implementing IMultiblock and register it
 */
public class MultiblockHandler
{
	static List<IMultiblock> multiblocks = new ArrayList<>();
	static Map<ResourceLocation, IMultiblock> byUniqueName = new HashMap<>();

	public static synchronized void registerMultiblock(IMultiblock multiblock)
	{
		multiblocks.add(multiblock);
		byUniqueName.put(multiblock.getUniqueName(), multiblock);
	}

	public static List<IMultiblock> getMultiblocks()
	{
		return multiblocks;
	}

	@Nullable
	public static IMultiblock getByUniqueName(ResourceLocation name)
	{
		return byUniqueName.get(name);
	}

	public interface IMultiblock
	{
		/**
		 * @return 多方块结构的名称。这用于锤子上的禁止NBT系统，因此这个名称必须是唯一的。
		 */
		ResourceLocation getUniqueName();

		/**
		 * 检查给定的方块是否可以用来触发多方块结构的创建。<br>
		 * 基本上，这是一个资源消耗较少的初步检查，以避免检查每个结构。
		 */
		boolean isBlockTrigger(BlockState state, Direction side, @Nonnull Level world);

		/**
		 * 此方法检查结构并设置新的结构。
		 *
		 * @return 如果结构有效并已转换则返回true
		 */
		boolean createStructure(Level world, BlockPos pos, Direction side, Player player);

		/**
		 * 获取结构信息
		 *
		 * @param world 世界对象
		 * @return 结构方块信息列表
		 */
		List<StructureBlockInfo> getStructure(@Nonnull Level world);

		/**
		 * 返回在IE手册中渲染结构时要应用的比例修饰符
		 */
		float getManualScale();

		Vec3i getSize(@Nonnull Level world);

		void disassemble(Level world, BlockPos startPos, boolean mirrored, Direction clickDirectionAtCreation);

		BlockPos getTriggerOffset();

		void initializeClient(Consumer<MultiblockManualData> consumer);

		Component getDisplayName();

		default Block getBlock()
		{
			return Blocks.AIR;
		}
	}

	public static MultiblockFormEvent postMultiblockFormationEvent(Player player, IMultiblock multiblock, BlockPos clickedBlock, ItemStack hammer)
	{
		MultiblockFormEvent event = new MultiblockFormEvent(player, multiblock, clickedBlock, hammer);
		NeoForge.EVENT_BUS.post(event);
		return event;
	}

	/**
	 * 该事件在尝试形成多方块结构之前触发。<br>
	 * 尚未对结构进行任何检查。该事件的存在只是为了在多方块结构形成之前取消其创建。
	 */
	public static class MultiblockFormEvent extends PlayerEvent implements ICancellableEvent
	{
		private final IMultiblock multiblock;
		private final BlockPos clickedBlock;
		private final ItemStack hammer;

		public MultiblockFormEvent(Player player, IMultiblock multiblock, BlockPos clickedBlock, ItemStack hammer)
		{
			super(player);
			this.multiblock = multiblock;
			this.clickedBlock = clickedBlock;
			this.hammer = hammer;
		}

		public IMultiblock getMultiblock()
		{
			return multiblock;
		}

		public BlockPos getClickedBlock()
		{
			return clickedBlock;
		}

		public ItemStack getHammer()
		{
			return hammer;
		}
	}
}