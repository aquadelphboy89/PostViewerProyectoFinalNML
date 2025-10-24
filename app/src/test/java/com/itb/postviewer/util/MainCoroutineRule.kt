package com.itb.postviewer.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Esta regla de JUnit reemplaza el Dispatcher.Main por un TestDispatcher.
 * Permite que los tests que usan viewModelScope (que se ejecuta en el Dispatcher.Main)
 * se ejecuten de forma síncrona y predecible.
 */
@ExperimentalCoroutinesApi
class MainCoroutineRule(
    // Usamos UnconfinedTestDispatcher para que las corrutinas se ejecuten inmediatamente.
    private val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {

    override fun starting(description: Description) {
        super.starting(description)
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        super.finished(description)
        Dispatchers.resetMain()
    }
}
