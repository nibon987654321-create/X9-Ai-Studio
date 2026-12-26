package x9.phantom.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.OfflineBolt
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import x9.phantom.R
import x9.phantom.data.repository.AnimationIntensity
import x9.phantom.data.repository.AppSettings
import x9.phantom.ui.components.GlassPanel
import x9.phantom.ui.theme.JetBrainsMonoFontFamily
import x9.phantom.ui.theme.OrbitronFontFamily
import x9.phantom.ui.theme.SpaceGroteskFontFamily
import x9.phantom.ui.theme.X9Theme

@Composable
fun SettingsScreen(
    settings: AppSettings,
    historyCount: Int,
    onBack: () -> Unit,
    onDarkThemeChanged: (Boolean) -> Unit,
    onHapticsChanged: (Boolean) -> Unit,
    onSoundChanged: (Boolean) -> Unit,
    onAnimationIntensityChanged: (AnimationIntensity) -> Unit,
    onFloatingParticlesChanged: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val colors = X9Theme.colors
    var showClearDialog by remember { mutableStateOf(false) }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = colors.glassFillElevated,
            titleContentColor = colors.textPrimary,
            textContentColor = colors.textSecondary,
            title = {
                Text(
                    text = stringResource(R.string.dialog_clear_history_title),
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.dialog_clear_history_message),
                    fontFamily = SpaceGroteskFontFamily
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearHistory()
                    },
                    modifier = Modifier.testTag("settings_confirm_clear_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_clear),
                        color = colors.accentDanger,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        color = colors.textSecondary
                    )
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = colors.textPrimary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.title_settings),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = OrbitronFontFamily,
                        fontSize = 17.sp,
                        color = colors.textPrimary
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Appearance Section
                SectionHeader(title = stringResource(R.string.section_appearance))
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    accentGlow = colors.accentCyan
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemeOptionChip(
                            label = stringResource(R.string.setting_dark_theme),
                            subtitle = stringResource(R.string.setting_dark_theme_desc),
                            icon = Icons.Outlined.DarkMode,
                            selected = settings.isDarkTheme,
                            testTag = "theme_dark_option",
                            modifier = Modifier.weight(1f),
                            onClick = { onDarkThemeChanged(true) }
                        )
                        ThemeOptionChip(
                            label = stringResource(R.string.setting_light_theme),
                            subtitle = stringResource(R.string.setting_light_theme_desc),
                            icon = Icons.Outlined.LightMode,
                            selected = !settings.isDarkTheme,
                            testTag = "theme_light_option",
                            modifier = Modifier.weight(1f),
                            onClick = { onDarkThemeChanged(false) }
                        )
                    }
                }

                // Feedback & Audio
                SectionHeader(title = stringResource(R.string.section_feedback))
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    accentGlow = colors.accentPurple
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsToggleRow(
                            icon = Icons.Outlined.Vibration,
                            iconTint = colors.accentCyan,
                            title = stringResource(R.string.setting_haptics),
                            subtitle = stringResource(R.string.setting_haptics_desc),
                            checked = settings.hapticsEnabled,
                            testTag = "switch_haptics",
                            onCheckedChange = onHapticsChanged
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp)
                                .height(1.dp)
                                .background(colors.glassBorderSubtle)
                        )
                        SettingsToggleRow(
                            icon = Icons.Outlined.VolumeUp,
                            iconTint = colors.accentPurple,
                            title = stringResource(R.string.setting_sound),
                            subtitle = stringResource(R.string.setting_sound_desc),
                            checked = settings.soundEnabled,
                            testTag = "switch_sound",
                            onCheckedChange = onSoundChanged
                        )
                    }
                }

                // Motion & Performance
                SectionHeader(title = stringResource(R.string.section_performance))
                GlassPanel(
                    modifier = Modifier.fillMaxWidth(),
                    accentGlow = colors.accentBlue
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Speed,
                                contentDescription = null,
                                tint = colors.accentBlue,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.setting_animation_intensity),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                                Text(
                                    text = when (settings.animationIntensity) {
                                        AnimationIntensity.HIGH -> stringResource(R.string.intensity_high_desc)
                                        AnimationIntensity.BALANCED -> stringResource(R.string.intensity_balanced_desc)
                                        AnimationIntensity.LOW -> stringResource(R.string.intensity_low_desc)
                                    },
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = colors.textSecondary,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IntensityPill(
                                label = stringResource(R.string.intensity_high),
                                selected = settings.animationIntensity == AnimationIntensity.HIGH,
                                testTag = "intensity_high",
                                modifier = Modifier.weight(1f),
                                onClick = { onAnimationIntensityChanged(AnimationIntensity.HIGH) }
                            )
                            IntensityPill(
                                label = stringResource(R.string.intensity_balanced),
                                selected = settings.animationIntensity == AnimationIntensity.BALANCED,
                                testTag = "intensity_balanced",
                                modifier = Modifier.weight(1f),
                                onClick = { onAnimationIntensityChanged(AnimationIntensity.BALANCED) }
                            )
                            IntensityPill(
                                label = stringResource(R.string.intensity_low),
                                selected = settings.animationIntensity == AnimationIntensity.LOW,
                                testTag = "intensity_low",
                                modifier = Modifier.weight(1f),
                                onClick = { onAnimationIntensityChanged(AnimationIntensity.LOW) }
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp)
                                .height(1.dp)
                                .background(colors.glassBorderSubtle)
                        )
                        SettingsToggleRow(
                            icon = Icons.Outlined.AutoAwesome,
                            iconTint = colors.accentCyan,
                            title = stringResource(R.string.setting_floating_particles),
                            subtitle = stringResource(R.string.setting_floating_particles_desc),
                            checked = settings.floatingParticlesEnabled,
                            testTag = "switch_particles",
                            onCheckedChange = onFloatingParticlesChanged
                        )
                    }
                }

                // Storage Section
                SectionHeader(title = stringResource(R.string.section_data))
                GlassPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .clickable(enabled = historyCount > 0) { showClearDialog = true }
                        .testTag("settings_clear_history_card"),
                    accentGlow = colors.accentDanger
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteSweep,
                                contentDescription = null,
                                tint = if (historyCount > 0) colors.accentDanger else colors.textTertiary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.setting_clear_history_title),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = if (historyCount > 0) colors.textPrimary else colors.textTertiary
                                    )
                                )
                                Text(
                                    text = stringResource(R.string.setting_clear_history_desc),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = colors.textSecondary,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.accentDanger.copy(alpha = 0.14f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "$historyCount",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.accentDanger
                            )
                        }
                    }
                }

                // About Section
                SectionHeader(title = stringResource(R.string.section_about))
                GlassPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("about_section_card"),
                    accentGlow = colors.accentCyan
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.x9_calc_icon_1798313096207),
                            contentDescription = stringResource(R.string.cd_app_logo),
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .border(
                                    width = 1.dp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(colors.accentCyan, colors.accentPurple)
                                    ),
                                    shape = RoundedCornerShape(20.dp)
                                )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = OrbitronFontFamily,
                                fontSize = 20.sp,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(colors.accentCyan, colors.accentPurple)
                                )
                            )
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            colors.accentCyan.copy(alpha = 0.16f),
                                            colors.accentPurple.copy(alpha = 0.16f)
                                        )
                                    )
                                )
                                .border(
                                    width = 1.dp,
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            colors.accentCyan.copy(alpha = 0.55f),
                                            colors.accentPurple.copy(alpha = 0.55f)
                                        )
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Developer: ${stringResource(R.string.developer_name)}",
                                fontFamily = OrbitronFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.sp,
                                color = colors.textPrimary,
                                modifier = Modifier.testTag("about_developer_credit")
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = stringResource(R.string.about_tagline),
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = colors.textSecondary,
                                fontSize = 13.sp
                            ),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            InfoChip(
                                label = "PACKAGE",
                                value = stringResource(R.string.package_label),
                                modifier = Modifier.weight(1f)
                            )
                            InfoChip(
                                label = "VERSION",
                                value = stringResource(R.string.version_label).removePrefix("Version "),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.accentSuccess.copy(alpha = 0.14f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.OfflineBolt,
                                contentDescription = null,
                                tint = colors.accentSuccess,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.about_offline_badge),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.accentSuccess
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.6.sp,
        color = X9Theme.colors.accentCyan,
        modifier = Modifier.padding(start = 6.dp, top = 4.dp)
    )
}

@Composable
private fun ThemeOptionChip(
    label: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = X9Theme.colors
    val bg by animateColorAsState(
        targetValue = if (selected) {
            colors.accentCyan.copy(alpha = if (colors.isDark) 0.20f else 0.14f)
        } else {
            Color.Transparent
        },
        animationSpec = tween(260),
        label = "themeChipBg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) colors.accentCyan else colors.glassBorderSubtle,
        animationSpec = tween(260),
        label = "themeChipBorder"
    )

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .border(width = 1.2.dp, color = border, shape = RoundedCornerShape(18.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .testTag(testTag)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) colors.accentCyan else colors.textSecondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = if (selected) colors.textPrimary else colors.textSecondary
        )
        Text(
            text = subtitle,
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 10.sp,
            color = colors.textTertiary,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = X9Theme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = colors.textPrimary
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = colors.bgTop,
                checkedTrackColor = colors.accentCyan,
                uncheckedThumbColor = colors.textSecondary,
                uncheckedTrackColor = colors.glassBorderSubtle
            )
        )
    }
}

@Composable
private fun IntensityPill(
    label: String,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = X9Theme.colors
    val bg by animateColorAsState(
        targetValue = if (selected) colors.accentBlue else Color.Transparent,
        animationSpec = tween(220),
        label = "intensityBg"
    )
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .border(
                width = 1.dp,
                color = if (selected) colors.accentCyan else colors.glassBorderSubtle,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(role = Role.RadioButton, onClick = onClick)
            .testTag(testTag)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else colors.textSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun InfoChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = X9Theme.colors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(colors.bgTop.copy(alpha = if (colors.isDark) 0.45f else 0.55f))
            .border(1.dp, colors.glassBorderSubtle, RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            letterSpacing = 1.2.sp,
            color = colors.textTertiary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )
    }
}
