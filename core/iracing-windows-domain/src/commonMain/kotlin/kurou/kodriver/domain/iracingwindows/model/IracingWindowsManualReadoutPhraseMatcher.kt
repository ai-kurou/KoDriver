package kurou.kodriver.domain.iracingwindows.model

import kurou.kodriver.domain.util.ManualReadoutPhraseMatch
import kurou.kodriver.domain.util.matchManualReadoutPhrase

/** 音声認識の確定結果の候補から、iRacing の手動読み上げ項目のキーと決め手になった語句を選ぶ。照合規則は [matchManualReadoutPhrase] を参照。 */
public fun matchIracingWindowsManualReadoutPhrase(candidates: List<String>): ManualReadoutPhraseMatch? =
    matchManualReadoutPhrase(candidates, iracingWindowsManualReadoutItemPhrases)
