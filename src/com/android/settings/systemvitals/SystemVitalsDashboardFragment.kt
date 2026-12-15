package com.android.settings.systemvitals

import android.content.Context
import android.content.Intent
import androidx.preference.Preference
import com.android.settings.R
import com.android.settings.dashboard.DashboardFragment
import com.android.settings.search.BaseSearchIndexProvider
import com.android.settingslib.search.SearchIndexable

@SearchIndexable
class SystemVitalsDashboardFragment : DashboardFragment() {

    override fun getPreferenceScreenResId(): Int = R.xml.system_vitals_dashboard

    override fun getLogTag(): String = TAG

    override fun getMetricsCategory(): Int = 1000 // Custom metrics category for System Monitor

    override fun onPreferenceTreeClick(preference: Preference): Boolean {
        if (KEY_LAUNCH_MONITOR == preference.key) {
            val context: Context? = activity
            if (context != null) { // Null check for robustness
                val intent = Intent(context, SystemVitalsActivity::class.java)
                startActivity(intent)
                return true
            }
        }
        return super.onPreferenceTreeClick(preference)
    }

    companion object {
        private const val TAG = "SystemVitalsDashboard"
        private const val KEY_LAUNCH_MONITOR = "launch_system_vitals"

        @JvmField
        val SEARCH_INDEX_DATA_PROVIDER: BaseSearchIndexProvider =
        BaseSearchIndexProvider(R.xml.system_vitals_dashboard)
    }
}
