package tr.canugur.phone.core.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface AppRoute {
    data object Favorites : AppRoute
    data object Recents : AppRoute
    data object Contacts : AppRoute
    data object Recordings : AppRoute
    data object Sync : AppRoute
}

interface AppNavigator {
    val currentRoute: StateFlow<AppRoute>
    fun navigate(route: AppRoute)
}

class DefaultAppNavigator(
    initialRoute: AppRoute = AppRoute.Recents,
) : AppNavigator {
    private val _currentRoute = MutableStateFlow(initialRoute)
    override val currentRoute: StateFlow<AppRoute> = _currentRoute.asStateFlow()

    override fun navigate(route: AppRoute) {
        _currentRoute.value = route
    }
}
