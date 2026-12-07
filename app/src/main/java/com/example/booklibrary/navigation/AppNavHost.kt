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
import com.example.booklibrary.model.BorrowStatus
import com.example.booklibrary.model.MembershipStatus
import com.example.booklibrary.model.UserRole
import com.example.booklibrary.ui.screens.admin.ManageBooksScreen
import com.example.booklibrary.ui.screens.admin.ManageCategoriesScreen
import com.example.booklibrary.ui.screens.admin.VerifyMembersScreen
import com.example.booklibrary.ui.screens.auth.LoginScreen
import com.example.booklibrary.ui.screens.auth.RegisterScreen
import com.example.booklibrary.ui.screens.borrowing.BorrowingScreen
import com.example.booklibrary.ui.screens.borrowing.HistoryScreen
import com.example.booklibrary.ui.screens.catalog.CatalogScreen
import com.example.booklibrary.ui.screens.detail.BookDetailScreen
import com.example.booklibrary.ui.screens.home.StaffDashboardScreen
import com.example.booklibrary.ui.screens.home.StudentDashboardScreen
import com.example.booklibrary.viewmodel.AuthViewModel
import com.example.booklibrary.viewmodel.BookViewModel
import com.example.booklibrary.viewmodel.BorrowingViewModel
import com.example.booklibrary.viewmodel.ManageBooksViewModel
import com.example.booklibrary.viewmodel.ManageCategoriesViewModel
import com.example.booklibrary.viewmodel.RegisterViewModel
import com.example.booklibrary.viewmodel.VerifyMembersViewModel

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel(),
    bookViewModel: BookViewModel = viewModel(),
    borrowingViewModel: BorrowingViewModel = viewModel(),
    manageBooksViewModel: ManageBooksViewModel = viewModel(),
    verifyMembersViewModel: VerifyMembersViewModel = viewModel()
) {
    val authState by authViewModel.uiState.collectAsState()
    val bookState by bookViewModel.uiState.collectAsState()
    val borrowings by borrowingViewModel.borrowings.collectAsState()
    val membersState by verifyMembersViewModel.uiState.collectAsState()

    val currentUser = authState.currentUser
    val userName = currentUser?.fullName ?: ""
    val pendingCount = borrowings.count { it.status == BorrowStatus.MENUNGGU }
    val activeCount = borrowings.count { it.status == BorrowStatus.DISETUJUI }
    val unpaidFineCount = borrowings.count { it.hasUnpaidFine }
    val pendingMemberCount =
        membersState.members.count { it.status == MembershipStatus.PENDING }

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
                },
                onOpenRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            val registerViewModel: RegisterViewModel = viewModel()
            RegisterScreen(
                viewModel = registerViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.STUDENT_HOME) {
            val homeBookViewModel: BookViewModel = viewModel()
            StudentDashboardScreen(
                userName = userName,
                bookViewModel = homeBookViewModel,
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
                totalBooks = bookState.totalBooks,
                activeCount = activeCount,
                pendingCount = pendingCount,
                pendingMemberCount = pendingMemberCount,
                unpaidFineCount = unpaidFineCount,
                onOpenManageBooks = { navController.navigate(Routes.MANAGE_BOOKS) },
                onOpenManageCategories = { navController.navigate(Routes.MANAGE_CATEGORIES) },
                onOpenVerifyMembers = { navController.navigate(Routes.VERIFY_MEMBERS) },
                onOpenBorrowing = { navController.navigate(Routes.BORROWING) },
                onOpenHistory = { navController.navigate(Routes.HISTORY) },
                onOpenCatalog = { navController.navigate(Routes.CATALOG) },
                onLogout = logout
            )
        }

        composable(Routes.CATALOG) {
            val catalogBookViewModel: BookViewModel = viewModel()
            CatalogScreen(
                bookViewModel = catalogBookViewModel,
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
                user = currentUser,
                bookViewModel = bookViewModel,
                borrowingViewModel = borrowingViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.BORROWING) {
            BorrowingScreen(
                user = currentUser,
                borrowingViewModel = borrowingViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.HISTORY) {
            HistoryScreen(
                user = currentUser,
                borrowingViewModel = borrowingViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.MANAGE_BOOKS) {
            ManageBooksScreen(
                viewModel = manageBooksViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.MANAGE_CATEGORIES) {
            val manageCategoriesViewModel: ManageCategoriesViewModel = viewModel()
            ManageCategoriesScreen(
                viewModel = manageCategoriesViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.VERIFY_MEMBERS) {
            VerifyMembersScreen(
                viewModel = verifyMembersViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}