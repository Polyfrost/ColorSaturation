package org.polyfrost.colorsaturation.client

//? if =1.21.1 || =1.8.9 {
/*import com.google.gson.JsonSyntaxException
import com.mojang.blaze3d.pipeline.RenderTarget
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.PostChain
import org.apache.logging.log4j.LogManager
import java.io.IOException
//? if =1.8.9
//import org.polyfrost.colorsaturation.mixin.client.PostChainAccessor

object SaturationHandler {
    private val logger = LogManager.getLogger(SaturationHandler::class.java)
    private val shaderLocation = location("minecraft", "shaders/post/color_saturation.json")

    private var postChain: PostChain? = null
    private var prevWidth = -1
    private var prevHeight = -1

    @JvmStatic
    val isActive: Boolean
        get() = ColorSaturationConfig.isEnabled && !ColorSaturationConfig.isIdentity

    @JvmStatic
    fun updateShaderUniforms() {
        val chain = postChain ?: return
        chain.setUniform("Saturation", ColorSaturationConfig.strength)
        chain.setUniform("Contrast", ColorSaturationConfig.contrast)
        chain.setUniform("Brightness", ColorSaturationConfig.brightness)
        chain.setUniform("Hue", ColorSaturationConfig.hue)
    }

    //? if =1.8.9 {
    /*private fun PostChain.setUniform(name: String, value: Float) {
        for (pass in (this as PostChainAccessor).passes) {
            pass.effect.getUniform(name)?.set(value)
        }
    }
    *///?}

    @JvmStatic
    fun free() {
        postChain?.close()
        postChain = null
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
        //~ if =1.8.9 '.mainRenderTarget' -> '.renderTarget'
        val renderTarget = minecraft.mainRenderTarget ?: return
        getPostChain(renderTarget)
    }

    @JvmStatic
    fun render(tickDelta: Float) {
        if (!isActive) {
            return
        }

        updateShaderUniforms()
        postChain?.process(tickDelta)
    }

    private fun getPostChain(renderTarget: RenderTarget): PostChain? {
        if (postChain != null && renderTarget.viewWidth == prevWidth && renderTarget.viewHeight == prevHeight) {
            return postChain
        }

        postChain?.close()
        postChain = null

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
            null
        } catch (e: JsonSyntaxException) {
            logger.error("Could not parse color saturation shader", e)
            null
        }
    }
}
*///?}

//? if >=1.21.4 && <1.21.8 {
/*import com.google.gson.JsonSyntaxException
import com.mojang.blaze3d.framegraph.FrameGraphBuilder
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.blaze3d.resource.CrossFrameResourcePool
import net.minecraft.client.Minecraft
import net.minecraft.client.renderer.LevelTargetBundle
import net.minecraft.client.renderer.PostChain
import org.apache.logging.log4j.LogManager
import org.polyfrost.colorsaturation.ColorSaturationConstants
*///?}

//? if =1.21.5 {
/*import com.mojang.blaze3d.systems.RenderPass
import java.util.function.Consumer
*///?}

//? if >=1.21.4 && <1.21.8 {
/*object SaturationHandler {
    private val logger = LogManager.getLogger(SaturationHandler::class.java)
    private val shaderLocation by lazy { location(ColorSaturationConstants.ID, "color_saturation") }

    @JvmStatic
    val isActive: Boolean
        get() = ColorSaturationConfig.isEnabled && !ColorSaturationConfig.isIdentity

    @JvmStatic
    fun updateShaderUniforms() {
    }

    @JvmStatic
    fun free() {
    }

    @JvmStatic
    fun render(renderTarget: RenderTarget, resourcePool: CrossFrameResourcePool) {
        if (!isActive) {
            return
        }

        val shader = try {
            Minecraft.getInstance().shaderManager.getPostChain(shaderLocation, LevelTargetBundle.MAIN_TARGETS)
        } catch (e: JsonSyntaxException) {
            logger.error("Could not load color saturation shader", e)
            null
        }

        val builder = FrameGraphBuilder()
        val targetBundle = PostChain.TargetBundle.of(
            LevelTargetBundle.MAIN_TARGET_ID,
            builder.importExternal("main", renderTarget),
        )

        //? if =1.21.5 {
        shader?.addToFrame(
            builder,
            renderTarget.viewWidth,
            renderTarget.viewHeight,
            targetBundle,
            Consumer { renderPass: RenderPass ->
                renderPass.setUniform("Saturation", ColorSaturationConfig.strength)
                renderPass.setUniform("Contrast", ColorSaturationConfig.contrast)
                renderPass.setUniform("Brightness", ColorSaturationConfig.brightness)
                renderPass.setUniform("Hue", ColorSaturationConfig.hue)
            }
        )
        //?} else {
        /*shader?.setUniform("Saturation", ColorSaturationConfig.strength)
        shader?.setUniform("Contrast", ColorSaturationConfig.contrast)
        shader?.setUniform("Brightness", ColorSaturationConfig.brightness)
        shader?.setUniform("Hue", ColorSaturationConfig.hue)
        shader?.addToFrame(
            builder,
            renderTarget.viewWidth,
            renderTarget.viewHeight,
            targetBundle
        )
        *///?}

        builder.execute(resourcePool)
    }
}
*///?}

//? if >1.21.5 {
import com.mojang.blaze3d.pipeline.RenderTarget
import com.mojang.renderpearl.api.pipeline.RenderPipeline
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
//? if >=1.21.11
import com.mojang.renderpearl.api.textures.FilterMode
import com.mojang.renderpearl.api.vertex.VertexFormat
import org.polyfrost.colorsaturation.ColorSaturationConstants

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
            output.getColorTextureView()!!,
            //? if >=26.2 {
            Optional.empty()
            //?} else {
            /*OptionalInt.empty()
            *///?}
        ).use { renderPass ->
            //? if >=26.3 {
            renderPass.setPipeline(RenderSystem.getCompiledPipeline(pipeline))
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
            //?} elif >=1.21.11 {
            /*renderPass.bindTexture(
                "DiffuseSampler",
                input.getColorTextureView()!!,
                RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST)
            )
            *///?} else {
            /*renderPass.bindSampler("DiffuseSampler", input.getColorTextureView()!!)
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
