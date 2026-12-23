/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.mixin;

import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.backend.opengl.GlDevice;
import com.mojang.renderpearl.backend.opengl.GlProgram;
import com.mojang.renderpearl.backend.opengl.GlRenderPipeline;
import com.mojang.renderpearl.backend.opengl.VertexArray;
import meteordevelopment.meteorclient.mixininterface.IRenderPipeline;
import org.lwjgl.opengl.GL11C;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GlRenderPipeline.class)
public abstract class GlRenderPipelineMixin {
    @Unique
    private boolean lineSmooth;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onInit(GlDevice device, CompiledRenderPipeline.CreateInfo createInfo, GlProgram program, VertexArray vertexArray, CallbackInfo ci) {
        lineSmooth = ((IRenderPipeline) (Object) createInfo).meteor$getLineSmooth();
    }

    @Inject(method = "bind", at = @At("RETURN"))
    private void bind$lineSmooth(CallbackInfo ci) {
        if (lineSmooth) {
            GL11C.glEnable(GL11C.GL_LINE_SMOOTH);
            GL11C.glLineWidth(1);
        } else {
            GL11C.glDisable(GL11C.GL_LINE_SMOOTH);
        }
    }
}
