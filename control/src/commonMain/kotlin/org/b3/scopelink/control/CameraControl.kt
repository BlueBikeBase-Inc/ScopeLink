package org.b3.scopelink.control

import org.b3.scopelink.device.Device

/**
 * Defines a protocol-independent contract for camera control operations.
 *
 * Implementations translate control requests into the communication
 * protocol supported by the target device.
 *
 * This contract is independent of media acquisition, streaming,
 * and presentation concerns.
 */
interface CameraControl {

    suspend fun getInformation(
        device: Device,
    ): DeviceInformation
}
