package org.b3.scopelink.control

import org.b3.scopelink.device.Device

interface CameraControl {

    suspend fun getInformation(
        device: Device,
    ): DeviceInformation
}
