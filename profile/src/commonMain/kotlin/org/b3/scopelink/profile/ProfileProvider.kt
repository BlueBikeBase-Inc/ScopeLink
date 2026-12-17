package org.b3.scopelink.profile

/**
 * Defines a contract for retrieving profile definitions.
 *
 * Implementations determine where and how definitions are obtained,
 * independently of hierarchical resolution.
 */
interface ProfileProvider {

    fun <L : ProfileLevel> get(
        level: L,
    ): ProfileDefinition<L>?
}
