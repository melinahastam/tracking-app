package showcase.tracking

import android.app.Service
import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.IBinder
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Reduced portfolio sample extracted from the production design.
 * Notification setup, permissions, persistence and API implementation are omitted.
 */
class TrackingForegroundService : Service(), LocationListener {
    companion object {
        private const val SAMPLE_INTERVAL_MS = 60_000L
        private const val MIN_DISTANCE_METERS = 0f
    }

    private lateinit var locationManager: LocationManager
    private lateinit var offlineQueue: OfflineLocationQueue
    private val sender = Executors.newSingleThreadExecutor()
    private val flushing = AtomicBoolean(false)
    private var lastAcceptedAt = 0L

    override fun onCreate() {
        super.onCreate()
        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        offlineQueue = OfflineLocationQueue(applicationContext)
        createTrackingNotificationChannel() // intentionally omitted
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(TRACKING_NOTIFICATION_ID, buildTrackingNotification())
        requestLocationUpdates()
        flushPendingLocations()
        return START_STICKY
    }

    @Suppress("MissingPermission") // Permission is checked by the Activity in the real app.
    private fun requestLocationUpdates() {
        listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .filter(locationManager::isProviderEnabled)
            .forEach { provider ->
                locationManager.requestLocationUpdates(
                    provider,
                    SAMPLE_INTERVAL_MS,
                    MIN_DISTANCE_METERS,
                    this
                )
            }
    }

    override fun onLocationChanged(location: Location) {
        val now = System.currentTimeMillis()
        if (now - lastAcceptedAt < SAMPLE_INTERVAL_MS) return
        lastAcceptedAt = now

        offlineQueue.enqueue(
            PendingLocation(
                eventId = UUID.randomUUID().toString(),
                latitude = location.latitude,
                longitude = location.longitude,
                recordedAtEpochMs = location.time
            )
        )
        flushPendingLocations()
    }

    private fun flushPendingLocations() {
        if (!flushing.compareAndSet(false, true)) return
        sender.execute {
            try {
                offlineQueue.pending(limit = 100).forEach { point ->
                    val accepted = sendAuthenticated(point) // intentionally omitted
                    if (accepted) offlineQueue.delete(point.eventId) else return@execute
                }
            } finally {
                flushing.set(false)
            }
        }
    }

    override fun onDestroy() {
        locationManager.removeUpdates(this)
        sender.shutdownNow()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

// Interfaces only; production implementations are private.
private class OfflineLocationQueue(context: Context) {
    // Persistence details are intentionally excluded from the public sample.
    fun enqueue(point: PendingLocation): Unit = error("Showcase stub")
    fun pending(limit: Int): List<PendingLocation> = error("Showcase stub")
    fun delete(eventId: String): Unit = error("Showcase stub")
}

private data class PendingLocation(
    val eventId: String,
    val latitude: Double,
    val longitude: Double,
    val recordedAtEpochMs: Long
)

private const val TRACKING_NOTIFICATION_ID = 2401
private fun createTrackingNotificationChannel(): Unit = error("Showcase stub")
private fun buildTrackingNotification(): android.app.Notification = error("Showcase stub")
private fun sendAuthenticated(point: PendingLocation): Boolean = error("Showcase stub")
