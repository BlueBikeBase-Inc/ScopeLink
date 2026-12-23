package org.b3.scopelink.control

import org.b3.scopelink.control.motion.MotionControl
import org.b3.scopelink.device.Device

/**
 * Represents a logical camera within the control plane.
 *
 * Provides access to camera-specific information
 * and control functions.
 */
interface Camera {
    val device: Device
    val motion: MotionControl

    suspend fun getInformation(): DeviceInformation
}
