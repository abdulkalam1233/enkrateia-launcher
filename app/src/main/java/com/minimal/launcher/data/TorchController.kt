package com.minimal.launcher.data

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TorchController(context: Context) {

    private val cameraManager = context.getSystemService(CameraManager::class.java)
    private val torchCameraId: String? = runCatching {
        cameraManager.cameraIdList.firstOrNull { id ->
            cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
    }.getOrNull()
    private val state = MutableStateFlow(false)

    val isOn: StateFlow<Boolean> = state.asStateFlow()

    init {
        cameraManager.registerTorchCallback(object : CameraManager.TorchCallback() {
            override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
                if (cameraId == torchCameraId) state.value = enabled
            }
        }, Handler(Looper.getMainLooper()))
    }

    fun toggle(): Boolean {
        val id = torchCameraId ?: return false
        return runCatching { cameraManager.setTorchMode(id, !state.value) }.isSuccess
    }
}
