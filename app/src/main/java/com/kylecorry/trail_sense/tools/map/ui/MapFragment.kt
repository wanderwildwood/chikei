package com.kylecorry.trail_sense.tools.map.ui

import com.kylecorry.trail_sense.shared.Notices
import com.kylecorry.trail_sense.tools.map.forage.ForageBox
import com.kylecorry.trail_sense.tools.map.streets.Streets
import com.kylecorry.trail_sense.tools.map.forage.Forage
import com.kylecorry.trail_sense.tools.map.geocache.GeocacheIntake
import com.kylecorry.trail_sense.tools.map.geocache.Geocaches
import com.kylecorry.trail_sense.shared.map_layers.preferences.repo.MapLayerPreferenceRepo
import com.kylecorry.andromeda.core.cache.DependencyRegistry
import com.kylecorry.trail_sense.tools.tools.infrastructure.getFeatureState
import com.kylecorry.trail_sense.shared.FeatureState
import com.kylecorry.trail_sense.tools.tools.infrastructure.Tools
import com.kylecorry.trail_sense.tools.paths.ui.commands.ToggleBacktrackCommand
import com.kylecorry.trail_sense.tools.paths.ui.commands.ChangeBacktrackFrequencyCommand
import androidx.lifecycle.lifecycleScope
import com.kylecorry.trail_sense.tools.paths.PathsToolRegistration
import androidx.navigation.fragment.findNavController
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import com.kylecorry.andromeda.alerts.Alerts
import com.kylecorry.andromeda.pickers.CoroutinePickers
import com.kylecorry.trail_sense.tools.map.sources.SavedArea
import com.kylecorry.trail_sense.tools.map.sources.SavedAreas
import com.kylecorry.trail_sense.tools.map.sources.TopoCredits
import com.kylecorry.trail_sense.tools.map.sources.TopoMapSource
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import android.view.View
import com.kylecorry.trail_sense.shared.sensors.gps.ISatelliteGPS
import com.kylecorry.trail_sense.shared.views.LocationDataPointView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.os.BundleCompat
import androidx.core.view.isVisible
import com.google.android.material.button.MaterialButton
import com.kylecorry.andromeda.core.coroutines.BackgroundMinimumState
import com.kylecorry.luna.concurrency.onMain
import com.kylecorry.andromeda.core.system.GeoUri
import com.kylecorry.andromeda.core.tryOrNothing
import com.kylecorry.andromeda.core.ui.useCallback
import com.kylecorry.andromeda.core.ui.useService
import com.kylecorry.andromeda.fragments.inBackground
import com.kylecorry.andromeda.fragments.show
import com.kylecorry.andromeda.fragments.useBackgroundEffect
import com.kylecorry.andromeda.fragments.useClickCallback
import com.kylecorry.andromeda.fragments.useFlow
import com.kylecorry.andromeda.pickers.Pickers
import com.kylecorry.andromeda.torch.ScreenTorch
import com.kylecorry.sol.units.Coordinate
import com.kylecorry.sol.units.Distance
import com.kylecorry.trail_sense.R
import com.kylecorry.trail_sense.settings.ui.ImproveAccuracyAlerter
import com.kylecorry.trail_sense.shared.CustomUiUtils
import com.kylecorry.trail_sense.shared.DistanceUtils.toRelativeDistance
import com.kylecorry.trail_sense.shared.FormatService
import com.kylecorry.trail_sense.shared.UserPreferences
import com.kylecorry.trail_sense.shared.dem.DEM
import com.kylecorry.trail_sense.shared.domain.BuiltInCoordinateFormat
import com.kylecorry.trail_sense.shared.extensions.TrailSenseReactiveFragment
import com.kylecorry.trail_sense.shared.extensions.useCoordinatePreference
import com.kylecorry.trail_sense.shared.extensions.useDestroyEffect
import com.kylecorry.trail_sense.shared.extensions.useFloatPreference
import com.kylecorry.trail_sense.shared.extensions.useIntPreference
import com.kylecorry.trail_sense.shared.extensions.useNavController
import com.kylecorry.trail_sense.shared.extensions.useNavigationSensors
import com.kylecorry.trail_sense.shared.extensions.usePauseEffect
import com.kylecorry.trail_sense.shared.map_layers.preferences.ui.MapLayersBottomSheet
import com.kylecorry.trail_sense.shared.map_layers.ui.setupMapAttribution
import com.kylecorry.trail_sense.shared.map_layers.ui.layers.getAttribution
import com.kylecorry.trail_sense.shared.map_layers.ui.layers.getLayerById
import com.kylecorry.trail_sense.tools.map.map_layers.ScaleBarLayer
import com.kylecorry.trail_sense.shared.navigateWithAnimation
import com.kylecorry.trail_sense.shared.requireMainActivity
import com.kylecorry.trail_sense.shared.sensors.SensorService
import com.kylecorry.trail_sense.shared.sharing.ActionItem
import com.kylecorry.trail_sense.shared.sharing.Share
import com.kylecorry.trail_sense.shared.views.DateTimeSliderSheet
import com.kylecorry.trail_sense.shared.views.SensorStatusBadgeView
import com.kylecorry.trail_sense.tools.beacons.domain.BeaconOwner
import com.kylecorry.trail_sense.tools.map.MapToolRegistration
import com.kylecorry.trail_sense.tools.map.infrastructure.FieldKit
import com.kylecorry.trail_sense.tools.map.infrastructure.LandWords
import com.kylecorry.trail_sense.tools.map.infrastructure.PointInfo
import com.kylecorry.trail_sense.tools.navigation.infrastructure.NavigationScreenLock
import com.kylecorry.trail_sense.tools.navigation.infrastructure.Navigator
import com.kylecorry.trail_sense.tools.navigation.ui.NavigationSheetView
import com.kylecorry.trail_sense.tools.offline_maps.ui.photo_maps.MapDistanceSheet
import com.kylecorry.trail_sense.tools.paths.infrastructure.commands.CreatePathCommand
import com.kylecorry.trail_sense.tools.paths.infrastructure.persistence.PathService
import java.time.Instant

class MapFragment : TrailSenseReactiveFragment(R.layout.fragment_tool_map) {
    override fun update() {
        val mapView = useView<MapView>(R.id.map)
        val lockButton = useView<MaterialButton>(R.id.lock_btn)
        val zoomInButton = useView<MaterialButton>(R.id.zoom_in_btn)
        val zoomOutButton = useView<MaterialButton>(R.id.zoom_out_btn)
        val timeButton = useView<MaterialButton>(R.id.time_btn)
        val hereButton = useView<MaterialButton>(R.id.here_btn)
        val menuButton = useView<MaterialButton>(R.id.menu_btn)
        val navigationSheetView = useView<NavigationSheetView>(R.id.navigation_sheet)
        val mapDistanceSheetView = useView<MapDistanceSheet>(R.id.distance_sheet)
        val attributionView = useView<TextView>(R.id.map_attribution)
        val timeSheet = useView<DateTimeSliderSheet>(R.id.time_sheet)
        val sensorStatusBadges = useView<SensorStatusBadgeView>(R.id.sensor_status_badges)
        val (mapTime, setMapTime) = useState<Instant?>(null)
        val (hasTimeDependentLayers, setHasTimeDependentLayers) = useState(false)

        useEffect(timeButton, timeSheet, mapTime, hasTimeDependentLayers) {
            timeButton.isVisible = hasTimeDependentLayers
            if (hasTimeDependentLayers) {
                timeButton.isChecked = mapTime != null || timeSheet.isVisible
            } else {
                if (timeSheet.isVisible) {
                    setMapTime(null)
                    timeSheet.hide()
                }
            }

            timeButton.setOnClickListener {
                if (timeSheet.isVisible) {
                    setMapTime(null)
                    timeSheet.hide()
                } else {
                    timeSheet.setTime(mapTime)
                    timeSheet.show()
                }
                timeButton.isChecked = mapTime != null || timeSheet.isVisible
            }

            timeSheet.onTimeChanged = {
                setMapTime(it)
            }
        }

        val prefs = useService<UserPreferences>()
        val navigation = useNavigationSensors(
            trueNorth = true,
            compassDelay = prefs.map.compassUpdateFrequency.sensorDelay
        )

        // This ref is used by listeners to avoid constantly re-registering
        val navigationRef = useRef(navigation)

        useEffect(hereButton) {
            hereButton.setOnClickListener { showHereActions(it, navigationRef.current.location) }
        }
        useEffect(navigation) {
            navigationRef.current = navigation
        }

        val context = useAndroidContext()
        val sensors = useService<SensorService>()
        val hasCompass = useMemo(sensors) { sensors.hasCompass() }
        val navigator = useService<Navigator>()
        val pathService = useService<PathService>()
        val destination = useFlow(navigator.destination2, state = BackgroundMinimumState.Resumed)
        val formatter = useService<FormatService>()
        val activity = useActivity()
        val navController = useNavController()
        val (lockMode, setLockMode) = useLockMode()

        val screenLight = useMemo(activity) {
            ScreenTorch(activity.window)
        }

        val screenLock = useMemo(prefs) {
            NavigationScreenLock(prefs.map.keepScreenUnlockedWhileOpen)
        }

        useEffect(mapView, prefs, resetOnResume) {
            mapView.useDensityPixelsForZoom = !prefs.map.highDetailMode
            mapView.layerManager.invalidate()
            mapView.invalidate()
        }

        useEffect(screenLock, activity, resetOnResume, destination) {
            screenLock.updateLock(activity)
        }

        useDestroyEffect(screenLock, activity) {
            screenLock.releaseLock(activity)
        }

        useClickCallback(lockButton, lockMode, hasCompass) {
            setLockMode(getNextLockMode(lockMode, hasCompass))
        }

        useEffect(attributionView) {
            attributionView.setupMapAttribution()
        }

        // Layers
        val manager = useMemo { MapToolLayerManager() }
        useEffect(manager, mapView, mapTime, manager.key) {
            manager.setTime(mapView, mapTime)
        }
        useEffectWithCleanup(manager, mapView, resetOnResume) {
            manager.resume(context, mapView, this@MapFragment)
            return@useEffectWithCleanup {
                manager.pause(mapView)
            }
        }

        useEffect(manager.key, mapView) {
            setHasTimeDependentLayers(mapView.layerManager.getLayers().any { it.isTimeDependent })
        }

        useEffect(mapView) {
            mapView.setBackgroundColor(Color.WHITE)
        }

        // The corner credits what is drawn: USGS, OpenTopoMap or the Terrain Tiles change as the map moves.
        val credits = useFlow(TopoCredits.changes, state = BackgroundMinimumState.Resumed)
        useBackgroundEffect(mapView, manager.key, attributionView, credits) {
            TopoCredits.viewBounds = mapView.mapBounds
            val attribution = mapView.getAttribution(context)
            onMain {
                attributionView.text = attribution
                attributionView.isVisible = attribution != null
                // Two lines of credit in a large phone font would cover the scale bar; measured once laid out.
                attributionView.post {
                    val bar = mapView.getLayerById(ScaleBarLayer.LAYER_ID) as? ScaleBarLayer
                    bar?.creditHeight = if (attributionView.isVisible) attributionView.height else 0
                    mapView.invalidate()
                }
            }
        }

        val layerEditSheet = useMemo(prefs) {
            MapLayersBottomSheet(
                MapToolRegistration.MAP_ID
            )
        }

        usePauseEffect(layerEditSheet) {
            tryOrNothing {
                layerEditSheet.setOnDismissListener(null)
                layerEditSheet.dismiss()
            }
        }

        val adjustLayers = useCallback<Unit>(manager, layerEditSheet, context, mapView) {
            manager.pause(mapView)
            layerEditSheet.setOnDismissListener {
                manager.resume(context, mapView, this@MapFragment)
                setHasTimeDependentLayers(
                    mapView.layerManager.getLayers().any { it.isTimeDependent })
            }
            layerEditSheet.show(this)
        }

        // Distance
        val stopDistanceMeasurement = useCallback<Unit>(mapDistanceSheetView, manager) {
            manager.stopDistanceMeasurement()
            mapDistanceSheetView.hide()
        }

        val startDistanceMeasurement =
            useCallback(
                mapDistanceSheetView,
                stopDistanceMeasurement,
                navController,
                manager,
                pathService,
                navigation.location
            ) { location: Coordinate?, startWithUserLocation: Boolean ->
                val initialPoints = listOfNotNull(
                    if (startWithUserLocation) navigation.location else null,
                    location
                ).toTypedArray()
                manager.startDistanceMeasurement(initialPoints)
                mapDistanceSheetView.show()
                mapDistanceSheetView.cancelListener = {
                    stopDistanceMeasurement()
                }
                mapDistanceSheetView.createPathListener = {
                    inBackground {
                        val id = CreatePathCommand(
                            pathService,
                            prefs.navigation,
                            null
                        ).execute(manager.getDistanceMeasurementPoints())

                        onMain {
                            navController.navigateWithAnimation(
                                R.id.pathDetailsFragment,
                                Bundle().apply {
                                    putLong("path_id", id)
                                }
                            )
                        }
                    }
                }
                mapDistanceSheetView.undoListener = {
                    manager.undoLastDistanceMeasurement()
                }
            }

        // Update layer values
        useEffect(mapView, navigation.location, navigation.locationAccuracy) {
            mapView.userLocation = navigation.location
            mapView.userLocationAccuracy = navigation.locationAccuracy
            mapView.invalidate()
        }

        useEffect(mapView, navigation.bearing) {
            mapView.userAzimuth = navigation.bearing
        }

        useEffect(manager, mapView.mapBounds, manager.key) {
            manager.onBoundsChanged()
        }

        val traceViews =
            useMemo(zoomInButton, zoomOutButton, timeButton, menuButton, sensorStatusBadges, hasTimeDependentLayers) {
                listOfNotNull(
                    zoomInButton,
                    zoomOutButton,
                    if (hasTimeDependentLayers) timeButton else null,
                    menuButton,
                    sensorStatusBadges
                )
            }

        useEffect(lockMode, mapView, lockButton, traceViews, screenLight, context, resetOnResume) {
            switchMapLockMode(lockMode, mapView, lockButton, traceViews, screenLight, context)
        }

        usePauseEffect(screenLight) {
            screenLight.off()
            requireMainActivity().setBottomNavigationEnabled(true)
        }

        useSavedMapState(mapView)

        useEffect(mapView, lockMode, navigation.location) {
            if (mapView.mapCenter == Coordinate.zero) {
                mapView.mapCenter = navigation.location
                mapView.resolution = 2f
            }

            if (lockMode == MapLockMode.Location || lockMode == MapLockMode.Compass) {
                mapView.mapCenter = navigation.location
            }
        }

        useEffect(mapView, lockMode, navigation.bearing) {
            if (lockMode == MapLockMode.Compass) {
                mapView.mapAzimuth = navigation.bearing.value
            }
        }

        useEffect(zoomInButton, zoomOutButton) {
            zoomInButton.setOnClickListener {
                mapView.zoom(2f)
            }

            zoomOutButton.setOnClickListener {
                mapView.zoom(0.5f)
            }
        }

        useEffect(navigationSheetView, destination, navigation) {
            if (destination != null) {
                navigationSheetView.updateNavigationSensorValues(navigation)
                navigationSheetView.setTrueNorthOverride(true)
                navigationSheetView.show(destination, true)
            } else {
                navigationSheetView.hide()
            }
        }

        // A point's actions: from a long press, or a point another app sent (with its label)
        val showPointActions = useCallback(
            manager,
            navController,
            startDistanceMeasurement,
            prefs
        ) { location: Coordinate, label: String? ->
            manager.setSelectedLocation(location)
            inBackground {
                val selectedElevation = DEM.getElevation(location).elevation
                val formattedLocation = formatter.formatLocation(location)
                val landWords = LandWords(requireContext()).describe(PointInfo.land(requireContext(), location))
                val ground = PointInfo.ground(location)

                onMain {
                    val pointView = layoutInflater.inflate(R.layout.view_point_info, null) as LinearLayout
                    pointView.findViewById<TextView>(R.id.point_land).apply {
                        text = landWords.title
                        isVisible = text != null
                    }
                    pointView.findViewById<TextView>(R.id.point_land_detail).apply {
                        text = landWords.lines.joinToString("\n").ifBlank { null }
                        isVisible = text != null
                    }
                    pointView.findViewById<TextView>(R.id.point_ground).apply {
                        text = ground?.let {
                            val aspect = it.aspect
                            if (aspect == null) {
                                getString(R.string.ground_flat)
                            } else {
                                getString(
                                    R.string.ground_slope,
                                    formatter.formatDegrees(it.slope),
                                    formatter.formatDirection(aspect.direction)
                                )
                            }
                        }
                        isVisible = text != null
                    }
                    // The title is in the chosen format; the second line gives the other
                    // one a map is read by, so a spot can be read out either way
                    pointView.findViewById<TextView>(R.id.point_coordinate).apply {
                        val other = if (prefs.navigation.coordinateFormat == BuiltInCoordinateFormat.UTM) {
                            BuiltInCoordinateFormat.DecimalDegrees
                        } else {
                            BuiltInCoordinateFormat.UTM
                        }
                        text = formatter.formatLocation(location, other, fallbackToDD = false)
                            .takeIf { it != "?" }
                        isVisible = text != null
                    }

                    // Build the data point row using the shared LocationDataPointView
                    val currentNavigation = navigationRef.current
                    val infoView = LocationDataPointView(requireContext(), null)
                    pointView.addView(infoView)
                    infoView.setDistance(
                        Distance.meters(currentNavigation.location.distanceTo(location))
                            .convertTo(prefs.baseDistanceUnits)
                    )
                    infoView.setDirection(currentNavigation.location.bearingTo(location))
                    infoView.setElevationDiff(
                        Distance.meters(
                            selectedElevation - currentNavigation.elevation.meters().value
                        )
                    )

                    Share.actions(
                        this@MapFragment,
                        label ?: formattedLocation,
                        listOf(
                            ActionItem(getString(R.string.beacon), R.drawable.ic_location) {
                                val uri = if (label == null) {
                                    GeoUri(location)
                                } else {
                                    GeoUri(location, null, mapOf("label" to label))
                                }
                                val bundle = Bundle().apply {
                                    putParcelable("initial_location", uri)
                                }
                                navController.navigateWithAnimation(
                                    R.id.placeBeaconFragment,
                                    bundle
                                )
                                manager.setSelectedLocation(null)
                            },
                            ActionItem(getString(R.string.navigate), R.drawable.ic_beacon) {
                                navigator.navigateTo(
                                    location,
                                    label ?: formattedLocation,
                                    BeaconOwner.Maps
                                )
                                manager.setSelectedLocation(null)
                            },
                            ActionItem(getString(R.string.distance), R.drawable.ruler) {
                                startDistanceMeasurement(location, true)
                                manager.setSelectedLocation(null)
                            },
                        ),
                        subtitle = listOfNotNull(
                            if (label != null) formattedLocation else null,
                            getString(
                                R.string.elevation_value,
                                formatter.formatElevation(Distance.meters(selectedElevation))
                            )
                        ).joinToString("\n"),
                        customView = pointView
                    ) {
                        manager.setSelectedLocation(null)
                    }
                }
            }
        }

        useEffect(mapView, manager, showPointActions) {
            mapView.setOnLongPressListener { location ->
                if (manager.isMeasuringDistance()) {
                    return@setOnLongPressListener
                }
                showPointActions(location, null)
            }
        }

        // A geocache file another app opened: read once, onto the Geocaches layer
        useEffect(mapView) {
            val args = arguments ?: return@useEffect
            val uri = BundleCompat.getParcelable(args, GeocacheIntake.ARG_OPENED, android.net.Uri::class.java)
                ?: return@useEffect
            args.remove(GeocacheIntake.ARG_OPENED)
            GeocacheIntake.import(this, uri)
        }

        // A point another app sent (geo:), shown once: centered, marked and with its actions
        useEffect(mapView, showPointActions) {
            val args = arguments ?: return@useEffect
            val point = BundleCompat.getParcelable(
                args,
                "initial_location",
                GeoUri::class.java
            ) ?: return@useEffect
            args.remove("initial_location")
            setLockMode(MapLockMode.Free)
            mapView.mapCenter = point.coordinate
            mapView.resolution = 2f
            showPointActions(point.coordinate, point.queryParameters["label"])
        }

        useEffect(mapDistanceSheetView, manager, prefs) {
            manager.setOnDistanceChangedCallback { distance ->
                val relative = distance
                    .convertTo(prefs.baseDistanceUnits)
                    .toRelativeDistance()
                mapDistanceSheetView.setDistance(relative)
            }
        }

        // Menu
        useClickCallback(menuButton, startDistanceMeasurement) {
            // Save this area only when the map comes from the network at all.
            val canSave = TopoMapSource.get(requireContext()) != TopoMapSource.PacksOnly
            // Geocaches has its own entry only while its layer is on
            val geocachesOn = DependencyRegistry.get<MapLayerPreferenceRepo>()
                .getActiveLayerIds(MapToolRegistration.MAP_ID).contains(Geocaches.LAYER_ID)
            val actions = listOfNotNull(
                MapAction.Measure to getString(R.string.measure),
                MapAction.CreatePath to getString(R.string.create_path),
                MapAction.AdjustLayers to getString(R.string.layers),
                MapAction.Trace to getString(R.string.trace),
                if (canSave) MapAction.SaveArea to getString(R.string.save_this_area) else null,
                if (geocachesOn) MapAction.Geocaches to getString(R.string.geocaches_menu) else null
            )

            Pickers.menu(
                menuButton,
                actions.map { action -> action.second }
            ) { index ->
                when (actions[index].first) {
                    MapAction.Measure, MapAction.CreatePath -> startDistanceMeasurement(
                        null,
                        false
                    )

                    MapAction.AdjustLayers -> adjustLayers()
                    MapAction.Trace -> setLockMode(MapLockMode.Trace)
                    MapAction.SaveArea -> saveArea(mapView)
                    MapAction.Geocaches -> GeocacheIntake.menu(this, menuButton)
                }
                true
            }
        }

        // Disclaimer
        useEffect(context) {
            CustomUiUtils.disclaimer(
                context,
                getString(R.string.map),
                getString(R.string.map_tool_disclaimer),
                "pref_map_tool_disclaimer_shown"
            )
        }

        // Sensor status
        useEffect(sensorStatusBadges, navigation.gps, navigation.compass) {
            val gps = navigation.gps ?: return@useEffect
            val compass = navigation.compass ?: return@useEffect
            sensorStatusBadges.setSensors(gps as ISatelliteGPS, compass)
            sensorStatusBadges.setOnClickListener {
                ImproveAccuracyAlerter(context).alert(sensorStatusBadges.getSensors())
            }
        }
    }

    private fun switchMapLockMode(
        mode: MapLockMode,
        map: MapView,
        button: MaterialButton,
        traceViews: List<View>,
        screenLight: ScreenTorch,
        context: android.content.Context
    ) {
        // Reset trace mode defaults
        map.isInteractive = true
        map.isZoomEnabled = true
        traceViews.forEach { it.isVisible = true }
        screenLight.off()
        requireMainActivity().setBottomNavigationEnabled(true)

        when (mode) {
            MapLockMode.Location -> {
                // Disable pan
                map.isPanEnabled = false

                // Zoom in and center on location
                map.resolution = 2f

                // Reset the rotation
                map.mapAzimuth = 0f

                // Show as locked
                button.setIconResource(R.drawable.satellite)
                button.isChecked = true
            }

            MapLockMode.Compass -> {
                // Disable pan
                map.isPanEnabled = false

                // Show as locked
                button.setIconResource(R.drawable.ic_compass_icon)
                button.isChecked = true
            }

            MapLockMode.Free -> {
                // Enable pan
                map.isPanEnabled = true

                // Reset the rotation
                map.mapAzimuth = 0f

                // Show as unlocked
                button.setIconResource(R.drawable.satellite)
                button.isChecked = false
            }

            MapLockMode.Trace -> {
                CustomUiUtils.disclaimer(
                    context,
                    getString(R.string.trace),
                    getString(R.string.map_trace_instructions),
                    "disclaimer_shown_map_trace",
                    cancelText = null
                )

                // Disable all interaction
                map.isInteractive = false
                map.isZoomEnabled = false

                // Show as locked
                button.setIconResource(R.drawable.lock)
                button.isChecked = true

                // Full brightness
                screenLight.on()

                // Hide buttons
                traceViews.forEach { it.isVisible = false }

                // Hide the bottom navigation
                requireMainActivity().setBottomNavigationEnabled(false)
            }
        }
    }

    private fun getNextLockMode(mode: MapLockMode, hasCompass: Boolean): MapLockMode {
        return when (mode) {
            MapLockMode.Location -> {
                if (hasCompass) {
                    MapLockMode.Compass
                } else {
                    MapLockMode.Free
                }
            }

            MapLockMode.Compass -> {
                MapLockMode.Free
            }

            MapLockMode.Free -> {
                MapLockMode.Location
            }

            MapLockMode.Trace -> {
                MapLockMode.Free
            }
        }
    }

    private fun useSavedMapState(mapView: MapView) {
        val prefs = useService<UserPreferences>()
        val shouldSave = useMemo(prefs, resetOnResume) {
            prefs.map.saveMapState
        }
        val key = "cache_map_state"
        val (center, setCenter) = useCoordinatePreference("${key}_coordinate")
        val (scale, setScale) = useFloatPreference("${key}_scale")

        useEffect(mapView, shouldSave) {
            if (!shouldSave) {
                setCenter(null)
                setScale(null)
            } else {
                // Intentionally not in the useEffect dependencies
                center?.let { mapView.mapCenter = it }
                scale?.let { mapView.resolutionPixels = it }
            }

            mapView.setOnScaleChangeListener {
                if (shouldSave) {
                    setScale(it)
                }
            }
            mapView.setOnCenterChangeListener {
                if (shouldSave) {
                    setCenter(it)
                }
            }
        }
    }

    private fun useLockMode(): Pair<MapLockMode, (MapLockMode) -> Unit> {
        val prefs = useService<UserPreferences>()
        val shouldSave = useMemo(prefs, resetOnResume) {
            prefs.map.saveMapState
        }
        val key = "cache_map_state"
        val (savedLockModeId, setSavedLockModeId) = useIntPreference("${key}_lock_mode")
        val savedLockMode = useMemo(savedLockModeId) {
            MapLockMode.entries.firstOrNull { it.id == savedLockModeId && it != MapLockMode.Trace }
        }
        val (lockMode, setLockMode) = useState(savedLockMode ?: MapLockMode.Free)
        val exposedSetLockMode = useCallback(shouldSave) { newLockMode: MapLockMode ->
            setLockMode(newLockMode)
            if (shouldSave) {
                setSavedLockModeId(newLockMode.id)
            }
        }

        useEffect(shouldSave) {
            if (!shouldSave) {
                setSavedLockModeId(null)
            }
        }

        return lockMode to exposedSetLockMode
    }

    private enum class MapLockMode(val id: Int) {
        Location(1),
        Compass(2),
        Free(3),
        Trace(4)
    }

    /**
     * Saves what is on the screen for use with no signal: the USGS topo map where it is the US,
     * and elevation for contour lines anywhere. The size is shown first, with a name to change.
     */
    private fun saveArea(mapView: MapView) {
        val context = requireContext()
        val bounds = mapView.mapBounds
        val formatter = FormatService.getInstance(context)
        inBackground {
            val plan = SavedAreas.plan(context, bounds)
            val estimate = formatter.formatFileSize(plan.estimatedBytes)
            if (plan.estimatedBytes > SavedAreas.MAX_BYTES) {
                onMain {
                    Alerts.dialog(
                        context,
                        getString(R.string.save_this_area),
                        getString(R.string.save_area_too_big, estimate),
                        cancelText = null
                    )
                }
                return@inBackground
            }
            val activeLayers = DependencyRegistry.get<MapLayerPreferenceRepo>()
                .getActiveLayerIds(MapToolRegistration.MAP_ID)
            val forageOn = activeLayers.contains(Forage.LAYER_ID)
            val streetsOn = activeLayers.contains(Streets.LAYER_ID)
            val geocachesOn = activeLayers.contains(Geocaches.LAYER_ID) && Geocaches.hasOpencaching
            val holds = getString(
                if (plan.mapTiles.isNotEmpty()) R.string.save_area_holds_map else R.string.save_area_holds_contours
            ).let { if (forageOn) getString(R.string.save_area_holds_forage, it) else it }
                .let { if (streetsOn) getString(R.string.save_area_holds_streets, it) else it }
                .let { if (geocachesOn) getString(R.string.save_area_holds_geocaches, it) else it }
            val defaultName = getString(
                R.string.saved_area_default_name,
                DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).format(LocalDate.now())
            )
            val name = onMain {
                CoroutinePickers.text(
                    context,
                    getString(R.string.save_this_area),
                    getString(R.string.save_area_message, estimate, holds),
                    default = defaultName,
                    hint = getString(R.string.name)
                )
            }?.trim()?.ifBlank { defaultName } ?: return@inBackground

            val box = ForageBox(bounds.south, bounds.west, bounds.north, bounds.east)
            // A second try fills in only what the first could not fetch
            var into: SavedArea? = null
            while (true) {
                var result: SavedAreas.SaveResult? = null
                // Layers asked for but not kept (an area too big for them, or no answer).
                val notKept = mutableListOf<Int>()
                Alerts.withProgress(context, getString(R.string.saving_area)) { setProgressOnMain ->
                    val main = Handler(Looper.getMainLooper())
                    var lastPercent = -1
                    result = SavedAreas.save(context, name, plan, into) { fraction ->
                        // Whole percents only: each step is a redraw of the panel.
                        val percent = (fraction * 100).toInt()
                        if (percent != lastPercent) {
                            lastPercent = percent
                            main.post { setProgressOnMain(fraction) }
                        }
                    }
                    // With the Forage layer in use, the area's edible plants are kept with it too
                    if (result != null && forageOn && !Forage.keepArea(context, box)) {
                        notKept += R.string.area_forage_not_kept
                    }
                    if (result != null && streetsOn && !Streets.keepArea(context, box)) {
                        notKept += R.string.area_streets_not_kept
                    }
                    if (result != null && geocachesOn) {
                        Geocaches.keepArea(context, box)
                    }
                }
                val saved = result
                val again = onMain {
                    if (saved == null) {
                        Alerts.dialog(
                            context,
                            getString(R.string.area_not_saved),
                            getString(R.string.area_not_saved_message),
                            cancelText = null
                        )
                        false
                    } else if (saved.missing == 0) {
                        Notices.toast(
                            context,
                            (listOf(getString(R.string.area_saved, saved.area.name, formatter.formatFileSize(saved.area.bytes))) +
                                notKept.map { getString(it) }).joinToString("\n")
                        )
                        false
                    } else {
                        val planned = plan.mapTiles.size + plan.terrainTiles.size
                        // Cancelled (Keep it, or Back) keeps the area as it is
                        val cancelled = suspendCoroutine<Boolean> { cont ->
                            Alerts.dialog(
                                context,
                                getString(R.string.area_partly_saved),
                                (listOf(
                                    getString(
                                        R.string.area_partly_saved_message,
                                        saved.area.name,
                                        formatter.formatFileSize(saved.area.bytes),
                                        saved.missing,
                                        planned
                                    )
                                ) + notKept.map { getString(it) }).joinToString("\n\n"),
                                okText = getString(R.string.area_save_try_again),
                                cancelText = getString(R.string.area_save_keep_it)
                            ) { keep ->
                                cont.resume(keep)
                            }
                        }
                        !cancelled
                    }
                }
                if (!again || saved == null) break
                into = saved.area
            }
        }
    }

    private fun showHereActions(anchor: View, location: Coordinate) {
        inBackground {
            val backtrack = Tools.getService(requireContext(), PathsToolRegistration.SERVICE_BACKTRACK)
            val isRecording = backtrack?.getFeatureState() == FeatureState.On
            onMain {
                // Field Kit's help page, last and only when Field Kit is on the phone.
                val help = FieldKit.installed(requireContext())
                Pickers.menu(
                    anchor,
                    listOfNotNull(
                        getString(R.string.mark_here),
                        getString(if (isRecording) R.string.stop_recording else R.string.record_track),
                        getString(R.string.track_detail),
                        if (help) getString(R.string.call_for_help_here) else null
                    )
                ) {
                    when (it) {
                        0 -> findNavController().navigateWithAnimation(
                            R.id.placeBeaconFragment,
                            Bundle().apply { putParcelable("initial_location", GeoUri(location)) }
                        )

                        1 -> ToggleBacktrackCommand(this@MapFragment).execute()
                        2 -> ChangeBacktrackFrequencyCommand(requireContext(), lifecycleScope) {}.execute()
                        3 -> FieldKit.open(requireContext(), location)
                    }
                    true
                }
            }
        }
    }
}
