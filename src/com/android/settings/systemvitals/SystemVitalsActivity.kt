package com.android.settings.systemvitals

import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.viewpager2.widget.ViewPager2
import com.android.settings.R
import com.android.settings.core.SettingsBaseActivity
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class SystemVitalsActivity : SettingsBaseActivity() {

    private var viewPager: ViewPager2? = null
    private var tabLayout: TabLayout? = null
    private var pagerAdapter: SystemVitalsPagerAdapter? = null

    private val tabTitleResIds = intArrayOf(
        R.string.tab_system_storage,
        R.string.tab_processes,
        R.string.tab_resources
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.system_vitals_activity)

        configureActionBar()
        bindViews()
        setupPager()
        attachTabsToPager()
    }

    private fun configureActionBar() {
        actionBar?.let { bar ->
            bar.title = getString(R.string.system_vitals_title)
            bar.setDisplayHomeAsUpEnabled(true)
        }
    }

    private fun bindViews() {
        tabLayout = findViewById(R.id.tab_layout)
        viewPager = findViewById(R.id.view_pager)
    }

    private fun setupPager() {
        pagerAdapter = SystemVitalsPagerAdapter(this).also {
            viewPager?.adapter = it
        }
    }

    private fun attachTabsToPager() {
        val layout = tabLayout ?: return
        val pager = viewPager ?: return

        TabLayoutMediator(layout, pager) { tab, index ->
            tab.setText(tabTitleResIds.getOrElse(index) { R.string.tab_system_storage })
        }.attach()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.systemvitals_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean = when (item.itemId) {
        android.R.id.home -> {
            finish()
            true
        }
        R.id.action_refresh -> {
            triggerRefresh()
            true
        }
        else -> super.onOptionsItemSelected(item)
    }

    private fun triggerRefresh() {
        val activeIndex = viewPager?.currentItem ?: return
        pagerAdapter?.refreshFragment(activeIndex)
    }
}