package com.example

import android.app.Application
import com.example.data.local.AtlasDatabase
import com.example.data.repository.AtlasRepository

class AtlasApplication : Application() {
    val database by lazy { AtlasDatabase.getDatabase(this) }
    val repository by lazy { AtlasRepository(database.atlasDao()) }
}
