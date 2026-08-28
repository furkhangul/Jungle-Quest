package com.fmsstech.fmssgames.games.junglequest.content

import com.fmsstech.fmssgames.games.junglequest.model.LanguageCode
import com.fmsstech.fmssgames.games.junglequest.model.SubjectType
import javax.inject.Inject

/** Aggregates one [JungleContentPackProvider] per (language, subject) pair. */
class JungleContentPackRegistry @Inject constructor(
    providers: Set<@JvmSuppressWildcards JungleContentPackProvider>
) {
    private val providersByKey: Map<Pair<LanguageCode, SubjectType>, JungleContentPackProvider> =
        providers.associateBy { it.language to it.subject }

    fun providerFor(language: LanguageCode, subject: SubjectType): JungleContentPackProvider? =
        providersByKey[language to subject]

    /** Subjects that actually have shipped content for [language] — used to avoid offering a teacher an empty subject. */
    fun availableSubjects(language: LanguageCode): Set<SubjectType> =
        providersByKey.keys.filter { it.first == language }.map { it.second }.toSet()
}
