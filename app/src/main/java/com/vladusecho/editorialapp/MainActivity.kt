package com.vladusecho.editorialapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.outlined.FactCheck
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.vladusecho.editorialapp.core.datastore.UserRole
import com.vladusecho.editorialapp.presentation.admin.AdminRolesScreen
import com.vladusecho.editorialapp.presentation.auth.LoginScreen
import com.vladusecho.editorialapp.presentation.auth.RegisterScreen
import com.vladusecho.editorialapp.presentation.auth.ResetPasswordScreen
import com.vladusecho.editorialapp.presentation.auth.VerifyEmailScreen
import com.vladusecho.editorialapp.presentation.author.AuthorProfileScreen
import com.vladusecho.editorialapp.presentation.drafts.DraftsScreen
import com.vladusecho.editorialapp.presentation.editor.ArticleEditorScreen
import com.vladusecho.editorialapp.presentation.feed.FeedScreen
import com.vladusecho.editorialapp.presentation.main.AuthGateState
import com.vladusecho.editorialapp.presentation.main.MainViewModel
import com.vladusecho.editorialapp.presentation.moderation.ModerationQueueScreen
import com.vladusecho.editorialapp.presentation.moderation.ModerationReviewScreen
import com.vladusecho.editorialapp.presentation.navigation.NavRoutes
import com.vladusecho.editorialapp.presentation.profile.ProfileScreen
import com.vladusecho.editorialapp.presentation.profile.ProfileSettingsScreen
import com.vladusecho.editorialapp.presentation.reader.ArticleDetailScreen
import com.vladusecho.editorialapp.ui.theme.EditorialAppTheme
import com.vladusecho.editorialapp.ui.theme.EditorialBlack
import com.vladusecho.editorialapp.ui.theme.EditorialBorder
import com.vladusecho.editorialapp.ui.theme.EditorialSurfaceVariant
import com.vladusecho.editorialapp.ui.theme.EditorialTextSecondary
import com.vladusecho.editorialapp.ui.theme.EditorialWhite
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EditorialAppTheme {
                EditorialAppRoot()
            }
        }
    }
}

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
private fun EditorialAppRoot(
    mainViewModel: MainViewModel = hiltViewModel()
) {
    val authState by mainViewModel.authState.collectAsStateWithLifecycle()

    when (val state = authState) {
        AuthGateState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = EditorialBlack)
            }
        }
        AuthGateState.Unauthenticated,
        AuthGateState.Guest,
        is AuthGateState.Authenticated -> {
            val navController = rememberNavController()
            val isAuthenticated = state is AuthGateState.Authenticated
            val isGuest = state is AuthGateState.Guest
            val role = (state as? AuthGateState.Authenticated)?.session?.role ?: UserRole.USER

            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route

            LaunchedEffect(state) {
                if (state is AuthGateState.Unauthenticated &&
                    currentRoute != NavRoutes.LOGIN &&
                    currentRoute != NavRoutes.REGISTER &&
                    currentRoute?.startsWith("verify_email") != true &&
                    currentRoute?.startsWith("reset_password") != true
                ) {
                    navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            }

            val requireLoginAction: () -> Unit = {
                mainViewModel.exitGuestMode()
                navController.navigate(NavRoutes.LOGIN) {
                    popUpTo(0) { inclusive = true }
                }
            }

            val tabs = buildList {
                add(BottomTab(NavRoutes.FEED, "Лента", Icons.AutoMirrored.Outlined.Article))
                if (role.canWriteArticles) {
                    add(BottomTab(NavRoutes.DRAFTS, "Черновики", Icons.Outlined.EditNote))
                }
                if (role.canModerate) {
                    add(BottomTab(NavRoutes.MODERATION_QUEUE, "Проверка", Icons.AutoMirrored.Outlined.FactCheck))
                }
                add(BottomTab(NavRoutes.PROFILE, "Профиль", Icons.Outlined.PersonOutline))
            }

            val showBottomBar = isAuthenticated && tabs.any { it.route == currentRoute }

            Scaffold(
                containerColor = EditorialWhite,
                bottomBar = {
                    if (showBottomBar) {
                        androidx.compose.foundation.layout.Column {
                            HorizontalDivider(color = EditorialBorder)
                            NavigationBar(
                                containerColor = EditorialWhite,
                                tonalElevation = 0.dp
                            ) {
                                tabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = {
                                            navController.navigate(tab.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        },
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = { Text(tab.label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = EditorialBlack,
                                            selectedTextColor = EditorialBlack,
                                            unselectedIconColor = EditorialTextSecondary,
                                            unselectedTextColor = EditorialTextSecondary,
                                            indicatorColor = EditorialSurfaceVariant
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = if (isAuthenticated || isGuest) NavRoutes.FEED else NavRoutes.LOGIN,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable(NavRoutes.LOGIN) {
                        LoginScreen(
                            onNavigateToRegister = { navController.navigate(NavRoutes.REGISTER) },
                            onNavigateToVerify = { email, password ->
                                navController.navigate(NavRoutes.verifyEmail(email, password))
                            },
                            onNavigateToForgotPassword = { email ->
                                navController.navigate(NavRoutes.resetPassword(email = email, isChange = false))
                            },
                            onContinueAsGuest = {
                                mainViewModel.enterGuestMode()
                                navController.navigate(NavRoutes.FEED) {
                                    popUpTo(NavRoutes.LOGIN) { inclusive = true }
                                }
                            },
                            onLoginSuccess = {
                                mainViewModel.exitGuestMode()
                                navController.navigate(NavRoutes.FEED) {
                                    popUpTo(NavRoutes.LOGIN) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(NavRoutes.REGISTER) {
                        RegisterScreen(
                            onNavigateToLogin = { navController.popBackStack() },
                            onNavigateToVerify = { email, password ->
                                navController.navigate(NavRoutes.verifyEmail(email, password))
                            }
                        )
                    }

                    composable(
                        route = NavRoutes.VERIFY_EMAIL,
                        arguments = listOf(
                            navArgument("email") {
                                type = NavType.StringType
                                defaultValue = ""
                            },
                            navArgument("password") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) {
                        VerifyEmailScreen(
                            onBack = { navController.popBackStack() },
                            onVerifiedAndLoggedIn = {
                                navController.navigate(NavRoutes.FEED) {
                                    popUpTo(NavRoutes.LOGIN) { inclusive = true }
                                }
                            },
                            onVerifiedNeedsLogin = {
                                navController.popBackStack(NavRoutes.LOGIN, inclusive = false)
                            }
                        )
                    }

                    composable(
                        route = NavRoutes.RESET_PASSWORD,
                        arguments = listOf(
                            navArgument("email") {
                                type = NavType.StringType
                                defaultValue = ""
                            },
                            navArgument("isChange") {
                                type = NavType.BoolType
                                defaultValue = false
                            }
                        )
                    ) { entry ->
                        val isChange = entry.arguments?.getBoolean("isChange") ?: false
                        ResetPasswordScreen(
                            isChangeMode = isChange,
                            onBack = { navController.popBackStack() },
                            onResetSuccess = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.FEED) {
                        FeedScreen(
                            onOpenArticle = { id -> navController.navigate(NavRoutes.articleDetail(id)) },
                            onOpenAuthor = { authorId -> navController.navigate(NavRoutes.authorProfile(authorId)) },
                            onOpenNewDraft = { navController.navigate(NavRoutes.editor()) },
                            onRequireLogin = requireLoginAction
                        )
                    }

                    composable(
                        route = NavRoutes.ARTICLE_DETAIL,
                        arguments = listOf(navArgument("articleId") { type = NavType.LongType })
                    ) {
                        ArticleDetailScreen(
                            onBack = { navController.popBackStack() },
                            onOpenAuthor = { authorId -> navController.navigate(NavRoutes.authorProfile(authorId)) },
                            onRequireLogin = requireLoginAction
                        )
                    }

                    composable(
                        route = NavRoutes.AUTHOR_PROFILE,
                        arguments = listOf(navArgument("accountId") { type = NavType.LongType })
                    ) {
                        AuthorProfileScreen(
                            onBack = { navController.popBackStack() },
                            onOpenArticle = { id -> navController.navigate(NavRoutes.articleDetail(id)) },
                            canBookmark = isAuthenticated
                        )
                    }

                    composable(NavRoutes.DRAFTS) {
                        DraftsScreen(
                            onCreateNew = { navController.navigate(NavRoutes.editor()) },
                            onEditArticle = { localId -> navController.navigate(NavRoutes.editor(localId)) },
                            onOpenPublishedArticle = { id -> navController.navigate(NavRoutes.articleDetail(id)) }
                        )
                    }

                    composable(
                        route = NavRoutes.EDITOR,
                        arguments = listOf(
                            navArgument("localId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) {
                        ArticleEditorScreen(
                            onBack = { navController.popBackStack() },
                            onSubmitted = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.MODERATION_QUEUE) {
                        ModerationQueueScreen(
                            onBack = null,
                            onOpenReview = { id -> navController.navigate(NavRoutes.moderationReview(id)) }
                        )
                    }

                    composable(
                        route = NavRoutes.MODERATION_REVIEW,
                        arguments = listOf(navArgument("articleId") { type = NavType.LongType })
                    ) { entry ->
                        val articleId = entry.arguments?.getLong("articleId") ?: 0L
                        ModerationReviewScreen(
                            articleId = articleId,
                            onBack = { navController.popBackStack() },
                            onModerated = { navController.popBackStack() }
                        )
                    }

                    composable(NavRoutes.PROFILE) {
                        ProfileScreen(
                            onOpenSettings = { navController.navigate(NavRoutes.PROFILE_SETTINGS) },
                            onOpenAdminRoles = { navController.navigate(NavRoutes.ADMIN_ROLES) },
                            onOpenArticle = { id -> navController.navigate(NavRoutes.articleDetail(id)) },
                            onEditDraft = { localId -> navController.navigate(NavRoutes.editor(localId)) }
                        )
                    }

                    composable(NavRoutes.PROFILE_SETTINGS) {
                        ProfileSettingsScreen(
                            onBack = { navController.popBackStack() },
                            onChangePassword = { email ->
                                navController.navigate(NavRoutes.resetPassword(email = email, isChange = true))
                            },
                            onLoggedOut = {
                                navController.navigate(NavRoutes.LOGIN) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(NavRoutes.ADMIN_ROLES) {
                        AdminRolesScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
