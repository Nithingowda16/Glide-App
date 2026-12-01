package com.glide.driver.domain

/** Domain boundaries for later integration; no API routes or wire fields are assumed. */
data class DriverProfile(val id: String, val displayName: String, val mobileNumber: String?)
data class DriverAssignment(val id: String, val serviceType: String, val scheduledAt: String, val agreedFare: String?)
data class ActiveTrip(val id: String, val status: String)

interface DriverRepository {
    suspend fun profile(): DriverProfile
    suspend fun assignments(): List<DriverAssignment>
    suspend fun activeTrip(): ActiveTrip?
    suspend fun setDutyStatus(onDuty: Boolean)
}

interface TripRepository {
    suspend fun accept(assignmentId: String)
    suspend fun reject(assignmentId: String)
    suspend fun markArrived(assignmentId: String)
    suspend fun recordBoarding(assignmentId: String, employeeId: String, eventId: String)
    suspend fun recordDropOff(assignmentId: String, employeeId: String, eventId: String)
    suspend fun complete(assignmentId: String, eventId: String)
}

interface SessionRepository {
    suspend fun restoreSession(): Boolean
    suspend fun logout()
}
