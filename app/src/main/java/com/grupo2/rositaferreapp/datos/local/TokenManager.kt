package com.grupo2.rositaferreapp.datos.local

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManager @Inject constructor() {
    var token: String? = null
}