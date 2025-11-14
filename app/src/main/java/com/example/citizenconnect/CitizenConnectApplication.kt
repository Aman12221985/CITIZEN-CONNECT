package com.example.smartcitizenconnect

import android.app.Application
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.security.ProviderInstaller
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings

class CitizenConnectApplication : Application(), ProviderInstaller.ProviderInstallListener {
    
    private lateinit var firebaseAnalytics: FirebaseAnalytics
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize Firebase
        FirebaseApp.initializeApp(this)
        
        // Initialize Firebase Analytics
        firebaseAnalytics = FirebaseAnalytics.getInstance(this)
        
        // Initialize Firestore settings
        val settings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .build()
        FirebaseFirestore.getInstance().firestoreSettings = settings
        
        // Initialize Google Play Services Security Provider
        ProviderInstaller.installIfNeededAsync(this, this)
    }
    
    override fun onProviderInstallFailed(errorCode: Int, recoveryIntent: android.content.Intent?) {
        GoogleApiAvailability.getInstance().showErrorNotification(this, errorCode)
    }
    
    override fun onProviderInstalled() {
        // Provider is installed, we can now use TLS 1.2
    }
}