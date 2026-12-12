package kurou.kodriver.domain.gt7ps5.model

import kurou.kodriver.domain.model.WheelIndex

/** 手動読み上げで読む、最も高温の輪とその摂氏温度。 */
public data class Gt7Ps5WheelTemperature(
    val wheel: WheelIndex,
    val celsius: Int,
)
