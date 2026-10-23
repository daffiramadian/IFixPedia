package com.ifixpedia.app

import android.app.Application
import com.ifixpedia.app.di.AppContainer

class iFixpediaApp : Application() {
    val container: AppContainer by lazy { AppContainer() }
}