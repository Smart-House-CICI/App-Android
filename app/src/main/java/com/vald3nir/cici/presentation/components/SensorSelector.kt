package com.vald3nir.cici.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.vald3nir.cici.domain.dtos.SensorDTO
import com.vald3nir.toolkit.designsystem.components.ToolkitSpacingSm
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIcon
import com.vald3nir.toolkit.designsystem.components.icons.ToolkitIconCatalog
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitText
import com.vald3nir.toolkit.designsystem.components.texts.ToolkitTextStyle

@Composable
internal fun SensorSelector(
    sensors: List<SensorDTO>,
    current: SensorDTO?,
    onChangeText: (SensorDTO) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentIndex = remember(sensors, current) { sensors.indexOf(current) }
    val hasPrevious = currentIndex > 0
    val hasNext = currentIndex in 0 until sensors.lastIndex

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(ToolkitSpacingSm),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ToolkitIcon(
            imageVector = ToolkitIconCatalog.ChevronLeft,
            onClick = {
                if (hasPrevious) {
                    onChangeText(sensors[currentIndex - 1])
                }
            }
        )
        ToolkitText(
            text = current?.alias.orEmpty(),
            style = ToolkitTextStyle.TitleMedium
        )
        ToolkitIcon(
            imageVector = ToolkitIconCatalog.ChevronRight,
            onClick = {
                if (hasNext) {
                    onChangeText(sensors[currentIndex + 1])
                }
            }
        )
    }
}