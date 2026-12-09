package com.rhf.devicemanager.firebase
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
class RhfMessagingService: FirebaseMessagingService() { override fun onMessageReceived(message: RemoteMessage) { /* UI dapat menambahkan notifikasi lokal sesuai kebutuhan */ } }
