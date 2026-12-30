package com.planto.ui.screens.settingsScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.StarRate
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.planto.R
import com.planto.ui.components.scaffoldItems.CustomTopBar
import com.planto.ui.theme.PlantoTheme

enum class SettingsAction {
    Language,
    Theme,
    Rate,
    ContactUs,
    FontSize,
    DefaultValues,
    BackupAndRestore,
    ClearAllData,
    ResetAllSettings,
    CalendarType
}

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    onAction: (SettingsAction) -> Unit = {}
) {
    var showCompletedTasks by rememberSaveable { mutableStateOf(true) }
    var starredTasksFirst by rememberSaveable { mutableStateOf(false) }
    var confirmBeforeDeleting by rememberSaveable { mutableStateOf(true) }
    var hapticFeedback by rememberSaveable { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(2.dp))
            }
            item {
                SettingsSection(title = "Appearance") {
                    SettingsItem(
                        icon = Icons.Outlined.Language,
                        title = "Language",
                        subtitle = "Choose your preferred language",
                        onClick = { onAction(SettingsAction.Language) }
                    )

                    SettingsItem(
                        icon = Icons.Outlined.DarkMode,
                        title = "Theme",
                        subtitle = "Light, Dark or System default",
                        onClick = { onAction(SettingsAction.Theme) }
                    )

                    SettingsItem(
                        icon = Icons.Outlined.TextFields,
                        title = "Font Size",
                        subtitle = "Adjust the text size",
                        onClick = { onAction(SettingsAction.FontSize) }
                    )

                    SettingsItem(
                        icon = Icons.Outlined.CalendarMonth,
                        title = "Calendar Type",
                        subtitle = "Jalali or Gregorian",
                        onClick = { onAction(SettingsAction.CalendarType) }
                    )
                }
            }

            item {
                SettingsSection(title = "Task List") {
                    SettingsToggleItem(
                        icon = Icons.Outlined.CheckCircleOutline,
                        title = "Show Completed Tasks",
                        subtitle = "Display completed tasks in your lists",
                        checked = showCompletedTasks,
                        onCheckedChange = { showCompletedTasks = it }
                    )

                    SettingsToggleItem(
                        icon = Icons.Outlined.StarRate,
                        title = "Starred Tasks First",
                        subtitle = "Show starred tasks before other tasks",
                        checked = starredTasksFirst,
                        onCheckedChange = { starredTasksFirst = it }
                    )
                }
            }

            item {
                SettingsSection(title = "Task Behavior") {
                    SettingsItem(
                        icon = Icons.Outlined.Tune,
                        title = "Default Values",
                        subtitle = "Set default date and category for new tasks",
                        onClick = { onAction(SettingsAction.DefaultValues) }
                    )

                    SettingsToggleItem(
                        icon = Icons.Outlined.DeleteForever,
                        title = "Confirm Before Deleting",
                        subtitle = "Ask for confirmation before deleting tasks",
                        checked = confirmBeforeDeleting,
                        onCheckedChange = { confirmBeforeDeleting = it },
                        iconTint = MaterialTheme.colorScheme.error
                    )

                    SettingsToggleItem(
                        icon = Icons.Outlined.Vibration,
                        title = "Haptic Feedback",
                        subtitle = "Enable vibration for interactions",
                        checked = hapticFeedback,
                        onCheckedChange = { hapticFeedback = it }
                    )
                }
            }

            item {
                SettingsSection(title = "Support") {
                    SettingsItem(
                        icon = Icons.Outlined.StarRate,
                        title = "Rate Planto",
                        subtitle = "Rate the app and share your feedback",
                        onClick = { onAction(SettingsAction.Rate) }
                    )

                    SettingsItem(
                        icon = Icons.Outlined.MailOutline,
                        title = "Contact Us",
                        subtitle = "Get in touch with our team",
                        onClick = { onAction(SettingsAction.ContactUs) }
                    )
                }
            }

            item {
                SettingsSection(title = "Data Management") {
                    SettingsItem(
                        icon = Icons.Outlined.Backup,
                        title = "Backup & Restore",
                        subtitle = "Back up or restore your tasks and categories",
                        onClick = { onAction(SettingsAction.BackupAndRestore) }
                    )

                    SettingsItem(
                        icon = Icons.Outlined.DeleteForever,
                        title = "Clear All Data",
                        subtitle = "Delete all tasks and categories",
                        onClick = { onAction(SettingsAction.ClearAllData) },
                        iconTint = MaterialTheme.colorScheme.error
                    )
                }
            }

            item {
                SettingsSection(title = "General") {
                    SettingsItem(
                        icon = Icons.Outlined.RestartAlt,
                        title = "Reset All Settings",
                        subtitle = "Restore all settings to their default values",
                        onClick = { onAction(SettingsAction.ResetAllSettings) },
                        iconTint = MaterialTheme.colorScheme.error
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 4.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.background
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 3.dp,
                pressedElevation = 1.dp
            )
        ) {
            Column(
                content = content
            )
        }
    }
}

@Composable
private fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(24.dp)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsToggleItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    iconTint: Color = MaterialTheme.colorScheme.primary
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                onCheckedChange(!checked)
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(24.dp)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    PlantoTheme {
        SettingsScreen()
    }
}