package com.francesco.trackthat.caratteristiche.impostazioni.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.navigation.NavController
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.francesco.trackthat.R
import com.francesco.trackthat.caratteristiche.autenticazione.data.viewModel.ViewModelUtente
import com.francesco.trackthat.caratteristiche.impostazioni.data.viewModel.ViewModelImpostazioni
import com.francesco.trackthat.navigation.Schermate

/**
 * Settings screen that displays app configuration options
 * Includes profile management, appearance settings, and account actions
 * @param viewModelUtente ViewModel for user-related actions
 * @param viewModelImpostazioni ViewModel for app settings
 * @param navController Navigation controller for screen navigation
 * @param onLogout Callback when user logs out
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImpostazioniScreen(
    viewModelUtente: ViewModelUtente,
    viewModelImpostazioni: ViewModelImpostazioni,
    navController: NavController,
    onLogout: () -> Unit
) {
    val uiState = viewModelImpostazioni.uiState.collectAsState().value

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text(stringResource(R.string.settings)) }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            // Gruppo Account
            SettingsCard {
                SettingNavigationItem(
                    icon = Icons.Default.Person,
                    text = stringResource(R.string.edit_profile),
                    iconColor = MaterialTheme.colorScheme.primary,
                    onClick = { navController.navigate(Schermate.ModificaProfilo.route) }
                )
                SettingNavigationItem(
                    icon = Icons.Default.List,
                    text = stringResource(R.string.manage_categories),
                    iconColor = MaterialTheme.colorScheme.secondary,
                    onClick = { navController.navigate(Schermate.GestioneCategorie.route) }
                )
            }

            Spacer(Modifier.height(16.dp))

            // Gruppo Aspetto
            SettingsCard {
                SettingNavigationItem(
                    icon = Icons.Default.Language,
                    text = stringResource(R.string.language),
                    iconColor = MaterialTheme.colorScheme.tertiary,
                    onClick = { navController.navigate(Schermate.Lingua.route) }
                )
                SettingSwitchItem(
                    icon = Icons.Default.DarkMode,
                    text = stringResource(R.string.dark_theme),
                    iconColor = MaterialTheme.colorScheme.primary,
                    checked = uiState.darkTheme,
                    onCheckedChange = { viewModelImpostazioni.toggleDarkTheme(it) }
                )
                SettingSwitchItem(
                    icon = Icons.Default.Notifications,
                    text = stringResource(R.string.notifications),
                    iconColor = MaterialTheme.colorScheme.secondary,
                    checked = uiState.notifiche,
                    onCheckedChange = { viewModelImpostazioni.toggleNotifiche(it) }
                )
            }

            Spacer(Modifier.height(16.dp))

            // Gruppo Supporto e info
            SettingsCard {
                SettingNavigationItem(
                    icon = Icons.Default.Email,
                    text = stringResource(R.string.contact_support),
                    iconColor = MaterialTheme.colorScheme.primary,
                    onClick = { navController.navigate(Schermate.Supporto.route) }
                )
                SettingNavigationItem(
                    icon = Icons.Default.Info,
                    text = stringResource(R.string.app_info),
                    iconColor = MaterialTheme.colorScheme.secondary,
                    onClick = { navController.navigate(Schermate.InfoApp.route) }
                )
            }

            Spacer(Modifier.height(28.dp))

            // Gruppo azioni pericolose
            SettingsCardDanger {
                SettingNavigationItem(
                    icon = Icons.Default.ExitToApp,
                    text = stringResource(R.string.logout),
                    iconColor = MaterialTheme.colorScheme.error,
                    onClick = {
                        viewModelUtente.signOut()
                        onLogout()
                    },
                    highlight = true
                )
                SettingNavigationItem(
                    icon = Icons.Default.Delete,
                    text = stringResource(R.string.delete_account),
                    iconColor = MaterialTheme.colorScheme.error,
                    onClick = { navController.navigate(Schermate.EliminaAccount.route) },
                    highlight = true
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

/**
 * Card component for grouping settings items
 * @param content Composable content to display inside the card
 */
@Composable
private fun SettingsCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.padding(vertical = 2.dp)) { content() }
    }
}

/**
 * Danger-themed card for critical actions like logout and account deletion
 * @param content Composable content to display inside the danger card
 */
@Composable
private fun SettingsCardDanger(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(vertical = 2.dp)) { content() }
    }
}

/**
 * Settings item that navigates to another screen when clicked
 * @param icon Icon to display for the setting
 * @param text Display text for the setting
 * @param iconColor Color for the icon background
 * @param onClick Callback when the item is clicked
 * @param highlight Whether to highlight the item (for dangerous actions)
 */
@Composable
private fun SettingNavigationItem(
    icon: ImageVector,
    text: String,
    iconColor: Color,
    onClick: () -> Unit,
    highlight: Boolean = false
) {
    ListItem(
        headlineContent = {
            Text(
                text,
                color = if (highlight) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
        },
        leadingContent = {
            IconWithBg(icon = icon, bgColor = iconColor.copy(alpha = 0.13f), iconColor = iconColor)
        },
        trailingContent = { Icon(Icons.Default.KeyboardArrowRight, contentDescription = null) },
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    )
    Divider(thickness = 0.4.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
}

/**
 * Settings item with a toggle switch for boolean preferences
 * @param icon Icon to display for the setting
 * @param text Display text for the setting
 * @param iconColor Color for the icon background
 * @param checked Current state of the switch
 * @param onCheckedChange Callback when switch state changes
 */
@Composable
private fun SettingSwitchItem(
    icon: ImageVector,
    text: String,
    iconColor: Color,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    ListItem(
        headlineContent = { Text(text) },
        leadingContent = { IconWithBg(icon = icon, bgColor = iconColor.copy(alpha = 0.13f), iconColor = iconColor) },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        },
        modifier = Modifier.fillMaxWidth()
    )
    Divider(thickness = 0.4.dp, color = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f))
}

/**
 * Icon component with circular background for settings items
 * @param icon The icon to display
 * @param bgColor Background color of the circular container
 * @param iconColor Tint color of the icon
 */
@Composable
private fun IconWithBg(
    icon: ImageVector,
    bgColor: Color,
    iconColor: Color,
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .background(bgColor, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(22.dp)
        )
    }
}