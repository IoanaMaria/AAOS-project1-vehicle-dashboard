package com.example.vehicledashboard2

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class DashboardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var speed = 0f
    private var gear = "P"
    private var ignition = "OFF"
    private var parkingBrake = false

    private var fuelLevel = 0f

    private var lowFuelWarning = false
    private var manufacturer = "Audi"
    private var model = "A6"
    private var modelYear = 2024

    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val gaugePaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val smallTextPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG)

    init {
        backgroundPaint.color = Color.rgb(3, 10, 25)

        gaugePaint.style = Paint.Style.STROKE
        gaugePaint.strokeWidth = 8f

        textPaint.color = Color.WHITE
        textPaint.textAlign = Paint.Align.CENTER
        textPaint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)

        smallTextPaint.color = Color.rgb(140, 170, 220)
        smallTextPaint.textAlign = Paint.Align.CENTER
        smallTextPaint.typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)

        glowPaint.style = Paint.Style.STROKE

        ringPaint.style = Paint.Style.STROKE

        tickPaint.style = Paint.Style.STROKE
        tickPaint.strokeCap = Paint.Cap.ROUND
        tickPaint.color = Color.rgb(170,190,230)
    }

    fun updateSpeed(value: Float) {
        speed = value.coerceIn(0f, 240f)
        invalidate()
    }

    fun updateGear(value: String) {
        gear = value
        invalidate()
    }

    fun updateIgnition(value: String) {
        ignition = value
        invalidate()
    }

    fun updateParkingBrake(value: Boolean) {
        parkingBrake = value
        invalidate()
    }

    fun updateFuel(level: Float) {
        fuelLevel = level
        invalidate()
    }

    fun updateLowFuelWarning(value: Boolean) {
        lowFuelWarning = value
        invalidate()
    }

    fun updateManufacturer(name: String) {
        manufacturer = name
        invalidate()
    }

    fun updateModel(name: String) {
        model = name
        invalidate()
    }

    fun updateModelYear(year: Int) {
        modelYear = year
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val width = width.toFloat()
        val height = height.toFloat()

        // Background
        //canvas.drawColor(Color.rgb(2, 8, 20))
        val background = LinearGradient(
            0f,
            0f,
            0f,
            height,
            Color.rgb(10, 20, 45),
            Color.BLACK,
            Shader.TileMode.CLAMP
        )

        backgroundPaint.shader = background

        canvas.drawRect(
            0f,
            0f,
            width,
            height,
            backgroundPaint
        )

        backgroundPaint.shader = null

        drawTopBar(canvas, width, height)

        // Road / center area
        drawRoad(canvas, width, height)

        // Speedometer
        val gaugeRadius = min(width, height) * 0.25f

        drawSpeedGauge(
            canvas,
            width * 0.25f,
            height * 0.48f,
            gaugeRadius
        )

        // vehicle panel
        drawVehiclePanel(
            canvas,
            width * 0.75f,
            height * 0.48f,
            gaugeRadius
        )

        // Bottom information
        drawBottomInfo(canvas, width, height)
    }

    private fun drawTopBar(
        canvas: Canvas,
        width: Float,
        height: Float
    ) {
        textPaint.textSize = height * 0.035f
        textPaint.color = Color.rgb(150, 180, 230)

        canvas.drawText(
            "10:28",
            width * 0.08f,
            height * 0.08f,
            textPaint
        )

        canvas.drawText(
            "VEHICLE DASHBOARD",
            width * 0.50f,
            height * 0.08f,
            textPaint
        )

        canvas.drawText(
            "21°",
            width * 0.92f,
            height * 0.08f,
            textPaint
        )
    }

    private fun drawSpeedGauge(
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        radius: Float
    ) {

        // Outer ring
        //------------------------------------
        // OUTER GLOW
        //------------------------------------

        glowPaint.strokeWidth = radius * 0.08f
        glowPaint.color = Color.argb(
            35,
            0,
            160,
            255
        )

        canvas.drawCircle(
            centerX,
            centerY,
            radius,
            glowPaint
        )


        //------------------------------------
        // METALLIC RING
        //------------------------------------

        val metallic = SweepGradient(
            centerX,
            centerY,
            intArrayOf(
                Color.WHITE,
                Color.rgb(170,180,210),
                Color.rgb(70,80,120),
                Color.rgb(210,220,245),
                Color.WHITE
            ),
            null
        )

        ringPaint.shader = metallic
        ringPaint.strokeWidth = radius * 0.04f

        canvas.drawCircle(
            centerX,
            centerY,
            radius * 0.97f,
            ringPaint
        )

        ringPaint.shader = null


        //------------------------------------
        // BLUE RING
        //------------------------------------

        ringPaint.color = Color.rgb(0,145,255)
        ringPaint.strokeWidth = radius * 0.018f

        canvas.drawCircle(
            centerX,
            centerY,
            radius * 0.90f,
            ringPaint
        )


        //------------------------------------
        // INNER DARK RING
        //------------------------------------

        ringPaint.color = Color.rgb(18,30,55)
        ringPaint.strokeWidth = radius * 0.012f

        canvas.drawCircle(
            centerX,
            centerY,
            radius * 0.84f,
            ringPaint
        )

        //solid center
        val radial = RadialGradient(
            centerX,
            centerY,
            radius * 0.82f,
            Color.rgb(22,30,65),
            Color.rgb(4,8,18),
            Shader.TileMode.CLAMP
        )

        backgroundPaint.shader = radial

        canvas.drawCircle(
            centerX,
            centerY,
            radius * 0.82f,
            backgroundPaint
        )

        backgroundPaint.shader = null

        //speed ticks (the lines)
        for(i in 0..60){

            val angle = Math.toRadians((-135 + i*270f/60).toDouble())

            val outer = radius * 0.93f

            val inner =
                if(i % 5 == 0)
                    radius * 0.76f
                else
                    radius * 0.84f

            tickPaint.strokeWidth =
                if(i % 5 == 0)
                    radius * 0.018f
                else
                    radius * 0.007f

            canvas.drawLine(
                centerX + cos(angle).toFloat()*inner,
                centerY + sin(angle).toFloat()*inner,

                centerX + cos(angle).toFloat()*outer,
                centerY + sin(angle).toFloat()*outer,

                tickPaint
            )
        }

        val speedValues = listOf(
            0,20,40,60,80,100,
            120,140,160,180,
            200,220,240
        )

        speedValues.forEach { value ->

            val angle =
                Math.toRadians((-135f + value * 270f / 240f).toDouble())

            val r = radius * 0.64f

            val x = centerX + cos(angle).toFloat() * r
            val y = centerY + sin(angle).toFloat() * r

            smallTextPaint.textSize = radius * 0.10f
            smallTextPaint.color = Color.rgb(180,200,230)

            canvas.drawText(
                value.toString(),
                x,
                y + radius * 0.025f,
                smallTextPaint
            )
        }

        // Blue bottom arc
        val arcShader = SweepGradient(
            centerX,
            centerY,
            intArrayOf(
                Color.CYAN,
                Color.rgb(0, 120, 255),
                Color.BLUE,
                Color.CYAN
            ),
            null
        )

        gaugePaint.shader = arcShader
        gaugePaint.strokeWidth = radius * 0.025f
        val rect = RectF(
            centerX - radius * 0.88f,
            centerY - radius * 0.88f,
            centerX + radius * 0.88f,
            centerY + radius * 0.88f
        )

        val sweep = speed / 240f * 270f

        canvas.drawArc(
            rect,
            -135f,
            sweep,
            false,
            gaugePaint
        )

        gaugePaint.shader = null

        // Needle
        drawNeedle(
            canvas,
            centerX,
            centerY,
            radius,
            speed
        )

        // Speed
        textPaint.color = Color.WHITE
        textPaint.textSize = radius * 0.62f
        textPaint.setShadowLayer(
            radius * 0.08f,
            0f,
            0f,
            Color.rgb(0,180,255)
        )

        canvas.drawText(
            speed.toInt().toString(),
            centerX,
            centerY + radius * 0.10f,
            textPaint
        )
        textPaint.clearShadowLayer()
        // KM/H
        smallTextPaint.textSize = radius * 0.14f

        canvas.drawText(
            "KM/H",
            centerX,
            centerY + radius * 0.32f,
            smallTextPaint
        )

    }

    private fun drawNeedle(
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        radius: Float,
        speed: Float
    ) {
        // 0 km/h = -135°
        // 240 km/h = 135°
        val angleDegrees = -135f + (speed / 240f) * 270f
        val angle = Math.toRadians(angleDegrees.toDouble())

        val needleLength = radius * 0.78f

        val endX =
            centerX + cos(angle).toFloat() * needleLength

        val endY =
            centerY + sin(angle).toFloat() * needleLength

        //gaugePaint.color = Color.WHITE
        gaugePaint.shader = LinearGradient(
            centerX,
            centerY,
            endX,
            endY,
            Color.WHITE,
            Color.rgb(0,180,255),
            Shader.TileMode.CLAMP
        )
        gaugePaint.strokeWidth = radius * 0.025f
        gaugePaint.strokeCap = Paint.Cap.ROUND

        canvas.drawLine(
            centerX,
            centerY,
            endX,
            endY,
            gaugePaint
        )
        gaugePaint.shader = null

        gaugePaint.color = Color.rgb(0, 150, 255)

        canvas.drawCircle(
            centerX,
            centerY,
            radius * 0.06f,
            gaugePaint
        )

        val centerGradient = RadialGradient(
            centerX,
            centerY,
            radius * 0.08f,
            Color.WHITE,
            Color.rgb(0,120,255),
            Shader.TileMode.CLAMP
        )

        backgroundPaint.shader = centerGradient

        canvas.drawCircle(
            centerX,
            centerY,
            radius * 0.06f,
            backgroundPaint
        )

        backgroundPaint.shader = null
    }

    private fun drawVehiclePanel(
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        radius: Float
    ) {

        val panelWidth = radius * 2.0f
        val panelHeight = radius * 1.8f

        val left = centerX - panelWidth / 2
        val top = centerY - panelHeight / 2
        val right = centerX + panelWidth / 2
        val bottom = centerY + panelHeight / 2

        val rect = RectF(
            left,
            top,
            right,
            bottom
        )

        val gradient = LinearGradient(
            left,
            top,
            right,
            bottom,
            Color.rgb(28,35,60),
            Color.rgb(12,16,30),
            Shader.TileMode.CLAMP
        )

        backgroundPaint.shader = gradient

        canvas.drawRoundRect(
            rect,
            40f,
            40f,
            backgroundPaint
        )

        backgroundPaint.shader = null

        ringPaint.shader = null
        ringPaint.style = Paint.Style.STROKE
        ringPaint.strokeWidth = 3f
        ringPaint.color = Color.argb(
            80,
            120,
            170,
            255
        )

        canvas.drawRoundRect(
            rect,
            40f,
            40f,
            ringPaint
        )

        //------------------------------------
        // MANUFACTURER
        //------------------------------------

        textPaint.textAlign = Paint.Align.CENTER
        textPaint.typeface = Typeface.create(
            "sans-serif-medium",
            Typeface.BOLD
        )

        textPaint.color = Color.rgb(210, 220, 235)
        textPaint.textSize = radius * 0.13f

        canvas.drawText(
            manufacturer.uppercase(),
            centerX,
            top + radius * 0.26f,
            textPaint
        )


        //------------------------------------
        // MODEL
        //------------------------------------

        textPaint.typeface = Typeface.create(
            "sans-serif",
            Typeface.BOLD
        )

        textPaint.color = Color.WHITE
        textPaint.textSize = radius * 0.26f

        canvas.drawText(
            model,
            centerX,
            top + radius * 0.52f,
            textPaint
        )


        //------------------------------------
        // YEAR
        //------------------------------------

        smallTextPaint.textAlign = Paint.Align.CENTER
        smallTextPaint.color = Color.rgb(160, 180, 210)
        smallTextPaint.textSize = radius * 0.11f

        canvas.drawText(
            modelYear.toString(),
            centerX,
            top + radius * 0.69f,
            smallTextPaint
        )

        ringPaint.shader = null
        ringPaint.color = Color.argb(60, 90, 150, 255)
        ringPaint.strokeWidth = 2f

        canvas.drawLine(
            left + panelWidth * 0.08f,
            top + panelHeight * 0.45f,
            right - panelWidth * 0.08f,
            top + panelHeight * 0.45f,
            ringPaint
        )

        //fuel
        smallTextPaint.color = Color.rgb(170,190,230)
        smallTextPaint.textSize = radius * 0.12f
        smallTextPaint.textAlign = Paint.Align.LEFT

        canvas.drawText(
            "FUEL",
            left + panelWidth * 0.08f,
            top + panelHeight * 0.56f,
            smallTextPaint
        )

        val fuelLeft = left + panelWidth * 0.08f
        val fuelTop = top + panelHeight * 0.60f

        val fuelWidth = panelWidth * 0.70f
        val fuelHeight = radius * 0.06f

        backgroundPaint.color = Color.rgb(35,45,70)

        canvas.drawRoundRect(
            RectF(
                fuelLeft,
                fuelTop,
                fuelLeft + fuelWidth,
                fuelTop + fuelHeight
            ),
            10f,
            10f,
            backgroundPaint
        )

        backgroundPaint.color = Color.rgb(0,180,255)

        canvas.drawRoundRect(
            RectF(
                fuelLeft,
                fuelTop,
                fuelLeft + fuelWidth * (fuelLevel / 100f),
                fuelTop + fuelHeight
            ),
            10f,
            10f,
            backgroundPaint
        )

        smallTextPaint.textAlign = Paint.Align.RIGHT

        canvas.drawText(
            "${fuelLevel.toInt()}%",
            right - panelWidth * 0.08f,
            fuelTop + fuelHeight,
            smallTextPaint
        )

        //gear
        canvas.drawLine(
            left + panelWidth * 0.08f,
            top + panelHeight * 0.72f,
            right - panelWidth * 0.08f,
            top + panelHeight * 0.72f,
            ringPaint
        )

        smallTextPaint.color = Color.rgb(170, 190, 230)
        smallTextPaint.textSize = radius * 0.12f
        smallTextPaint.textAlign = Paint.Align.LEFT

        canvas.drawText(
            "GEAR",
            left + panelWidth * 0.08f,
            top + panelHeight * 0.81f,
            smallTextPaint
        )

        val gears = listOf("P","R","N","D")

        textPaint.textAlign = Paint.Align.CENTER
        textPaint.textSize = radius * 0.16f

        val start = left + panelWidth * 0.18f
        val spacing = panelWidth * 0.20f

        gears.forEachIndexed { i, g ->

            if (g == gear)
                textPaint.color = Color.rgb(0,180,255)
            else
                textPaint.color = Color.rgb(120,140,170)

            canvas.drawText(
                g,
                start + spacing * i,
                top + panelHeight * 0.93f,
                textPaint
            )
        }

        val selected =
            gears.indexOf(gear)

        if(selected >= 0){

            val x = start + spacing * selected

            gaugePaint.color = Color.rgb(0,180,255)
            gaugePaint.strokeWidth = 4f

            canvas.drawLine(
                x - radius*0.05f,
                top + panelHeight*0.96f,
                x + radius*0.05f,
                top + panelHeight*0.96f,
                gaugePaint
            )
        }
    }

    private fun drawRoad(
        canvas: Canvas,
        width: Float,
        height: Float
    ) {
        roadPaint.color = Color.rgb(7, 18, 40)
        roadPaint.style = Paint.Style.FILL

        val path = Path()

        path.moveTo(width * 0.43f, height * 0.52f)
        path.lineTo(width * 0.57f, height * 0.52f)
        path.lineTo(width * 0.80f, height)
        path.lineTo(width * 0.20f, height)

        path.close()

        canvas.drawPath(path, roadPaint)

        // Road center line
        roadPaint.color = Color.rgb(35, 80, 140)
        roadPaint.strokeWidth = 3f
        roadPaint.style = Paint.Style.STROKE

        val centerRoad = Path()

        centerRoad.moveTo(
            width * 0.50f,
            height * 0.54f
        )

        centerRoad.lineTo(
            width * 0.50f,
            height
        )

        canvas.drawPath(
            centerRoad,
            roadPaint
        )

        roadPaint.color = Color.argb(90,255,255,255)
        roadPaint.strokeWidth = 2f

        for(i in 0..9){

            val y1 = height*0.55f + i*height*0.05f
            val y2 = y1 + height*0.03f

            canvas.drawLine(
                width*0.5f,
                y1,
                width*0.5f,
                y2,
                roadPaint
            )
        }
    }

    private fun drawBottomInfo(
        canvas: Canvas,
        width: Float,
        height: Float
    ) {
        textPaint.textSize = height * 0.035f

        // Ignition
        textPaint.color =
            if (ignition == "ON")
                Color.rgb(50, 220, 130)
            else
                Color.rgb(160, 170, 190)

        canvas.drawText(
            "IGNITION: $ignition",
            width * 0.25f,
            height * 0.91f,
            textPaint
        )

        // LOW FUEL WARNING
        if (lowFuelWarning) {

            textPaint.color = Color.rgb(255, 170, 40)
            textPaint.textSize = height * 0.030f

            canvas.drawText(
                "⚠ LOW FUEL",
                width * 0.75f,
                height * 0.84f,
                textPaint
            )
        }

        // Parking brake
        textPaint.color =
            if (parkingBrake)
                Color.rgb(255, 80, 80)
            else
                Color.rgb(50, 220, 130)

        canvas.drawText(
            if (parkingBrake)
                "PARKING BRAKE ON"
            else
                "PARKING BRAKE OFF",
            width * 0.75f,
            height * 0.91f,
            textPaint
        )
    }
}