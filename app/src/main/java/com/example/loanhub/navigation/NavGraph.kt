package com.example.loanhub.navigation

import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.loanhub.domain.model.Draft
import com.example.loanhub.domain.model.LoanApplication
import com.example.loanhub.domain.model.LoanType
import com.example.loanhub.ui.applications.ApplicationsScreen
import com.example.loanhub.ui.credits.CreditsScreen
import com.example.loanhub.ui.detail.ApplicationDetailScreen
import com.example.loanhub.ui.form.LoanFormScreen
import com.example.loanhub.ui.preview.PreviewScreen

object Routes {
    const val APPLICATIONS = "applications"
    const val CREDITS = "credits"
    const val FORM = "form/{loanType}"
    const val FORM_DRAFT = "form/{loanType}/draft/{draftId}"
    const val FORM_EDIT = "form/{loanType}/edit/{applicationId}"
    const val PREVIEW = "preview"
    const val DETAIL = "detail/{applicationId}"

    fun form(loanType: LoanType) = "form/${loanType.name}"
    fun formWithDraft(loanType: LoanType, draftId: String) = "form/${loanType.name}/draft/$draftId"
    fun formEdit(loanType: LoanType, applicationId: String) = "form/${loanType.name}/edit/$applicationId"
    fun detail(applicationId: String) = "detail/$applicationId"
}

@Composable
fun LoanHubNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Routes.APPLICATIONS,
        modifier = modifier
    ) {
        composable(Routes.APPLICATIONS) {
            ApplicationsScreen(
                onApplicationClick = { app ->
                    navController.navigate(Routes.detail(app.id))
                },
                onDraftContinue = { draft ->
                    try {
                        val loanType = LoanType.valueOf(draft.loanType)
                        navController.navigate(Routes.formWithDraft(loanType, draft.id))
                    } catch (_: Exception) { }
                }
            )
        }

        composable(Routes.CREDITS) {
            CreditsScreen(
                onCreditClick = { loanType ->
                    navController.navigate(Routes.form(loanType))
                }
            )
        }

        composable(Routes.FORM) { backStackEntry ->
            val loanTypeName = backStackEntry.arguments?.getString("loanType") ?: LoanType.CONSUMER.name
            val loanType = try {
                LoanType.valueOf(loanTypeName)
            } catch (_: Exception) {
                LoanType.CONSUMER
            }
            LoanFormScreen(
                loanType = loanType,
                draftId = null,
                onComplete = { application ->
                    navController.navigate(Routes.PREVIEW) {
                        launchSingleTop = true
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.FORM_DRAFT) { backStackEntry ->
            val loanTypeName = backStackEntry.arguments?.getString("loanType") ?: LoanType.CONSUMER.name
            val draftId = backStackEntry.arguments?.getString("draftId") ?: ""
            val loanType = try {
                LoanType.valueOf(loanTypeName)
            } catch (_: Exception) {
                LoanType.CONSUMER
            }
            LoanFormScreen(
                loanType = loanType,
                draftId = draftId.ifBlank { null },
                onComplete = { application ->
                    navController.navigate(Routes.PREVIEW) {
                        launchSingleTop = true
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.FORM_EDIT) { backStackEntry ->
            val loanTypeName = backStackEntry.arguments?.getString("loanType") ?: LoanType.CONSUMER.name
            val applicationId = backStackEntry.arguments?.getString("applicationId") ?: ""
            val loanType = try {
                LoanType.valueOf(loanTypeName)
            } catch (_: Exception) {
                LoanType.CONSUMER
            }
            LoanFormScreen(
                loanType = loanType,
                applicationId = applicationId.ifBlank { null },
                onComplete = { application ->
                    navController.navigate(Routes.PREVIEW) {
                        launchSingleTop = true
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.PREVIEW) {
            PreviewScreen(
                onConfirm = {
                    navController.navigate(Routes.APPLICATIONS) {
                        popUpTo(Routes.APPLICATIONS) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.DETAIL) { backStackEntry ->
            val applicationId = backStackEntry.arguments?.getString("applicationId") ?: ""
            ApplicationDetailScreen(
                applicationId = applicationId,
                onBack = { navController.popBackStack() },
                onEdit = { app ->
                    navController.navigate(Routes.formEdit(app.loanType, app.id))
                }
            )
        }
    }
}
