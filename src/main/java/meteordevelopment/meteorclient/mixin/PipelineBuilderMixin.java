/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package meteordevelopment.meteorclient.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.blaze3d.pipeline.PipelineBuilder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.ShaderSource;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import meteordevelopment.meteorclient.mixininterface.IRenderPipeline;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(PipelineBuilder.class)
public abstract class PipelineBuilderMixin {
    @ModifyReturnValue(method = "generateBackendCreateInfo", at = @At("RETURN"))
    private CompiledRenderPipeline.@Nullable CreateInfo generateBackendCreateInfo$lineSmooth(CompiledRenderPipeline.@Nullable CreateInfo createInfo, RenderPipeline pipeline, RenderPassLayout.Subpass subpass, ShaderSource shaderSource) {
        if (createInfo != null) {
            ((IRenderPipeline) (Object) createInfo).meteor$setLineSmooth(((IRenderPipeline) pipeline).meteor$getLineSmooth());
        }

        return createInfo;
    }
}
