package br.inatel.ogwandroid.ui.docs

import androidx.lifecycle.ViewModel
import br.inatel.ogwandroid.services.configuration.ConfigurationAppManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class DocumentationWebViewModel @Inject constructor(
    private val configurationAppManager: ConfigurationAppManager
) : ViewModel() {
    val documentationBaseUrl = configurationAppManager.appConfig.amplifyAppBaseUrl
}