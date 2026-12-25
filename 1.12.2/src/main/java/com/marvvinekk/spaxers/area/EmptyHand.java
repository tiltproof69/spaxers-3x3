package com.marvvinekk.spaxers.area;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.event.RenderSpecificHandEvent;

import net.minecraft.world.World;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumFacing;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.Minecraft;
import net.minecraft.block.state.IBlockState;

import org.apache.commons.lang3.tuple.Pair;

import javax.vecmath.Matrix4f;
import javax.annotation.Nullable;

import java.util.List;
import java.util.Collections;

import com.marvvinekk.spaxers.SpaxersMod;

@Mod.EventBusSubscriber(modid = SpaxersMod.MODID, value = Side.CLIENT)
public final class EmptyHand {
	private EmptyHand() {
	}

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onRenderHand(RenderSpecificHandEvent event) {
		EntityPlayerSP player = Minecraft.getMinecraft().player;
		if (player == null || event.getHand() != EnumHand.MAIN_HAND || !WhirlwindEntity.isAway(player, event.getItemStack()))
			return;
		event.setCanceled(true);
		Minecraft.getMinecraft().getItemRenderer().renderItemInFirstPerson(player, event.getPartialTicks(), event.getInterpolatedPitch(), EnumHand.MAIN_HAND, event.getSwingProgress(), ItemStack.EMPTY, event.getEquipProgress());
	}

	static IBakedModel wrap(IBakedModel model) {
		return new HeldModel(model);
	}

	private static final class HeldModel extends BakedModelWrapper<IBakedModel> {
		private final ItemOverrideList overrides = new ItemOverrideList(Collections.emptyList()) {
			@Override
			public IBakedModel handleItemState(IBakedModel model, ItemStack stack, @Nullable World world, @Nullable EntityLivingBase holder) {
				IBakedModel found = originalModel.getOverrides().handleItemState(originalModel, stack, world, holder);
				return holder != null && stack == holder.getHeldItemMainhand() && WhirlwindEntity.isAway(holder, stack) ? new AwayModel(found) : found;
			}
		};

		HeldModel(IBakedModel model) {
			super(model);
		}

		@Override
		public ItemOverrideList getOverrides() {
			return overrides;
		}
	}

	private static final class AwayModel extends BakedModelWrapper<IBakedModel> {
		AwayModel(IBakedModel model) {
			super(model);
		}

		@Override
		public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType context) {
			Pair<? extends IBakedModel, Matrix4f> normal = originalModel.handlePerspective(context);
			switch (context) {
				case FIRST_PERSON_LEFT_HAND:
				case FIRST_PERSON_RIGHT_HAND:
				case THIRD_PERSON_LEFT_HAND:
				case THIRD_PERSON_RIGHT_HAND:
					return Pair.of(new NoModel(originalModel), normal.getRight());
				default:
					return normal;
			}
		}
	}

	private static final class NoModel extends BakedModelWrapper<IBakedModel> {
		NoModel(IBakedModel model) {
			super(model);
		}

		@Override
		public List<BakedQuad> getQuads(@Nullable IBlockState state, @Nullable EnumFacing side, long random) {
			return Collections.emptyList();
		}

		@Override
		public boolean isBuiltInRenderer() {
			return false;
		}
	}
}
