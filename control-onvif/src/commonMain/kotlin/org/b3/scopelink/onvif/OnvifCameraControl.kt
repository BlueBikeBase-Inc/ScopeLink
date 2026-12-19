package org.b3.scopelink.onvif

import io.ktor.client.*
import org.b3.scopelink.control.CameraControl
import org.b3.scopelink.control.DeviceInformation
import org.b3.scopelink.device.CredentialProvider
import org.b3.scopelink.device.Device
import org.b3.scopelink.onvif.endpoint.EndpointResolver
import org.b3.scopelink.onvif.service.device.DeviceInformationParser
import org.b3.scopelink.onvif.service.device.DeviceService
import org.b3.scopelink.onvif.soap.implements.KtorSoapTransport
import org.b3.scopelink.profile.ProfileProvider
import org.b3.scopelink.profile.ProfileResolver

/**
 * Implements camera control using the ONVIF protocol.
 */
class OnvifCameraControl(
    httpClient: HttpClient,
    private val profileProvider: ProfileProvider,
    private val credentialProvider: CredentialProvider,
    private val profileResolver: ProfileResolver = ProfileResolver(),
): CameraControl {
    override suspend fun getInformation(device: Device): DeviceInformation {
        val profile = profileResolver.resolve(
            device.profileLevel,
            profileProvider,
        )

        val endpoint = endpointResolver.resolveDeviceService(
            device = device,
            profile = profile,
        )

        val credential = device.credentialRef?.let { ref ->
            requireNotNull(credentialProvider.get(ref)) {
                "Device credential not found."
            }
        }

        val response = deviceService.getDeviceInformation(
            endpoint = endpoint,
            credential = credential,
        )

        return DeviceInformationParser.parse(response)
    }

    private val endpointResolver = EndpointResolver()
    private val deviceService = DeviceService(
        transport = KtorSoapTransport(httpClient),
    )
}
