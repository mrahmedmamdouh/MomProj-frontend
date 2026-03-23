package shared.error.data

import infrastructure.BaseTest
import shared.error.data.ErrorCodeMapper
import shared.error.domain.ErrorCode
import shared.error.domain.ErrorCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class ErrorCodeMapperTest : BaseTest() {

    @Test
    fun `mapErrorCodeToCategory maps system error codes correctly`() = runTest {
        assertEquals(ErrorCategory.SYSTEM, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.SYS_001))
        assertEquals(ErrorCategory.SYSTEM, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.SYS_002))
        assertEquals(ErrorCategory.SYSTEM, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.SYS_010))
    }

    @Test
    fun `mapErrorCodeToCategory maps authentication error codes correctly`() = runTest {
        assertEquals(ErrorCategory.AUTHENTICATION, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.AUTH_001))
        assertEquals(ErrorCategory.AUTHENTICATION, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.AUTH_002))
        assertEquals(ErrorCategory.AUTHENTICATION, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.AUTH_003))
    }

    @Test
    fun `mapErrorCodeToCategory maps validation error codes correctly`() = runTest {
        assertEquals(ErrorCategory.VALIDATION, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.VAL_001))
        assertEquals(ErrorCategory.VALIDATION, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.VAL_002))
        assertEquals(ErrorCategory.VALIDATION, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.VAL_007))
    }

    @Test
    fun `mapErrorCodeToCategory maps ecommerce error codes correctly`() = runTest {
        assertEquals(ErrorCategory.ECOMMERCE, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.ECOM_001))
        assertEquals(ErrorCategory.ECOMMERCE, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.ECOM_005))
        assertEquals(ErrorCategory.ECOMMERCE, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.ECOM_009))
    }

    @Test
    fun `mapErrorCodeToCategory maps cart error codes correctly`() = runTest {
        assertEquals(ErrorCategory.SHOPPING_CART, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.CART_001))
        assertEquals(ErrorCategory.SHOPPING_CART, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.CART_006))
    }

    @Test
    fun `mapErrorCodeToCategory maps order error codes correctly`() = runTest {
        assertEquals(ErrorCategory.ORDER_MANAGEMENT, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.ORDER_001))
        assertEquals(ErrorCategory.ORDER_MANAGEMENT, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.ORDER_005))
    }

    @Test
    fun `mapErrorCodeToCategory maps payment error codes correctly`() = runTest {
        assertEquals(ErrorCategory.PAYMENT, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.PAY_001))
        assertEquals(ErrorCategory.PAYMENT, ErrorCodeMapper.mapErrorCodeToCategory(ErrorCode.PAY_005))
    }

    @Test
    fun `isRetriable returns true for retriable error codes`() = runTest {
        assertTrue(ErrorCodeMapper.isRetriable(ErrorCode.SYS_001))
        assertTrue(ErrorCodeMapper.isRetriable(ErrorCode.SYS_002))
        assertTrue(ErrorCodeMapper.isRetriable(ErrorCode.ECOM_005))
        assertTrue(ErrorCodeMapper.isRetriable(ErrorCode.PAY_002))
    }

    @Test
    fun `isRetriable returns false for non-retriable error codes`() = runTest {
        assertFalse(ErrorCodeMapper.isRetriable(ErrorCode.VAL_001))
        assertFalse(ErrorCodeMapper.isRetriable(ErrorCode.AUTH_002))
        assertFalse(ErrorCodeMapper.isRetriable(ErrorCode.USER_001))
    }

    @Test
    fun `mapErrorCodeToStringKey returns correct resource key format`() = runTest {
        val expectedKey = "error.sys_001"
        val actualKey = ErrorCodeMapper.mapErrorCodeToStringKey(ErrorCode.SYS_001)
        
        assertEquals(expectedKey, actualKey)
        assertTrue(actualKey.startsWith("error."))
    }

    @Test
    fun `mapErrorCodeToStringKey handles all error categories correctly`() = runTest {
        assertEquals("error.auth_002", ErrorCodeMapper.mapErrorCodeToStringKey(ErrorCode.AUTH_002))
        assertEquals("error.user_001", ErrorCodeMapper.mapErrorCodeToStringKey(ErrorCode.USER_001))
        assertEquals("error.val_003", ErrorCodeMapper.mapErrorCodeToStringKey(ErrorCode.VAL_003))
        assertEquals("error.ecom_002", ErrorCodeMapper.mapErrorCodeToStringKey(ErrorCode.ECOM_002))
        assertEquals("error.cart_001", ErrorCodeMapper.mapErrorCodeToStringKey(ErrorCode.CART_001))
        assertEquals("error.order_003", ErrorCodeMapper.mapErrorCodeToStringKey(ErrorCode.ORDER_003))
        assertEquals("error.pay_001", ErrorCodeMapper.mapErrorCodeToStringKey(ErrorCode.PAY_001))
    }

    @Test
    fun `getCategoryDisplayName returns correct category keys`() = runTest {
        assertEquals("error.category.system", ErrorCodeMapper.getCategoryDisplayName(ErrorCategory.SYSTEM))
        assertEquals("error.category.authentication", ErrorCodeMapper.getCategoryDisplayName(ErrorCategory.AUTHENTICATION))
        assertEquals("error.category.validation", ErrorCodeMapper.getCategoryDisplayName(ErrorCategory.VALIDATION))
        assertEquals("error.category.ecommerce", ErrorCodeMapper.getCategoryDisplayName(ErrorCategory.ECOMMERCE))
    }

    @Test
    fun `getErrorIcon returns correct icon names`() = runTest {
        assertEquals("ic_system_error", ErrorCodeMapper.getErrorIcon(ErrorCode.SYS_001))
        assertEquals("ic_auth_error", ErrorCodeMapper.getErrorIcon(ErrorCode.AUTH_002))
        assertEquals("ic_validation_error", ErrorCodeMapper.getErrorIcon(ErrorCode.VAL_001))
        assertEquals("ic_ecommerce_error", ErrorCodeMapper.getErrorIcon(ErrorCode.ECOM_001))
    }
}