package com.mirocare.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mirocare.app.ui.screens.dashboard.DashboardScreen
import com.mirocare.app.ui.screens.estatisticas.EstatisticasScreen
import com.mirocare.app.ui.screens.historico.HistoricoScreen
import com.mirocare.app.ui.screens.medicamentos.CadastroMedicamentoScreen
import com.mirocare.app.ui.screens.medicamentos.MedicamentosScreen
import com.mirocare.app.ui.screens.perfil.PerfilScreen

@Composable
fun MiroCareNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Dashboard.route) {

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onAdministrarAgora = { navController.navigate(Screen.Medicamentos.route) },
                onVerHistorico = { navController.navigate(Screen.Historico.route) }
            )
        }

        composable(Screen.Medicamentos.route) {
            MedicamentosScreen(
                onNovoMedicamento = { navController.navigate(Screen.CadastroMedicamento.rotaParaNovo()) },
                onEditarMedicamento = { id -> navController.navigate(Screen.CadastroMedicamento.rotaParaEdicao(id)) }
            )
        }

        composable(
            route = Screen.CadastroMedicamento.route,
            arguments = listOf(navArgument("medicamentoId") {
                type = NavType.LongType
                defaultValue = -1L
            })
        ) { backStackEntry ->
            val medicamentoId = backStackEntry.arguments?.getLong("medicamentoId") ?: -1L
            CadastroMedicamentoScreen(
                medicamentoId = if (medicamentoId == -1L) null else medicamentoId,
                onSalvarConcluido = { navController.popBackStack() },
                onVoltar = { navController.popBackStack() }
            )
        }

        composable(Screen.Estatisticas.route) {
            EstatisticasScreen()
        }

        composable(Screen.Perfil.route) {
            PerfilScreen()
        }

        composable(Screen.Historico.route) {
            HistoricoScreen(onVoltar = { navController.popBackStack() })
        }
    }
}
