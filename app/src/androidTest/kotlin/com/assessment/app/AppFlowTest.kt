package com.assessment.app

import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import com.assessment.app.ui.screens.TAG_BTN_NOT_TEST
import com.assessment.app.ui.screens.TAG_BTN_TEST_TEXT
import com.assessment.app.ui.screens.TAG_CONTENT_TEXT
import com.assessment.app.ui.screens.TAG_LOGIN_BUTTON
import com.assessment.app.ui.screens.TAG_PASSWORD_FIELD
import com.assessment.app.ui.screens.TAG_PIN_FIELD
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumentation APK — Kotlin + UiAutomator2
 *
 * Flow:
 *  1. Launch com.assessment.app
 *  2. Enter "Test@2026" in the password field → click Login
 *  3. Page 2: read content text
 *       → "test text 1" found  → click "Test text"
 *       → not found            → click "Not test text"
 *  4. Page 3: enter PIN "8526" via the numeric numpad field
 *
 * UiAutomator2 finds Compose nodes by their testTag via the
 * content-description / resource-name semantics exposed through
 * the accessibility layer.
 */
@RunWith(AndroidJUnit4::class)
class AppFlowTest {

    companion object {
        private const val TARGET_PACKAGE  = "com.assessment.app"
        private const val LAUNCH_TIMEOUT  = 5_000L
        private const val UI_TIMEOUT      = 5_000L
        private const val PASSWORD        = "Test@2026"
        private const val PIN             = "8526"
        private const val EXPECTED_TEXT   = "test text 1"
    }

    private lateinit var device: UiDevice

    @Before
    fun setUp() {
        device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

        // Start from the home screen for a clean state
        device.pressHome()
        device.wait(
            Until.hasObject(By.pkg(device.launcherPackageName).depth(0)),
            LAUNCH_TIMEOUT
        )
    }

    @Test
    fun testFullAppFlow() {
        // ── 1. Launch the app ────────────────────────────────────────────────
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val launchIntent = context.packageManager
            .getLaunchIntentForPackage(TARGET_PACKAGE)
            ?.apply { addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK) }

        assertNotNull("App not installed: $TARGET_PACKAGE", launchIntent)
        context.startActivity(launchIntent)

        device.wait(Until.hasObject(By.pkg(TARGET_PACKAGE).depth(0)), LAUNCH_TIMEOUT)

        // ── 2. Login screen ──────────────────────────────────────────────────
        //
        // Compose exposes testTag values through the accessibility node's
        // "resource-name" property, so we find them with By.res().
        //
        val passwordField = device.wait(
            Until.findObject(By.res(TARGET_PACKAGE, TAG_PASSWORD_FIELD)),
            UI_TIMEOUT
        )
        assertNotNull("Password field not found", passwordField)
        passwordField.click()
        passwordField.text = PASSWORD          // types via the IME

        val loginButton = device.wait(
            Until.findObject(By.res(TARGET_PACKAGE, TAG_LOGIN_BUTTON)),
            UI_TIMEOUT
        )
        assertNotNull("Login button not found", loginButton)
        loginButton.click()

        // ── 3. Text Check screen ─────────────────────────────────────────────
        device.wait(Until.hasObject(By.res(TARGET_PACKAGE, TAG_BTN_TEST_TEXT)), UI_TIMEOUT)

        val contentNode = device.findObject(By.res(TARGET_PACKAGE, TAG_CONTENT_TEXT))
        val isTestText1Present = contentNode?.text?.equals(EXPECTED_TEXT, ignoreCase = true) == true

        if (isTestText1Present) {
            // "test text 1" found → click "Test text" → go to PIN page
            val btnTestText = device.findObject(By.res(TARGET_PACKAGE, TAG_BTN_TEST_TEXT))
            assertNotNull("'Test text' button not found", btnTestText)
            btnTestText.click()
        } else {
            // Text not found → click "Not test text" → exit app
            val btnNotTestText = device.findObject(By.res(TARGET_PACKAGE, TAG_BTN_NOT_TEST))
            assertNotNull("'Not test text' button not found", btnNotTestText)
            btnNotTestText.click()
            return   // flow ends here
        }

        // ── 4. PIN screen ────────────────────────────────────────────────────
        val pinField = device.wait(
            Until.findObject(By.res(TARGET_PACKAGE, TAG_PIN_FIELD)),
            UI_TIMEOUT
        )
        assertNotNull("PIN field not found", pinField)

        // Clicking the field triggers the numeric numpad (KeyboardType.NumberPassword)
        pinField.click()

        // setText routes input through the active IME — the numeric keyboard
        // for this field. Internally this is equivalent to:
        //   adb shell input text "8526"
        pinField.text = PIN

        // Dismiss the soft keyboard
        device.pressBack()
    }
}
