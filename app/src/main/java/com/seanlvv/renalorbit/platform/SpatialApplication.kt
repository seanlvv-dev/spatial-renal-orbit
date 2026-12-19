package com.seanlvv.renalorbit.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.seanlvv.renalorbit.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}

