package kurou.kodriver.presentation

import androidx.compose.runtime.Composable

internal typealias AppBackHandler = @Composable (
    enabled: Boolean,
    onProgress: (Float) -> Unit,
    onBack: () -> Unit,
) -> Unit
