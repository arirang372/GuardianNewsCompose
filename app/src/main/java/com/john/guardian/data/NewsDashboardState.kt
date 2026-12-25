package com.john.guardian.data

import com.john.guardian.models.Section

data class NewsDashboardState(
    val sections: List<Section> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
