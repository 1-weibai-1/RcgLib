/*
 * BluSunrize
 * Copyright (c) 2023
 *
 * This code is licensed under "Blu's License of Common Sense"
 * Details can be found in the license file in the root folder of this project
 */

package net.weibai.rcglib.api.multiblocks.blocks.env;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.weibai.rcglib.api.multiblocks.blocks.MultiblockRegistration;
import net.weibai.rcglib.api.multiblocks.blocks.logic.IMultiblockState;
import net.weibai.rcglib.utils.SetRestrictedField;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface IMultiblockBEHelperDummy<State extends IMultiblockState> extends IMultiblockBEHelper<State>
{
	SetRestrictedField<Factory> MAKE_HELPER = SetRestrictedField.common();

	void setPositionInMB(BlockPos pos);

	interface Factory
	{
		<T extends IMultiblockState>
		IMultiblockBEHelperDummy<T> makeFor(BlockEntity be, MultiblockRegistration<T> logic);
	}
}
