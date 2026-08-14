package com.vald3nir.cici.presentation.features.solar.input

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.vald3nir.cici.R
import com.vald3nir.toolkit.designsystem.components.buttons.ToolkitBaseButton
import com.vald3nir.toolkit.designsystem.components.inputs.ToolkitInputInteger
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitText
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitTextStyle

@Composable
internal fun InputSolarDialog(
    day: Int,
    month: Int,
    year: Int,
    initialPower: Double,
    onConfirm: (Double) -> Unit,
    onDismiss: () -> Unit,
) {
    var power by remember(day, month, year) { mutableDoubleStateOf(initialPower) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            ToolkitText(
                text = stringResource(R.string.solar_input_dialog_title, day, month, year),
                style = ToolkitTextStyle.TitleSmall
            )
        },
        text = {
            ToolkitInputInteger(
                inputValue = power.toInt(),
                label = stringResource(R.string.solar_input_dialog_label),
                placeholder = stringResource(R.string.solar_input_dialog_placeholder),
                onValueChange = { power = it.toDouble() }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                ToolkitText(text = stringResource(R.string.action_cancel), style = ToolkitTextStyle.LabelMedium)
            }
        },
        confirmButton = {
            ToolkitBaseButton(
                text = stringResource(R.string.action_save),
                onClick = { onConfirm(power) }
            )
        }
    )
}