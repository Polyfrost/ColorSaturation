package org.polyfrost.colorsaturation.client

//? if =1.8.9 {
/*import com.google.gson.JsonSyntaxException
import net.minecraft.client.Minecraft
import net.minecraft.client.render.Effect
import net.minecraft.client.render.platform.GLX
import net.minecraft.client.render.platform.GlStateManager
import net.minecraft.client.render.texture.TextureUtil
import net.minecraft.client.render.vertex.DefaultVertexFormat
import net.minecraft.client.render.vertex.Tesselator
import org.apache.logging.log4j.LogManager
import org.lwjgl.opengl.GL11
import org.lwjgl.util.vector.Matrix4f
import java.io.IOException
import java.nio.ByteBuffer

object SaturationHandler {
    private val logger = LogManager.getLogger(SaturationHandler::class.java)

    private var effect: Effect? = null
    private var effectFailed = false
    private var spareTexture = 0
    private var spareWidth = 0
    private var spareHeight = 0
    private val projection = Matrix4f()

    @JvmStatic
    val isActive: Boolean
        get() = ColorSaturationConfig.isEnabled && !ColorSaturationConfig.isIdentity

    @JvmStatic
    fun updateShaderUniforms() {
    }

    @JvmStatic
    fun free() {
        effect?.close()
        effect = null
        effectFailed = false
        deleteSpareTexture()
    }

    @JvmStatic
    fun render() {
        if (!isActive || !GLX.useFbo()) {
            free()
            return
        }

        val effect = getEffect() ?: return
        val target = Minecraft.getInstance().renderTarget ?: return
        val width = target.width
        val height = target.height
        val w = width.toFloat()
        val h = height.toFloat()
        val source = target.colorTextureId
        val output = getSpareTexture(width, height)

        GlStateManager.disableBlend()
        GlStateManager.disableDepthTest()
        GlStateManager.disableAlphaTest()
        GlStateManager.depthMask(false)
        GlStateManager.colorMask(true, true, true, true)
        GlStateManager.viewport(0, 0, width, height)

        target.bindWrite(false)
        GLX.framebufferTexture2D(GLX.GL_FRAMEBUFFER, GLX.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, output, 0)
        target.colorTextureId = output
        spareTexture = source
        GlStateManager.clear(GL11.GL_COLOR_BUFFER_BIT)

        projection.setIdentity()
        projection.m00 = 2f / w
        projection.m11 = 2f / -h
        projection.m22 = -0.0020001999f
        projection.m03 = -1f
        projection.m13 = 1f
        projection.m23 = -1.0001999f
        effect.setSampler("DiffuseSampler", source)
        effect.safeGetUniform("ProjMat").set(projection)
        effect.safeGetUniform("InSize").set(w, h)
        effect.safeGetUniform("OutSize").set(w, h)
        effect.safeGetUniform("Saturation").set(ColorSaturationConfig.strength)
        effect.safeGetUniform("Contrast").set(ColorSaturationConfig.contrast)
        effect.safeGetUniform("Brightness").set(ColorSaturationConfig.brightness)
        effect.safeGetUniform("Hue").set(ColorSaturationConfig.hue)
        effect.apply()

        val tesselator = Tesselator.getInstance()
        val buffer = tesselator.buffer
        buffer.begin(GL11.GL_QUADS, DefaultVertexFormat.POSITION)
        buffer.vertex(0.0, h.toDouble(), 500.0).nextVertex()
        buffer.vertex(w.toDouble(), h.toDouble(), 500.0).nextVertex()
        buffer.vertex(w.toDouble(), 0.0, 500.0).nextVertex()
        buffer.vertex(0.0, 0.0, 500.0).nextVertex()
        tesselator.end()
        effect.clear()

        GlStateManager.disableBlend()
        GlStateManager.depthMask(true)
    }

    private fun getSpareTexture(width: Int, height: Int): Int {
        if (spareTexture != 0 && spareWidth == width && spareHeight == height) {
            return spareTexture
        }

        deleteSpareTexture()
        spareTexture = TextureUtil.genTextures()
        spareWidth = width
        spareHeight = height
        GlStateManager.bindTexture(spareTexture)
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST)
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST)
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP)
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP)
        GL11.glTexImage2D(
            GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, width, height, 0,
            GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, null as ByteBuffer?
        )
        return spareTexture
    }

    private fun deleteSpareTexture() {
        if (spareTexture != 0) {
            TextureUtil.deleteTextures(spareTexture)
            spareTexture = 0
        }
    }

    private fun getEffect(): Effect? {
        if (effect != null || effectFailed) {
            return effect
        }

        try {
            effect = Effect(Minecraft.getInstance().resourceManager, "color_saturation")
        } catch (e: IOException) {
            logger.error("Could not load color saturation shader", e)
        } catch (e: JsonSyntaxException) {
            logger.error("Could not parse color saturation shader", e)
        }
        effectFailed = effect == null
        return effect
    }
}
*///?}

//? if =1.21.1 {
/*import com.google.gson.JsonSyntaxException
import com.mojang.blaze3d.platform.GlConst
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.platform.TextureUtil
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.VertexFormat
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.EffectInstance
import org.apache.logging.log4j.LogManager
import org.joml.Matrix4f
import org.polyfrost.colorsaturation.mixin.client.RenderTargetAccessor
import java.io.IOException

object SaturationHandler {
    private val logger = LogManager.getLogger(SaturationHandler::class.java)

    private var effect: EffectInstance? = null
    private var effectFailed = false
    private var spareTexture = 0
    private var spareWidth = 0
    private var spareHeight = 0
    private val projection = Matrix4f()

    @JvmStatic
    val isActive: Boolean
        get() = ColorSaturationConfig.isEnabled && !ColorSaturationConfig.isIdentity

    @JvmStatic
    fun updateShaderUniforms() {
    }

    @JvmStatic
    fun free() {
        effect?.close()
        effect = null
        effectFailed = false
        deleteSpareTexture()
    }

    @JvmStatic
    fun render() {
        if (!isActive) {
            free()
            return
        }

        val effect = getEffect() ?: return
        val target = Minecraft.getInstance().mainRenderTarget
        val w = target.width.toFloat()
        val h = target.height.toFloat()
        val source = target.colorTextureId
        val output = getSpareTexture(target.width, target.height)

        RenderSystem.disableBlend()
        RenderSystem.viewport(0, 0, target.width, target.height)
        RenderSystem.depthFunc(GlConst.GL_ALWAYS)
        RenderSystem.depthMask(false)

        target.bindWrite(false)
        GlStateManager._glFramebufferTexture2D(
            GlConst.GL_FRAMEBUFFER, GlConst.GL_COLOR_ATTACHMENT0, GlConst.GL_TEXTURE_2D, output, 0
        )
        (target as RenderTargetAccessor).setColorTextureId(output)
        spareTexture = source
        RenderSystem.clear(GlConst.GL_COLOR_BUFFER_BIT, false)

        projection.setOrtho(0f, w, 0f, h, 0.1f, 1000f)
        effect.setSampler("DiffuseSampler") { source }
        effect.safeGetUniform("ProjMat").set(projection)
        effect.safeGetUniform("InSize").set(w, h)
        effect.safeGetUniform("OutSize").set(w, h)
        effect.safeGetUniform("Saturation").set(ColorSaturationConfig.strength)
        effect.safeGetUniform("Contrast").set(ColorSaturationConfig.contrast)
        effect.safeGetUniform("Brightness").set(ColorSaturationConfig.brightness)
        effect.safeGetUniform("Hue").set(ColorSaturationConfig.hue)
        effect.apply()

        val builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION)
        builder.addVertex(0f, 0f, 500f)
        builder.addVertex(w, 0f, 500f)
        builder.addVertex(w, h, 500f)
        builder.addVertex(0f, h, 500f)
        BufferUploader.draw(builder.buildOrThrow())
        effect.clear()

        RenderSystem.depthMask(true)
        RenderSystem.depthFunc(GlConst.GL_LEQUAL)
    }

    private fun getSpareTexture(width: Int, height: Int): Int {
        if (spareTexture != 0 && spareWidth == width && spareHeight == height) {
            return spareTexture
        }

        deleteSpareTexture()
        spareTexture = TextureUtil.generateTextureId()
        spareWidth = width
        spareHeight = height
        GlStateManager._bindTexture(spareTexture)
        GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MIN_FILTER, GlConst.GL_NEAREST)
        GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_MAG_FILTER, GlConst.GL_NEAREST)
        GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_WRAP_S, GlConst.GL_CLAMP_TO_EDGE)
        GlStateManager._texParameter(GlConst.GL_TEXTURE_2D, GlConst.GL_TEXTURE_WRAP_T, GlConst.GL_CLAMP_TO_EDGE)
        GlStateManager._texImage2D(
            GlConst.GL_TEXTURE_2D, 0, GlConst.GL_RGBA8, width, height, 0,
            GlConst.GL_RGBA, GlConst.GL_UNSIGNED_BYTE, null
        )
        return spareTexture
    }

    private fun deleteSpareTexture() {
        if (spareTexture != 0) {
            TextureUtil.releaseTextureId(spareTexture)
            spareTexture = 0
        }
    }

    private fun getEffect(): EffectInstance? {
        if (effect != null || effectFailed) {
            return effect
        }

        try {
            effect = EffectInstance(Minecraft.getInstance().resourceManager, "color_saturation")
        } catch (e: IOException) {
            logger.error("Could not load color saturation shader", e)
        } catch (e: JsonSyntaxException) {
            logger.error("Could not parse color saturation shader", e)
        }
        effectFailed = effect == null
        return effect
    }
}
*///?}

//? if >1.21.5 {
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.pipeline.RenderPipeline
//? if >=26.2 {
import com.mojang.renderpearl.api.pipeline.BindGroupLayout
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
//?} else {
//import java.util.OptionalInt
//?}
//? if >=26.1 {
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import com.mojang.renderpearl.api.pipeline.CompareOp
import com.mojang.renderpearl.api.pipeline.DepthStencilState
import java.util.Optional
//?} else {
//import com.mojang.blaze3d.platform.DepthTestFunction
//?}
import com.mojang.blaze3d.resource.CrossFrameResourcePool
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.renderpearl.api.pipeline.UniformType
import com.mojang.renderpearl.api.textures.FilterMode
import com.mojang.blaze3d.vertex.VertexFormat
import org.polyfrost.colorsaturation.ColorSaturationConstants
//? if >=26.4
import net.minecraft.client.renderer.RenderPassLayouts

object SaturationHandler {
    private val saturationPipeline by lazy { createPipeline("saturation_pipeline", "post/color_saturation", true) }
    private val copyPipeline by lazy { createPipeline("copy_pipeline", "post/copy", false) }

    private fun createPipeline(name: String, fragmentShader: String, withConfig: Boolean): RenderPipeline {
        val builder = RenderPipeline.builder()
            .withLocation(location(ColorSaturationConstants.ID, name))
            .withVertexShader(location(ColorSaturationConstants.ID, "core/fullscreen_triangle"))
            .withFragmentShader(location(ColorSaturationConstants.ID, fragmentShader))

        //? if >=26.2 {
        builder.withVertexBinding(0, DefaultVertexFormat.POSITION)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .withDepthStencilState(Optional.empty())
            .withColorTargetState(ColorTargetState.DEFAULT)

        //? if >=26.3 {
        val bindGroupLayout = BindGroupLayout.builder()
            .withUniform("DiffuseSampler", UniformType.COMBINED_IMAGE_SAMPLER)
        //?} else {
        /*val bindGroupLayout = BindGroupLayout.builder().withSampler("DiffuseSampler")
        *///?}
        if (withConfig) {
            bindGroupLayout.withUniform("SaturationConfig", UniformType.UNIFORM_BUFFER)
        }
        builder.withBindGroupLayout(bindGroupLayout.build())
        //?}
        //? if <26.2 {
        /*builder.withVertexFormat(DefaultVertexFormat.POSITION, VertexFormat.Mode.TRIANGLES)
        *///?}
        //? if =26.1 {
        /*builder.withDepthStencilState(Optional.empty())
            .withColorTargetState(ColorTargetState.DEFAULT)
        *///?}
        //? if <26.1 {
        /*builder.withDepthWrite(false)
            .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
            .withColorWrite(true, true)
        *///?}
        //? if <26.2 {
        /*if (withConfig) {
            builder.withUniform("SaturationConfig", UniformType.UNIFORM_BUFFER)
        }
        builder.withSampler("DiffuseSampler")
        *///?}

        return builder.build()
    }

    @JvmStatic
    val isActive: Boolean
        get() = ColorSaturationConfig.isEnabled && !ColorSaturationConfig.isIdentity

    @JvmStatic
    fun updateShaderUniforms() {
    }

    @JvmStatic
    fun free() {
        InternalTargetTracker.free()
    }

    @JvmStatic
    fun render(renderTarget: RenderTarget, resourcePool: CrossFrameResourcePool) {
        if (!isActive) {
            InternalTargetTracker.free()
            return
        }

        InternalTargetTracker.updateSize(renderTarget)
        SaturationUniforms.upload(
            ColorSaturationConfig.strength,
            ColorSaturationConfig.contrast,
            ColorSaturationConfig.brightness,
            ColorSaturationConfig.hue,
        )

        val tempTarget = InternalTargetTracker.target ?: return
        drawPass("ColorSaturation/Saturation", saturationPipeline, tempTarget, renderTarget)
        // Copy back with a draw instead of copyTextureToTexture, which turns the screen black on Intel GPUs
        drawPass("ColorSaturation/Copy", copyPipeline, renderTarget, tempTarget)
    }

    private fun drawPass(label: String, pipeline: RenderPipeline, output: RenderTarget, input: RenderTarget) {
        val commandEncoder = RenderSystem.getDevice().createCommandEncoder()
        val vertexBuffer = FullscreenTriangle.vertexBuffer

        commandEncoder.createRenderPass(
            { label },
            // both targets are plain RGBA8 colour attachments without depth
            //? if >=26.4
            RenderPassLayouts.COLOR_ONLY,
            output.getColorTextureView()!!,
            //? if >=26.2 {
            Optional.empty()
            //?} else {
            /*OptionalInt.empty()
            *///?}
        ).use { renderPass ->
            //? if >=26.3 {
            //~ if >=26.4 '(pipeline)' -> '(pipeline, renderPass.activeSubpass())'
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(pipeline, renderPass.activeSubpass()))
            //?} else {
            /*renderPass.setPipeline(pipeline)
            *///?}
            //? if >=26.2 {
            renderPass.setVertexBuffer(0, vertexBuffer.slice())
            //?} else {
            /*renderPass.setVertexBuffer(0, vertexBuffer)
            *///?}
            //? if >=26.3 {
            renderPass.setUniform(
                "DiffuseSampler",
                input.getColorTextureView()!!,
                RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST)
            )
            //?} else {
            /*renderPass.bindTexture(
                "DiffuseSampler",
                input.getColorTextureView()!!,
                RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST)
            )
            *///?}
            if (pipeline === saturationPipeline) {
                renderPass.setUniform("SaturationConfig", SaturationUniforms.buffer)
            }
            //? if >=26.2 {
            renderPass.draw(FullscreenTriangle.VERTEX_COUNT, 1, 0, 0)
            //?} else {
            /*renderPass.draw(0, FullscreenTriangle.VERTEX_COUNT)
            *///?}
        }
    }
}
//?}
