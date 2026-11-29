package com.kizakiworks.placebolocationaccuracy.ui

import android.content.Intent
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.content.res.Resources
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.materialswitch.MaterialSwitch
import com.kizakiworks.placebolocationaccuracy.BuildConfig
import com.kizakiworks.placebolocationaccuracy.PlaceboApp
import com.kizakiworks.placebolocationaccuracy.R
import com.kizakiworks.placebolocationaccuracy.config.ModuleConfig
import io.github.libxposed.service.XposedService

class MainActivity : AppCompatActivity() {

    private var remotePrefs: SharedPreferences? = null
    private var localizedResources: Resources? = null

    private val serviceListener: (XposedService?) -> Unit = { service ->
        runOnUiThread {
            if (!isFinishing && !isDestroyed) {
                applyServiceState(service)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupEdgeToEdge()
        setContentView(R.layout.activity_main)
        applySystemBarInsets()
        setupLanguageSwitcher()
        setupInfoHints()
        setupSisterCard()
        setupFooter()
        PlaceboApp.addServiceListener(serviceListener)
    }

    private fun activeRes(): Resources = localizedResources ?: resources

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val res = createConfigurationContext(newConfig).resources
        localizedResources = res
        val content = findViewById<View>(R.id.contentContainer)
        content.alpha = 0.92f
        applyLocalizedTexts(res)
        applyServiceState(PlaceboApp.currentService, res)
        refreshSisterCard(res)
        content.animate()
            .alpha(1f)
            .setDuration(110L)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    override fun onResume() {
        super.onResume()
        refreshSisterCard()
    }

    override fun onDestroy() {
        PlaceboApp.removeServiceListener(serviceListener)
        super.onDestroy()
    }

    private fun setupEdgeToEdge() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val isNight = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !isNight
            isAppearanceLightNavigationBars = !isNight
        }
    }

    private fun applySystemBarInsets() {
        val container = findViewById<View>(R.id.contentContainer)
        val initialLeft = container.paddingLeft
        val initialTop = container.paddingTop
        val initialRight = container.paddingRight
        val initialBottom = container.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(container) { view, windowInsets ->
            val bars = windowInsets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(
                left = initialLeft + bars.left,
                top = initialTop + bars.top,
                right = initialRight + bars.right,
                bottom = initialBottom + bars.bottom
            )
            windowInsets
        }
    }

    private fun setupLanguageSwitcher() {
        val badgeView = findViewById<TextView>(R.id.tvLanguageBadge)
        badgeView.setText(resolveCurrentLanguageBadgeRes())

        val btnLanguage = findViewById<View>(R.id.btnLanguage)
        btnLanguage.setOnClickListener {
            showLanguageDropdown(btnLanguage)
        }
    }

    private fun resolveCurrentLanguageTag(): String {
        val locales = AppCompatDelegate.getApplicationLocales()
        if (locales.isEmpty) return LANG_SYSTEM
        val tag = locales.toLanguageTags()
        return when {
            tag.startsWith("zh-TW", ignoreCase = true) ||
                tag.startsWith("zh-Hant", ignoreCase = true) -> LANG_ZH_TW
            tag.startsWith("zh-CN", ignoreCase = true) ||
                tag.startsWith("zh-Hans", ignoreCase = true) -> LANG_ZH_CN
            tag.startsWith("en", ignoreCase = true) -> LANG_EN
            else -> LANG_SYSTEM
        }
    }

    private fun resolveCurrentLanguageBadgeRes(): Int = when (resolveCurrentLanguageTag()) {
        LANG_ZH_TW -> R.string.language_badge_zh_tw
        LANG_ZH_CN -> R.string.language_badge_zh_cn
        LANG_EN -> R.string.language_badge_en
        else -> R.string.language_badge_system
    }

    private fun showLanguageDropdown(anchor: View) {
        val res = activeRes()
        val tags = arrayOf(LANG_SYSTEM, LANG_ZH_TW, LANG_ZH_CN, LANG_EN)
        val labels = arrayOf(
            res.getString(R.string.language_option_system),
            res.getString(R.string.language_option_zh_tw),
            res.getString(R.string.language_option_zh_cn),
            res.getString(R.string.language_option_en)
        )
        val currentTag = resolveCurrentLanguageTag()

        val density = resources.displayMetrics.density
        val contentView = LayoutInflater.from(this).inflate(R.layout.popup_language_menu, null)
        val card = contentView.findViewById<View>(R.id.cardLanguagePopup)
        val itemsContainer = contentView.findViewById<LinearLayout>(R.id.containerLanguageItems)

        val popupWindow = PopupWindow(
            contentView,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        ).apply {
            isOutsideTouchable = true
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            elevation = 0f
        }

        val activeBgColor = ContextCompat.getColor(this, R.color.brand_primary_container)
        val activeTextColor = ContextCompat.getColor(this, R.color.brand_primary)
        val normalTextColor = ContextCompat.getColor(this, R.color.text_primary)
        val itemRadius = 14f * density

        tags.forEachIndexed { index, tag ->
            val isSelected = tag == currentTag
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                val hPad = (12 * density).toInt()
                val vPad = (10 * density).toInt()
                setPadding(hPad, vPad, hPad, vPad)
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    if (index > 0) topMargin = (2 * density).toInt()
                }
                background = GradientDrawable().apply {
                    cornerRadius = itemRadius
                    setColor(if (isSelected) activeBgColor else Color.TRANSPARENT)
                }
                isClickable = true
                isFocusable = true
            }

            val labelView = TextView(this).apply {
                text = labels[index]
                textSize = 14f
                setTextColor(if (isSelected) activeTextColor else normalTextColor)
                setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            row.addView(labelView)

            if (isSelected) {
                val dot = View(this).apply {
                    val size = (7 * density).toInt()
                    layoutParams = LinearLayout.LayoutParams(size, size)
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(activeTextColor)
                    }
                }
                row.addView(dot)
            }

            row.setOnClickListener {
                popupWindow.dismiss()
                if (tag != currentTag) {
                    val targetLocales = if (tag == LANG_SYSTEM) {
                        LocaleListCompat.getEmptyLocaleList()
                    } else {
                        LocaleListCompat.forLanguageTags(tag)
                    }
                    AppCompatDelegate.setApplicationLocales(targetLocales)
                }
            }

            itemsContainer.addView(row)
        }

        contentView.measure(
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        val popupWidth = contentView.measuredWidth
        val shadowPad = (6 * density).toInt()
        val xOffset = anchor.width - popupWidth + shadowPad
        val yOffset = (2 * density).toInt()

        popupWindow.showAsDropDown(anchor, xOffset, yOffset)

        card.pivotX = card.measuredWidth.toFloat()
        card.pivotY = 0f
        card.scaleX = 0.92f
        card.scaleY = 0.85f
        card.alpha = 0f
        card.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(150L)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun setupInfoHints() {
        bindInfoHint(
            R.id.btnInfoBlockNetworkLocation,
            R.string.pref_block_network_location_title,
            R.string.pref_block_network_location_summary
        )
        bindInfoHint(
            R.id.btnInfoBlockGmsWifi,
            R.string.pref_block_gms_wifi_title,
            R.string.pref_block_gms_wifi_summary
        )
        bindInfoHint(
            R.id.btnInfoBlockGmsCell,
            R.string.pref_block_gms_cell_title,
            R.string.pref_block_gms_cell_summary
        )
        bindInfoHint(
            R.id.btnInfoBlockGmsBle,
            R.string.pref_block_gms_ble_title,
            R.string.pref_block_gms_ble_summary
        )
        bindInfoHint(
            R.id.btnInfoBlockLocationBypass,
            R.string.pref_block_location_bypass_title,
            R.string.pref_block_location_bypass_summary
        )
        bindInfoHint(
            R.id.btnInfoVerboseLogging,
            R.string.pref_verbose_logging_title,
            R.string.pref_verbose_logging_summary
        )
    }

    private fun bindInfoHint(buttonId: Int, titleRes: Int, summaryRes: Int) {
        val btn = findViewById<View>(buttonId)
        btn.setOnClickListener {
            showInfoHintPopup(btn, titleRes, summaryRes)
        }
    }

    private fun showInfoHintPopup(anchor: View, titleRes: Int, summaryRes: Int) {
        val res = activeRes()
        val density = resources.displayMetrics.density
        val screenWidth = resources.displayMetrics.widthPixels
        val screenHeight = resources.displayMetrics.heightPixels

        val contentView = LayoutInflater.from(this).inflate(R.layout.popup_info_hint, null)
        val card = contentView.findViewById<View>(R.id.cardInfoHintPopup)
        contentView.findViewById<TextView>(R.id.tvHintTitle).text = res.getString(titleRes)
        contentView.findViewById<TextView>(R.id.tvHintBody).text = res.getString(summaryRes)

        val popupWindow = PopupWindow(
            contentView,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        ).apply {
            isOutsideTouchable = true
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            elevation = 0f
        }

        contentView.measure(
            View.MeasureSpec.makeMeasureSpec(screenWidth, View.MeasureSpec.AT_MOST),
            View.MeasureSpec.makeMeasureSpec(screenHeight, View.MeasureSpec.AT_MOST)
        )
        val popupWidth = contentView.measuredWidth
        val popupHeight = contentView.measuredHeight

        val anchorLoc = IntArray(2)
        anchor.getLocationInWindow(anchorLoc)
        val anchorCenterX = anchorLoc[0] + anchor.width / 2
        val gap = (6 * density).toInt()
        val bottomSafeMargin = (28 * density).toInt()

        val x = ((screenWidth - popupWidth) / 2).coerceAtLeast(0)
        val fitsBelow = anchorLoc[1] + anchor.height + gap + popupHeight + bottomSafeMargin <= screenHeight
        val y = if (fitsBelow) {
            anchorLoc[1] + anchor.height + gap
        } else {
            (anchorLoc[1] - popupHeight - gap).coerceAtLeast((36 * density).toInt())
        }

        popupWindow.showAtLocation(window.decorView, Gravity.NO_GRAVITY, x, y)

        val shadowPad = 8f * density
        card.pivotX = (anchorCenterX - x - shadowPad).coerceIn(0f, card.measuredWidth.toFloat())
        card.pivotY = if (fitsBelow) 0f else card.measuredHeight.toFloat()
        card.scaleX = 0.92f
        card.scaleY = 0.88f
        card.alpha = 0f
        card.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(140L)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun setupSisterCard() {
        findViewById<View>(R.id.cardSisterAlibi).setOnClickListener {
            val launchIntent = packageManager.getLaunchIntentForPackage(SISTER_ALIBI_PACKAGE)
            if (launchIntent != null) {
                runCatching { startActivity(launchIntent) }
            } else {
                openExternalUrl(URL_SISTER_ALIBI)
            }
        }
        refreshSisterCard()
    }

    private fun refreshSisterCard(res: Resources = activeRes()) {
        val isInstalled = runCatching {
            packageManager.getLaunchIntentForPackage(SISTER_ALIBI_PACKAGE) != null
        }.getOrDefault(false)

        val pillBadge = findViewById<View>(R.id.pillSisterBadge)
        val dotBadge = findViewById<View>(R.id.dotSisterBadge)
        val tvBadge = findViewById<TextView>(R.id.tvSisterBadge)
        val tvSummary = findViewById<TextView>(R.id.tvSisterSummary)
        val tvAction = findViewById<TextView>(R.id.tvSisterAction)

        if (isInstalled) {
            tvBadge.text = res.getString(R.string.sister_alibi_badge_installed)
            tvSummary.text = res.getString(R.string.sister_alibi_summary_installed)
            tvAction.text = res.getString(R.string.sister_alibi_action_open)
            pillBadge.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.companion_ok_bg))
            dotBadge.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.companion_ok_dot))
            tvBadge.setTextColor(ContextCompat.getColor(this, R.color.companion_ok_text))
            tvAction.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.companion_ok_bg))
            tvAction.setTextColor(ContextCompat.getColor(this, R.color.companion_ok_text))
        } else {
            tvBadge.text = res.getString(R.string.sister_alibi_badge_recommended)
            tvSummary.text = res.getString(R.string.sister_alibi_summary_install)
            tvAction.text = res.getString(R.string.sister_alibi_action_get)
            pillBadge.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.companion_rec_bg))
            dotBadge.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.companion_rec_fg))
            tvBadge.setTextColor(ContextCompat.getColor(this, R.color.companion_rec_fg))
            tvAction.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(this, R.color.companion_rec_bg))
            tvAction.setTextColor(ContextCompat.getColor(this, R.color.companion_rec_fg))
        }
    }

    private fun applyLocalizedTexts(res: Resources) {
        findViewById<TextView>(R.id.tvAppSubtitle).text = res.getString(R.string.app_subtitle)
        findViewById<View>(R.id.btnLanguage).contentDescription = res.getString(R.string.language_button_desc)
        findViewById<TextView>(R.id.tvLanguageBadge).text = res.getString(resolveCurrentLanguageBadgeRes())

        findViewById<TextView>(R.id.tvSectionProtection).text = res.getString(R.string.section_protection)
        findViewById<TextView>(R.id.tvTitleBlockNetworkLocation).text = res.getString(R.string.pref_block_network_location_title)
        findViewById<TextView>(R.id.tvTitleBlockGmsWifi).text = res.getString(R.string.pref_block_gms_wifi_title)
        findViewById<TextView>(R.id.tvTitleBlockGmsCell).text = res.getString(R.string.pref_block_gms_cell_title)
        findViewById<TextView>(R.id.tvTitleBlockGmsBle).text = res.getString(R.string.pref_block_gms_ble_title)
        findViewById<TextView>(R.id.tvTitleBlockLocationBypass).text = res.getString(R.string.pref_block_location_bypass_title)

        findViewById<TextView>(R.id.tvSectionDiagnostics).text = res.getString(R.string.section_diagnostics)
        findViewById<TextView>(R.id.tvTitleVerboseLogging).text = res.getString(R.string.pref_verbose_logging_title)

        val infoDesc = res.getString(R.string.info_hint_desc)
        listOf(
            R.id.btnInfoStatus,
            R.id.btnInfoBlockNetworkLocation,
            R.id.btnInfoBlockGmsWifi,
            R.id.btnInfoBlockGmsCell,
            R.id.btnInfoBlockGmsBle,
            R.id.btnInfoBlockLocationBypass,
            R.id.btnInfoVerboseLogging
        ).forEach { id -> findViewById<View>(id).contentDescription = infoDesc }

        findViewById<TextView>(R.id.tvSectionScopeHint).text = res.getString(R.string.section_scope_hint)
        findViewById<TextView>(R.id.tvScopeGroupRequired).text = res.getString(R.string.scope_group_required)
        findViewById<TextView>(R.id.tvScopeGroupRecommended).text = res.getString(R.string.scope_group_recommended)
        findViewById<Chip>(R.id.chipScopeSystem).text = res.getString(R.string.scope_chip_system)
        findViewById<Chip>(R.id.chipScopeGms).text = res.getString(R.string.scope_chip_gms)
        findViewById<Chip>(R.id.chipScopeGsf).text = res.getString(R.string.scope_chip_gsf)
        findViewById<Chip>(R.id.chipScopePhone).text = res.getString(R.string.scope_chip_phone)
        findViewById<Chip>(R.id.chipScopeBluetooth).text = res.getString(R.string.scope_chip_bluetooth)

        findViewById<TextView>(R.id.tvSectionCompanion).text = res.getString(R.string.section_companion)

        findViewById<View>(R.id.btnGithubRepo).contentDescription = res.getString(R.string.footer_github_desc)
        findViewById<TextView>(R.id.tvFooterGithub).text = res.getString(R.string.footer_github_label)
        findViewById<TextView>(R.id.tvFooterVersion).text =
            res.getString(R.string.footer_version_format, BuildConfig.VERSION_NAME)
        findViewById<View>(R.id.btnAuthorProfile).contentDescription = res.getString(R.string.footer_author_desc)
        findViewById<TextView>(R.id.tvFooterAuthor).text = res.getString(R.string.footer_author_label)
    }

    private fun setupFooter() {
        findViewById<TextView>(R.id.tvFooterVersion).text =
            getString(R.string.footer_version_format, BuildConfig.VERSION_NAME)

        findViewById<View>(R.id.btnGithubRepo).setOnClickListener {
            openExternalUrl(URL_GITHUB_REPO)
        }
        findViewById<View>(R.id.btnAuthorProfile).setOnClickListener {
            openExternalUrl(URL_AUTHOR_PROFILE)
        }
    }

    private fun openExternalUrl(url: String) {
        runCatching {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    private fun applyServiceState(service: XposedService?, res: Resources = activeRes()) {
        val card = findViewById<MaterialCardView>(R.id.cardStatus)
        val heroContent = findViewById<View>(R.id.heroContent)
        val iconContainer = findViewById<FrameLayout>(R.id.statusIconContainer)
        val iconView = findViewById<ImageView>(R.id.ivStatusIcon)
        val title = findViewById<TextView>(R.id.tvStatusTitle)
        val pill = findViewById<TextView>(R.id.tvStatusPill)
        val detail = findViewById<TextView>(R.id.tvStatusDetail)

        if (service != null) {
            val frameworkInfo = runCatching {
                "${service.frameworkName} ${service.frameworkVersion} · API ${service.apiVersion}"
            }.getOrDefault("Modern Xposed · API 101+")

            card.strokeColor = ContextCompat.getColor(this, R.color.status_active_stroke)
            heroContent.setBackgroundResource(R.drawable.bg_hero_active)
            iconContainer.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.status_active_icon_bg)
            )
            iconView.setImageResource(R.drawable.ic_shield_check)
            iconView.imageTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.status_active_icon_tint)
            )

            title.text = res.getString(R.string.status_active)
            title.setTextColor(ContextCompat.getColor(this, R.color.status_active_title))

            pill.text = frameworkInfo
            pill.setTextColor(ContextCompat.getColor(this, R.color.status_active_pill_text))
            pill.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.status_active_pill_bg)
            )

            detail.visibility = View.GONE
            findViewById<View>(R.id.btnInfoStatus).apply {
                visibility = View.VISIBLE
                contentDescription = res.getString(R.string.info_hint_desc)
            }
            bindInfoHint(R.id.btnInfoStatus, R.string.status_active, R.string.status_active_detail)

            remotePrefs = runCatching {
                service.getRemotePreferences(ModuleConfig.PREFS_NAME)
            }.onFailure {
                Toast.makeText(this, res.getString(R.string.prefs_error_world_readable), Toast.LENGTH_LONG).show()
            }.getOrNull()
        } else {
            card.strokeColor = ContextCompat.getColor(this, R.color.status_inactive_stroke)
            heroContent.setBackgroundResource(R.drawable.bg_hero_inactive)
            iconContainer.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.status_inactive_icon_bg)
            )
            iconView.setImageResource(R.drawable.ic_shield_alert)
            iconView.imageTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.status_inactive_icon_tint)
            )

            title.text = res.getString(R.string.status_inactive)
            title.setTextColor(ContextCompat.getColor(this, R.color.status_inactive_title))

            pill.text = res.getString(R.string.status_pill_inactive)
            pill.setTextColor(ContextCompat.getColor(this, R.color.status_inactive_pill_text))
            pill.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(this, R.color.status_inactive_pill_bg)
            )

            findViewById<View>(R.id.btnInfoStatus).visibility = View.GONE
            detail.visibility = View.VISIBLE
            detail.text = res.getString(R.string.status_inactive_detail)
            detail.setTextColor(ContextCompat.getColor(this, R.color.status_inactive_detail))

            remotePrefs = null
        }

        bindAllSwitches()
    }

    private fun bindAllSwitches() {
        bindSwitch(
            R.id.rowBlockNetworkLocation,
            R.id.switchBlockNetworkLocation,
            ModuleConfig.KEY_BLOCK_NETWORK_LOCATION,
            ModuleConfig.DEFAULT_BLOCK_NETWORK_LOCATION
        )
        bindSwitch(
            R.id.rowBlockGmsWifi,
            R.id.switchBlockGmsWifi,
            ModuleConfig.KEY_BLOCK_GMS_WIFI,
            ModuleConfig.DEFAULT_BLOCK_GMS_WIFI
        )
        bindSwitch(
            R.id.rowBlockGmsCell,
            R.id.switchBlockGmsCell,
            ModuleConfig.KEY_BLOCK_GMS_CELL,
            ModuleConfig.DEFAULT_BLOCK_GMS_CELL
        )
        bindSwitch(
            R.id.rowBlockGmsBle,
            R.id.switchBlockGmsBle,
            ModuleConfig.KEY_BLOCK_GMS_BLE,
            ModuleConfig.DEFAULT_BLOCK_GMS_BLE
        )
        bindSwitch(
            R.id.rowBlockLocationBypass,
            R.id.switchBlockLocationBypass,
            ModuleConfig.KEY_BLOCK_LOCATION_BYPASS,
            ModuleConfig.DEFAULT_BLOCK_LOCATION_BYPASS
        )
        bindSwitch(
            R.id.rowVerboseLogging,
            R.id.switchVerboseLogging,
            ModuleConfig.KEY_VERBOSE_LOGGING,
            ModuleConfig.DEFAULT_VERBOSE_LOGGING
        )
    }

    private fun bindSwitch(rowId: Int, switchId: Int, key: String, defaultValue: Boolean) {
        val row = findViewById<View>(rowId)
        val sw = findViewById<MaterialSwitch>(switchId)
        sw.setOnCheckedChangeListener(null)

        val prefs = remotePrefs
        if (prefs == null) {
            sw.isChecked = defaultValue
            sw.isEnabled = false
            row.isEnabled = false
            row.alpha = 0.88f
            row.setOnClickListener(null)
            return
        }

        sw.isEnabled = true
        row.isEnabled = true
        row.alpha = 1f
        sw.isChecked = runCatching { prefs.getBoolean(key, defaultValue) }.getOrDefault(defaultValue)
        sw.setOnCheckedChangeListener { _, isChecked ->
            runCatching { prefs.edit().putBoolean(key, isChecked).apply() }
        }
        row.setOnClickListener {
            sw.toggle()
        }
    }

    companion object {
        private const val LANG_SYSTEM = ""
        private const val LANG_ZH_TW = "zh-TW"
        private const val LANG_ZH_CN = "zh-CN"
        private const val LANG_EN = "en"
        private const val URL_GITHUB_REPO = "https://github.com/kizaki-R/Placebo-Location-Accuracy"
        private const val URL_AUTHOR_PROFILE = "https://github.com/kizaki-R"
        private const val SISTER_ALIBI_PACKAGE = "com.kizakiworks.alibimocklocation"
        private const val URL_SISTER_ALIBI = "https://github.com/kizaki-R/Alibi-Mock-Location"
    }
}
