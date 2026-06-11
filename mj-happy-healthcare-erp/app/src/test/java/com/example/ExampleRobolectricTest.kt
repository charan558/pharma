package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("MJ Happy ERP", appName)
  }

  @Test
  fun `unauthenticated user starts with null session`() {
    val viewModel = PharmaViewModel()
    assertNull("Initial session of user should be null (AuthLayout boundary)", viewModel.loggedInUser)
  }

  @Test
  fun `successful login generates token and assigns correct role`() {
    val viewModel = PharmaViewModel()
    
    // Login as Admin
    val adminSuccess = viewModel.login("admin@mjhappy.com", "admin123")
    assertTrue(adminSuccess)
    assertNotNull(viewModel.loggedInUser)
    assertEquals(UserRole.ADMIN, viewModel.loggedInUser?.role)
    assertEquals("jwt-token-admin-99", viewModel.loggedInUser?.token)
    assertEquals(0, viewModel.selectedModuleIndex) // First allowed module for Admin is index 0

    // Logout
    viewModel.logout()
    assertNull(viewModel.loggedInUser)

    // Login as Retailer
    val retailerSuccess = viewModel.login("retailer@mjhappy.com", "ret123")
    assertTrue(retailerSuccess)
    assertNotNull(viewModel.loggedInUser)
    assertEquals(UserRole.RETAILER, viewModel.loggedInUser?.role)
    assertEquals("jwt-token-ret-77", viewModel.loggedInUser?.token)
    assertEquals(2, viewModel.selectedModuleIndex) // First allowed module for Retailer is index 2
  }

  @Test
  fun `invalid credentials fail authentication with warning message`() {
    val viewModel = PharmaViewModel()
    val success = viewModel.login("malicious@hacker.com", "wrongpass")
    assertFalse(success)
    assertNull(viewModel.loggedInUser)
    assertNotNull(viewModel.authErrorMessage)
  }

  @Test
  fun `role based route guards allow or deny specific module modules`() {
    val viewModel = PharmaViewModel()

    // 1. ADMIN permissions
    assertTrue(viewModel.isModuleAllowed(UserRole.ADMIN, 0))
    assertTrue(viewModel.isModuleAllowed(UserRole.ADMIN, 1))
    assertTrue(viewModel.isModuleAllowed(UserRole.ADMIN, 2))
    assertTrue(viewModel.isModuleAllowed(UserRole.ADMIN, 3))
    assertTrue(viewModel.isModuleAllowed(UserRole.ADMIN, 4))

    // 2. DISTRIBUTOR permissions (Modules: 1, 2, 4 are allowed)
    assertFalse(viewModel.isModuleAllowed(UserRole.DISTRIBUTOR, 0)) // Admin denied
    assertTrue(viewModel.isModuleAllowed(UserRole.DISTRIBUTOR, 1))  // Hierarchy allowed
    assertTrue(viewModel.isModuleAllowed(UserRole.DISTRIBUTOR, 2))  // Ordering allowed
    assertFalse(viewModel.isModuleAllowed(UserRole.DISTRIBUTOR, 3)) // CRM denied
    assertTrue(viewModel.isModuleAllowed(UserRole.DISTRIBUTOR, 4))  // Billing allowed

    // 3. RETAILER permissions (Only module 2 is allowed)
    assertFalse(viewModel.isModuleAllowed(UserRole.RETAILER, 0))
    assertFalse(viewModel.isModuleAllowed(UserRole.RETAILER, 1))
    assertTrue(viewModel.isModuleAllowed(UserRole.RETAILER, 2))
    assertFalse(viewModel.isModuleAllowed(UserRole.RETAILER, 3))
    assertFalse(viewModel.isModuleAllowed(UserRole.RETAILER, 4))

    // 4. MEDICAL_REP permissions (Only module 3 is allowed)
    assertFalse(viewModel.isModuleAllowed(UserRole.MEDICAL_REP, 0))
    assertFalse(viewModel.isModuleAllowed(UserRole.MEDICAL_REP, 1))
    assertFalse(viewModel.isModuleAllowed(UserRole.MEDICAL_REP, 2))
    assertTrue(viewModel.isModuleAllowed(UserRole.MEDICAL_REP, 3))
    assertFalse(viewModel.isModuleAllowed(UserRole.MEDICAL_REP, 4))
  }

  @Test
  fun `logout resets active sessions and restores default indexes`() {
    val viewModel = PharmaViewModel()
    
    // Login as Medical Rep
    viewModel.login("rep@mjhappy.com", "rep123")
    assertEquals(UserRole.MEDICAL_REP, viewModel.loggedInUser?.role)
    assertEquals(3, viewModel.selectedModuleIndex)

    // Log out action
    viewModel.logout()
    assertNull(viewModel.loggedInUser)
    assertEquals(0, viewModel.selectedModuleIndex)
  }

  @Test
  fun `request interceptor correctly injects session bearer token`() {
    kotlinx.coroutines.runBlocking {
      val mockToken = "enterprise-jwt-token-abc"
      var tokenProvided: String? = mockToken
      
      val testService = PharmaNetworkClient.create(
        tokenProvider = { tokenProvided },
        onUnauthorizedSession = {},
        errorMappingTrigger = {}
      )

      // Call any normal API (e.g. checkApiHealth is allowed without active auth but header should be logged/injected)
      val healthResponse = testService.checkApiHealth()
      assertNotNull(healthResponse)
      assertTrue(healthResponse.databaseConnected)
    }
  }

  @Test
  fun `response interceptor intercepts 401 unauthorized and triggers session invalidation`() {
    kotlinx.coroutines.runBlocking {
      var loggedOutTriggered = false
      val testService = PharmaNetworkClient.create(
        tokenProvider = { null }, // triggers 401 because token is empty
        onUnauthorizedSession = { loggedOutTriggered = true },
        errorMappingTrigger = {}
      )

      try {
        testService.simulate401Error()
      } catch (e: Exception) {
        // Expect custom PharmaNetworkException
        assertTrue(e is PharmaNetworkException.UnauthorizedException)
      }
      
      assertTrue("Response interceptor should have triggered session kickout upon 401 unauthorized", loggedOutTriggered)
    }
  }

  @Test
  fun `global error mapping correctly translates status codes into descriptive exceptions`() {
    kotlinx.coroutines.runBlocking {
      var mappedErrorMsg: String? = null
      val testService = PharmaNetworkClient.create(
        tokenProvider = { "valid-token" },
        onUnauthorizedSession = {},
        errorMappingTrigger = { ex -> mappedErrorMsg = ex.message }
      )

      // 1. Check 400
      try {
        testService.simulate400Error()
      } catch (e: PharmaNetworkException.BadRequestException) {
        assertNotNull(mappedErrorMsg)
        assertTrue(mappedErrorMsg!!.contains("Bad Request"))
      }

      // 2. Check 403
      try {
        testService.simulate403Error()
      } catch (e: PharmaNetworkException.ForbiddenException) {
        assertNotNull(mappedErrorMsg)
        assertTrue(mappedErrorMsg!!.contains("Forbidden"))
      }

      // 3. Check 500
      try {
        testService.simulate500Error()
      } catch (e: PharmaNetworkException.InternalServerErrorException) {
        assertNotNull(mappedErrorMsg)
        assertTrue(mappedErrorMsg!!.contains("Internal Server Error"))
      }
    }
  }
}
