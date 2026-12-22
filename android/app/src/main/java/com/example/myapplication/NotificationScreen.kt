package com.example.myapplication

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.example.myapplication.ui.theme.NotificationTokens

internal data class NotificationPreferences(
    val email: Boolean = true,
    val push: Boolean = true,
    val sms: Boolean = false
)

@Composable
internal fun NotificationScreen(
    initialPreferences: NotificationPreferences,
    onBack: () -> Unit,
    onSave: (NotificationPreferences) -> Unit
) {
    var email by rememberSaveable(initialPreferences.email) { mutableStateOf(initialPreferences.email) }
    var push by rememberSaveable(initialPreferences.push) { mutableStateOf(initialPreferences.push) }
    var sms by rememberSaveable(initialPreferences.sms) { mutableStateOf(initialPreferences.sms) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NotificationTokens.ScreenBackground)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(NotificationTokens.ContainerPadding),
        verticalArrangement = Arrangement.spacedBy(NotificationTokens.ItemSpacing)
    ) {
        SettingsHeader(onBack)
        Text(
            text = stringResource(R.string.notification_preferences),
            style = NotificationTokens.TitleStyle,
            color = NotificationTokens.PrimaryText
        )
        Text(
            text = stringResource(R.string.notification_preferences_description),
            style = NotificationTokens.BodyStyle,
            color = NotificationTokens.SecondaryText
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    NotificationTokens.CardBackground,
                    RoundedCornerShape(NotificationTokens.CardRadius)
                )
                .padding(NotificationTokens.ContainerPadding),
            verticalArrangement = Arrangement.spacedBy(NotificationTokens.ItemSpacing)
        ) {
            Text(
                text = stringResource(R.string.notification_channels),
                style = NotificationTokens.HeadingStyle,
                color = NotificationTokens.PrimaryText
            )
            NotificationRow(
                label = stringResource(R.string.email_notifications),
                description = stringResource(R.string.email_notifications_description),
                checked = email,
                onCheckedChange = { email = it }
            )
            HorizontalDivider(
                thickness = NotificationTokens.DividerThickness,
                color = NotificationTokens.Divider
            )
            NotificationRow(
                label = stringResource(R.string.push_notifications),
                description = stringResource(R.string.push_notifications_description),
                checked = push,
                onCheckedChange = { push = it }
            )
            HorizontalDivider(
                thickness = NotificationTokens.DividerThickness,
                color = NotificationTokens.Divider
            )
            NotificationRow(
                label = stringResource(R.string.sms_notifications),
                description = stringResource(R.string.sms_notifications_description),
                checked = sms,
                onCheckedChange = { sms = it }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = NotificationTokens.ButtonMinHeight)
                .clip(RoundedCornerShape(NotificationTokens.ButtonRadius))
                .background(NotificationTokens.Action)
                .clickable(role = Role.Button) { onSave(NotificationPreferences(email, push, sms)) }
                .padding(horizontal = NotificationTokens.ButtonHorizontalPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.save_preferences),
                style = NotificationTokens.LabelStyle,
                color = NotificationTokens.ActionLabel
            )
        }
    }
}

@Composable
private fun SettingsHeader(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .heightIn(min = NotificationTokens.HeaderMinHeight)
            .clickable(role = Role.Button, onClick = onBack),
        horizontalArrangement = Arrangement.spacedBy(NotificationTokens.ItemSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(Modifier.size(NotificationTokens.BackIconSize)) {
            val stroke = NotificationTokens.BackIconStroke.toPx()
            val color = NotificationTokens.PrimaryText
            val tip = Offset(size.width * 0.1f, center.y)
            drawLine(color, tip, Offset(size.width, center.y), stroke)
            drawLine(color, tip, Offset(center.x, size.height * 0.1f), stroke)
            drawLine(color, tip, Offset(center.x, size.height * 0.9f), stroke)
        }
        Text(
            text = stringResource(R.string.settings),
            style = NotificationTokens.HeadingStyle,
            color = NotificationTokens.PrimaryText
        )
    }
}

@Composable
private fun NotificationRow(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = NotificationTokens.RowMinHeight)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        horizontalArrangement = Arrangement.spacedBy(NotificationTokens.ItemSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(NotificationTokens.RowTextSpacing)
        ) {
            Text(
                text = label,
                style = NotificationTokens.LabelStyle,
                color = NotificationTokens.PrimaryText
            )
            Text(
                text = description,
                style = NotificationTokens.BodyStyle,
                color = NotificationTokens.SecondaryText
            )
        }

        val trackColor = if (checked) NotificationTokens.Action else NotificationTokens.SwitchOffTrack
        Box(
            modifier = Modifier
                .size(width = NotificationTokens.SwitchWidth, height = NotificationTokens.SwitchHeight)
                .background(trackColor, CircleShape)
                .padding(horizontal = NotificationTokens.SwitchInset),
            contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
        ) {
            Box(
                Modifier.size(NotificationTokens.SwitchThumbSize)
                    .background(NotificationTokens.SwitchThumb, CircleShape)
            )
        }
    }
}

@Preview(widthDp = 390, heightDp = 844, showBackground = true)
@Composable
private fun NotificationScreenPreview() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        NotificationScreen(NotificationPreferences(), onBack = {}, onSave = {})
    }
}
