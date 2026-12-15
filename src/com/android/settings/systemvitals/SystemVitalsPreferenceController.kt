package com.android.settings.systemvitals

import android.content.Context
import com.android.settings.R
import com.android.settings.core.BasePreferenceController

class SystemVitalsPreferenceController(
    context: Context,
    preferenceKey: String
) : BasePreferenceController(context, preferenceKey) {

    override fun getAvailabilityStatus(): Int = AVAILABLE

    override fun getSummary(): CharSequence =
        mContext.getString(R.string.system_vitals_summary)
}
