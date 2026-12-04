package gz.dam.maquinacafe.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import gz.dam.maquinacafe.model.CoffeeMachineState
import gz.dam.maquinacafe.viewmodel.MyViewModel

@Composable
fun CoffeeScreen(viewModel: MyViewModel) {
    val estado = viewModel.estado
    val saldo = viewModel.saldo
    val puedeInteractuar = estado is CoffeeMachineState.Idle || estado is CoffeeMachineState.Error

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Cafetera MVVM",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyLarge // Usa tu Type.kt
        )

        // Display de información integrado con el colorScheme de Theme.kt
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = when (estado) {
                    is CoffeeMachineState.Error -> MaterialTheme.colorScheme.errorContainer
                    is CoffeeMachineState.ServingCoffee -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Saldo: ${String.format("%.2f", saldo)} €",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = when (estado) {
                        is CoffeeMachineState.Idle -> "Introduce monedas y selecciona tu bebida"
                        is CoffeeMachineState.MakingCoffee -> "Preparando ${estado.cafe.nombre}..."
                        is CoffeeMachineState.ServingCoffee ->
                            "¡${estado.cafe.nombre} listo! Cambio: ${String.format("%.2f", estado.cambio)} €"
                        is CoffeeMachineState.Error -> estado.mensaje
                    }
                )
            }
        }

        // Botonera de monedas
        Text("Introducir monedas", fontWeight = FontWeight.Medium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            viewModel.monedasAdmitidas.forEach { moneda ->
                OutlinedButton(
                    onClick = { viewModel.insertarMoneda(moneda) },
                    enabled = puedeInteractuar,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "+${String.format("%.2f", moneda)}€",
                        maxLines = 1,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Botonera de cafés
        Text("Seleccionar bebida", fontWeight = FontWeight.Medium)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            viewModel.menuCafes.forEach { cafe ->
                Button(
                    onClick = { viewModel.seleccionarCafe(cafe) },
                    enabled = puedeInteractuar,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("${cafe.nombre} — ${String.format("%.2f", cafe.precio)} €")
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Botones inferiores de control
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { viewModel.devolverDinero() },
                enabled = puedeInteractuar && saldo > 0.0,
                modifier = Modifier.weight(1f)
            ) {
                Text("Devolver")
            }

            Button(
                onClick = { viewModel.recogerYLimpiar() },
                enabled = estado is CoffeeMachineState.ServingCoffee || estado is CoffeeMachineState.Error,
                modifier = Modifier.weight(1f)
            ) {
                Text(if (estado is CoffeeMachineState.ServingCoffee) "Recoger" else "Limpiar")
            }
        }
    }
}