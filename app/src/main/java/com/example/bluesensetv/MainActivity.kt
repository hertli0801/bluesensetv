package com.example.bluesensetv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.tv.material3.*
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalTvMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        com.google.firebase.FirebaseApp.initializeApp(this)
        super.onCreate(savedInstanceState)
        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = RectangleShape
            ) {
                BlueSenseApp()
            }
        }
    }
}

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun BlueSenseApp() {
    var pantallaActual by remember { mutableStateOf("Inicio") }
    var nivelAgua by remember { mutableStateOf(55) }
    var distanciaCm by remember { mutableStateOf(9.55f) }
    var estadoBomba by remember { mutableStateOf("APAGADO") }

    // Conexión con Firebase Realtime Database
    LaunchedEffect(Unit) {
        val database = FirebaseDatabase.getInstance()
        val refTinaco = database.getReference("tinaco")

        refTinaco.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val porcentaje = snapshot.child("porcentaje").getValue(Int::class.java)
                val distancia = snapshot.child("distancia_cm").getValue(Float::class.java)
                val bomba = snapshot.child("bomba").getValue(String::class.java)

                if (porcentaje != null) nivelAgua = porcentaje
                if (distancia != null) distanciaCm = distancia
                if (bomba != null) estadoBomba = bomba
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    Row(modifier = Modifier.fillMaxSize().background(Color(0xFF121212))) {
        // ---- MENÚ LATERAL DE NAVEGACIÓN ----
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(240.dp)
                .background(Color(0xFF1A1A1A))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "BlueSense TV",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            val opcionesMenu = listOf("Inicio", "Monitoreo", "Control", "Historial")
            opcionesMenu.forEach { opcion ->
                Surface(
                    onClick = { pantallaActual = opcion },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ClickableSurfaceDefaults.colors(
                        containerColor = if (pantallaActual == opcion) Color(0xFF1E88E5) else Color.Transparent,
                        focusedContainerColor = Color(0xFF2196F3)
                    )
                ) {
                    Text(
                        text = opcion.uppercase(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        // ---- ENCABEZADO SUPERIOR Y CONTENEDOR DINÁMICO ----
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            // Barra superior con título dinámico y reloj estático del mockup
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when(pantallaActual) {
                        "Inicio" -> "Panel Residencial General"
                        "Monitoreo" -> "Lectura de Sensores en Tiempo Real"
                        "Control" -> "Panel de Control y Actuadores"
                        else -> "Historial Analítico de Consumo"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.Gray
                )
                Text(text = "03:25 PM", style = MaterialTheme.typography.titleMedium, color = Color.Gray)
            }

            // Renderizado de la sección activa
            Box(modifier = Modifier.fillMaxSize()) {
                when (pantallaActual) {
                    "Inicio" -> PantallaInicio(nivelAgua, estadoBomba, alPresionarAccesoRapido = { pantallaActual = "Monitoreo" })
                    "Monitoreo" -> PantallaMonitoreo(nivelAgua, distanciaCm)
                    "Control" -> PantallaControl(estadoBomba)
                    "Historial" -> PantallaHistorial()
                }
            }
        }
    }
}

// ---- PANTALLA 1: INICIO ----
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun PantallaInicio(nivel: Int, bomba: String, alPresionarAccesoRapido: () -> Unit) {
    Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
        // Bloque Central Principal
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFF1E2538))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("SISTEMA ESTABLE", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                Text("Tinaco principal conectado por Wi-Fi. Última actualización: Hace un momento.", color = Color.LightGray)
                Spacer(modifier = Modifier.height(12.dp))
                Text("$nivel% Capacidad Útil", style = MaterialTheme.typography.displayMedium, color = Color(0xFF64B5F6))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bloques de Información Inferiores (Fila de 3 tarjetas)
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = alPresionarAccesoRapido,
                modifier = Modifier.weight(1f).height(90.dp),
                colors = ClickableSurfaceDefaults.colors(containerColor = Color(0xFF1A1A1A), focusedContainerColor = Color(0xFF2196F3))
            ) {
                Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("⚡ Acceso Rápido", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    Text("Monitoreo (Presione OK)", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
                }
            }

            Box(modifier = Modifier.weight(1f).height(90.dp).background(Color(0xFF1A1A1A)).padding(12.dp), contentAlignment = Alignment.Center) {
                Text("🔧 Actuador: $bomba", style = MaterialTheme.typography.bodyMedium, color = Color.White)
            }

            Box(modifier = Modifier.weight(1f).height(90.dp).background(Color(0xFF1A1A1A)).padding(12.dp), contentAlignment = Alignment.Center) {
                Text("📊 Red: firebase-iot-db", style = MaterialTheme.typography.bodyMedium, color = Color.White)
            }
        }
    }
}

// ---- PANTALLA 2: MONITOREO DETALLADO ----
@Composable
fun PantallaMonitoreo(nivel: Int, distancia: Float) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.fillMaxSize()) {
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp), modifier = Modifier.fillMaxWidth()) {
            // Tarjeta Nivel de Agua
            Box(modifier = Modifier.weight(1f).height(160.dp).background(Color(0xFF1A1A1A)).padding(20.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("NIVEL DE AGUA (PORCENTAJE)", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    Text("$nivel%", style = MaterialTheme.typography.displayMedium, color = Color.White)
                    Text("• Estado: Estable (Suficiente)", style = MaterialTheme.typography.bodySmall, color = Color(0xFF4CAF50))
                }
            }
            // Tarjeta Distancia Física
            Box(modifier = Modifier.weight(1f).height(160.dp).background(Color(0xFF1A1A1A)).padding(20.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("DISTANCIA FÍSICA (SENSOR)", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                    Text("$distancia cm", style = MaterialTheme.typography.displayMedium, color = Color.White)
                    Text("Mapeo desde el borde (Vacío: 20cm)", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
        }

        // Banner de Umbral de Seguridad
        Box(modifier = Modifier.fillMaxWidth().background(Color(0xFF3E2723)).padding(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("⚠️ UMBRAL DE SEGURIDAD CONFIGURADO", style = MaterialTheme.typography.bodyMedium, color = Color(0xFFFFCC80))
                Text("La alerta visual de nivel crítico se activará de forma automática al caer al 25% o menos de volumen.", style = MaterialTheme.typography.bodySmall, color = Color.LightGray)
            }
        }
    }
}

// ---- PANTALLA 3: CONTROL ----
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun PantallaControl(bomba: String) {
    val database = FirebaseDatabase.getInstance()
    Column(verticalArrangement = Arrangement.spacedBy(24.dp), modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxWidth().background(Color(0xFF1A1A1A)).padding(24.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("ESTADO ACTUAL DEL ACTUADOR LOCAL (BOMBA DE AGUA)", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                Text("SISTEMA DE RELLENADO: $bomba", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            }
        }

        Button(
            onClick = {
                val nuevoEstado = if (bomba == "APAGADO") "ENCENDIDO" else "APAGADO"
                database.getReference("tinaco").child("bomba").setValue(nuevoEstado)
            },
            modifier = Modifier.width(320.dp)
        ) {
            Text(if (bomba == "APAGADO") "[PRESIONE OK] ENCENDER BOMBA MANUALLY" else "[PRESIONE OK] APAGAR BOMBA MANUALLY")
        }

        Text("Nota: Se enviará un pulso lógico digital alto (1) al nodo de Firebase.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
    }
}

// ---- PANTALLA 4: HISTORIAL ----
@Composable
fun PantallaHistorial() {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.fillMaxSize()) {
        Text("Simulación Gráfica de Consumo Semanal (Litros / Porcentaje Promedio)", style = MaterialTheme.typography.bodyLarge, color = Color.White)

        // Simulación visual del Dashboard con cajas alineadas horizontalmente que emulan las barras del PDF
        Row(
            modifier = Modifier.fillMaxWidth().height(180.dp).background(Color(0xFF1A1A1A)).padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            val barras = listOf("L: 60%" to 100.dp, "M: 45%" to 75.dp, "M: 85%" to 140.dp, "J: 55%" to 90.dp, "V: 40%" to 65.dp, "S: 75%" to 125.dp)
            barras.forEach { (texto, altura) ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.width(50.dp).height(altura).background(Color(0xFF2196F3)))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(texto, style = MaterialTheme.typography.bodySmall, color = Color.White)
                }
            }
        }
        Text("Frecuencia de ciclo de llenado promedio: 1.4 veces por día | Consumo estimado estable.", style = MaterialTheme.typography.bodyMedium, color = Color.LightGray)
    }
}