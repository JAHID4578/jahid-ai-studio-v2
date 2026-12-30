package com.example.ads

import android.graphics.Typeface
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView

/**
 * Non-intrusive Banner Ad container styled to match JAHID AI STUDIO.
 * Clearly separated from buttons and content with an explicit "Ad" label.
 */
@Composable
fun StudioBannerAd(
    adUnitId: String,
    visible: Boolean,
    isTestMode: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!visible || LocalInspectionMode.current) return

    val context = LocalContext.current
    val bannerDesc = stringResource(R.string.cd_ad_banner)
    val adLabel = stringResource(R.string.ad_badge_label)
    val testBadge = stringResource(R.string.ad_test_mode_badge)
    var adLoaded by remember(adUnitId) { mutableStateOf(false) }

    val adView = remember(adUnitId) {
        runCatching {
            AdView(context).apply {
                setAdSize(AdSize.BANNER)
                this.adUnitId = adUnitId
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        adLoaded = true
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        adLoaded = false
                    }
                }
                loadAd(AdRequest.Builder().build())
            }
        }.getOrNull()
    }

    DisposableEffect(adView) {
        onDispose {
            runCatching { adView?.destroy() }
        }
    }

    if (adView == null || !adLoaded) return

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = bannerDesc }
            .testTag("admob_banner_container"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AdAttributionBadge(label = adLabel)
                if (isTestMode) {
                    Text(
                        text = testBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            AndroidView(
                factory = { adView },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
            )
        }
    }
}

/**
 * Policy-compliant Native Ad card clearly separated from prompts and app content.
 * Displays an explicit "Ad" badge, advertiser/headline/body, icon, and CTA button.
 */
@Composable
fun StudioNativeAdCard(
    adUnitId: String,
    visible: Boolean,
    isTestMode: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!visible || LocalInspectionMode.current) return

    val context = LocalContext.current
    val nativeDesc = stringResource(R.string.cd_ad_native)
    val adLabel = stringResource(R.string.ad_badge_label)
    val testBadge = stringResource(R.string.ad_test_mode_badge)

    var loadedNativeAd by remember(adUnitId) { mutableStateOf<NativeAd?>(null) }

    DisposableEffect(adUnitId) {
        var active = true
        val loader = runCatching {
            AdLoader.Builder(context, adUnitId)
                .forNativeAd { nativeAd ->
                    if (!active) {
                        nativeAd.destroy()
                    } else {
                        loadedNativeAd?.destroy()
                        loadedNativeAd = nativeAd
                    }
                }
                .withAdListener(object : AdListener() {
                    override fun onAdFailedToLoad(error: LoadAdError) {
                        // Silently collapse card when no ad fill or offline
                    }
                })
                .build()
        }.getOrNull()

        runCatching { loader?.loadAd(AdRequest.Builder().build()) }

        onDispose {
            active = false
            runCatching { loadedNativeAd?.destroy() }
            loadedNativeAd = null
        }
    }

    val nativeAd = loadedNativeAd ?: return

    val titleColor = MaterialTheme.colorScheme.onSurface.toArgb()
    val bodyColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val ctaBgColor = MaterialTheme.colorScheme.primary.toArgb()
    val ctaTextColor = MaterialTheme.colorScheme.onPrimary.toArgb()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .semantics { contentDescription = nativeDesc }
            .testTag("admob_native_container"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AdAttributionBadge(label = adLabel)
                if (isTestMode) {
                    Text(
                        text = testBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            AndroidView(
                modifier = Modifier.fillMaxWidth(),
                factory = { ctx ->
                    val adView = NativeAdView(ctx)
                    val root = LinearLayout(ctx).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                        )
                    }

                    val iconView = ImageView(ctx).apply {
                        val sizePx = (44 * ctx.resources.displayMetrics.density).toInt()
                        layoutParams = LinearLayout.LayoutParams(sizePx, sizePx).apply {
                            marginEnd = (12 * ctx.resources.displayMetrics.density).toInt()
                        }
                        scaleType = ImageView.ScaleType.CENTER_CROP
                    }

                    val textColumn = LinearLayout(ctx).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    }

                    val headlineView = TextView(ctx).apply {
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                        setTypeface(null, Typeface.BOLD)
                        maxLines = 1
                        ellipsize = TextUtils.TruncateAt.END
                    }

                    val bodyView = TextView(ctx).apply {
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                        maxLines = 2
                        ellipsize = TextUtils.TruncateAt.END
                    }

                    textColumn.addView(headlineView)
                    textColumn.addView(bodyView)

                    val ctaButton = Button(ctx).apply {
                        val padH = (14 * ctx.resources.displayMetrics.density).toInt()
                        val minH = (48 * ctx.resources.displayMetrics.density).toInt()
                        setPadding(padH, 0, padH, 0)
                        minimumHeight = minH
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                        isAllCaps = false
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            minH,
                        ).apply {
                            marginStart = (10 * ctx.resources.displayMetrics.density).toInt()
                        }
                    }

                    root.addView(iconView)
                    root.addView(textColumn)
                    root.addView(ctaButton)
                    adView.addView(root)

                    adView.iconView = iconView
                    adView.headlineView = headlineView
                    adView.bodyView = bodyView
                    adView.callToActionView = ctaButton
                    adView
                },
                update = { adView ->
                    val headlineView = adView.headlineView as? TextView
                    val bodyView = adView.bodyView as? TextView
                    val iconView = adView.iconView as? ImageView
                    val ctaView = adView.callToActionView as? Button

                    headlineView?.text = nativeAd.headline.orEmpty()
                    headlineView?.setTextColor(titleColor)

                    if (!nativeAd.body.isNullOrBlank()) {
                        bodyView?.text = nativeAd.body
                        bodyView?.setTextColor(bodyColor)
                        bodyView?.visibility = android.view.View.VISIBLE
                    } else {
                        bodyView?.visibility = android.view.View.GONE
                    }

                    val iconDrawable = nativeAd.icon?.drawable
                    if (iconDrawable != null) {
                        iconView?.setImageDrawable(iconDrawable)
                        iconView?.visibility = android.view.View.VISIBLE
                    } else {
                        iconView?.visibility = android.view.View.GONE
                    }

                    if (!nativeAd.callToAction.isNullOrBlank()) {
                        ctaView?.text = nativeAd.callToAction
                        ctaView?.setBackgroundColor(ctaBgColor)
                        ctaView?.setTextColor(ctaTextColor)
                        ctaView?.visibility = android.view.View.VISIBLE
                    } else {
                        ctaView?.visibility = android.view.View.GONE
                    }

                    adView.setNativeAd(nativeAd)
                },
            )
        }
    }
}

@Composable
private fun AdAttributionBadge(label: String) {
    Box(
        modifier = Modifier
            .background(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                shape = RoundedCornerShape(6.dp),
            )
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}
