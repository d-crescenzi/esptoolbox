package com.crescenzi.esptoolbox.presentation.cross_promo

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.dropUnlessResumed
import com.crescenzi.esptoolbox.R
import com.crescenzi.esptoolbox.presentation.main_shell.CrossPromoPage
import com.crescenzi.esptoolbox.presentation.main_shell.LocalNavController
import com.crescenzi.esptoolbox.presentation.widget.AppIconButton

@Composable
fun CrossPromoEntryButton() {
    val navController = LocalNavController.current
    val openPromo = dropUnlessResumed {
        navController.navigate(CrossPromoPage()) { launchSingleTop = true }
    }
    AppIconButton(
        icon = Icons.Rounded.Info,
        description = stringResource(R.string.btn_about),
        onTap = openPromo,
    )
}
