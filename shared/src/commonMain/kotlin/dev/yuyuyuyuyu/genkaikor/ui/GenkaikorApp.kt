package dev.yuyuyuyuyu.genkaikor.ui

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalUriHandler
import com.mikepenz.aboutlibraries.Libs
import dev.yuyuyuyuyu.genkaikor.di.domainModule
import dev.yuyuyuyuyu.genkaikor.di.uiModule
import dev.yuyuyuyuyu.genkaikor.ui.genkaikor.Genkaikor
import dev.yuyuyuyuyu.genkaikor.ui.genkaikor.GenkaikorViewModel
import dev.yuyuyuyuyu.mycomposables.LittleDivaTheme
import dev.yuyuyuyuyu.mycomposables.MyScaffold
import genkaikor.shared.generated.resources.Res
import genkaikor.shared.generated.resources.app_name
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.KoinApplication
import org.koin.compose.viewmodel.koinViewModel
import org.koin.dsl.koinConfiguration

@Composable
fun GenkaikorApp(libraries: Libs?) {
    val focusManager = LocalFocusManager.current
    val uriHandler = LocalUriHandler.current

    KoinApplication(
        configuration =
            koinConfiguration {
                modules(uiModule, domainModule)
            },
    ) {
        LittleDivaTheme {
            MyScaffold(
                title = stringResource(Res.string.app_name),
                libraries =
                    libraries?.let { libs ->
                        libs.copy(libraries = libs.libraries.distinctBy { it.name })
                    },
                modifier =
                    Modifier.pointerInput(focusManager) {
                        detectTapGestures { focusManager.clearFocus() }
                    },
                onSourceCodeButtonClick = {
                    uriHandler.openUri("https://github.com/yuyuyuyuyu-dev/genkaikor")
                },
            ) { innerPadding ->
                val viewModel = koinViewModel<GenkaikorViewModel>()
                Genkaikor(
                    inputText = viewModel.inputText,
                    genkaiText = viewModel.genkaiText,
                    onInputTextChange = viewModel::changeInputText,
                    modifier = Modifier.padding(innerPadding),
                )
            }
        }
    }
}
