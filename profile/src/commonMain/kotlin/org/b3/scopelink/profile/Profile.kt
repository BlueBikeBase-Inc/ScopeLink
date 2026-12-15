package org.b3.scopelink.profile

data class Profile(
    val level: ProfileLevel,
    val fields: ProfileFields,
    val sources: List<ProfileLevel>,
    val verification: VerificationRecord?,
)
