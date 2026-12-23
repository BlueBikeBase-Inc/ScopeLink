package org.b3.scopelink.control.motion

/**
 * Defines Protocol-independent motion control
 * operations for a camera.
 */
interface MotionControl {

    suspend fun getCapabilities(): MotionCapability

    /**
     * Initiates continuous movement using
     * the specified velocity vector and timeout.
     */
    suspend fun move(
        vector: PanTilt,
        timeoutSeconds: Int,
    )

    /**
     * Stops the current movement.
     */
    suspend fun stop()
}
