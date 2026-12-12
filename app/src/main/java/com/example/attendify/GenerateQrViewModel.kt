package com.example.attendify

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class GenerateQrViewModel : ViewModel() {

    var secondsLeft by mutableIntStateOf(SESSION_SECONDS)
        private set

    var qrContent by mutableStateOf("")
        private set

    private var timerJob: Job? = null

    init {
        regenerate()
    }

    // Creates a new QR text and restarts the countdown
    fun regenerate() {
        // TEMP (fake data): the backend teammate will replace this
        // with the real session token coming from the server
        val now = System.currentTimeMillis()
        qrContent = "attendify|cs312|5|$now|${now + SESSION_SECONDS * 1000L}"
        secondsLeft = SESSION_SECONDS
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (secondsLeft > 0) {
                delay(1000)
                secondsLeft--
            }
        }
    }

    companion object {
        const val SESSION_SECONDS = 300
    }
}

