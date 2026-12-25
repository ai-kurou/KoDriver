package kurou.kodriver.domain.engine

import kurou.kodriver.domain.model.IracingWindowsReadoutItemKey

/** 手動で依頼された現在値の読み上げ。本文は依頼時点の値で確定している。 */
public data class IracingWindowsManualReadoutText(
    val text: String,
    override val readoutItemKey: IracingWindowsReadoutItemKey,
    override val resolvedText: String? = null,
) : ReadoutTextEvent {
    override val narratedText: String = resolvedText ?: text

    override fun withResolvedText(text: String): IracingWindowsManualReadoutText = copy(resolvedText = text)
}
