package kurou.kodriver.core.designsystem

import dev.vicart.compose.material.symbols.MaterialSymbols
import dev.vicart.compose.material.symbols.SymbolIcon

/**
 * 読み上げ開始音を表す Material Symbols のアイコン定義。
 *
 * 様式（Outlined / Filled）は [KoDriverSymbol] の `style` で呼び出し側が指定する。
 * feature モジュール側でアイコンを直接指定せず、ここの値を参照すること。
 * [ReadoutStartSoundIcons]（`ImageVector` 版）は、使う側が残っている間だけ併存させる。
 */
public object ReadoutStartSoundSymbols {
    /** 開始音あり。 */
    public val On: SymbolIcon = MaterialSymbols.MUSIC_NOTE

    /** 開始音なし。 */
    public val Off: SymbolIcon = MaterialSymbols.MUSIC_OFF
}
