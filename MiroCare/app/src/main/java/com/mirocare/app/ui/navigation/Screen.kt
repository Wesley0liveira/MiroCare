package com.mirocare.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.QueryStats
import androidx.compose.ui.graphics.vector.ImageVector
import com.mirocare.app.R

/**
 * Rotas de navegacao do app. As 4 primeiras compoe o menu inferior.
 */
sealed class Screen(val route: String, val labelRes: Int, val icon: ImageVector? = null) {
    object Dashboard : Screen("dashboard", R.string.nav_inicio, Icons.Filled.Home)
    object Medicamentos : Screen("medicamentos", R.string.nav_medicamentos, Icons.Filled.Medication)
    object Estatisticas : Screen("estatisticas", R.string.nav_estatisticas, Icons.Filled.QueryStats)
    object Perfil : Screen("perfil", R.string.nav_perfil, Icons.Filled.Pets)

    object CadastroMedicamento : Screen("cadastro_medicamento?medicamentoId={medicamentoId}", 0) {
        fun rotaParaEdicao(medicamentoId: Long) = "cadastro_medicamento?medicamentoId=$medicamentoId"
        fun rotaParaNovo() = "cadastro_medicamento?medicamentoId=-1"
    }

    object Historico : Screen("historico", 0)

    companion object {
        val itensMenuInferior = listOf(Dashboard, Medicamentos, Estatisticas, Perfil)
    }
}
