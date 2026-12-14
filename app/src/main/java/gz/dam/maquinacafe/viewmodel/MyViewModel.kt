package gz.dam.maquinacafe.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import gz.dam.maquinacafe.model.CoffeeMachineState
import gz.dam.maquinacafe.model.CoffeeType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * ViewModel encargado de gestionar el saldo, el catálogo y las transiciones de estado.
 */
class MyViewModel : ViewModel() {

    val menuCafes = listOf(
        CoffeeType("Café Solo", 1.00),
        CoffeeType("Cortado", 1.20),
        CoffeeType("Café con Leche", 1.30),
        CoffeeType("Cappuccino", 1.50)
    )
    val monedasAdmitidas = listOf(0.10, 0.20, 0.50, 1.00, 2.00)

    var estado by mutableStateOf<CoffeeMachineState>(CoffeeMachineState.Idle)
        private set

    var saldo by mutableDoubleStateOf(0.0)
        private set

    fun insertarMoneda(cantidad: Double) {
        if (estado is CoffeeMachineState.Idle || estado is CoffeeMachineState.Error) {
            saldo += cantidad
            estado = CoffeeMachineState.Idle
        }
    }

    fun seleccionarCafe(cafe: CoffeeType) {
        if (estado !is CoffeeMachineState.Idle && estado !is CoffeeMachineState.Error) return

        if (saldo < cafe.precio) {
            val falta = String.format("%.2f", cafe.precio - saldo)
            estado = CoffeeMachineState.Error("Saldo insuficiente. Faltan $falta €")
            return
        }

        val cambio = saldo - cafe.precio
        saldo = 0.0

        viewModelScope.launch {
            estado = CoffeeMachineState.MakingCoffee(cafe)
            delay(2000)
            estado = CoffeeMachineState.ServingCoffee(cafe, cambio)
        }
    }

    fun devolverDinero() {
        if (saldo > 0.0 && (estado is CoffeeMachineState.Idle || estado is CoffeeMachineState.Error)) {
            saldo = 0.0
            estado = CoffeeMachineState.Idle
        }
    }

    fun recogerYLimpiar() {
        estado = CoffeeMachineState.Idle
    }
}