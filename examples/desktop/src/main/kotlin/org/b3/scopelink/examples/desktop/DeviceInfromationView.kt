package org.b3.scopelink.examples.desktop

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.b3.foundation.ui.view.View
import org.b3.scopelink.control.CameraControl
import org.b3.scopelink.control.DeviceInformation
import org.b3.scopelink.device.Device

class DeviceInformationView(
    private val control: CameraControl,
    private val device: Device,
) : View {

    @Composable
    override fun onRender() {

        val scope = rememberCoroutineScope()

        var information by remember {
            mutableStateOf<DeviceInformation?>(null)
        }

        var loading by remember {
            mutableStateOf(false)
        }

        var error by remember {
            mutableStateOf<String?>(null)
        }

        MaterialTheme {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "ScopeLink Desktop",
                    style = MaterialTheme.typography.headlineMedium,
                )

                Text("Host: ${device.host}")

                Button(
                    enabled = !loading,
                    onClick = {
                        loading = true
                        information = null
                        error = null

                        scope.launch {
                            try {
                                information = control.getInformation(device)
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                error = e::class.simpleName
                            } finally {
                                loading = false
                            }
                        }
                    },
                ) {
                    Text("Get Device Information")
                }

                if (loading) {
                    CircularProgressIndicator()
                }

                information?.let {
                    Text("Manufacturer: ${it.manufacturer}")
                    Text("Model: ${it.model}")
                    Text("Firmware: ${it.firmwareVersion}")
                    Text("Serial Number: ${it.serialNumber}")
                    Text("Hardware ID: ${it.hardwareId}")
                }

                error?.let {
                    Text(
                        text = "Error: $it",
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}
