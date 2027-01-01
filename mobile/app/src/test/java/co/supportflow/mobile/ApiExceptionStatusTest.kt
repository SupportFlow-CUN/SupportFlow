package co.supportflow.mobile

import co.supportflow.mobile.data.ApiException
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ApiExceptionStatusTest {
    @Test
    fun unauthorizedResponseExpiresSession() {
        assertTrue(ApiException("Sesión inválida", 401).isUnauthorized)
    }

    @Test
    fun forbiddenAndServerErrorsKeepSession() {
        assertFalse(ApiException("Sin permiso", 403).isUnauthorized)
        assertFalse(ApiException("Error de servidor", 500).isUnauthorized)
    }

    @Test
    fun networkAndValidationErrorsKeepSession() {
        assertFalse(ApiException("Sin conexión").isUnauthorized)
        assertFalse(ApiException("Datos inválidos", 422).isUnauthorized)
    }
}
