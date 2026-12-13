package kurou.kodriver.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private val VEHICLE_CLASS_IMAGE_SIZE = 72.dp

/** 車両クラスの画像と [label] を並べた、単一選択のカード。 */
@Composable
public fun VehicleClassImageOption(
    image: DrawableResource,
    accessibleName: String,
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = animateListRowSelectionColor(if (selected) colors.primaryContainer else colors.surfaceContainerLow),
        contentColor = animateListRowSelectionColor(if (selected) colors.onPrimaryContainer else colors.onSurface),
        border =
            BorderStroke(
                1.dp,
                animateListRowSelectionColor(if (selected) colors.primary else colors.outlineVariant),
            ),
        modifier =
            modifier.semantics { contentDescription = accessibleName }.selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            ),
    ) {
        VehicleClassImageOptionContent(image = image, label = label, modifier = Modifier)
    }
}

/** 車両クラスの画像と [label] を並べた、対象かどうかを表示するだけのカード。対象外は薄く表示する。 */
@Composable
public fun VehicleClassTargetOption(
    image: DrawableResource,
    accessibleName: String,
    label: String,
    target: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (target) colors.primaryContainer else colors.surfaceContainerLow,
        contentColor = if (target) colors.onPrimaryContainer else colors.onSurface,
        border = BorderStroke(1.dp, if (target) colors.primary else colors.outlineVariant),
        modifier =
            modifier.semantics(mergeDescendants = true) {
                contentDescription = "$accessibleName、$label"
            },
    ) {
        VehicleClassImageOptionContent(
            image = image,
            label = label,
            modifier = Modifier.alpha(if (target) 1f else 0.5f),
        )
    }
}

@Composable
private fun VehicleClassImageOptionContent(
    image: DrawableResource,
    label: String,
    modifier: Modifier,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(KoDriverSpacing.extraSmall),
        modifier = Modifier.padding(KoDriverSpacing.extraSmall).then(modifier),
    ) {
        Image(
            painter = painterResource(image),
            contentDescription = null,
            modifier = Modifier.size(VEHICLE_CLASS_IMAGE_SIZE),
        )
        Text(label, style = MaterialTheme.typography.labelLarge)
    }
}
