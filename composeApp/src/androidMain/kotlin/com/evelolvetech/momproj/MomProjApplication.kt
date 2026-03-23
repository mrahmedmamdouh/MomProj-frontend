package com.evelolvetech.momproj

import android.app.Application
import com.evelolvetech.momproj.di.initKoin

class MomProjApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        initKoin(this)
    }
}
