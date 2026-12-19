package org.b3.scopelink.foundation

import org.b3.foundation.application.Application
import org.b3.foundation.application.Feature
import org.b3.foundation.application.FeatureKey
import org.b3.scopelink.control.CameraControl
import org.b3.scopelink.onvif.OnvifCameraControl

/**
 * Integrates ScopeLink camera control with Application Foundation.
 */
object ScopeLink : Feature<Application, ScopeLinkConfiguration, CameraControl> {
    override val key = FeatureKey<CameraControl>("ScopeLink")

    override fun configuration(): ScopeLinkConfiguration =
        ScopeLinkConfiguration()

    override fun adapt(application: Application, configuration: ScopeLinkConfiguration) {
        configuration.validate()

        application.register(
            key = key,
            instance = OnvifCameraControl(
                httpClient = configuration.httpClient,
                profileProvider = configuration.profileProvider,
                credentialProvider = configuration.credentialProvider,
            ),
        )
    }
}
