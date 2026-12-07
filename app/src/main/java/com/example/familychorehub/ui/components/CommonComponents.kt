package com.example.familychorehub.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.familychorehub.theme.*
import com.example.familychorehub.ui.AppSpace
import com.example.familychorehub.ui.AppTab

@Composable
fun HearthTopBar(
    subtitle: String,
    title: String,
    modifier: Modifier = Modifier,
    showBack: Boolean = false,
    onBackClick: () -> Unit = {},
    avatarInitial: String = "S",
    onNotificationsClick: (() -> Unit)? = null,
    onAvatarClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showBack) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = HearthOnBackground
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            } else {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(HearthPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Hearth Logo",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
            }
            Column {
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = HearthSecondary,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = title,
                    fontSize = 18.sp,
                    color = HearthOnBackground,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(HearthSurfaceContainer)
                    .clickable(enabled = onNotificationsClick != null) { onNotificationsClick?.invoke() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    tint = HearthOnSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                // Red badge dot
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 8.dp, end = 8.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE53935))
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // User Avatar
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(HearthTertiaryContainer)
                    .border(1.5.dp, HearthOutlineVariant, CircleShape)
                    .clickable(enabled = onAvatarClick != null) { onAvatarClick?.invoke() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = avatarInitial,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = HearthTertiary
                )
            }
        }
    }
}

@Composable
fun DennisSpaceSwitcher(
    activeSpace: AppSpace,
    onSpaceSelected: (AppSpace) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(HearthBackground)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "D.E.N.N.I.S.",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = HearthOnBackground,
                letterSpacing = 0.8.sp
            )
            Text(
                text = if (activeSpace == AppSpace.SANCTUM) "Sanctum • Sovereign Floor" else "Hearth • Family & Meals",
                fontSize = 11.sp,
                color = HearthSecondary
            )
        }

        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(HearthSurfaceContainer)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SpacePillButton(
                label = "Sanctum",
                selected = activeSpace == AppSpace.SANCTUM,
                onClick = { onSpaceSelected(AppSpace.SANCTUM) }
            )
            SpacePillButton(
                label = "Hearth",
                selected = activeSpace == AppSpace.HEARTH,
                onClick = { onSpaceSelected(AppSpace.HEARTH) }
            )
        }
    }
}

@Composable
private fun SpacePillButton(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(13.dp))
            .background(if (selected) HearthPrimary else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else HearthOnSurfaceVariant
        )
    }
}

@Composable
fun HearthBottomNavBar(
    activeSpace: AppSpace = AppSpace.HEARTH,
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = HearthSurface,
        tonalElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = HearthSurfaceContainerHigh)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (activeSpace == AppSpace.SANCTUM) {
                NavButton(
                    label = "Sanctum",
                    icon = Icons.Default.Shield,
                    isSelected = selectedTab == AppTab.SANCTUM,
                    onClick = { onTabSelected(AppTab.SANCTUM) }
                )
                NavButton(
                    label = "Meals",
                    icon = Icons.Default.Restaurant,
                    isSelected = selectedTab == AppTab.MEALS,
                    onClick = { onTabSelected(AppTab.MEALS) }
                )
                NavButton(
                    label = "Settings",
                    icon = Icons.Default.Settings,
                    isSelected = selectedTab == AppTab.SETTINGS,
                    onClick = { onTabSelected(AppTab.SETTINGS) }
                )
            } else {
                NavButton(
                    label = "Meals",
                    icon = Icons.Default.Restaurant,
                    isSelected = selectedTab == AppTab.MEALS,
                    onClick = { onTabSelected(AppTab.MEALS) }
                )
                NavButton(
                    label = "Today",
                    icon = Icons.Default.CheckCircle,
                    isSelected = selectedTab == AppTab.TODAY,
                    onClick = { onTabSelected(AppTab.TODAY) }
                )
                NavButton(
                    label = "Family",
                    icon = Icons.Default.Groups,
                    isSelected = selectedTab == AppTab.FAMILY,
                    onClick = { onTabSelected(AppTab.FAMILY) }
                )
                NavButton(
                    label = "Zones",
                    icon = Icons.Default.Tune,
                    isSelected = selectedTab == AppTab.SETUP,
                    onClick = { onTabSelected(AppTab.SETUP) }
                )
                NavButton(
                    label = "Settings",
                    icon = Icons.Default.Settings,
                    isSelected = selectedTab == AppTab.SETTINGS,
                    onClick = { onTabSelected(AppTab.SETTINGS) }
                )
            }
        }
    }
}

@Composable
private fun NavButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) HearthSecondaryContainer else Color.Transparent)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) HearthPrimary else HearthOutline,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) HearthPrimary else HearthOutline
        )
    }
}

@Composable
fun PointsBadge(points: Int) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(HearthBadgeBg)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = HearthTertiary,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = "$points",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = HearthTertiary
        )
    }
}
