package com.vald3nir.cici.presentation.features.app

import com.vald3nir.toolkit.core.baseclasses.BaseViewModel
import com.vald3nir.toolkit.core.baseclasses.BaseViewModelParameters
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject


@HiltViewModel
internal class AppViewModel @Inject constructor(parameters: BaseViewModelParameters) : BaseViewModel(parameters)