package infrastructure

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import kotlin.test.AfterTest
import kotlin.test.BeforeTest

@OptIn(ExperimentalCoroutinesApi::class)
abstract class BaseTest {
    protected val testDispatcher = StandardTestDispatcher()
    
    @BeforeTest
    open fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }
    
    @AfterTest
    open fun tearDown() {
        Dispatchers.resetMain()
    }
    
    protected fun runTest(block: suspend TestScope.() -> Unit) {
        runTest(testDispatcher) {
            block()
        }
    }
}