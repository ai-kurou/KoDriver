package kurou.kodriver.core.appupdatedata

import kurou.kodriver.domain.captureError
import kurou.kodriver.domain.repository.AppInstaller
import java.util.Base64

/**
 * Windows で、ダウンロード・検証済みの MSI を別プロセスから `msiexec` で実行する。
 *
 * 別プロセスは、このアプリの終了を待ってから `msiexec /i <msi> /passive /norestart` を実行し、
 * 成否にかかわらず、実行ファイルが残っていれば KoDriver を起動し直す。
 * 終了コードが 0・3010 以外なら [APP_UPDATE_FAILED_ARGUMENT] を付けて起動し、アプリ側で失敗を表示する。ユーザー単位インストールのため UAC は出ない。
 * ランチャーを起動できたらアプリの終了を依頼する。起動できなければ例外を記録し、終了せず false を返す。
 */
internal class WindowsAppInstaller(
    private val isWindows: Boolean,
    private val currentPid: Long,
    private val appPath: String?,
    private val exitRequester: AppExitRequester,
    private val startProcess: (List<String>) -> Unit = { command -> ProcessBuilder(command).start() },
) : AppInstaller {
    override suspend fun install(filePath: String): Boolean {
        if (!isWindows) return false
        val script = buildScript(filePath)
        val command =
            listOf(
                "powershell.exe",
                "-NoProfile",
                "-NonInteractive",
                "-WindowStyle",
                "Hidden",
                "-EncodedCommand",
                Base64.getEncoder().encodeToString(script.toByteArray(Charsets.UTF_16LE)),
            )
        try {
            startProcess(command)
        } catch (e: Exception) {
            // IOException のほか SecurityException なども、起動できなかったものとして扱う
            captureError(e)
            return false
        }
        exitRequester.request()
        return true
    }

    internal fun buildScript(msiPath: String): String {
        val msiArgument = quote("\"$msiPath\"")
        // インストールに失敗・中止した場合も、アプリが終了したままにならないよう起動し直す
        val restart =
            appPath
                ?.let {
                    val start = "Start-Process -FilePath ${quote(it)}"
                    val startFailed = "$start -ArgumentList ${quote(APP_UPDATE_FAILED_ARGUMENT)}"
                    "if (Test-Path -LiteralPath ${quote(it)}) { if (\$ok) { $start } else { $startFailed } }"
                }.orEmpty()
        return """
            Wait-Process -Id $currentPid -ErrorAction SilentlyContinue
            ${'$'}p = Start-Process -FilePath msiexec -ArgumentList '/i', $msiArgument, '/passive', '/norestart' -Wait -PassThru
            ${'$'}ok = (${'$'}p.ExitCode -eq 0) -or (${'$'}p.ExitCode -eq 3010)
            $restart
            """.trimIndent()
    }

    // PowerShell の単一引用符リテラル。内部の単一引用符は二重にする。
    private fun quote(value: String): String = "'" + value.replace("'", "''") + "'"
}
