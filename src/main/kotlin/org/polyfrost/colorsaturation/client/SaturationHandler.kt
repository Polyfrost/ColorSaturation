package org.polyfrost.colorsaturation.client

//? if =1.21.1 || =1.8.9 {
/*import com.google.gson.JsonSyntaxException
import com.mojang.blaze3d.pipeline.RenderTarget
//~ if =1.8.9 'com.mojang.blaze3d.shaders' -> 'net.minecraft.client.render.shaders'
import com.mojang.blaze3d.shaders.Program
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.PostChain
import org.apache.logging.log4j.LogManager
import java.io.IOException
//? if =1.8.9 {
/*import net.minecraft.client.render.platform.GLX
import org.lwjgl.opengl.GL11
*///?}

object SaturationHandler {
    private val logger = LogManager.getLogger(SaturationHandler::class.java)
    private val shaderLocation = location("minecraft", "shaders/post/color_saturation.json")

    private var postChain: PostChain? = null
    private var loadFailed = false
    private var prevWidth = -1
    private var prevHeight = -1

    @JvmStatic
    val isActive: Boolean
        get() = ColorSaturationConfig.isEnabled && !ColorSaturationConfig.isIdentity

    private fun updateShaderUniforms() {
        val chain = postChain ?: return
        chain.setUniform("Saturation", ColorSaturationConfig.strength)
        chain.setUniform("Contrast", ColorSaturationConfig.contrast)
        chain.setUniform("Brightness", ColorSaturationConfig.brightness)
        chain.setUniform("Hue", ColorSaturationConfig.hue)
    }

    //? if =1.8.9 {
    /*private fun PostChain.setUniform(name: String, value: Float) {
        for (pass in passes) {
            pass.effect.getUniform(name)?.set(value)
        }
    }

    private var mainTexture = 0

    @JvmStatic
    fun redirectWorld() {
        if (!GLX.useFbo() || !GLX.usePostProcess) return

        restoreMain()
        update()
        val main = Minecraft.getInstance().mainRenderTarget
        val world = postChain?.getTempTarget("world") ?: return main.bindWrite(false)
        mainTexture = main.colorTextureId
        attachToMain(main, world.colorTextureId)
    }

    @JvmStatic
    fun restoreMain() {
        if (mainTexture == 0) return

        attachToMain(Minecraft.getInstance().mainRenderTarget, mainTexture)
        mainTexture = 0
    }

    private fun attachToMain(main: RenderTarget, texture: Int) {
        GLX.bindFramebuffer(GLX.GL_FRAMEBUFFER, main.frameBufferId)
        GLX.framebufferTexture2D(GLX.GL_FRAMEBUFFER, GLX.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, texture, 0)
        main.colorTextureId = texture
        main.bindWrite(false)
    }
    *///?}

    @JvmStatic
    fun free() {
        postChain?.close()
        postChain = null
        loadFailed = false
        prevWidth = -1
        prevHeight = -1
    }

    @JvmStatic
    fun update() {
        if (!isActive) {
            free()
            return
        }

        val minecraft = Minecraft.getInstance()
        val renderTarget = minecraft.mainRenderTarget ?: return
        getPostChain(renderTarget)
    }

    @JvmStatic
    fun render(tickDelta: Float) {
        //? if =1.8.9 {
        /*if (mainTexture == 0) {
            return
        }
        restoreMain()
        *///?} else {
        if (!isActive) {
            return
        }
        //?}

        updateShaderUniforms()
        postChain?.process(tickDelta)
    }

    private fun getPostChain(renderTarget: RenderTarget): PostChain? {
        if (loadFailed) return null
        if (postChain != null && renderTarget.viewWidth == prevWidth && renderTarget.viewHeight == prevHeight) {
            return postChain
        }

        postChain?.close()
        postChain = null

        // vanilla keeps the shader cached when a chain fails to load, even after a reload
        Program.Type.FRAGMENT.programs.remove("color_saturation")
        return try {
            val minecraft = Minecraft.getInstance()
            PostChain(minecraft.textureManager, minecraft.resourceManager, renderTarget, shaderLocation).also {
                it.resize(renderTarget.viewWidth, renderTarget.viewHeight)
                postChain = it
                prevWidth = renderTarget.viewWidth
                prevHeight = renderTarget.viewHeight
                updateShaderUniforms()
            }
        } catch (e: IOException) {
            logger.error("Could not load color saturation shader", e)
            loadFailed = true
            null
        } catch (e: JsonSyntaxException) {
            logger.error("Could not parse color saturation shader", e)
            loadFailed = true
            null
        }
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
    fun free() {
        InternalTargetTracker.free()
    }

    @JvmStatic
    fun render(renderTarget: RenderTarget) {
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
        val outputView = output.getColorTextureView() ?: return
        val inputView = input.getColorTextureView() ?: return
        val commandEncoder = RenderSystem.getDevice().createCommandEncoder()
        val vertexBuffer = FullscreenTriangle.vertexBuffer

        commandEncoder.createRenderPass(
            { label },
            // both targets are plain RGBA8 colour attachments without depth
            //? if >=26.4
            RenderPassLayouts.COLOR_ONLY,
            outputView,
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
                inputView,
                RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST)
            )
            //?} else {
            /*renderPass.bindTexture(
                "DiffuseSampler",
                inputView,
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
