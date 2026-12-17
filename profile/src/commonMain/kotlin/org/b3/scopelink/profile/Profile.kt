package org.b3.scopelink.profile

data class Profile(
    val level: ProfileLevel,
    val fields: ProfileFields,
    val levels: List<ProfileLevel>,
    val verification: VerificationRecord?,
)
