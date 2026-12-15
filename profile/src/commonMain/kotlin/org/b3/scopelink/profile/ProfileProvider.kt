package org.b3.scopelink.profile

interface ProfileProvider {

    fun <L : ProfileLevel> get(
        level: L,
    ): ProfileDefinition<L>?
}
