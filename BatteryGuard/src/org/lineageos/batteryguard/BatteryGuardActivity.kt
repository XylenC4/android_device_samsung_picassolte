/*
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.batteryguard

import android.os.Bundle
import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity

class BatteryGuardActivity : CollapsingToolbarBaseActivity() {
    public override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportFragmentManager
            .beginTransaction()
            .replace(
                com.android.settingslib.collapsingtoolbar.R.id.content_frame,
                BatteryGuardFragment()
            )
            .commit()
    }
}
