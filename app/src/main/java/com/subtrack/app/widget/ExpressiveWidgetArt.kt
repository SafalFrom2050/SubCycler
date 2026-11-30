package com.subtrack.app.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import androidx.annotation.FontRes
import androidx.core.content.res.ResourcesCompat
import com.subtrack.app.notification.ExpressiveNotificationArt
import com.subtrack.core.domain.model.AppLauncherIcon
import com.subtrack.core.domain.model.CyclePhase
import com.subtrack.core.domain.model.CycleStatus
import com.subtrack.core.domain.model.Subscription
import com.subtrack.core.ui.R as CoreUiR
import com.subtrack.core.ui.components.drawSubCyclerSwirlLogoOnCanvas
import com.subtrack.core.ui.theme.BrandColorHarmonizer
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

enum class LivingWidgetSizeTier {
    COMPACT_2X2,
    WIDE_4X2,
    TALL_4X3
}

/**
 * Shape-only & flat color-block backdrop renderer for SubCycler's **Native `RemoteViews` Home-Screen Widgets**.
 *
 * All typography, pills, row containers, touch ripples, and Android 12+ dynamic widget corner radii
 * are rendered natively by Android `RemoteViews`. This helper supplies strictly non-text accents:
 * - Pure Flat Color-Block Living Stack Mood backdrop with tone-on-tone M3E polygon geometry
 * - Dynamic 3-petal swirl emblem
 * - Transparent curly spend/savings efficiency wave & 2-zone cycle rhythm strips
 * - Shape-only scalloped cookie shell + sweeping perimeter ring for `Next Up Cookie`
 */
object ExpressiveWidgetArt {

    private val typefaceCache = ConcurrentHashMap<Int, Typeface>()

    fun loadWidgetTypeface(context: Context, @FontRes fontResId: Int): Typeface {
        typefaceCache[fontResId]?.let { return it }
        val loaded = runCatching { ResourcesCompat.getFont(context, fontResId) }.getOrNull()
            ?: Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        typefaceCache[fontResId] = loaded
        return loaded
    }

    /**
     * Renders a single line of authentic Google Sans Flex typography at exact physical screen DPI
     * for cross-process `AppWidgetHostView` / Pixel Launcher `RemoteViews` (where Android blocks
     * custom `@font` TTF loading inside third-party `TextView`s).
     */
    fun renderWidgetTextBitmap(
        context: Context,
        text: String,
        @FontRes fontResId: Int,
        textSizeSp: Float,
        colorArgb: Int,
        maxWidthDp: Float = 0f,
        letterSpacing: Float = 0f,
        tabularNumbers: Boolean = false
    ): Bitmap {
        val metrics = context.resources.displayMetrics
        val densityDpi = metrics.densityDpi.coerceAtLeast(160)
        val density = densityDpi / 160f

        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            textSize = textSizeSp * density
            color = colorArgb
            typeface = loadWidgetTypeface(context, fontResId)
            if (letterSpacing != 0f) {
                this.letterSpacing = letterSpacing
            }
            if (tabularNumbers) {
                fontFeatureSettings = "tnum"
            }
        }

        val safeText = text.ifEmpty { " " }
        val renderedText = if (maxWidthDp > 0f) {
            TextUtils.ellipsize(safeText, paint, maxWidthDp * density, TextUtils.TruncateAt.END).toString()
        } else {
            safeText
        }

        val fm = paint.fontMetrics
        val padPx = ceil(density * 0.75f).toInt().coerceAtLeast(1)
        val widthPx = (ceil(paint.measureText(renderedText)).toInt() + padPx * 2).coerceAtLeast(2)
        val heightPx = (ceil(fm.descent - fm.ascent).toInt() + padPx * 2).coerceAtLeast(2)

        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        bitmap.density = densityDpi
        val canvas = Canvas(bitmap)
        canvas.drawText(renderedText, padPx.toFloat(), padPx - fm.ascent, paint)
        return bitmap
    }

    /**
     * Renders the scalloped 12-petal `SAVE` / `YEARLY` seal with optically centered, auto-fitted
     * Google Sans Flex typography so even long currency totals never clip inside the petals.
     */
    fun renderSavingsSealBitmap(
        context: Context,
        topLabel: String,
        amountText: String,
        subLabel: String,
        sealArgb: Int,
        onSealArgb: Int,
        compact: Boolean,
        sizePx: Int = 220
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val cx = sizePx / 2f
        val cy = sizePx / 2f

        val sealPath = ExpressiveNotificationArt.buildScallopedPath(
            cx = cx,
            cy = cy,
            radius = sizePx * 0.485f,
            petals = 12,
            amplitudeFraction = 0.068f
        )
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = sealArgb
        }
        canvas.drawPath(sealPath, fillPaint)

        val secondaryInk = (onSealArgb and 0x00FFFFFF) or (0xCC shl 24)
        val maxTextW = sizePx * 0.70f

        val topPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = secondaryInk
            textAlign = Paint.Align.CENTER
            typeface = loadWidgetTypeface(context, CoreUiR.font.google_sans_flex_bold)
            textSize = sizePx * (if (compact) 0.125f else 0.115f)
            letterSpacing = 0.08f
        }
        val amountPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = onSealArgb
            textAlign = Paint.Align.CENTER
            typeface = loadWidgetTypeface(context, CoreUiR.font.google_sans_flex_wide_extrabold)
            fontFeatureSettings = "tnum"
            textSize = sizePx * (if (compact) 0.21f else 0.205f)
        }
        val measuredAmountW = amountPaint.measureText(amountText)
        if (measuredAmountW > maxTextW && measuredAmountW > 0f) {
            amountPaint.textSize = amountPaint.textSize * (maxTextW / measuredAmountW)
        }

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = secondaryInk
            textAlign = Paint.Align.CENTER
            typeface = loadWidgetTypeface(context, CoreUiR.font.google_sans_flex_medium)
            textSize = sizePx * (if (compact) 0.125f else 0.115f)
        }

        val amtFm = amountPaint.fontMetrics
        val amtBaseline = cy - (amtFm.ascent + amtFm.descent) / 2f
        val topBaseline = amtBaseline + amtFm.ascent - sizePx * 0.045f
        val subFm = subPaint.fontMetrics
        val subBaseline = amtBaseline + amtFm.descent - subFm.ascent + sizePx * 0.025f

        canvas.drawText(topLabel, cx, topBaseline, topPaint)
        canvas.drawText(amountText, cx, amtBaseline, amountPaint)
        canvas.drawText(subLabel, cx, subBaseline, subPaint)

        return bitmap
    }

    /**
     * Renders the complete **Next Up Cookie** widget artwork (`480×480` transparent-corner
     * scalloped silhouette + perimeter progress arc + optically centered Google Sans Flex
     * countdown stack) with zero extra IPC overhead.
     */
    fun renderNextUpCookieBitmap(
        context: Context,
        soonest: CycleStatus?,
        serviceName: String,
        countdownText: String,
        captionText: String,
        inkArgb: Int,
        secondaryInkArgb: Int,
        launcherIcon: AppLauncherIcon,
        isDark: Boolean,
        useStackMood: Boolean = true,
        activeSubscriptionsForMood: List<Subscription> = emptyList(),
        sizePx: Int = 480
    ): Bitmap {
        val bitmap = renderNextUpCookieShellBitmap(
            soonest = soonest,
            launcherIcon = launcherIcon,
            isDark = isDark,
            useStackMood = useStackMood,
            activeSubscriptionsForMood = activeSubscriptionsForMood,
            sizePx = sizePx
        )
        val canvas = Canvas(bitmap)
        val cx = sizePx / 2f
        val cy = sizePx / 2f

        val servicePaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = secondaryInkArgb
            textAlign = Paint.Align.CENTER
            typeface = loadWidgetTypeface(context, CoreUiR.font.google_sans_flex_wide_bold)
            textSize = sizePx * 0.072f
        }
        val ellipsizedService = TextUtils.ellipsize(
            serviceName,
            servicePaint,
            sizePx * 0.50f,
            TextUtils.TruncateAt.END
        ).toString()

        val countdownPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = inkArgb
            textAlign = Paint.Align.CENTER
            typeface = loadWidgetTypeface(context, CoreUiR.font.google_sans_flex_wide_extrabold)
            fontFeatureSettings = "tnum"
            textSize = sizePx * when {
                countdownText == "Today" -> 0.135f
                countdownText.length >= 4 -> 0.155f
                else -> 0.205f
            }
        }
        val maxCountW = sizePx * 0.56f
        val measuredCountW = countdownPaint.measureText(countdownText)
        if (measuredCountW > maxCountW && measuredCountW > 0f) {
            countdownPaint.textSize = countdownPaint.textSize * (maxCountW / measuredCountW)
        }

        val captionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            color = secondaryInkArgb
            textAlign = Paint.Align.CENTER
            typeface = loadWidgetTypeface(context, CoreUiR.font.google_sans_flex_medium)
            textSize = sizePx * 0.064f
        }
        val ellipsizedCaption = TextUtils.ellipsize(
            captionText,
            captionPaint,
            sizePx * 0.52f,
            TextUtils.TruncateAt.END
        ).toString()

        val countFm = countdownPaint.fontMetrics
        val countBaseline = cy - (countFm.ascent + countFm.descent) / 2f
        val serviceBaseline = countBaseline + countFm.ascent - sizePx * 0.035f
        val captionFm = captionPaint.fontMetrics
        val captionBaseline = countBaseline + countFm.descent - captionFm.ascent + sizePx * 0.028f

        canvas.drawText(ellipsizedService, cx, serviceBaseline, servicePaint)
        canvas.drawText(countdownText, cx, countBaseline, countdownPaint)
        canvas.drawText(ellipsizedCaption, cx, captionBaseline, captionPaint)

        return bitmap
    }

    fun classifySizeTier(minWidthDp: Int, minHeightDp: Int): LivingWidgetSizeTier = when {
        minHeightDp >= 185 -> LivingWidgetSizeTier.TALL_4X3
        minWidthDp >= 220 -> LivingWidgetSizeTier.WIDE_4X2
        else -> LivingWidgetSizeTier.COMPACT_2X2
    }

    /**
     * Renders a **Pure Flat Color-Block** Living Stack Mood backdrop matching the in-app Hero HUD:
     * one confident solid jewel color + crisp tone-on-tone geometric M3 Expressive shapes
     * (top-right white `Clover8` watermark + subtle bottom-left graphic depth block; zero rainbow,
     * zero silk-photo haze, zero rasterized text).
     */
    fun renderHeroMoodBackdropBitmap(
        context: Context,
        activeSubscriptionsForMood: List<Subscription>,
        useStackMood: Boolean,
        isDark: Boolean,
        launcherIcon: AppLauncherIcon,
        widthPx: Int = 560,
        heightPx: Int = 300
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val heroMood = BrandColorHarmonizer.resolveHeroMoodPalette(
            activeSubscriptions = activeSubscriptionsForMood,
            useStackMood = useStackMood,
            isDark = isDark,
            fallbackIcon = launcherIcon
        )
        canvas.drawColor(ExpressiveNotificationArt.toArgb(heroMood.baseColor))

        // Subtle bottom-left dark graphic depth block
        val lowerShade = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isDark) 0x26000000 else 0x17000000
        }
        canvas.save()
        canvas.rotate(20f, 36f, heightPx - 12f)
        val blockSize = min(widthPx, heightPx) * 0.62f
        canvas.drawRoundRect(
            RectF(-blockSize * 0.35f, heightPx - blockSize * 0.65f, blockSize * 0.65f, heightPx + blockSize * 0.35f),
            blockSize * 0.34f,
            blockSize * 0.34f,
            lowerShade
        )
        canvas.restore()

        // Crisp tone-on-tone top-right Clover8 polygon watermark
        val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ExpressiveNotificationArt.toArgb(heroMood.watermarkTint, if (isDark) 26 else 34)
        }
        canvas.drawPath(
            ExpressiveNotificationArt.buildScallopedPath(
                cx = widthPx - 36f,
                cy = 34f,
                radius = min(widthPx, heightPx) * 0.44f,
                petals = 8,
                amplitudeFraction = 0.09f
            ),
            wmPaint
        )

        return bitmap
    }

    /**
     * Renders ONLY the crisp dynamic 3-petal SubCycler swirl emblem (`96×96`).
     */
    fun renderSwirlBadgeBitmap(
        activeSubscriptionsForMood: List<Subscription>,
        useStackMood: Boolean,
        launcherIcon: AppLauncherIcon,
        sizePx: Int = 96
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val swirlColors = BrandColorHarmonizer.resolveSwirlPetalColors(
            activeSubscriptions = activeSubscriptionsForMood,
            useStackMood = useStackMood,
            fallbackIcon = launcherIcon
        )
        drawSubCyclerSwirlLogoOnCanvas(
            canvas = canvas,
            bounds = RectF(0f, 0f, sizePx.toFloat(), sizePx.toFloat()),
            colors = swirlColors,
            cornerRadiusPx = sizePx * 0.30f
        )
        return bitmap
    }

    /**
     * Renders a **100% transparent-background** Material 3 Expressive curly Spend wave + chunky
     * theme-accent Saved pill matching `FinancialEfficiencyHud` on the home screen.
     */
    fun renderWavyEfficiencyStripBitmap(
        spendFraction: Float,
        waveArgb: Int,
        savedArgb: Int,
        showSavedPill: Boolean = true,
        widthPx: Int = 420,
        heightPx: Int = 36
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val centerY = heightPx / 2f
        val strokeW = 10.5f
        val halfStroke = strokeW / 2f
        val savedPillH = 12.5f
        val visualGap = 15f
        val waveStartX = halfStroke
        val waveVisualEndX = if (showSavedPill) {
            (widthPx - visualGap) * spendFraction.coerceIn(0.22f, 0.88f)
        } else {
            widthPx - savedPillH - visualGap
        }
        val waveEndX = (waveVisualEndX - halfStroke).coerceAtLeast(waveStartX + 1f)

        val amp = 6.8f
        val wavelength = 48f
        val rampPx = 18f
        val wavePath = Path()
        var x = waveStartX
        var first = true
        while (x <= waveEndX) {
            val distStart = x - waveStartX
            val distEnd = waveEndX - x
            val env = min(1f, min(distStart, distEnd) / rampPx).coerceIn(0f, 1f)
            val y = centerY + amp * env * sin((distStart / wavelength) * (2.0 * PI).toFloat())
            if (first) {
                wavePath.moveTo(x, y)
                first = false
            } else {
                wavePath.lineTo(x, y)
            }
            x += 3f
        }
        wavePath.lineTo(waveEndX, centerY)

        val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = waveArgb
            style = Paint.Style.STROKE
            strokeWidth = strokeW
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        canvas.drawPath(wavePath, wavePaint)

        val savedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = savedArgb }
        if (showSavedPill) {
            val savedStartX = (waveVisualEndX + visualGap).coerceAtMost(widthPx - savedPillH)
            val savedRect = RectF(savedStartX, centerY - savedPillH / 2f, widthPx.toFloat(), centerY + savedPillH / 2f)
            canvas.drawRoundRect(savedRect, savedPillH / 2f, savedPillH / 2f, savedPaint)
        } else {
            canvas.drawCircle(widthPx - savedPillH / 2f, centerY, savedPillH * 0.52f, savedPaint)
        }

        return bitmap
    }

    /**
     * Renders a **100% transparent-background** slim 2-zone Active + `45°` Hatched Break strip
     * (`260×28`) for native widget next-up cards.
     */
    fun renderMiniRhythmStripBitmap(
        status: CycleStatus,
        accentArgb: Int,
        isDark: Boolean,
        widthPx: Int = 260,
        heightPx: Int = 28
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val sub = status.subscription
        val centerY = heightPx / 2f
        val barH = 12f
        val r = barH / 2f
        val activeDays = sub.activeDays.coerceAtLeast(1)
        val breakDays = if (sub.isRotating) sub.blackoutDays.coerceAtLeast(0) else 0
        val gap = if (breakDays > 0) 10f else 0f
        val total = (activeDays + breakDays).coerceAtLeast(1)
        val activeW = if (breakDays > 0) {
            ((widthPx - gap) * (activeDays.toFloat() / total)).coerceIn(widthPx * 0.44f, widthPx * 0.76f)
        } else {
            widthPx.toFloat()
        }
        val isBlackout = status.phase == CyclePhase.BLACKOUT

        val trackBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isDark) 0x3DFFFFFF else 0x26151918
        }
        canvas.drawRoundRect(RectF(0f, centerY - r, activeW, centerY + r), r, r, trackBg)

        val activeProgress = if (isBlackout) 1f else status.progressFraction.coerceIn(0.14f, 1f)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isBlackout) ((accentArgb and 0x00FFFFFF) or (0x66 shl 24)) else accentArgb
        }
        canvas.drawRoundRect(
            RectF(0f, centerY - r, (activeW * activeProgress).coerceAtLeast(barH), centerY + r),
            r,
            r,
            fillPaint
        )

        if (breakDays > 0) {
            val breakLeft = activeW + gap
            val breakRect = RectF(breakLeft, centerY - r, widthPx.toFloat(), centerY + r)
            val breakPath = Path().apply { addRoundRect(breakRect, r, r, Path.Direction.CW) }
            canvas.save()
            canvas.clipPath(breakPath)
            val bBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isDark) 0x30B3C3CF else 0x2A4C5D6B
            }
            canvas.drawRect(breakRect, bBg)
            val hatch = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (isBlackout) ((accentArgb and 0x00FFFFFF) or (0xC0 shl 24)) else (if (isDark) 0x66B3C3CF else 0x554C5D6B)
                strokeWidth = 3f
            }
            var hx = breakRect.left - 18f
            while (hx < breakRect.right + 18f) {
                canvas.drawLine(hx, breakRect.bottom + 3f, hx + 14f, breakRect.top - 3f, hatch)
                hx += 11f
            }
            canvas.restore()
        }

        return bitmap
    }

    /**
     * Renders **shape-only** transparent-corner organic silhouette + perimeter progress ring
     * (`480×480`, ZERO rasterized text!) behind real native `TextView`s in `Next Up Cookie`.
     */
    fun renderNextUpCookieShellBitmap(
        soonest: CycleStatus?,
        launcherIcon: AppLauncherIcon,
        isDark: Boolean,
        useStackMood: Boolean = true,
        activeSubscriptionsForMood: List<Subscription> = emptyList(),
        sizePx: Int = 480
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val moodPool = activeSubscriptionsForMood.ifEmpty { listOfNotNull(soonest?.subscription) }
        val accent = BrandColorHarmonizer.resolveEffectiveAccentTokens(
            activeSubscriptions = moodPool,
            useStackMood = useStackMood,
            isDark = isDark,
            fallbackIcon = launcherIcon
        )

        val containerArgb: Int
        val inkArgb: Int
        val ringAccentArgb: Int
        val silhouette: Path

        if (soonest == null) {
            containerArgb = ExpressiveNotificationArt.toArgb(accent.primaryContainer)
            inkArgb = ExpressiveNotificationArt.toArgb(accent.onPrimaryContainer)
            ringAccentArgb = ExpressiveNotificationArt.toArgb(accent.primary)
            silhouette = ExpressiveNotificationArt.buildScallopedPath(cx, cy, sizePx * 0.46f, petals = 12, amplitudeFraction = 0.065f)
        } else {
            val sub = soonest.subscription
            val palette = BrandColorHarmonizer.harmonizedTonalPalette(sub.name, sub.colorHex, isDark)
            val isBreakReady = soonest.phase == CyclePhase.BLACKOUT && soonest.daysRemainingInPhase <= 1
            if (isBreakReady) {
                containerArgb = ExpressiveNotificationArt.toArgb(accent.heroPop)
                inkArgb = ExpressiveNotificationArt.toArgb(accent.onHeroPop)
                ringAccentArgb = ExpressiveNotificationArt.toArgb(accent.onHeroPop)
                silhouette = ExpressiveNotificationArt.buildScallopedPath(cx, cy, sizePx * 0.47f, petals = 12, amplitudeFraction = 0.075f)
            } else {
                containerArgb = ExpressiveNotificationArt.toArgb(
                    if (useStackMood) palette.container else accent.heroBase
                )
                inkArgb = ExpressiveNotificationArt.toArgb(
                    if (useStackMood) palette.content else accent.heroContent
                )
                ringAccentArgb = ExpressiveNotificationArt.toArgb(
                    if (useStackMood) palette.content else accent.heroPop
                )
                silhouette = if (sub.isRotating) {
                    ExpressiveNotificationArt.buildScallopedPath(cx, cy, sizePx * 0.46f, petals = 10, amplitudeFraction = 0.068f)
                } else {
                    Path().apply {
                        addRoundRect(RectF(28f, 28f, sizePx - 28f, sizePx - 28f), 116f, 116f, Path.Direction.CW)
                    }
                }
            }
        }

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = containerArgb
        }
        canvas.drawPath(silhouette, fillPaint)

        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = (inkArgb and 0x00FFFFFF) or (0x2C shl 24)
            strokeWidth = 3f
        }
        canvas.drawPath(silhouette, rimPaint)

        val arcR = sizePx * 0.365f
        val arcRect = RectF(cx - arcR, cy - arcR, cx + arcR, cy + arcR)
        val trackArcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = (inkArgb and 0x00FFFFFF) or (0x2E shl 24)
            strokeWidth = 10f
            strokeCap = Paint.Cap.ROUND
            pathEffect = DashPathEffect(floatArrayOf(14f, 14f), 0f)
        }
        canvas.drawArc(arcRect, -90f, 360f, false, trackArcPaint)

        if (soonest != null) {
            val progress = soonest.progressFraction.coerceIn(0.06f, 1f)
            val sweep = 360f * progress
            val activeArcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = ringAccentArgb
                strokeWidth = 11f
                strokeCap = Paint.Cap.ROUND
            }
            canvas.drawArc(arcRect, -90f, sweep, false, activeArcPaint)

            val tipRad = ((-90.0 + sweep) * PI / 180.0)
            val tipX = cx + arcR * cos(tipRad).toFloat()
            val tipY = cy + arcR * sin(tipRad).toFloat()
            canvas.drawCircle(tipX, tipY, 9.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ringAccentArgb })
        }

        return bitmap
    }
}
