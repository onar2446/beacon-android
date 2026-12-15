package eg.beacon.app.data

import android.content.Context
import eg.beacon.app.model.Region
import eg.beacon.app.model.Role

class LocalPreferences(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("beacon_local", Context.MODE_PRIVATE)

    fun roleOrNull(): Role? = preferences.getString(KEY_ROLE, null)?.let { value ->
        Role.entries.firstOrNull { it.name == value }
    }

    fun regionOrNull(): Region? = preferences.getString(KEY_REGION, null)?.let { value ->
        Region.entries.firstOrNull { it.name == value }
    }

    fun save(role: Role, region: Region) {
        preferences.edit()
            .putString(KEY_ROLE, role.name)
            .putString(KEY_REGION, region.name)
            .apply()
    }

    private companion object {
        const val KEY_ROLE = "role"
        const val KEY_REGION = "region"
    }
}
