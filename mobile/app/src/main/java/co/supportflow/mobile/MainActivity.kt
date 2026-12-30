package co.supportflow.mobile

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import co.supportflow.mobile.ui.HomeScreen
import co.supportflow.mobile.ui.LoginScreen
import co.supportflow.mobile.ui.SessionViewModel
import co.supportflow.mobile.ui.TicketFormScreen
import co.supportflow.mobile.ui.TicketFormViewModel
import co.supportflow.mobile.ui.theme.HeaderTop
import co.supportflow.mobile.ui.theme.SupportFlowTheme

class MainActivity : ComponentActivity() {

    private val viewModel: SessionViewModel by viewModels()
    private val ticketFormViewModel: TicketFormViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Iconos claros sobre la franja verde de la barra de estado.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT,
                Color.TRANSPARENT,
            ),
        )

        setContent {
            SupportFlowTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        Spacer(
                            Modifier
                                .fillMaxWidth()
                                .windowInsetsTopHeight(WindowInsets.statusBars)
                                .background(HeaderTop),
                        )
                    },
                ) { innerPadding ->
                    val contentModifier = Modifier
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                        .imePadding()

                    val session = viewModel.session

                    if (session == null) {
                        LoginScreen(
                            initialServerUrl = viewModel.serverUrl,
                            isLoading = viewModel.isLoading,
                            error = viewModel.error,
                            onLogin = viewModel::login,
                            modifier = contentModifier,
                        )
                    } else if (ticketFormViewModel.isOpen) {
                        TicketFormScreen(
                            viewModel = ticketFormViewModel,
                            onSubmit = {
                                ticketFormViewModel.submit(
                                    viewModel.serverUrl,
                                    session.token,
                                )
                            },
                            modifier = contentModifier,
                        )
                    } else {
                        HomeScreen(
                            user = session.user,
                            onLogout = viewModel::logout,
                            onCreateTicket = ticketFormViewModel::open,
                            modifier = contentModifier,
                        )
                    }
                }
            }
        }
    }
}