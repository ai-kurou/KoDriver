package kurou.kodriver.feature.manualreadoutlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlexBox
import androidx.compose.foundation.layout.FlexBoxConfig
import androidx.compose.foundation.layout.FlexWrap
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbols
import dev.vicart.compose.material.symbols.SymbolIcon
import kurou.kodriver.core.designsystem.KoDriverExtendedColors
import kurou.kodriver.core.designsystem.KoDriverSpacing
import kurou.kodriver.core.designsystem.KoDriverSymbol
import kurou.kodriver.domain.model.ManualReadoutItemCategory
import kurou.kodriver.feature.manualreadoutlist.generated.resources.Res
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_category_brake
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_category_distance
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_category_engine
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_category_force_feedback
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_category_fuel
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_category_incident
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_category_time
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_category_tyre
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_category_virtual_energy
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_list_category_count
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_list_item_count
import kurou.kodriver.feature.manualreadoutlist.generated.resources.manual_readout_list_no_items
import org.jetbrains.compose.resources.stringResource

/** 読み上げカテゴリ専用。警告・温度を表す色とは別の拡張カラーを参照する。 */
@Composable
internal fun manualReadoutCategoryColor(category: ManualReadoutItemCategory): Color {
    val colors = KoDriverExtendedColors.current
    return when (category) {
        ManualReadoutItemCategory.VIRTUAL_ENERGY -> colors.categoryVirtualEnergy
        ManualReadoutItemCategory.FUEL -> colors.categoryFuel
        ManualReadoutItemCategory.TYRE -> colors.categoryTyre
        ManualReadoutItemCategory.BRAKE -> colors.categoryBrake
        ManualReadoutItemCategory.TIME -> colors.categoryTime
        ManualReadoutItemCategory.DISTANCE -> colors.categoryDistance
        ManualReadoutItemCategory.FORCE_FEEDBACK -> colors.categoryForceFeedback
        ManualReadoutItemCategory.ENGINE -> colors.categoryEngine
        ManualReadoutItemCategory.INCIDENT -> colors.categoryIncident
    }
}

internal fun manualReadoutCategoryIcon(category: ManualReadoutItemCategory): SymbolIcon =
    when (category) {
        ManualReadoutItemCategory.VIRTUAL_ENERGY -> MaterialSymbols.BOLT
        ManualReadoutItemCategory.FUEL -> MaterialSymbols.LOCAL_GAS_STATION
        ManualReadoutItemCategory.TYRE -> MaterialSymbols.DONUT_LARGE
        ManualReadoutItemCategory.BRAKE -> MaterialSymbols.ALBUM
        ManualReadoutItemCategory.TIME -> MaterialSymbols.TIMER
        ManualReadoutItemCategory.DISTANCE -> MaterialSymbols.STRAIGHTEN
        ManualReadoutItemCategory.FORCE_FEEDBACK -> MaterialSymbols.VIBRATION
        ManualReadoutItemCategory.ENGINE -> MaterialSymbols.CAR_REPAIR
        ManualReadoutItemCategory.INCIDENT -> MaterialSymbols.REPORT
    }

@Composable
internal fun manualReadoutCategoryLabel(category: ManualReadoutItemCategory): String =
    stringResource(
        when (category) {
            ManualReadoutItemCategory.VIRTUAL_ENERGY -> Res.string.manual_readout_category_virtual_energy
            ManualReadoutItemCategory.FUEL -> Res.string.manual_readout_category_fuel
            ManualReadoutItemCategory.TYRE -> Res.string.manual_readout_category_tyre
            ManualReadoutItemCategory.BRAKE -> Res.string.manual_readout_category_brake
            ManualReadoutItemCategory.TIME -> Res.string.manual_readout_category_time
            ManualReadoutItemCategory.DISTANCE -> Res.string.manual_readout_category_distance
            ManualReadoutItemCategory.FORCE_FEEDBACK -> Res.string.manual_readout_category_force_feedback
            ManualReadoutItemCategory.ENGINE -> Res.string.manual_readout_category_engine
            ManualReadoutItemCategory.INCIDENT -> Res.string.manual_readout_category_incident
        },
    )

@Composable
internal fun ManualReadoutCategoryChips(
    summary: ManualReadoutCategorySummary,
    itemCount: Int,
) {
    val counts = summary.counts
    if (counts.isEmpty()) {
        Text(
            if (itemCount == 0) {
                stringResource(Res.string.manual_readout_list_no_items)
            } else {
                stringResource(Res.string.manual_readout_list_item_count, itemCount)
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        FlexBox(
            config =
                FlexBoxConfig {
                    wrap(FlexWrap.Wrap)
                    gap(KoDriverSpacing.extraSmall)
                },
        ) {
            counts.forEach { (category, count) ->
                val color = manualReadoutCategoryColor(category)
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ) {
                    Row(
                        modifier = Modifier.padding(KoDriverSpacing.extraSmall),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(KoDriverSpacing.extraSmall),
                    ) {
                        KoDriverSymbol(
                            icon = manualReadoutCategoryIcon(category),
                            contentDescription = null,
                            size = 16.dp,
                            tint = color,
                        )
                        Text(
                            stringResource(
                                Res.string.manual_readout_list_category_count,
                                manualReadoutCategoryLabel(category),
                                count,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                }
            }
        }
    }
}
