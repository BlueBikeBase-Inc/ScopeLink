package org.b3.scopelink.profile

sealed interface ProfileLevel {

    data object Generic : ProfileLevel

    data class Vendor(
        val vendorId: String,
    ) : ProfileLevel {
        init {
            require(validId(vendorId))
        }
    }

    data class Model(
        val vendorId: String,
        val modelId: String,
    ) : ProfileLevel {
        init {
            require(validId(vendorId))
            require(validId(modelId))
        }
    }
}

private fun validId(value: String): Boolean =
    value.matches(Regex("[a-z0-9]+(?:-[a-z0-9]+)*"))
