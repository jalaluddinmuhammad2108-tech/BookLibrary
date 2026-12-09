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
import com.example.booklibrary.ui.components.StudentBottomBar
import com.example.booklibrary.ui.components.StudentTab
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
import com.example.booklibrary.ui.screens.profile.ProfileScreen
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
    val isStudent = currentUser?.role == UserRole.MAHASISWA
    val userName = currentUser?.fullName ?: ""
    val pendingCount = borrowings.count { it.status == BorrowStatus.MENUNGGU }
    val activeCount = borrowings.count { it.status == BorrowStatus.DISETUJUI }
    val unpaidFineCount = borrowings.count { it.hasUnpaidFine }
    val pendingMemberCount =
        membersState.members.count { it.status == MembershipStatus.PENDING }
    val totalMembers =
        membersState.members.count { it.status == MembershipStatus.ACTIVE }

    val goBack: () -> Unit = { navController.popBackStack() }
    val logout: () -> Unit = {
        authViewModel.logout()
        navController.navigate(Routes.LOGIN) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    val goToTab: (StudentTab) -> Unit = { tab ->
        if (tab == StudentTab.HOME) {
            navController.popBackStack(Routes.STUDENT_HOME, inclusive = false)
        } else {
            val route = when (tab) {
                StudentTab.CATALOG -> Routes.CATALOG
                StudentTab.BORROWING -> Routes.BORROWING
                else -> Routes.PROFILE
            }
            navController.navigate(route) {
                popUpTo(Routes.STUDENT_HOME) { inclusive = false }
                launchSingleTop = true
            }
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
                onBack = goBack
            )
        }

        composable(Routes.STUDENT_HOME) {
            val homeBookViewModel: BookViewModel = viewModel()
            StudentDashboardScreen(
                userName = userName,
                bookViewModel = homeBookViewModel,
                onOpenCatalog = { goToTab(StudentTab.CATALOG) },
                onOpenDetail = { bookId -> navController.navigate(Routes.bookDetail(bookId)) },
                bottomBar = {
                    StudentBottomBar(selected = StudentTab.HOME, onSelect = goToTab)
                }
            )
        }

        composable(Routes.STAFF_HOME) {
            StaffDashboardScreen(
                userName = userName,
                totalBooks = bookState.totalBooks,
                totalMembers = totalMembers,
                activeCount = activeCount,
                pendingCount = pendingCount,
                pendingMemberCount = pendingMemberCount,
                unpaidFineCount = unpaidFineCount,
                borrowings = borrowings,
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
            // Pencarian katalog dimulai kosong setiap katalog dibuka.
            val catalogBookViewModel: BookViewModel = viewModel()
            CatalogScreen(
                bookViewModel = catalogBookViewModel,
                onBack = if (isStudent) null else goBack,
                onOpenDetail = { bookId -> navController.navigate(Routes.bookDetail(bookId)) },
                bottomBar = {
                    if (isStudent) {
                        StudentBottomBar(selected = StudentTab.CATALOG, onSelect = goToTab)
                    }
                }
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
                onBack = goBack
            )
        }

        composable(Routes.BORROWING) {
            BorrowingScreen(
                user = currentUser,
                borrowingViewModel = borrowingViewModel,
                onBack = if (isStudent) null else goBack,
                bottomBar = {
                    if (isStudent) {
                        StudentBottomBar(selected = StudentTab.BORROWING, onSelect = goToTab)
                    }
                }
            )
        }

        composable(Routes.PROFILE) {
            ProfileScreen(
                user = currentUser,
                onOpenHistory = { navController.navigate(Routes.HISTORY) },
                onLogout = logout,
                bottomBar = {
                    StudentBottomBar(selected = StudentTab.PROFILE, onSelect = goToTab)
                }
            )
        }

        composable(Routes.HISTORY) {
            HistoryScreen(
                user = currentUser,
                borrowingViewModel = borrowingViewModel,
                onBack = goBack
            )
        }

        composable(Routes.MANAGE_BOOKS) {
            ManageBooksScreen(
                viewModel = manageBooksViewModel,
                onBack = goBack
            )
        }

        composable(Routes.MANAGE_CATEGORIES) {
            val manageCategoriesViewModel: ManageCategoriesViewModel = viewModel()
            ManageCategoriesScreen(
                viewModel = manageCategoriesViewModel,
                onBack = goBack
            )
        }

        composable(Routes.VERIFY_MEMBERS) {
            VerifyMembersScreen(
                viewModel = verifyMembersViewModel,
                onBack = goBack
            )
        }
    }
}