package com.fmsstech.fmssgames.games.junglequest.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.fmsstech.fmssgames.core.designsystem.theme.FMSSRadius
import com.fmsstech.fmssgames.core.designsystem.theme.Neutral0

private val HUD_BUTTON_SIZE = 52.dp
private val HUD_BUTTON_ICON_SIZE = 26.dp

// A saturated emerald chip instead of a near-white one — the white pill read
// as pale/washed-out against the colorful forest scene even with a colored
// icon on it; a solid, vivid container carries its own color instead of
// leaning on the icon alone.
private val JungleHudPillColor = Color(0xFF14B892)

// White reads cleanly on the vivid emerald container.
private val JungleHudIconColor = Neutral0

/**
 * Fully round, floating icon button for HUD affordances (settings, hint)
 * sitting directly on top of the busy forest photo — a heavier and more
 * opaque container than a generic toolbar icon button, so it stays clearly
 * legible over any background art.
 */
@Composable
fun JungleHudIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    containerColor: Color = JungleHudPillColor,
    iconTint: Color = JungleHudIconColor
) {
    Box(
        modifier = modifier
            .size(HUD_BUTTON_SIZE)
            .background(color = containerColor, shape = FMSSRadius.pill)
            .clickable(onClickLabel = contentDescription, role = Role.Button, onClick = onClick)
            .semantics { this.contentDescription = contentDescription; role = Role.Button },
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(HUD_BUTTON_ICON_SIZE))
    }
}
