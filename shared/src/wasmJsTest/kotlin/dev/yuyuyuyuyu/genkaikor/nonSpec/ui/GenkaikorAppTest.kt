package dev.yuyuyuyuyu.genkaikor.nonSpec.ui

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import dev.yuyuyuyuyu.genkaikor.ui.GenkaikorApp
import dev.yuyuyuyuyu.mycomposables.SimpleTopAppBarTestTags
import genkaikor.shared.generated.resources.Res
import genkaikor.shared.generated.resources.app_name
import genkaikor.shared.generated.resources.open_source_licenses
import org.jetbrains.compose.resources.getString
import kotlin.js.ExperimentalWasmJsInterop
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class GenkaikorAppTest {
    @Test
    fun `should show the open source licenses screen when it is chosen from the menu`() =
        runComposeUiTest {
            // Arrange
            setContent {
                GenkaikorApp(libraries = null)
            }

            // Act
            chooseOpenSourceLicensesFromMenu()

            // Assert
            onNodeWithText(getString(Res.string.open_source_licenses)).assertExists()
            onNodeWithTag(SimpleTopAppBarTestTags.NAVIGATE_BACK_BUTTON).assertExists()
        }

    @Test
    fun `should return to the main screen with the typed text kept when back is pressed`() =
        runComposeUiTest {
            // Arrange
            setContent {
                GenkaikorApp(libraries = null)
            }
            onNode(hasSetTextAction()).performTextInput("ことりんっっっ！")
            chooseOpenSourceLicensesFromMenu()

            // Act
            onNodeWithTag(SimpleTopAppBarTestTags.NAVIGATE_BACK_BUTTON).performClick()

            // Assert
            onNodeWithText(getString(Res.string.app_name)).assertExists()
            onNodeWithTag(SimpleTopAppBarTestTags.NAVIGATE_BACK_BUTTON).assertDoesNotExist()
            onNode(hasSetTextAction()).assert(hasText("ことりんっっっ！"))
        }

    @Test
    fun `should return to the main screen in one step after the licenses are chosen twice`() =
        runComposeUiTest {
            // Arrange
            setContent {
                GenkaikorApp(libraries = null)
            }
            chooseOpenSourceLicensesFromMenu()
            chooseOpenSourceLicensesFromMenu()

            // Act
            onNodeWithTag(SimpleTopAppBarTestTags.NAVIGATE_BACK_BUTTON).performClick()

            // Assert
            onNodeWithText(getString(Res.string.app_name)).assertExists()
            onNodeWithTag(SimpleTopAppBarTestTags.NAVIGATE_BACK_BUTTON).assertDoesNotExist()
        }

    @Test
    fun `should open the source code page when it is chosen from the menu`() =
        runComposeUiTest {
            // Arrange
            recordOpenedUrl()
            setContent {
                GenkaikorApp(libraries = null)
            }

            // Act
            chooseSourceCodeFromMenu()

            // Assert
            assertEquals("https://github.com/yuyuyuyuyu-dev/genkaikor", openedUrl())
        }

    @Test
    fun `text field should lose focus when the screen outside it is tapped`() =
        runComposeUiTest {
            // Arrange
            setContent {
                GenkaikorApp(libraries = null)
            }
            onNode(hasSetTextAction()).requestFocus()

            // Act
            onRoot().performTouchInput { click(centerLeft) }

            // Assert
            onNode(hasSetTextAction()).assertIsNotFocused()
        }

    private fun ComposeUiTest.chooseOpenSourceLicensesFromMenu() {
        chooseFromMenu(menuItemTag = SimpleTopAppBarTestTags.OPEN_SOURCE_LICENSES_BUTTON)
    }

    private fun ComposeUiTest.chooseSourceCodeFromMenu() {
        chooseFromMenu(menuItemTag = SimpleTopAppBarTestTags.SOURCE_CODE_BUTTON)
    }

    private fun ComposeUiTest.chooseFromMenu(menuItemTag: String) {
        onNodeWithTag(SimpleTopAppBarTestTags.MENU_BUTTON).performClick()
        onNodeWithTag(menuItemTag).performClick()
    }
}

@OptIn(ExperimentalWasmJsInterop::class)
private fun recordOpenedUrl(): Unit =
    js(
        """{
            window.open = (url) => {
                globalThis.openedUrl = url;
                return null;
            };
        }""",
    )

@OptIn(ExperimentalWasmJsInterop::class)
private fun openedUrl(): String? = js("globalThis.openedUrl ?? null")
