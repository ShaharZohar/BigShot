package com.bigshot

import android.app.Application
import android.content.Context
import com.bigshot.util.FirebaseInitializer
import com.bigshot.util.LocaleHelper
import com.google.firebase.FirebaseApp

class RealEstateApp : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        
        // Initialize demo data if needed
        FirebaseInitializer.initializeFirebaseWithDemoData()
    }
    
    override fun attachBaseContext(base: Context) {
        // Apply saved language preference
        val language = LocaleHelper.getLanguage(base)
        super.attachBaseContext(LocaleHelper.setLocale(base, language))
    }
}
