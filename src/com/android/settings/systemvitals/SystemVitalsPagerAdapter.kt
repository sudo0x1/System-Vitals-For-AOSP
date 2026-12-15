package com.android.settings.systemvitals

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class SystemVitalsPagerAdapter(
    fragmentActivity: FragmentActivity
) : FragmentStateAdapter(fragmentActivity) {

    private var storageFragment: StorageFragment? = null
    private var processesFragment: ProcessesFragment? = null
    private var resourcesFragment: ResourcesFragment? = null

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> storageFragment ?: StorageFragment().also { storageFragment = it }
            1 -> processesFragment ?: ProcessesFragment().also { processesFragment = it }
            2 -> resourcesFragment ?: ResourcesFragment().also { resourcesFragment = it }
            else -> StorageFragment()
        }
    }

    override fun getItemCount(): Int = 3

    fun refreshFragment(position: Int) {
        when (position) {
            0 -> storageFragment?.refreshData()
            1 -> processesFragment?.refreshData()
            2 -> resourcesFragment?.refreshData()
        }
    }
}
