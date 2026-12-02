package com.example.gestionpsdm

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.example.gestionpsdm.data.local.ZarorDatabase
import com.example.gestionpsdm.model.RolUsuario
import com.example.gestionpsdm.navigation.Screen
import com.example.gestionpsdm.remote.client.RetrofitClient
import com.example.gestionpsdm.remote.client.mensaje
import com.example.gestionpsdm.repository.*
import com.example.gestionpsdm.ui.components.PantallaRemota
import com.example.gestionpsdm.ui.screens.*
import com.example.gestionpsdm.ui.theme.GestionPSDMTheme
import com.example.gestionpsdm.viewmodel.*
import kotlinx.coroutines.delay
import com.example.gestionpsdm.remote.client.OpenMeteoClient

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GestionPSDMTheme {
                val actual by SesionRepository.compartida.sesion.collectAsState()
                LaunchedEffect(actual?.clave) {
                    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        com.example.gestionpsdm.utils.limpiarCapturas(applicationContext, actual?.clave)
                    }
                }
                val sesion = actual
                if (sesion == null) {
                    val login: LoginViewModel = viewModel()
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        containerColor = MaterialTheme.colorScheme.background
                    ) { margen ->
                        LoginScreen(viewModel = login, modifier = Modifier.padding(margen))
                    }
                } else key(sesion.clave) {
                    Navegacion(sesion)
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun Navegacion(sesion: Sesion) {
        val usuarioActual = sesion.usuario
        val navController = rememberNavController()
        DisposableEffect(navController, sesion) {
            onDispose {
                if (SesionRepository.compartida.sesion.value !== sesion && navController.currentDestination != null) {
                    navController.popBackStack(navController.graph.id, true)
                }
            }
        }
        val entradaActual by navController.currentBackStackEntryAsState()
        val rutaInicio = if (usuarioActual.puedeSolicitarReserva()) Screen.Home.route else Screen.PanelRol.route
        val rutaActual = entradaActual?.destination?.route ?: rutaInicio
        val servicios = remember(sesion) { RetrofitClient.Servicios(sesion) }
        val cache = remember(sesion) { CacheRepository(ZarorDatabase.obtenerDatabase(this).cache(), sesion) }
        val espacios = remember(sesion) { EspaciosRoomRepository(servicios.reservas, cache) }
        val reservas = remember(sesion) { ReservasRoomRepository(servicios.reservas, cache) }
        val pagos = remember(sesion) { PagosRoomRepository(servicios.reservas, cache, contentResolver) }
        val finanzas = remember(sesion) { FinanzasRepository(servicios.finanzas, cache) }
        var avisoSesion by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(sesion) {
            delay((sesion.vence - SystemClock.elapsedRealtime()).coerceAtLeast(0))
            SesionRepository.compartida.cerrar(sesion)
        }
        LaunchedEffect(sesion, rutaActual) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                try {
                    SesionRepository.compartida.validar(sesion)
                    avisoSesion = null
                } catch (e: Exception) { avisoSesion = e.mensaje() }
            }
        }
        fun cerrarSesion() = SesionRepository.compartida.cerrar(sesion)
        val estaEnInicio =
            rutaActual == Screen.Home.route ||
                    rutaActual == Screen.PanelRol.route

        val tituloPantalla = when {

            rutaActual == Screen.Home.route ->
                "Inicio"

            rutaActual == Screen.PanelRol.route -> "Panel principal"

            rutaActual == Screen.Espacios.route ->
                "Espacios"

            rutaActual == Screen.MisReservas.route ->
                "Mis reservas"

            rutaActual.startsWith(
                "${Screen.SolicitarReserva.route}/"
            ) -> "Solicitar reserva"

            rutaActual == Screen.Finanzas.route ->
                "Finanzas"

            rutaActual == Screen.GestionUsuarios.route ->
                "Usuarios"

            rutaActual == Screen.GestionReservas.route ->
                "Reservas"

            rutaActual == Screen.GestionEspacios.route ->
                "Gestionar espacios"

            rutaActual == Screen.InformeFinanciero.route ->
                "Informe financiero"

            rutaActual == Screen.RevisarPagos.route ->
                "Revisar pagos"

            rutaActual == Screen.RegistrarGasto.route ->
                "Registrar gasto"

            rutaActual == Screen.ConsultarIngresos.route ->
                "Ingresos"

            else -> "Junta de Vecinos"
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,

            topBar = {

                if (
                    usuarioActual.activo &&
                    rutaActual != Screen.Login.route
                ) {

                    TopAppBar(
                        title = {
                            Text(
                                text = tituloPantalla,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },

                        navigationIcon = {

                            if (!estaEnInicio) {

                                TextButton(
                                    onClick = {
                                        navController.popBackStack()
                                    },
                                    modifier = Modifier.semantics {
                                        contentDescription =
                                            "Volver a la pantalla anterior"
                                    }
                                ) {
                                    Text("←")
                                }
                            }
                        },

                        actions = {

                            if (!estaEnInicio) {

                                TextButton(
                                    onClick = {

                                        val volvio =
                                            navController.popBackStack(
                                                rutaInicio,
                                                false
                                            )

                                        if (!volvio) {
                                            navController.navigate(
                                                rutaInicio
                                            ) {
                                                launchSingleTop = true
                                            }
                                        }
                                    }
                                ) {
                                    Text("Inicio")
                                }
                            }

                            TextButton(
                                onClick = {
                                    cerrarSesion()
                                }
                            ) {
                                Text("Salir")
                            }
                        },

                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor =
                                MaterialTheme.colorScheme.surface,

                            titleContentColor =
                                MaterialTheme.colorScheme.onSurface,

                            navigationIconContentColor =
                                MaterialTheme.colorScheme.primary,

                            actionIconContentColor =
                                MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        ) { innerPadding ->


            Column(Modifier.padding(innerPadding)) {
                avisoSesion?.let { Text(it) }
                NavHost(navController, startDestination = rutaInicio) {
                    if (usuarioActual.rol != RolUsuario.RESIDENTE) {
                        composable(Screen.PanelRol.route) {
                            PanelRolScreen(rol = usuarioActual.rol, onNavegar = { navController.navigate(it) }, onCerrarSesion = ::cerrarSesion)
                        }
                    }
                    if (usuarioActual.puedeSolicitarReserva()) {
                        composable(Screen.Home.route) {
                            HomeScreen(onVerEspacios = { navController.navigate(Screen.Espacios.route) },
                                onVerFinanzas = { navController.navigate(Screen.Finanzas.route) },
                                onVerMisReservas = { navController.navigate(Screen.MisReservas.route) }, onCerrarSesion = ::cerrarSesion)
                        }
                        composable(Screen.Espacios.route) {
                            val vm: EspaciosViewModel = viewModel(factory = EspaciosViewModelFactory(espacios))
                            PantallaRemota(vm) { lista ->
                                EspaciosScreen(espacios = lista, preferenciasViewModel = viewModel(),
                                    onSolicitarReserva = { navController.navigate("${Screen.SolicitarReserva.route}/$it") })
                            }
                        }

                        composable("${Screen.SolicitarReserva.route}/{idEspacio}") { entrada ->

                            val vm: ReservaViewModel = viewModel(
                                factory = ReservaViewModelFactory(reservas)
                            )

                            val climaRepository = remember {
                                ClimaRepository(
                                    api = OpenMeteoClient.api,
                                    latitud = -33.45,
                                    longitud = -70.66
                                )
                            }

                            val climaViewModel: ClimaViewModel = viewModel(
                                factory = ClimaViewModelFactory(climaRepository)
                            )

                            entrada.arguments?.getString("idEspacio")?.let {

                                SolicitarReservaScreen(
                                    viewModel = vm,
                                    climaViewModel = climaViewModel,
                                    idEspacio = it
                                )
                            }
                        }

                        composable(Screen.MisReservas.route) {
                            val vm = viewModel { ComprobantesViewModel(pagos, reservas, usuarioActual.rol) }
                            PantallaRemota(vm) { MisReservasScreen(vm, it, sesion.clave) }
                        }
                        composable(Screen.Finanzas.route) {
                            val vm = viewModel { FinanzasViewModel(finanzas, false) }
                            PantallaRemota(vm) { FinanzasScreen(it) }
                        }
                    }
                    if (usuarioActual.puedeAdministrarEspacios()) {
                        composable(Screen.GestionUsuarios.route) {
                            val vm = viewModel { GestionUsuariosViewModel(UsuariosRepository(servicios.usuarios)) }
                            PantallaRemota(vm) { GestionUsuariosScreen(viewModel = vm, usuarios = it) }
                        }
                        composable(Screen.GestionEspacios.route) {
                            val vm: EspaciosViewModel = viewModel(factory = EspaciosViewModelFactory(espacios))
                            PantallaRemota(vm) { GestionEspaciosScreen(espacios = it, onCambiarEstado = vm::cambiarEstado) }
                        }
                        composable(Screen.GestionReservas.route) {
                            val vm: GestionReservasViewModel = viewModel(factory = GestionReservasViewModelFactory(reservas))
                            PantallaRemota(vm) { GestionReservasScreen(vm, it) }
                        }
                    }
                    if (usuarioActual.rol == RolUsuario.TESORERIA) {
                        composable(Screen.RevisarPagos.route) {
                            val vm = viewModel { ComprobantesViewModel(pagos, reservas, usuarioActual.rol) }
                            PantallaRemota(vm) { RevisarPagosScreen(vm, it) }
                        }
                        composable(Screen.RegistrarGasto.route) {
                            val vm: GastoViewModel = viewModel(factory = GastoViewModelFactory(finanzas))
                            PantallaRemota(vm) { RegistrarGastoScreen(vm, it) }
                        }
                        composable(Screen.ConsultarIngresos.route) {
                            val vm: IngresoViewModel = viewModel(factory = IngresoViewModelFactory(finanzas))
                            PantallaRemota(vm) { ConsultarIngresosScreen(vm, it) }
                        }
                    }
                    if (usuarioActual.rol in setOf(RolUsuario.TESORERIA, RolUsuario.DIRECTIVA)) {
                        composable(Screen.InformeFinanciero.route) {
                            val vm = viewModel { FinanzasViewModel(finanzas, true) }
                            PantallaRemota(vm) { InformeFinancieroScreen(it) }
                        }
                    }
                }
            }
        }
    }
}
