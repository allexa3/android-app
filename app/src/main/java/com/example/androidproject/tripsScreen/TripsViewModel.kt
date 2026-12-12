package com.example.androidproject.tripsScreen

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

data class TripListEntry(
    val instanceId: Int,
    val trip: TripItem
)

class TripsViewModel(application: android.app.Application) : ViewModel() {

    private var nextInstanceId = 1

    val trips = mutableStateListOf<TripListEntry>().apply {
        addAll(defaultTrips.map { TripListEntry(nextInstanceId++, it) })
    }

    var selectedEntry by mutableStateOf<TripListEntry?>(null)
        private set

    val favoriteIds = mutableStateListOf<Int>()

    private val detailsDisplayCounts = mutableStateMapOf<Int, Int>()

    fun openDetails(entry: TripListEntry) {
        val currentCount = detailsDisplayCounts[entry.instanceId] ?: 0
        detailsDisplayCounts[entry.instanceId] = currentCount + 1
        selectedEntry = entry
    }

    fun closeDetails() {
        selectedEntry = null
    }

    fun getDisplayCount(entry: TripListEntry): Int {
        return detailsDisplayCounts[entry.instanceId] ?: 1
    }

    fun isFavorite(entry: TripListEntry): Boolean {
        return favoriteIds.contains(entry.instanceId)
    }

    fun toggleFavorite(entry: TripListEntry): Boolean {
        return if (favoriteIds.contains(entry.instanceId)) {
            favoriteIds.remove(entry.instanceId)
            false
        } else {
            favoriteIds.add(entry.instanceId)
            true
        }
    }

    fun clearFavorites() {
        favoriteIds.clear()
    }

    fun addTrip(entry: TripListEntry) {
        val index = trips.indexOf(entry)
        val addedTrip = entry.trip.copy(
            title = "Title added",
            price = "0 EUR",
            description = "Description for the added offer.",
            fullDescription = "Description for the added offer."
        )
        val newEntry = TripListEntry(nextInstanceId++, addedTrip)
        if (index >= 0) {
            trips.add(index + 1, newEntry)
        } else {
            trips.add(newEntry)
        }
    }

    fun removeTrip(entry: TripListEntry) {
        trips.remove(entry)
        favoriteIds.remove(entry.instanceId)
    }

    fun resetList() {
        trips.clear()
        trips.addAll(defaultTrips.map { TripListEntry(nextInstanceId++, it) })
    }
}