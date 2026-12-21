package kurou.kodriver.domain.manualreadout.model

import kurou.kodriver.domain.model.Simulator

/** シミュレーターの指定セットを読み上げる依頼。 */
public data class ManualReadoutRequest(
    val simulator: Simulator,
    val setId: String,
)
