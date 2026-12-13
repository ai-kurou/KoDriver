package kurou.kodriver.core.telemetrylogdata

import kurou.kodriver.domain.model.registerAceWindowsReadoutItemKeys
import kurou.kodriver.domain.model.registerAcrWindowsReadoutItemKeys
import kurou.kodriver.domain.model.registerGt7Ps5ReadoutItemKeys
import kurou.kodriver.domain.model.registerLmuWindowsReadoutItemKeys

/** 保存済みの読み上げキーを復元できるよう、全シミュレーターのキー一覧を登録する。 */
internal fun registerReadoutItemKeys() {
    registerLmuWindowsReadoutItemKeys()
    registerGt7Ps5ReadoutItemKeys()
    registerAceWindowsReadoutItemKeys()
    registerAcrWindowsReadoutItemKeys()
}
