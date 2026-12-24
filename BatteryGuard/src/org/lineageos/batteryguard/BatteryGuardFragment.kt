/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.batteryguard

import android.os.Bundle
import com.android.settingslib.widget.SettingsBasePreferenceFragment

class BatteryGuardFragment : SettingsBasePreferenceFragment() {
    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.battery_guard_settings, rootKey)
    }
}
