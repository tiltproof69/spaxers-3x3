package com.marvvinekk.spaxers.area;

import org.lwjgl.opengl.GL11;

import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.renderer.RenderType;

final class SpaxerRenderTypes extends RenderType {
	static final RenderType FILL = makeType("spaxers_blueprint_fill", DefaultVertexFormats.POSITION_COLOR, GL11.GL_QUADS, 256, false, true,
			RenderType.State.getBuilder().transparency(TRANSLUCENT_TRANSPARENCY).cull(CULL_DISABLED).writeMask(COLOR_WRITE).build(false));

	private SpaxerRenderTypes(String name, VertexFormat format, int mode, int size, boolean crumbling, boolean sort, Runnable setup, Runnable clear) {
		super(name, format, mode, size, crumbling, sort, setup, clear);
	}
}
