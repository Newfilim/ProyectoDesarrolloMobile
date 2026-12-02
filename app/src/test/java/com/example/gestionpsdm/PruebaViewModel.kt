package com.example.gestionpsdm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.*

/** Cada caso controla la cola de Main y libera el scope antes de restaurarla. */
@OptIn(ExperimentalCoroutinesApi::class)
internal fun <V : ViewModel> probarViewModel(crear: () -> V, prueba: suspend TestScope.(V) -> Unit) = runTest {
    Dispatchers.setMain(StandardTestDispatcher(testScheduler))
    try {
        val vm = crear()
        try {
            prueba(vm)
        } finally {
            vm.viewModelScope.cancel()
            runCurrent()
        }
    } finally {
        Dispatchers.resetMain()
    }
}
