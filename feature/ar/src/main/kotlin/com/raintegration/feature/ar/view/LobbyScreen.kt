package com.raintegration.feature.ar.view

import com.raintegration.core.designsystem.component.BrandMark
import com.raintegration.core.designsystem.component.PrimaryButton
import com.raintegration.core.designsystem.component.SecondaryButton
import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.core.designsystem.theme.RaRadius
import com.raintegration.feature.ar.component.LobbyCameraOption
import com.raintegration.feature.ar.component.LobbyHero
import com.raintegration.feature.ar.component.LobbyTip
import com.raintegration.feature.ar.state.ToyShape
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp

@Composable
fun LobbyScreen(
    frontCamera: Boolean,
    onCamera: (front: Boolean) -> Unit,
    onPlay: () -> Unit,
    onSpace: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RaColors.Background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                BrandMark(modifier = Modifier.size(52.dp))
                Column {
                    Text(text = "Gravita", style = MaterialTheme.typography.headlineMedium, color = RaColors.Ink)
                    Text(
                        text = "Brinque com a física usando as mãos",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RaColors.TextSecondary,
                    )
                }
            }
            LobbyHero(modifier = Modifier.fillMaxWidth().height(150.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(RaRadius.Lg))
                    .background(RaColors.White)
                    .border(1.dp, RaColors.Border, RoundedCornerShape(RaRadius.Lg))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                LobbyTip(ToyShape.BALL, RaColors.ToyBlue, "Empurre", "Mão aberta na frente da câmera derruba e empurra os objetos.")
                LobbyTip(ToyShape.CUBE, RaColors.ToyRed, "Pegue", "Junte polegar e indicador perto de um objeto para segurar.")
                LobbyTip(ToyShape.CONE, RaColors.ToyOrange, "Arremesse", "Abra a mão em movimento para soltar e lançar.")
                LobbyTip(ToyShape.CYLINDER, RaColors.ToyGreen, "Crie", "Toque na tela para criar novos objetos.")
                LobbyTip(ToyShape.CUBE, RaColors.ToyViolet, "Espaço", "No modo Espaço o objeto fica no lugar do ambiente onde você soltou. Ande e volte: ele continua lá.")
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(text = "Câmera", style = MaterialTheme.typography.titleSmall, color = RaColors.Ink)
                Row(
                    modifier = Modifier.fillMaxWidth().selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    LobbyCameraOption(
                        title = "Frontal",
                        text = "Celular apoiado, as duas mãos livres",
                        selected = frontCamera,
                        onClick = { onCamera(true) },
                        modifier = Modifier.weight(1f),
                    )
                    LobbyCameraOption(
                        title = "Traseira",
                        text = "Segure o celular e use a outra mão",
                        selected = !frontCamera,
                        onClick = { onCamera(false) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
        }
        PrimaryButton(text = "Jogar no palco", onClick = onPlay, modifier = Modifier.fillMaxWidth().padding(top = 16.dp))
        SecondaryButton(
            text = "Modo Espaço · câmera traseira",
            onClick = onSpace,
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 16.dp),
        )
    }
}
