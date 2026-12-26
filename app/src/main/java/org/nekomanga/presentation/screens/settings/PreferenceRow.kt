package org.nekomanga.presentation.screens.settings

import org.nekomanga.presentation.components.listcard.ListCardType
import org.nekomanga.presentation.screens.settings.Preference.PreferenceItem
import org.nekomanga.presentation.screens.settings.widgets.SearchTerm

/** One row in the list of a settings page. */
internal sealed interface PreferenceRow {
    /** Unique in the list, also for two settings with the same title in different groups. */
    val key: String

    data class Header(val title: String) : PreferenceRow {
        override val key = title
    }

    data class Setting(
        val item: PreferenceItem<*>,
        val group: String?,
        val cardType: ListCardType,
    ) : PreferenceRow {
        override val key = if (group == null) item.title else "$group-${item.title}"
    }
}

/** Returns the rows of the page. The list shows exactly these rows, so an index is a list index. */
internal fun List<Preference>.toRows(): List<PreferenceRow> = flatMap { preference ->
    when (preference) {
        is Preference.PreferenceGroup ->
            if (preference.enabled) preference.toRows() else emptyList()
        is PreferenceItem<*> ->
            listOf(PreferenceRow.Setting(preference, group = null, ListCardType.Single))
    }
}

private fun Preference.PreferenceGroup.toRows(): List<PreferenceRow> =
    listOf(PreferenceRow.Header(title)) +
        preferenceItems.mapIndexed { index, item ->
            val cardType =
                when {
                    preferenceItems.size == 1 -> ListCardType.Single
                    index == 0 -> ListCardType.Top
                    index == preferenceItems.lastIndex -> ListCardType.Bottom
                    else -> ListCardType.Center
                }
            PreferenceRow.Setting(item, group = title, cardType)
        }

/**
 * Returns the index of the setting that [term] describes, or -1. A term can also be the title of a
 * group, and a setting can be hidden while another setting is off. The header of the group is the
 * result then.
 */
internal fun List<PreferenceRow>.indexOfSetting(term: SearchTerm): Int {
    val setting = indexOfFirst { row ->
        row is PreferenceRow.Setting &&
            row.item.enabled &&
            row.item.title == term.title &&
            (term.group == null || row.group == term.group)
    }
    if (setting >= 0) return setting
    return indexOfFirst { it is PreferenceRow.Header && it.title == (term.group ?: term.title) }
}
