package com.seanlvv.renalorbit

import com.pico.spatial.ui.design.PicoTheme
import com.pico.spatial.ui.foundation.dsl.DefaultWindowContainer
import com.pico.spatial.ui.foundation.dsl.SpatialAppScope
import com.seanlvv.renalorbit.ui.RenalOrbitVolume

fun mainApp(scope: SpatialAppScope) =
    with(scope) {
        DefaultWindowContainer {
            PicoTheme {
                RenalOrbitVolume()
            }
        }
    }

