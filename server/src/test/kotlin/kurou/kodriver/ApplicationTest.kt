package kurou.kodriver

import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.plugins.websocket.webSocket
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import io.ktor.websocket.CloseReason
import io.ktor.websocket.Frame
import io.ktor.websocket.readText
import io.mockk.mockk
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.withTimeout
import kurou.kodriver.domain.acewindows.model.AceWindowsBrakeTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsCarGapData
import kurou.kodriver.domain.acewindows.model.AceWindowsFfbClippingData
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagData
import kurou.kodriver.domain.acewindows.model.AceWindowsFlagType
import kurou.kodriver.domain.acewindows.model.AceWindowsFuelData
import kurou.kodriver.domain.acewindows.model.AceWindowsMyBestLapData
import kurou.kodriver.domain.acewindows.model.AceWindowsNearbyVehicleData
import kurou.kodriver.domain.acewindows.model.AceWindowsOverallPositionData
import kurou.kodriver.domain.acewindows.model.AceWindowsRemainingFuelLapsData
import kurou.kodriver.domain.acewindows.model.AceWindowsStatusData
import kurou.kodriver.domain.acewindows.model.AceWindowsStatusType
import kurou.kodriver.domain.acewindows.model.AceWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.acewindows.model.AceWindowsVehicleApproachData
import kurou.kodriver.domain.acewindows.repository.AceWindowsBrakeTemperatureRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsCarGapRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFfbClippingRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFlagRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsFuelRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsMyBestLapRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsOverallPositionRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsRemainingFuelLapsRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsStatusRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsTyreCarcassTemperatureRepository
import kurou.kodriver.domain.acewindows.repository.AceWindowsVehicleApproachRepository
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsBrakeTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsCarGapUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFfbClippingUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFlagUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsFuelUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsMyBestLapUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsOverallPositionUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsRemainingFuelLapsUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsStatusUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsTyreCarcassTemperatureUseCase
import kurou.kodriver.domain.acewindows.usecase.ObserveAceWindowsVehicleApproachUseCase
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStageProgressRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsStatusRepository
import kurou.kodriver.domain.acrwindows.repository.AcrWindowsVehicleRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsStatusRepository
import kurou.kodriver.domain.iracingwindows.repository.IracingWindowsTelemetryRepository
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsBrakeWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsCarGapData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsClassCarGapData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsEngineData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFfbClippingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsFuelUnit
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsInputsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsNearbyVehicleData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsNearbyVehiclesData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsPitState
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsPitStatusData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsRaceFlagsData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTelemetryData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTimingData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreCarcassTemperatureData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreDetachedData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWearRatio
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsTyreWheelData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleClassData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleDamageData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVehicleData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyData
import kurou.kodriver.domain.lmuwindows.model.LmuWindowsVirtualEnergyRatio
import kurou.kodriver.domain.lmuwindows.model.PrimaryFlag
import kurou.kodriver.domain.lmuwindows.model.SectorFlagState
import kurou.kodriver.domain.lmuwindows.model.SessionPhase
import kurou.kodriver.domain.lmuwindows.model.SessionYellowFlagState
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsBrakeTemperatureRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsBrakeWearRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsCarGapRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsClassCarGapRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFfbClippingRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsFlagRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsPitStatusRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsTyreCarcassTemperatureRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsTyreDetachedRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsTyreWearRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleApproachRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleClassRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVehicleDamageRepository
import kurou.kodriver.domain.lmuwindows.repository.LmuWindowsVirtualEnergyRepository
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsBrakeTemperatureUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsBrakeWearUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsCarGapUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsClassCarGapUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsFfbClippingUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsNearbyVehiclesUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsPitStatusUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsRaceFlagsUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsTyreCarcassTemperatureUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsTyreDetachedUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsTyreWearUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleClassUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVehicleDamageUseCase
import kurou.kodriver.domain.lmuwindows.usecase.ObserveLmuWindowsVirtualEnergyUseCase
import kurou.kodriver.domain.model.BrakeThicknessMeters
import kurou.kodriver.domain.model.CelsiusReading
import kurou.kodriver.domain.model.FuelPercent
import kurou.kodriver.domain.model.PressureKpa
import kurou.kodriver.domain.model.Simulator
import kurou.kodriver.domain.model.WheelIndex
import kurou.kodriver.domain.repository.SimulatorProcessRepository
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import java.io.IOException
import java.net.ServerSocket
import java.net.URI
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

class ApplicationTest {
    @Test
    fun `バージョンエンドポイントはアプリバージョンをJSONで返す`() =
        testApplication {
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }
            val response = client.get("/version")
            assertEquals(HttpStatusCode.OK, response.status)
            assertEquals("""{"version":"${BuildConfig.APP_VERSION}"}""", response.bodyAsText())
        }

    @Test
    fun `ルートはサーバーの応答を返す`() =
        testApplication {
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }
            val response = client.get("/")
            assertEquals(HttpStatusCode.OK, response.status)
            assertEquals("""{"status":"ok"}""", response.bodyAsText())
        }

    @Test
    fun `フラッグ情報をJSONでWebSocketへ送信し、同一値は重複して送信されない`() =
        testApplication {
            val repository = FakeLmuWindowsFlagRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags = ObserveLmuWindowsRaceFlagsUseCase(repository),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/flags") {
                    repository.emit(greenFlagData)
                    repository.emit(greenFlagData)
                    repository.emit(yellowFlagData)

                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(GREEN_FLAG_JSON, first)
                    assertEquals(YELLOW_FLAG_JSON, second)
                }
        }

    @Test
    fun `Originヘッダを持つWebSocket接続は拒否される`() =
        testApplication {
            val repository = FakeLmuWindowsFlagRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags = ObserveLmuWindowsRaceFlagsUseCase(repository),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket(
                    "/ws/lmu_windows/flags",
                    request = { header(HttpHeaders.Origin, "https://evil.example.com") },
                ) {
                    val reason = withTimeout(1_000) { closeReason.await() }
                    assertEquals(CloseReason.Codes.VIOLATED_POLICY.code, reason?.code)
                }
        }

    @Test
    fun `近接情報をJSONでWebSocketへ送信し、同一値は重複して送信されない`() =
        testApplication {
            val repository = FakeLmuWindowsVehicleApproachRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles = ObserveLmuWindowsNearbyVehiclesUseCase(repository),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/vehicle_approach") {
                    repository.emit(vehicleApproachDataLeft)
                    repository.emit(vehicleApproachDataLeft)
                    repository.emit(vehicleApproachDataRight)

                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(VEHICLE_APPROACH_LEFT_JSON, first)
                    assertEquals(VEHICLE_APPROACH_RIGHT_JSON, second)
                }
        }

    @Test
    fun `車両故障情報をJSONでWebSocketへ送信し、同一値は重複して送信されない`() =
        testApplication {
            val repository = FakeLmuWindowsVehicleDamageRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage = ObserveLmuWindowsVehicleDamageUseCase(repository),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/damage") {
                    repository.emit(overheatingDamage)
                    repository.emit(overheatingDamage)
                    repository.emit(partDetachedDamage)

                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(OVERHEATING_DAMAGE_JSON, first)
                    assertEquals(PART_DETACHED_DAMAGE_JSON, second)
                }
        }

    @Test
    fun `ACEブレーキ温度情報をJSONでWebSocketへ送信する`() =
        testApplication {
            val repository = FakeAceWindowsBrakeTemperatureRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases().copy(
                                observeAceWindowsBrakeTemperature =
                                    ObserveAceWindowsBrakeTemperatureUseCase(
                                        repository,
                                    ),
                            ),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/ace_windows/brake_temperature") {
                    repository.emit(AceWindowsBrakeTemperatureData(tyreCarcassTemperatureData1.wheels))
                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val firstReceived = TimeSource.Monotonic.markNow()
                    repository.emit(AceWindowsBrakeTemperatureData(tyreCarcassTemperatureData1.wheels))
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    // 送信間隔の下限がルートに設定されていることを、1件目の受信から2件目の受信までの時間で確かめる。
                    // 1件目の配送時間だけ測定値が短くなるため、下限の100msより小さい値と比べる。
                    assertTrue(firstReceived.elapsedNow() >= 50.milliseconds)

                    assertEquals(TYRE_CARCASS_TEMPERATURE_JSON_1, first)
                    assertEquals(TYRE_CARCASS_TEMPERATURE_JSON_1, second)
                }
        }

    @Test
    fun `ACEカーカス温度情報をJSONでWebSocketへ送信し、同一値も継続して送信される`() =
        testApplication {
            val repository = FakeAceWindowsTyreCarcassTemperatureRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases().copy(
                                observeAceWindowsTyreCarcassTemperature =
                                    ObserveAceWindowsTyreCarcassTemperatureUseCase(
                                        repository,
                                    ),
                            ),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/ace_windows/tyre_carcass_temperature") {
                    repository.emit(AceWindowsTyreCarcassTemperatureData(tyreCarcassTemperatureData1.wheels))
                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val firstReceived = TimeSource.Monotonic.markNow()
                    repository.emit(AceWindowsTyreCarcassTemperatureData(tyreCarcassTemperatureData1.wheels))
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    // 送信間隔の下限がルートに設定されていることを、1件目の受信から2件目の受信までの時間で確かめる。
                    // 1件目の配送時間だけ測定値が短くなるため、下限の100msより小さい値と比べる。
                    assertTrue(firstReceived.elapsedNow() >= 50.milliseconds)
                    repository.emit(AceWindowsTyreCarcassTemperatureData(tyreCarcassTemperatureData2.wheels))
                    val third = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(TYRE_CARCASS_TEMPERATURE_JSON_1, first)
                    assertEquals(TYRE_CARCASS_TEMPERATURE_JSON_1, second)
                    assertEquals(TYRE_CARCASS_TEMPERATURE_JSON_2, third)
                }
        }

    @Test
    fun `カーカス温度情報をJSONでWebSocketへ送信し、同一値も継続して送信される`() =
        testApplication {
            val repository = FakeLmuWindowsTyreCarcassTemperatureRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        repository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/tyre_carcass_temperature") {
                    val sendStarted = TimeSource.Monotonic.markNow()
                    repository.emit(tyreCarcassTemperatureData1)
                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    repository.emit(tyreCarcassTemperatureData1)
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    // 送信間隔の下限がルートに設定されていることを、2件目が届くまでの経過時間の下限で確かめる。
                    assertTrue(sendStarted.elapsedNow() >= 100.milliseconds)
                    repository.emit(tyreCarcassTemperatureData2)
                    val third = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(TYRE_CARCASS_TEMPERATURE_JSON_1, first)
                    assertEquals(TYRE_CARCASS_TEMPERATURE_JSON_1, second)
                    assertEquals(TYRE_CARCASS_TEMPERATURE_JSON_2, third)
                }
        }

    @Test
    fun `ブレーキ温度情報をJSONでWebSocketへ送信し、同一値も継続して送信される`() =
        testApplication {
            val repository = FakeLmuWindowsBrakeTemperatureRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        repository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/brake_temperature") {
                    val sendStarted = TimeSource.Monotonic.markNow()
                    repository.emit(brakeTemperatureData1)
                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    repository.emit(brakeTemperatureData1)
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    // 送信間隔の下限がルートに設定されていることを、2件目が届くまでの経過時間の下限で確かめる。
                    assertTrue(sendStarted.elapsedNow() >= 100.milliseconds)
                    repository.emit(brakeTemperatureData2)
                    val third = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(BRAKE_TEMPERATURE_JSON_1, first)
                    assertEquals(BRAKE_TEMPERATURE_JSON_1, second)
                    assertEquals(BRAKE_TEMPERATURE_JSON_2, third)
                }
        }

    @Test
    fun `車両クラス情報をJSONでWebSocketへ送信し、同一値は重複して送信されない`() =
        testApplication {
            val repository = FakeLmuWindowsVehicleClassRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        repository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/vehicle_class") {
                    repository.emit(vehicleClassData1)
                    repository.emit(vehicleClassData1)
                    repository.emit(vehicleClassData2)

                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(VEHICLE_CLASS_JSON_1, first)
                    assertEquals(VEHICLE_CLASS_JSON_2, second)
                }
        }

    @Test
    fun `摩耗情報をJSONでWebSocketへ送信し、同一値も継続して送信される`() =
        testApplication {
            val repository = FakeLmuWindowsTyreWearRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear = ObserveLmuWindowsTyreWearUseCase(repository),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/tyre_wear") {
                    val sendStarted = TimeSource.Monotonic.markNow()
                    repository.emit(tyreWearData1)
                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    repository.emit(tyreWearData1)
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    // 送信間隔の下限がルートに設定されていることを、2件目が届くまでの経過時間の下限で確かめる。
                    assertTrue(sendStarted.elapsedNow() >= 100.milliseconds)
                    repository.emit(tyreWearData2)
                    val third = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(TYRE_WEAR_JSON_1, first)
                    assertEquals(TYRE_WEAR_JSON_1, second)
                    assertEquals(TYRE_WEAR_JSON_2, third)
                }
        }

    @Test
    fun `バーチャルエネルギー残量をJSONでWebSocketへ送信し、同一値も継続して送信される`() =
        testApplication {
            val repository = FakeLmuWindowsVirtualEnergyRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy = ObserveLmuWindowsVirtualEnergyUseCase(repository),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/virtual_energy") {
                    val sendStarted = TimeSource.Monotonic.markNow()
                    repository.emit(virtualEnergyData1)
                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    repository.emit(virtualEnergyData1)
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    // 送信間隔の下限がルートに設定されていることを、2件目が届くまでの経過時間の下限で確かめる。
                    assertTrue(sendStarted.elapsedNow() >= 100.milliseconds)
                    repository.emit(virtualEnergyData2)
                    val third = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(VIRTUAL_ENERGY_JSON_1, first)
                    assertEquals(VIRTUAL_ENERGY_JSON_1, second)
                    assertEquals(VIRTUAL_ENERGY_JSON_2, third)
                }
        }

    @Test
    fun `車両との時間差をJSONでWebSocketへ送信し、同一値も継続して送信される`() =
        testApplication {
            val repository = FakeLmuWindowsCarGapRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(EmptyLmuWindowsVirtualEnergyRepository),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(repository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/car_gap") {
                    val sendStarted = TimeSource.Monotonic.markNow()
                    repository.emit(carGapData1)
                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    repository.emit(carGapData1)
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    // 送信間隔の下限がルートに設定されていることを、2件目が届くまでの経過時間の下限で確かめる。
                    assertTrue(sendStarted.elapsedNow() >= 100.milliseconds)
                    repository.emit(carGapData2)
                    val third = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(CAR_GAP_JSON_1, first)
                    assertEquals(CAR_GAP_JSON_1, second)
                    assertEquals(CAR_GAP_JSON_2, third)
                }
        }

    @Test
    fun `同クラス前後車両との時間差をJSONでWebSocketへ送信し、同一値も継続して送信される`() =
        testApplication {
            val repository = FakeLmuWindowsClassCarGapRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(EmptyLmuWindowsVirtualEnergyRepository),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(repository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(
                                        EmptyLmuWindowsCarGapRepository,
                                    ),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/class_car_gap") {
                    val sendStarted = TimeSource.Monotonic.markNow()
                    repository.emit(classCarGapData1)
                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    repository.emit(classCarGapData1)
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    // 送信間隔の下限がルートに設定されていることを、2件目が届くまでの経過時間の下限で確かめる。
                    assertTrue(sendStarted.elapsedNow() >= 100.milliseconds)
                    repository.emit(classCarGapData2)
                    val third = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(CLASS_CAR_GAP_JSON_1, first)
                    assertEquals(CLASS_CAR_GAP_JSON_1, second)
                    assertEquals(CLASS_CAR_GAP_JSON_2, third)
                }
        }

    @Test
    fun `LMUのFFBクリッピングをJSONでWebSocketへ送信し、同一値は重複して送信されない`() =
        testApplication {
            val repository = FakeLmuWindowsFfbClippingRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(EmptyLmuWindowsVirtualEnergyRepository),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(repository),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(
                                        EmptyLmuWindowsCarGapRepository,
                                    ),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/ffb_clipping") {
                    repository.emit(lmuFfbClippingData)
                    repository.emit(lmuFfbClippingData)
                    repository.emit(LmuWindowsFfbClippingData(ffbTorque = 0.5f))

                    val message = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val next = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(LMU_FFB_CLIPPING_JSON, message)
                    assertEquals("""{"ffbTorque":0.5}""", next)
                }
        }

    @Test
    fun `ACE燃料残量をJSONでWebSocketへ送信し、同一値も継続して送信される`() =
        testApplication {
            val repository = FakeAceWindowsFuelRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases().copy(
                                observeAceWindowsFuel = ObserveAceWindowsFuelUseCase(repository),
                            ),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/ace_windows/fuel") {
                    repository.emit(aceFuelData1)
                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val firstReceived = TimeSource.Monotonic.markNow()
                    repository.emit(aceFuelData1)
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    // 送信間隔の下限がルートに設定されていることを、1件目の受信から2件目の受信までの時間で確かめる。
                    // 1件目の配送時間だけ測定値が短くなるため、下限の100msより小さい値と比べる。
                    assertTrue(firstReceived.elapsedNow() >= 50.milliseconds)
                    repository.emit(aceFuelData2)
                    val third = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(ACE_FUEL_JSON_1, first)
                    assertEquals(ACE_FUEL_JSON_1, second)
                    assertEquals(ACE_FUEL_JSON_2, third)
                }
        }

    @Test
    fun `ACEフラッグ情報をJSONでWebSocketへ送信し、同一値は重複して送信されない`() =
        testApplication {
            val repository = FakeAceWindowsFlagRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases().copy(
                                observeAceWindowsFlag = ObserveAceWindowsFlagUseCase(repository),
                            ),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/ace_windows/flags") {
                    repository.emit(aceFlagData1)
                    repository.emit(aceFlagData1)
                    repository.emit(aceFlagData2)

                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(ACE_FLAG_JSON_1, first)
                    assertEquals(ACE_FLAG_JSON_2, second)
                }
        }

    @Test
    fun `ACEステータスをJSONでWebSocketへ送信し、同一値も継続して送信される`() =
        testApplication {
            val repository = FakeAceWindowsStatusRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases().copy(
                                observeAceWindowsStatus = ObserveAceWindowsStatusUseCase(repository),
                            ),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/ace_windows/status") {
                    repository.emit(aceStatusData1)
                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val firstReceived = TimeSource.Monotonic.markNow()
                    repository.emit(aceStatusData1)
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    // 送信間隔の下限がルートに設定されていることを、1件目の受信から2件目の受信までの時間で確かめる。
                    // 1件目の配送時間だけ測定値が短くなるため、下限の100msより小さい値と比べる。
                    assertTrue(firstReceived.elapsedNow() >= 50.milliseconds)
                    repository.emit(aceStatusData2)
                    val third = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(ACE_STATUS_JSON_1, first)
                    assertEquals(ACE_STATUS_JSON_1, second)
                    assertEquals(ACE_STATUS_JSON_2, third)
                }
        }

    @Test
    fun `ACE並走車両情報をJSONでWebSocketへ送信する`() =
        testApplication {
            val repository = FakeAceWindowsVehicleApproachRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases().copy(
                                observeAceWindowsVehicleApproach = ObserveAceWindowsVehicleApproachUseCase(repository),
                            ),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/ace_windows/vehicle_approach") {
                    repository.emit(aceVehicleApproachData)

                    val message = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(ACE_VEHICLE_APPROACH_JSON, message)
                }
        }

    @Test
    fun `ACE自己ベストラップをJSONでWebSocketへ送信する`() =
        testApplication {
            val repository = FakeAceWindowsMyBestLapRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases().copy(
                                observeAceWindowsMyBestLap = ObserveAceWindowsMyBestLapUseCase(repository),
                            ),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/ace_windows/my_best_lap") {
                    repository.emit(aceBestLapTimeData)

                    val message = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(ACE_BEST_LAP_TIME_JSON, message)
                }
        }

    @Test
    fun `ACE燃料残り周回数をJSONでWebSocketへ送信する`() =
        testApplication {
            val repository = FakeAceWindowsRemainingFuelLapsRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases().copy(
                                observeAceWindowsRemainingFuelLaps =
                                    ObserveAceWindowsRemainingFuelLapsUseCase(
                                        repository,
                                    ),
                            ),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/ace_windows/remaining_fuel_laps") {
                    repository.emit(aceRemainingFuelLapsData)
                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val firstReceived = TimeSource.Monotonic.markNow()
                    repository.emit(aceRemainingFuelLapsData)
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    // 送信間隔の下限がルートに設定されていることを、1件目の受信から2件目の受信までの時間で確かめる。
                    // 1件目の配送時間だけ測定値が短くなるため、下限の100msより小さい値と比べる。
                    assertTrue(firstReceived.elapsedNow() >= 50.milliseconds)

                    assertEquals(ACE_REMAINING_FUEL_LAPS_JSON, first)
                    assertEquals(ACE_REMAINING_FUEL_LAPS_JSON, second)
                }
        }

    @Test
    fun `ACEの前後ギャップをJSONでWebSocketへ送信する`() =
        testApplication {
            val repository = FakeAceWindowsCarGapRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases().copy(
                                observeAceWindowsCarGap = ObserveAceWindowsCarGapUseCase(repository),
                            ),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/ace_windows/car_gap") {
                    repository.emit(aceCarGapData)
                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val firstReceived = TimeSource.Monotonic.markNow()
                    repository.emit(aceCarGapData)
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    // 送信間隔の下限がルートに設定されていることを、1件目の受信から2件目の受信までの時間で確かめる。
                    // 1件目の配送時間だけ測定値が短くなるため、下限の100msより小さい値と比べる。
                    assertTrue(firstReceived.elapsedNow() >= 50.milliseconds)

                    assertEquals(ACE_GAP_JSON, first)
                    assertEquals(ACE_GAP_JSON, second)
                }
        }

    @Test
    fun `ACEの総合順位・総台数をJSONでWebSocketへ送信する`() =
        testApplication {
            val repository = FakeAceWindowsOverallPositionRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases().copy(
                                observeAceWindowsOverallPosition = ObserveAceWindowsOverallPositionUseCase(repository),
                            ),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/ace_windows/overall_position") {
                    repository.emit(aceOverallPositionData)
                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val firstReceived = TimeSource.Monotonic.markNow()
                    repository.emit(aceOverallPositionData)
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    // 送信間隔の下限がルートに設定されていることを、1件目の受信から2件目の受信までの時間で確かめる。
                    // 1件目の配送時間だけ測定値が短くなるため、下限の100msより小さい値と比べる。
                    assertTrue(firstReceived.elapsedNow() >= 50.milliseconds)

                    assertEquals(ACE_OVERALL_POSITION_JSON, first)
                    assertEquals(ACE_OVERALL_POSITION_JSON, second)
                }
        }

    @Test
    fun `ACEのFFBクリッピングをJSONでWebSocketへ送信し、同一値は重複して送信されない`() =
        testApplication {
            val repository = FakeAceWindowsFfbClippingRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases().copy(
                                observeAceWindowsFfbClipping = ObserveAceWindowsFfbClippingUseCase(repository),
                            ),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/ace_windows/ffb_clipping") {
                    repository.emit(aceFfbClippingData)
                    repository.emit(aceFfbClippingData)
                    repository.emit(AceWindowsFfbClippingData(ffbStrength = 0.5f))

                    val message = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val nextMessage = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(ACE_FFB_CLIPPING_JSON, message)
                    assertEquals("""{"ffbStrength":0.5}""", nextMessage)
                }
        }

    @Test
    fun `ピット状態をJSONでWebSocketへ送信し、同一値は重複して送信されない`() =
        testApplication {
            val repository = FakeLmuWindowsPitStatusRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus = ObserveLmuWindowsPitStatusUseCase(repository),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/pit_status") {
                    repository.emit(pitStatusData1)
                    repository.emit(pitStatusData1)
                    repository.emit(pitStatusData2)

                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(PIT_STATUS_JSON_1, first)
                    assertEquals(PIT_STATUS_JSON_2, second)
                }
        }

    @Test
    fun `タイヤ脱落状態をJSONでWebSocketへ送信し、同一値は重複して送信されない`() =
        testApplication {
            val repository = FakeLmuWindowsTyreDetachedRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached = ObserveLmuWindowsTyreDetachedUseCase(repository),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/tyre_detached") {
                    repository.emit(tyreDetachedData1)
                    repository.emit(tyreDetachedData1)
                    repository.emit(tyreDetachedData2)

                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(TYRE_DETACHED_JSON_1, first)
                    assertEquals(TYRE_DETACHED_JSON_2, second)
                }
        }

    @Test
    fun `ブレーキ摩耗情報とnullをJSONでWebSocketへ送信する`() =
        testApplication {
            val repository = FakeLmuWindowsBrakeWearRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(repository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(EmptyLmuWindowsTyreDetachedRepository),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/brake_wear") {
                    repository.emit(null)
                    repository.emit(brakeWearData)

                    val unavailable = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    assertEquals("null", unavailable)

                    val message =
                        withTimeout(1_000) {
                            (incoming.receive() as Frame.Text).readText()
                        }
                    assertEquals(BRAKE_WEAR_JSON, message)
                }
        }

    @Test
    fun `ブレーキ摩耗情報は同一値でも毎回送信される`() =
        testApplication {
            val repository = FakeLmuWindowsBrakeWearRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(repository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(EmptyLmuWindowsTyreDetachedRepository),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                )
            }

            client
                .config {
                    install(WebSockets)
                }.webSocket("/ws/lmu_windows/brake_wear") {
                    repository.emit(brakeWearData)
                    repository.emit(brakeWearData)
                    repository.emit(null)

                    val first = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val second = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    val third = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }

                    assertEquals(BRAKE_WEAR_JSON, first)
                    assertEquals(BRAKE_WEAR_JSON, second)
                    assertEquals("null", third)
                }
        }

    @Test
    fun `KoDriverServerはstartで起動しstopで停止する`() {
        val port = ServerSocket(0).use { it.localPort }
        val server =
            KoDriverServer(
                useCases =
                    KoDriverServerUseCases(
                        lmuWindows =
                            LmuWindowsServerUseCases(
                                observeLmuWindowsRaceFlags =
                                    ObserveLmuWindowsRaceFlagsUseCase(
                                        FakeLmuWindowsFlagRepository(),
                                    ),
                                observeLmuWindowsNearbyVehicles =
                                    ObserveLmuWindowsNearbyVehiclesUseCase(
                                        EmptyLmuWindowsVehicleApproachRepository,
                                    ),
                                observeLmuWindowsVehicleDamage =
                                    ObserveLmuWindowsVehicleDamageUseCase(
                                        EmptyLmuWindowsVehicleDamageRepository,
                                    ),
                                observeLmuWindowsTyreCarcassTemperature =
                                    ObserveLmuWindowsTyreCarcassTemperatureUseCase(
                                        EmptyLmuWindowsTyreCarcassTemperatureRepository,
                                    ),
                                observeLmuWindowsBrakeTemperature =
                                    ObserveLmuWindowsBrakeTemperatureUseCase(
                                        EmptyLmuWindowsBrakeTemperatureRepository,
                                    ),
                                observeLmuWindowsVehicleClass =
                                    ObserveLmuWindowsVehicleClassUseCase(
                                        EmptyLmuWindowsVehicleClassRepository,
                                    ),
                                observeLmuWindowsTyreWear =
                                    ObserveLmuWindowsTyreWearUseCase(
                                        EmptyLmuWindowsTyreWearRepository,
                                    ),
                                observeLmuWindows = ObserveLmuWindowsUseCase(EmptyLmuWindowsRepository),
                                observeLmuWindowsVirtualEnergy =
                                    ObserveLmuWindowsVirtualEnergyUseCase(
                                        EmptyLmuWindowsVirtualEnergyRepository,
                                    ),
                                observeLmuWindowsPitStatus =
                                    ObserveLmuWindowsPitStatusUseCase(
                                        EmptyLmuWindowsPitStatusRepository,
                                    ),
                                observeLmuWindowsBrakeWear =
                                    ObserveLmuWindowsBrakeWearUseCase(EmptyLmuWindowsBrakeWearRepository),
                                observeLmuWindowsTyreDetached =
                                    ObserveLmuWindowsTyreDetachedUseCase(
                                        EmptyLmuWindowsTyreDetachedRepository,
                                    ),
                                observeLmuWindowsCarGap =
                                    ObserveLmuWindowsCarGapUseCase(EmptyLmuWindowsCarGapRepository),
                                observeLmuWindowsClassCarGap =
                                    ObserveLmuWindowsClassCarGapUseCase(EmptyLmuWindowsClassCarGapRepository),
                                observeLmuWindowsFfbClipping =
                                    ObserveLmuWindowsFfbClippingUseCase(EmptyLmuWindowsFfbClippingRepository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows =
                            emptyAceWindowsServerUseCases(),
                    ),
                port = port,
                host = "127.0.0.1",
            )
        server.serviceAdvertiser = KoDriverServiceAdvertiser(jmdnsFactory = { throw IOException("test") })
        server.start()
        try {
            val response = URI("http://127.0.0.1:$port/").toURL().readText()
            assertEquals("""{"status":"ok"}""", response)
        } finally {
            server.stop()
        }
    }

    @Test
    fun `全テレメトリをJSONで送信し同一値も継続配信する`() =
        testApplication {
            val repository = FakeLmuWindowsRepository()
            application {
                module(
                    KoDriverServerUseCases(
                        lmuWindows =
                            emptyLmuWindowsServerUseCases().copy(
                                observeLmuWindows = ObserveLmuWindowsUseCase(repository),
                            ),
                        acrWindows = emptyAcrWindowsServerUseCases(),
                        iracingWindows = emptyIracingWindowsServerUseCases(),
                        aceWindows = emptyAceWindowsServerUseCases(),
                    ),
                )
            }
            client.config { install(WebSockets) }.webSocket("/ws/lmu_windows/telemetry") {
                val telemetry =
                    timingTelemetryData1.copy(
                        timestampMs = 123456L,
                        engine = LmuWindowsEngineData(rpm = 6500.0, maxRpm = 9000.0, gear = 4),
                        inputs = LmuWindowsInputsData(throttle = 0.8, brake = 0.2, clutch = 0.1, steering = -0.3),
                        fuel = LmuWindowsFuelData(LmuWindowsFuelUnit(42.0), LmuWindowsFuelUnit(100.0)),
                        vehicle = LmuWindowsVehicleData(1.0, 2.0, 50.0, 100.0, 200.0, 300.0),
                    )
                val sendStarted = TimeSource.Monotonic.markNow()
                repeat(2) {
                    repository.emit(telemetry)
                    val message = withTimeout(1_000) { (incoming.receive() as Frame.Text).readText() }
                    assertEquals(telemetry, serverJson.decodeFromString<LmuWindowsTelemetryData>(message))
                }
                // 送信間隔の下限がルートに設定されていることを、2件目が届くまでの経過時間の下限で確かめる。
                assertTrue(sendStarted.elapsedNow() >= 100.milliseconds)
            }
        }

    @Test
    fun `createKoDriverServerはKoinから依存を解決してKoDriverServerを生成する`() {
        val koin =
            startKoin {
                modules(
                    module {
                        single<SimulatorProcessRepository> {
                            object : SimulatorProcessRepository {
                                override fun observeLaunchedSimulators(): Flow<Simulator> = emptyFlow()
                            }
                        }
                        single<LmuWindowsFlagRepository> { FakeLmuWindowsFlagRepository() }
                        single<LmuWindowsVehicleApproachRepository> { EmptyLmuWindowsVehicleApproachRepository }
                        single<LmuWindowsVehicleDamageRepository> { EmptyLmuWindowsVehicleDamageRepository }
                        single<LmuWindowsTyreCarcassTemperatureRepository> {
                            EmptyLmuWindowsTyreCarcassTemperatureRepository
                        }
                        single<LmuWindowsBrakeTemperatureRepository> {
                            EmptyLmuWindowsBrakeTemperatureRepository
                        }
                        single<LmuWindowsVehicleClassRepository> { EmptyLmuWindowsVehicleClassRepository }
                        single<LmuWindowsTyreWearRepository> { EmptyLmuWindowsTyreWearRepository }
                        single<LmuWindowsRepository> { EmptyLmuWindowsRepository }
                        single<LmuWindowsVirtualEnergyRepository> { EmptyLmuWindowsVirtualEnergyRepository }
                        single<AceWindowsFuelRepository> { EmptyAceWindowsFuelRepository }
                        single<AceWindowsFlagRepository> { EmptyAceWindowsFlagRepository }
                        single<AceWindowsStatusRepository> { EmptyAceWindowsStatusRepository }
                        single<AceWindowsBrakeTemperatureRepository> { FakeAceWindowsBrakeTemperatureRepository() }
                        single<AceWindowsTyreCarcassTemperatureRepository> {
                            EmptyAceWindowsTyreCarcassTemperatureRepository
                        }
                        single<AceWindowsVehicleApproachRepository> { EmptyAceWindowsVehicleApproachRepository }
                        single<AceWindowsMyBestLapRepository> { EmptyAceWindowsMyBestLapRepository }
                        single<AceWindowsCarGapRepository> { EmptyAceWindowsCarGapRepository }
                        single<AceWindowsOverallPositionRepository> { EmptyAceWindowsOverallPositionRepository }
                        single<AceWindowsFfbClippingRepository> { EmptyAceWindowsFfbClippingRepository }
                        single<AceWindowsRemainingFuelLapsRepository> {
                            EmptyAceWindowsRemainingFuelLapsRepository
                        }
                        single<LmuWindowsPitStatusRepository> { EmptyLmuWindowsPitStatusRepository }
                        single<LmuWindowsBrakeWearRepository> { EmptyLmuWindowsBrakeWearRepository }
                        single<LmuWindowsTyreDetachedRepository> { EmptyLmuWindowsTyreDetachedRepository }
                        single<LmuWindowsCarGapRepository> { EmptyLmuWindowsCarGapRepository }
                        single<LmuWindowsClassCarGapRepository> { EmptyLmuWindowsClassCarGapRepository }
                        single<LmuWindowsFfbClippingRepository> { EmptyLmuWindowsFfbClippingRepository }
                        single<AcrWindowsVehicleRepository> { mockk() }
                        single<AcrWindowsStatusRepository> { mockk() }
                        single<IracingWindowsStatusRepository> { mockk() }
                        single<IracingWindowsTelemetryRepository> { mockk() }
                        single<AcrWindowsStageProgressRepository> { mockk() }
                    },
                )
            }.koin
        try {
            val server = createKoDriverServer(koin)
            assertNotNull(server)
        } finally {
            stopKoin()
        }
    }
}

// --- テストデータ ---

private val greenFlagData =
    LmuWindowsRaceFlagsData(
        gamePhase = SessionPhase.GREEN_FLAG,
        yellowFlagState = SessionYellowFlagState.NONE,
        sectorFlags = listOf(SectorFlagState.CLEAR, SectorFlagState.YELLOW, SectorFlagState.CLEAR),
        playerFlag = PrimaryFlag.BLUE,
        playerUnderYellow = true,
    )

private val yellowFlagData =
    LmuWindowsRaceFlagsData(
        gamePhase = SessionPhase.FULL_COURSE_YELLOW,
        yellowFlagState = SessionYellowFlagState.PENDING,
        sectorFlags = listOf(SectorFlagState.YELLOW, SectorFlagState.YELLOW, SectorFlagState.YELLOW),
        playerFlag = PrimaryFlag.UNKNOWN,
        playerUnderYellow = true,
    )

private const val GREEN_FLAG_JSON =
    """{"gamePhase":"GREEN_FLAG","yellowFlagState":"NONE","sectorFlags":["CLEAR","YELLOW","CLEAR"],""" +
        """"playerFlag":"BLUE","playerUnderYellow":true,"playerFinishStatus":"NONE"}"""

private const val YELLOW_FLAG_JSON =
    """{"gamePhase":"FULL_COURSE_YELLOW","yellowFlagState":"PENDING","sectorFlags":["YELLOW","YELLOW","YELLOW"],""" +
        """"playerFlag":"UNKNOWN","playerUnderYellow":true,"playerFinishStatus":"NONE"}"""

private val vehicleApproachDataLeft =
    LmuWindowsNearbyVehiclesData(
        listOf(LmuWindowsNearbyVehicleData(vehicleId = 3, lateralMeters = -1.5, longitudinalMeters = 0.5)),
    )

private val vehicleApproachDataRight =
    LmuWindowsNearbyVehiclesData(
        listOf(LmuWindowsNearbyVehicleData(vehicleId = 5, lateralMeters = 2.0, longitudinalMeters = -4.0)),
    )

private const val VEHICLE_APPROACH_LEFT_JSON =
    """{"vehicles":[{"vehicleId":3,"lateralMeters":-1.5,"longitudinalMeters":0.5}]}"""

private const val VEHICLE_APPROACH_RIGHT_JSON =
    """{"vehicles":[{"vehicleId":5,"lateralMeters":2.0,"longitudinalMeters":-4.0}]}"""

private val overheatingDamage =
    LmuWindowsVehicleDamageData(
        overheating = true,
        partDetached = false,
        lastImpactMagnitude = 0.5,
    )

private val partDetachedDamage =
    LmuWindowsVehicleDamageData(
        overheating = false,
        partDetached = true,
        lastImpactMagnitude = 1.2,
    )

private const val OVERHEATING_DAMAGE_JSON =
    """{"overheating":true,"partDetached":false,"lastImpactMagnitude":0.5}"""

private const val PART_DETACHED_DAMAGE_JSON =
    """{"overheating":false,"partDetached":true,"lastImpactMagnitude":1.2}"""

private val tyreCarcassTemperatureData1 =
    LmuWindowsTyreCarcassTemperatureData(
        wheels =
            mapOf(
                WheelIndex.FRONT_LEFT to CelsiusReading(80.0f),
                WheelIndex.FRONT_RIGHT to CelsiusReading(82.0f),
                WheelIndex.REAR_LEFT to CelsiusReading(85.0f),
                WheelIndex.REAR_RIGHT to CelsiusReading(87.0f),
            ),
    )

private val tyreCarcassTemperatureData2 =
    LmuWindowsTyreCarcassTemperatureData(
        wheels =
            mapOf(
                WheelIndex.FRONT_LEFT to CelsiusReading(90.0f),
                WheelIndex.FRONT_RIGHT to CelsiusReading(91.0f),
                WheelIndex.REAR_LEFT to CelsiusReading(92.0f),
                WheelIndex.REAR_RIGHT to CelsiusReading(93.0f),
            ),
    )

private const val TYRE_CARCASS_TEMPERATURE_JSON_1 =
    """{"wheels":{"FRONT_LEFT":80.0,"FRONT_RIGHT":82.0,"REAR_LEFT":85.0,"REAR_RIGHT":87.0}}"""

private const val TYRE_CARCASS_TEMPERATURE_JSON_2 =
    """{"wheels":{"FRONT_LEFT":90.0,"FRONT_RIGHT":91.0,"REAR_LEFT":92.0,"REAR_RIGHT":93.0}}"""

private val brakeTemperatureData1 =
    LmuWindowsBrakeTemperatureData(
        wheels =
            mapOf(
                WheelIndex.FRONT_LEFT to CelsiusReading(320.0f),
                WheelIndex.FRONT_RIGHT to CelsiusReading(325.0f),
                WheelIndex.REAR_LEFT to CelsiusReading(280.0f),
                WheelIndex.REAR_RIGHT to CelsiusReading(285.0f),
            ),
    )

private val brakeTemperatureData2 =
    LmuWindowsBrakeTemperatureData(
        wheels =
            mapOf(
                WheelIndex.FRONT_LEFT to CelsiusReading(330.0f),
                WheelIndex.FRONT_RIGHT to CelsiusReading(331.0f),
                WheelIndex.REAR_LEFT to CelsiusReading(290.0f),
                WheelIndex.REAR_RIGHT to CelsiusReading(291.0f),
            ),
    )

private const val BRAKE_TEMPERATURE_JSON_1 =
    """{"wheels":{"FRONT_LEFT":320.0,"FRONT_RIGHT":325.0,"REAR_LEFT":280.0,"REAR_RIGHT":285.0}}"""

private const val BRAKE_TEMPERATURE_JSON_2 =
    """{"wheels":{"FRONT_LEFT":330.0,"FRONT_RIGHT":331.0,"REAR_LEFT":290.0,"REAR_RIGHT":291.0}}"""

private val vehicleClassData1 = LmuWindowsVehicleClassData.fromRawValue("Hypercar")

private val vehicleClassData2 = LmuWindowsVehicleClassData.fromRawValue("LMP2")

private const val VEHICLE_CLASS_JSON_1 = """{"name":"Hypercar"}"""

private const val VEHICLE_CLASS_JSON_2 = """{"name":"LMP2"}"""

private val tyreWearData1 =
    LmuWindowsTyreWearData(
        wheels =
            mapOf(
                WheelIndex.FRONT_LEFT to LmuWindowsTyreWearRatio(0.8),
                WheelIndex.FRONT_RIGHT to LmuWindowsTyreWearRatio(0.82),
                WheelIndex.REAR_LEFT to LmuWindowsTyreWearRatio(0.85),
                WheelIndex.REAR_RIGHT to LmuWindowsTyreWearRatio(0.87),
            ),
    )

private val tyreWearData2 =
    LmuWindowsTyreWearData(
        wheels =
            mapOf(
                WheelIndex.FRONT_LEFT to LmuWindowsTyreWearRatio(0.5),
                WheelIndex.FRONT_RIGHT to LmuWindowsTyreWearRatio(0.51),
                WheelIndex.REAR_LEFT to LmuWindowsTyreWearRatio(0.52),
                WheelIndex.REAR_RIGHT to LmuWindowsTyreWearRatio(0.53),
            ),
    )

private const val TYRE_WEAR_JSON_1 =
    """{"wheels":{"FRONT_LEFT":0.8,"FRONT_RIGHT":0.82,"REAR_LEFT":0.85,"REAR_RIGHT":0.87}}"""

private const val TYRE_WEAR_JSON_2 =
    """{"wheels":{"FRONT_LEFT":0.5,"FRONT_RIGHT":0.51,"REAR_LEFT":0.52,"REAR_RIGHT":0.53}}"""

private val tyreDetachedData1 =
    LmuWindowsTyreDetachedData(
        wheels =
            mapOf(
                WheelIndex.FRONT_LEFT to false,
                WheelIndex.FRONT_RIGHT to false,
                WheelIndex.REAR_LEFT to false,
                WheelIndex.REAR_RIGHT to false,
            ),
    )

private val tyreDetachedData2 =
    LmuWindowsTyreDetachedData(
        wheels =
            mapOf(
                WheelIndex.FRONT_LEFT to true,
                WheelIndex.FRONT_RIGHT to false,
                WheelIndex.REAR_LEFT to false,
                WheelIndex.REAR_RIGHT to false,
            ),
    )

private const val TYRE_DETACHED_JSON_1 =
    """{"wheels":{"FRONT_LEFT":false,"FRONT_RIGHT":false,"REAR_LEFT":false,"REAR_RIGHT":false}}"""

private const val TYRE_DETACHED_JSON_2 =
    """{"wheels":{"FRONT_LEFT":true,"FRONT_RIGHT":false,"REAR_LEFT":false,"REAR_RIGHT":false}}"""

// --- Fake リポジトリ ---

private class FakeLmuWindowsFlagRepository : LmuWindowsFlagRepository {
    private val channel = Channel<LmuWindowsRaceFlagsData>(capacity = Channel.UNLIMITED)

    override fun flagStream(): Flow<LmuWindowsRaceFlagsData> = channel.receiveAsFlow()

    fun emit(data: LmuWindowsRaceFlagsData) {
        channel.trySend(data).getOrThrow()
    }
}

private class FakeLmuWindowsVehicleApproachRepository : LmuWindowsVehicleApproachRepository {
    private val channel = Channel<LmuWindowsNearbyVehiclesData>(capacity = Channel.UNLIMITED)

    override fun nearbyVehiclesStream(): Flow<LmuWindowsNearbyVehiclesData> = channel.receiveAsFlow()

    fun emit(data: LmuWindowsNearbyVehiclesData) {
        channel.trySend(data).getOrThrow()
    }
}

private object EmptyLmuWindowsVehicleApproachRepository : LmuWindowsVehicleApproachRepository {
    override fun nearbyVehiclesStream(): Flow<LmuWindowsNearbyVehiclesData> = emptyFlow()
}

private object EmptyLmuWindowsVehicleDamageRepository : LmuWindowsVehicleDamageRepository {
    override fun vehicleDamageStream(): Flow<LmuWindowsVehicleDamageData> = emptyFlow()
}

private class FakeLmuWindowsVehicleDamageRepository : LmuWindowsVehicleDamageRepository {
    private val channel = Channel<LmuWindowsVehicleDamageData>(capacity = Channel.UNLIMITED)

    override fun vehicleDamageStream(): Flow<LmuWindowsVehicleDamageData> = channel.receiveAsFlow()

    fun emit(data: LmuWindowsVehicleDamageData) {
        channel.trySend(data).getOrThrow()
    }
}

private object EmptyLmuWindowsTyreCarcassTemperatureRepository : LmuWindowsTyreCarcassTemperatureRepository {
    override fun tyreCarcassTemperatureStream(): Flow<LmuWindowsTyreCarcassTemperatureData> = emptyFlow()
}

private object EmptyLmuWindowsBrakeTemperatureRepository : LmuWindowsBrakeTemperatureRepository {
    override fun brakeTemperatureStream(): Flow<LmuWindowsBrakeTemperatureData> = emptyFlow()
}

private class FakeLmuWindowsTyreCarcassTemperatureRepository : LmuWindowsTyreCarcassTemperatureRepository {
    private val channel = Channel<LmuWindowsTyreCarcassTemperatureData>(capacity = Channel.UNLIMITED)

    override fun tyreCarcassTemperatureStream(): Flow<LmuWindowsTyreCarcassTemperatureData> = channel.receiveAsFlow()

    fun emit(data: LmuWindowsTyreCarcassTemperatureData) {
        channel.trySend(data).getOrThrow()
    }
}

private class FakeLmuWindowsBrakeTemperatureRepository : LmuWindowsBrakeTemperatureRepository {
    private val channel = Channel<LmuWindowsBrakeTemperatureData>(capacity = Channel.UNLIMITED)

    override fun brakeTemperatureStream(): Flow<LmuWindowsBrakeTemperatureData> = channel.receiveAsFlow()

    fun emit(data: LmuWindowsBrakeTemperatureData) {
        channel.trySend(data).getOrThrow()
    }
}

private object EmptyLmuWindowsVehicleClassRepository : LmuWindowsVehicleClassRepository {
    override fun vehicleClassStream(): Flow<LmuWindowsVehicleClassData> = emptyFlow()
}

private class FakeLmuWindowsVehicleClassRepository : LmuWindowsVehicleClassRepository {
    private val channel = Channel<LmuWindowsVehicleClassData>(capacity = Channel.UNLIMITED)

    override fun vehicleClassStream(): Flow<LmuWindowsVehicleClassData> = channel.receiveAsFlow()

    fun emit(data: LmuWindowsVehicleClassData) {
        channel.trySend(data).getOrThrow()
    }
}

private object EmptyLmuWindowsTyreWearRepository : LmuWindowsTyreWearRepository {
    override fun tyreWearStream(): Flow<LmuWindowsTyreWearData> = emptyFlow()
}

private class FakeLmuWindowsTyreWearRepository : LmuWindowsTyreWearRepository {
    private val channel = Channel<LmuWindowsTyreWearData>(capacity = Channel.UNLIMITED)

    override fun tyreWearStream(): Flow<LmuWindowsTyreWearData> = channel.receiveAsFlow()

    fun emit(data: LmuWindowsTyreWearData) {
        channel.trySend(data).getOrThrow()
    }
}

private object EmptyLmuWindowsRepository : LmuWindowsRepository {
    override fun telemetryStream(): Flow<LmuWindowsTelemetryData> = emptyFlow()

    override suspend fun isConnected(): Boolean = false

    override suspend fun disconnect() = Unit
}

private class FakeLmuWindowsRepository : LmuWindowsRepository {
    private val channel = Channel<LmuWindowsTelemetryData>(capacity = Channel.UNLIMITED)

    override fun telemetryStream(): Flow<LmuWindowsTelemetryData> = channel.receiveAsFlow()

    override suspend fun isConnected(): Boolean = false

    override suspend fun disconnect() = Unit

    fun emit(data: LmuWindowsTelemetryData) {
        channel.trySend(data).getOrThrow()
    }
}

private val emptyWheels =
    WheelIndex.entries.associateWith {
        LmuWindowsTyreWheelData(
            surfaceTemperature = CelsiusReading(0f),
            carcassTemperature = CelsiusReading(0f),
            brakeTemperature = CelsiusReading(0f),
            pressureKpa = PressureKpa(0.0),
            wear = LmuWindowsTyreWearRatio(0.0),
        )
    }

private val timingTelemetryData1 =
    LmuWindowsTelemetryData(
        timestampMs = 0L,
        engine = LmuWindowsEngineData(rpm = 0.0, maxRpm = 0.0, gear = 0),
        inputs = LmuWindowsInputsData(throttle = 0.0, brake = 0.0, clutch = 0.0, steering = 0.0),
        tyres = LmuWindowsTyreData(wheels = emptyWheels),
        fuel = LmuWindowsFuelData(currentLiters = LmuWindowsFuelUnit(0.0), capacityLiters = LmuWindowsFuelUnit(0.0)),
        timing =
            LmuWindowsTimingData(
                currentLapTimeMs = 65_000L,
                lastLapTimeMs = 90_000L,
                bestLapTimeMs = 88_000L,
                sector1Ms = 30_000L,
                sector1And2Ms = 28_000L,
                currentLap = 3,
                maxLaps = 10,
            ),
        vehicle =
            LmuWindowsVehicleData(
                localVelocityX = 0.0,
                localVelocityY = 0.0,
                localVelocityZ = 0.0,
                positionX = 0.0,
                positionY = 0.0,
                positionZ = 0.0,
            ),
    )

private val virtualEnergyData1 =
    LmuWindowsVirtualEnergyData(remainingRatio = LmuWindowsVirtualEnergyRatio(0.5), session = 10)
private val virtualEnergyData2 =
    LmuWindowsVirtualEnergyData(remainingRatio = LmuWindowsVirtualEnergyRatio(0.3), session = 10)

private const val VIRTUAL_ENERGY_JSON_1 = """{"remainingRatio":0.5,"session":10}"""
private const val VIRTUAL_ENERGY_JSON_2 = """{"remainingRatio":0.3,"session":10}"""

private object EmptyLmuWindowsVirtualEnergyRepository : LmuWindowsVirtualEnergyRepository {
    override fun virtualEnergyStream(): Flow<LmuWindowsVirtualEnergyData> = emptyFlow()
}

private class FakeLmuWindowsVirtualEnergyRepository : LmuWindowsVirtualEnergyRepository {
    private val channel = Channel<LmuWindowsVirtualEnergyData>(capacity = Channel.UNLIMITED)

    override fun virtualEnergyStream(): Flow<LmuWindowsVirtualEnergyData> = channel.receiveAsFlow()

    fun emit(data: LmuWindowsVirtualEnergyData) {
        channel.trySend(data).getOrThrow()
    }
}

private val aceFuelData1 = AceWindowsFuelData(remainingPercent = FuelPercent(42.0))
private val aceFuelData2 = AceWindowsFuelData(remainingPercent = FuelPercent(28.5))

private const val ACE_FUEL_JSON_1 = """{"remainingPercent":42.0}"""
private const val ACE_FUEL_JSON_2 = """{"remainingPercent":28.5}"""

private object EmptyAceWindowsFuelRepository : AceWindowsFuelRepository {
    override fun fuelStream(): Flow<AceWindowsFuelData> = emptyFlow()

    override suspend fun isConnected(): Boolean = false
}

private class FakeAceWindowsFuelRepository : AceWindowsFuelRepository {
    private val channel = Channel<AceWindowsFuelData>(capacity = Channel.UNLIMITED)

    override fun fuelStream(): Flow<AceWindowsFuelData> = channel.receiveAsFlow()

    override suspend fun isConnected(): Boolean = false

    fun emit(data: AceWindowsFuelData) {
        channel.trySend(data).getOrThrow()
    }
}

private val aceFlagData1 = AceWindowsFlagData(flag = AceWindowsFlagType.BLUE_FLAG)
private val aceFlagData2 = AceWindowsFlagData(flag = AceWindowsFlagType.YELLOW_FLAG)

private const val ACE_FLAG_JSON_1 = """{"flag":"BLUE_FLAG"}"""
private const val ACE_FLAG_JSON_2 = """{"flag":"YELLOW_FLAG"}"""

private object EmptyAceWindowsFlagRepository : AceWindowsFlagRepository {
    override fun flagStream(): Flow<AceWindowsFlagData> = emptyFlow()
}

private class FakeAceWindowsFlagRepository : AceWindowsFlagRepository {
    private val channel = Channel<AceWindowsFlagData>(capacity = Channel.UNLIMITED)

    override fun flagStream(): Flow<AceWindowsFlagData> = channel.receiveAsFlow()

    fun emit(data: AceWindowsFlagData) {
        channel.trySend(data).getOrThrow()
    }
}

private val aceStatusData1 = AceWindowsStatusData(status = AceWindowsStatusType.LIVE)
private val aceStatusData2 = AceWindowsStatusData(status = AceWindowsStatusType.PAUSE)

private const val ACE_STATUS_JSON_1 = """{"status":"LIVE","carLocation":"UNASSIGNED"}"""
private const val ACE_STATUS_JSON_2 = """{"status":"PAUSE","carLocation":"UNASSIGNED"}"""

private object EmptyAceWindowsStatusRepository : AceWindowsStatusRepository {
    override fun statusStream(): Flow<AceWindowsStatusData> = emptyFlow()
}

private class FakeAceWindowsStatusRepository : AceWindowsStatusRepository {
    private val channel = Channel<AceWindowsStatusData>(capacity = Channel.UNLIMITED)

    override fun statusStream(): Flow<AceWindowsStatusData> = channel.receiveAsFlow()

    fun emit(data: AceWindowsStatusData) {
        channel.trySend(data).getOrThrow()
    }
}

private class FakeAceWindowsTyreCarcassTemperatureRepository : AceWindowsTyreCarcassTemperatureRepository {
    private val channel = Channel<AceWindowsTyreCarcassTemperatureData>(Channel.UNLIMITED)

    override fun tyreCarcassTemperatureStream(): Flow<AceWindowsTyreCarcassTemperatureData> = channel.receiveAsFlow()

    fun emit(data: AceWindowsTyreCarcassTemperatureData) {
        channel.trySend(data)
    }
}

private class FakeAceWindowsBrakeTemperatureRepository : AceWindowsBrakeTemperatureRepository {
    private val channel = Channel<AceWindowsBrakeTemperatureData>(Channel.UNLIMITED)

    override fun brakeTemperatureStream(): Flow<AceWindowsBrakeTemperatureData> = channel.receiveAsFlow()

    fun emit(data: AceWindowsBrakeTemperatureData) {
        channel.trySend(data)
    }
}

private object EmptyAceWindowsTyreCarcassTemperatureRepository : AceWindowsTyreCarcassTemperatureRepository {
    override fun tyreCarcassTemperatureStream(): Flow<AceWindowsTyreCarcassTemperatureData> = emptyFlow()
}

private object EmptyAceWindowsVehicleApproachRepository : AceWindowsVehicleApproachRepository {
    override fun vehicleApproachStream(): Flow<AceWindowsVehicleApproachData> = emptyFlow()
}

private object EmptyAceWindowsMyBestLapRepository : AceWindowsMyBestLapRepository {
    override fun myBestLapStream(): Flow<AceWindowsMyBestLapData> = emptyFlow()
}

private object EmptyAceWindowsRemainingFuelLapsRepository : AceWindowsRemainingFuelLapsRepository {
    override fun remainingFuelLapsStream(): Flow<AceWindowsRemainingFuelLapsData> = emptyFlow()
}

private class FakeAceWindowsVehicleApproachRepository : AceWindowsVehicleApproachRepository {
    private val channel = Channel<AceWindowsVehicleApproachData>(capacity = Channel.UNLIMITED)

    override fun vehicleApproachStream(): Flow<AceWindowsVehicleApproachData> = channel.receiveAsFlow()

    fun emit(data: AceWindowsVehicleApproachData) {
        channel.trySend(data).getOrThrow()
    }
}

private val aceVehicleApproachData =
    AceWindowsVehicleApproachData(nearbyVehicles = listOf(AceWindowsNearbyVehicleData(distanceMeters = 12.5)))

private const val ACE_VEHICLE_APPROACH_JSON = """{"nearbyVehicles":[{"distanceMeters":12.5}]}"""

private class FakeAceWindowsMyBestLapRepository : AceWindowsMyBestLapRepository {
    private val channel = Channel<AceWindowsMyBestLapData>(capacity = Channel.UNLIMITED)

    override fun myBestLapStream(): Flow<AceWindowsMyBestLapData> = channel.receiveAsFlow()

    fun emit(data: AceWindowsMyBestLapData) {
        channel.trySend(data).getOrThrow()
    }
}

private val aceBestLapTimeData = AceWindowsMyBestLapData(bestLapTimeMs = 95_123, currentLap = 3)

private const val ACE_BEST_LAP_TIME_JSON = """{"bestLapTimeMs":95123,"currentLap":3}"""

private class FakeAceWindowsRemainingFuelLapsRepository : AceWindowsRemainingFuelLapsRepository {
    private val channel = Channel<AceWindowsRemainingFuelLapsData>(capacity = Channel.UNLIMITED)

    override fun remainingFuelLapsStream(): Flow<AceWindowsRemainingFuelLapsData> = channel.receiveAsFlow()

    fun emit(data: AceWindowsRemainingFuelLapsData) {
        channel.trySend(data).getOrThrow()
    }
}

private val aceRemainingFuelLapsData = AceWindowsRemainingFuelLapsData(remainingLaps = 2.5f)

private const val ACE_REMAINING_FUEL_LAPS_JSON = """{"remainingLaps":2.5}"""

private val pitStatusData1 =
    LmuWindowsPitStatusData(inPits = true, pitState = LmuWindowsPitState.ENTERING, inGarageStall = false)
private val pitStatusData2 =
    LmuWindowsPitStatusData(inPits = false, pitState = LmuWindowsPitState.NONE, inGarageStall = true)

private const val PIT_STATUS_JSON_1 = """{"inPits":true,"pitState":"ENTERING","inGarageStall":false}"""
private const val PIT_STATUS_JSON_2 = """{"inPits":false,"pitState":"NONE","inGarageStall":true}"""

private object EmptyLmuWindowsPitStatusRepository : LmuWindowsPitStatusRepository {
    override fun pitStatusStream(): Flow<LmuWindowsPitStatusData> = emptyFlow()
}

private class FakeLmuWindowsPitStatusRepository : LmuWindowsPitStatusRepository {
    private val channel = Channel<LmuWindowsPitStatusData>(capacity = Channel.UNLIMITED)

    override fun pitStatusStream(): Flow<LmuWindowsPitStatusData> = channel.receiveAsFlow()

    fun emit(data: LmuWindowsPitStatusData) {
        channel.trySend(data).getOrThrow()
    }
}

private object EmptyLmuWindowsTyreDetachedRepository : LmuWindowsTyreDetachedRepository {
    override fun tyreDetachedStream(): Flow<LmuWindowsTyreDetachedData> = emptyFlow()
}

private class FakeLmuWindowsTyreDetachedRepository : LmuWindowsTyreDetachedRepository {
    private val channel = Channel<LmuWindowsTyreDetachedData>(capacity = Channel.UNLIMITED)

    override fun tyreDetachedStream(): Flow<LmuWindowsTyreDetachedData> = channel.receiveAsFlow()

    fun emit(data: LmuWindowsTyreDetachedData) {
        channel.trySend(data).getOrThrow()
    }
}

private val brakeWearData =
    LmuWindowsBrakeWearData(
        wheels = mapOf(WheelIndex.FRONT_LEFT to BrakeThicknessMeters(0.03f)),
    )

private const val BRAKE_WEAR_JSON = """{"wheels":{"FRONT_LEFT":0.03}}"""

private object EmptyLmuWindowsBrakeWearRepository : LmuWindowsBrakeWearRepository {
    override fun brakeWearStream(): Flow<LmuWindowsBrakeWearData?> = emptyFlow()
}

private class FakeLmuWindowsBrakeWearRepository : LmuWindowsBrakeWearRepository {
    private val channel = Channel<LmuWindowsBrakeWearData?>(capacity = Channel.UNLIMITED)

    override fun brakeWearStream(): Flow<LmuWindowsBrakeWearData?> = channel.receiveAsFlow()

    fun emit(data: LmuWindowsBrakeWearData?) {
        channel.trySend(data).getOrThrow()
    }
}

private object EmptyLmuWindowsCarGapRepository : LmuWindowsCarGapRepository {
    override fun carGapStream(): Flow<LmuWindowsCarGapData> = emptyFlow()
}

private class FakeLmuWindowsCarGapRepository : LmuWindowsCarGapRepository {
    private val channel = Channel<LmuWindowsCarGapData>(capacity = Channel.UNLIMITED)

    override fun carGapStream(): Flow<LmuWindowsCarGapData> = channel.receiveAsFlow()

    fun emit(data: LmuWindowsCarGapData) {
        channel.trySend(data).getOrThrow()
    }
}

private val carGapData1 = LmuWindowsCarGapData(1.25, -2.5, 0.0, 4.75, 1.5, 8.25)
private val carGapData2 = LmuWindowsCarGapData(2.0, 3.0, 4.0, 5.0)

private const val CAR_GAP_JSON_1 =
    """{"timeGapCarAheadSeconds":1.25,"timeGapCarBehindSeconds":-2.5,""" +
        """"timeGapPlaceAheadSeconds":0.0,"timeGapPlaceBehindSeconds":4.75,""" +
        """"overallGapAheadSeconds":1.5,"overallGapBehindSeconds":8.25}"""
private const val CAR_GAP_JSON_2 =
    """{"timeGapCarAheadSeconds":2.0,"timeGapCarBehindSeconds":3.0,""" +
        """"timeGapPlaceAheadSeconds":4.0,"timeGapPlaceBehindSeconds":5.0,""" +
        """"overallGapAheadSeconds":null,"overallGapBehindSeconds":null}"""

private object EmptyLmuWindowsClassCarGapRepository : LmuWindowsClassCarGapRepository {
    override fun classCarGapStream(): Flow<LmuWindowsClassCarGapData> = emptyFlow()
}

private object EmptyLmuWindowsFfbClippingRepository : LmuWindowsFfbClippingRepository {
    override fun ffbClippingStream(): Flow<LmuWindowsFfbClippingData> = emptyFlow()
}

private class FakeLmuWindowsFfbClippingRepository : LmuWindowsFfbClippingRepository {
    private val channel = Channel<LmuWindowsFfbClippingData>(capacity = Channel.UNLIMITED)

    override fun ffbClippingStream(): Flow<LmuWindowsFfbClippingData> = channel.receiveAsFlow()

    fun emit(data: LmuWindowsFfbClippingData) {
        channel.trySend(data).getOrThrow()
    }
}

private class FakeLmuWindowsClassCarGapRepository : LmuWindowsClassCarGapRepository {
    private val channel = Channel<LmuWindowsClassCarGapData>(capacity = Channel.UNLIMITED)

    override fun classCarGapStream(): Flow<LmuWindowsClassCarGapData> = channel.receiveAsFlow()

    fun emit(data: LmuWindowsClassCarGapData) {
        channel.trySend(data).getOrThrow()
    }
}

private val classCarGapData1 = LmuWindowsClassCarGapData(1.25, 2.5, classPosition = 2, classVehicleCount = 3)
private val classCarGapData2 = LmuWindowsClassCarGapData(null, 3.0, classPosition = 1, classVehicleCount = 4)

private const val CLASS_CAR_GAP_JSON_1 =
    """{"gapAheadSeconds":1.25,"gapBehindSeconds":2.5,"classPosition":2,"classVehicleCount":3}"""
private const val CLASS_CAR_GAP_JSON_2 =
    """{"gapAheadSeconds":null,"gapBehindSeconds":3.0,"classPosition":1,"classVehicleCount":4}"""

private object EmptyAceWindowsCarGapRepository : AceWindowsCarGapRepository {
    override fun carGapStream(): Flow<AceWindowsCarGapData> = emptyFlow()
}

private object EmptyAceWindowsOverallPositionRepository : AceWindowsOverallPositionRepository {
    override fun overallPositionStream(): Flow<AceWindowsOverallPositionData> = emptyFlow()
}

private object EmptyAceWindowsFfbClippingRepository : AceWindowsFfbClippingRepository {
    override fun ffbClippingStream(): Flow<AceWindowsFfbClippingData> = emptyFlow()
}

private class FakeAceWindowsFfbClippingRepository : AceWindowsFfbClippingRepository {
    private val channel = Channel<AceWindowsFfbClippingData>(capacity = Channel.UNLIMITED)

    override fun ffbClippingStream(): Flow<AceWindowsFfbClippingData> = channel.receiveAsFlow()

    fun emit(data: AceWindowsFfbClippingData) {
        channel.trySend(data).getOrThrow()
    }
}

private class FakeAceWindowsCarGapRepository : AceWindowsCarGapRepository {
    private val channel = Channel<AceWindowsCarGapData>(capacity = Channel.UNLIMITED)

    override fun carGapStream(): Flow<AceWindowsCarGapData> = channel.receiveAsFlow()

    fun emit(data: AceWindowsCarGapData) {
        channel.trySend(data).getOrThrow()
    }
}

private val aceCarGapData = AceWindowsCarGapData(gapAheadSeconds = -1.5f, gapBehindSeconds = 2.25f)

private const val ACE_GAP_JSON =
    """{"gapAheadSeconds":-1.5,"gapBehindSeconds":2.25,"debugActiveCars":null,"debugRawWords":[]}"""

private class FakeAceWindowsOverallPositionRepository : AceWindowsOverallPositionRepository {
    private val channel = Channel<AceWindowsOverallPositionData>(capacity = Channel.UNLIMITED)

    override fun overallPositionStream(): Flow<AceWindowsOverallPositionData> = channel.receiveAsFlow()

    fun emit(data: AceWindowsOverallPositionData) {
        channel.trySend(data).getOrThrow()
    }
}

private val aceOverallPositionData = AceWindowsOverallPositionData(position = 2, totalDrivers = 20)

private const val ACE_OVERALL_POSITION_JSON = """{"position":2,"totalDrivers":20}"""

private val aceFfbClippingData = AceWindowsFfbClippingData(ffbStrength = 1.0f)

private val lmuFfbClippingData = LmuWindowsFfbClippingData(ffbTorque = 1.0f)
private const val LMU_FFB_CLIPPING_JSON = """{"ffbTorque":1.0}"""
private const val ACE_FFB_CLIPPING_JSON = """{"ffbStrength":1.0}"""
