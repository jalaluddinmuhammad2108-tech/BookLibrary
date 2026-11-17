package com.example.booklibrary.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.booklibrary.model.UserRole
import com.example.booklibrary.ui.screens.admin.ManageBooksScreen
import com.example.booklibrary.ui.screens.auth.LoginScreen
import com.example.booklibrary.ui.screens.borrowing.BorrowingScreen
import com.example.booklibrary.ui.screens.borrowing.HistoryScreen
import com.example.booklibrary.ui.screens.catalog.CatalogScreen
import com.example.booklibrary.ui.screens.detail.BookDetailScreen
import com.example.booklibrary.ui.screens.home.StaffDashboardScreen
import com.example.booklibrary.ui.screens.home.StudentDashboardScreen
import com.example.booklibrary.viewmodel.AuthViewModel

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel()
) {
    val authState by authViewModel.uiState.collectAsState()
    val userName = authState.currentUser?.fullName ?: ""

    // Logout: bersihkan data login dan hapus seluruh back stack
    val logout: () -> Unit = {
        authViewModel.logout()
        navController.navigate(Routes.LOGIN) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.LOGIN,
        modifier = modifier
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = { user ->
                    val destination = when (user.role) {
                        UserRole.MAHASISWA -> Routes.STUDENT_HOME
                        UserRole.PETUGAS -> Routes.STAFF_HOME
                    }
                    navController.navigate(destination) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.STUDENT_HOME) {
            StudentDashboardScreen(
                userName = userName,
                onOpenCatalog = { navController.navigate(Routes.CATALOG) },
                onOpenBorrowing = { navController.navigate(Routes.BORROWING) },
                onOpenHistory = { navController.navigate(Routes.HISTORY) },
                onOpenDetail = { bookId -> navController.navigate(Routes.bookDetail(bookId)) },
                onLogout = logout
            )
        }

        composable(Routes.STAFF_HOME) {
            StaffDashboardScreen(
                userName = userName,
                onOpenManageBooks = { navController.navigate(Routes.MANAGE_BOOKS) },
                onOpenBorrowing = { navController.navigate(Routes.BORROWING) },
                onOpenCatalog = { navController.navigate(Routes.CATALOG) },
                onLogout = logout
            )
        }

        composable(Routes.CATALOG) {
            CatalogScreen(
                onBack = { navController.popBackStack() },
                onOpenDetail = { bookId -> navController.navigate(Routes.bookDetail(bookId)) }
            )
        }

        composable(
            route = Routes.BOOK_DETAIL,
            arguments = listOf(navArgument(Routes.BOOK_ID_ARG) { type = NavType.IntType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getInt(Routes.BOOK_ID_ARG) ?: 0
            BookDetailScreen(
                bookId = bookId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.BORROWING) {
            BorrowingScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.HISTORY) {
            HistoryScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.MANAGE_BOOKS) {
            ManageBooksScreen(onBack = { navController.popBackStack() })
        }
    }
}