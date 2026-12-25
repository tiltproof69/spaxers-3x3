package com.marvvinekk.spaxers.area;

import net.neoforged.neoforge.common.DataMapHooks;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import javax.annotation.Nullable;

public final class ToolTransforms {
	private ToolTransforms() {
	}

	public static Holder<BlockTransformer> vanilla(Level level, ResourceKey<BlockTransformer> key) {
		return level.registryAccess().lookupOrThrow(Registries.BLOCK_TRANSFORMER).getOrThrow(key);
	}

	@Nullable
	public static BlockState result(Level level, BlockPos pos, Direction face, @Nullable Holder<BlockTransformer> transformer, ResourceKey<SoundEvent> sound) {
		if (transformer == null)
			return null;
		for (BlockTransformer.BlockTransformData data : DataMapHooks.appendDatamapTransformers(transformer, transformer.value().transforms())) {
			if (data.disallowedFaces().contains(face) || data.sound().filter(s -> s.is(sound)).isEmpty())
				continue;
			BlockState state = data.blockStateProvider().value().getOptionalState(level, level.getRandom(), pos);
			if (state != null)
				return data.updateFromNeighbors() ? Block.updateFromNeighbourShapes(state, level, pos) : state;
		}
		return null;
	}
}
