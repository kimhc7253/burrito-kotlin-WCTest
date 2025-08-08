package com.example.wctest

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.reown.android.CoreClient
import com.reown.appkit.client.AppKit
import com.reown.appkit.client.Modal
import com.reown.sign.client.SignClient
import com.reown.sign.client.Sign
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.wctest.ui.theme.WCTestTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WCTestTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var isConnected by remember { mutableStateOf(false) }
    var walletAddress by remember { mutableStateOf("") }
    var connectionStatus by remember { mutableStateOf("연결되지 않음") }

    // AppKit 초기화 및 기존 연결 확인
    LaunchedEffect(Unit) {
        try {
            connectionStatus = "초기화 중"
            
            // AppKit 델리게이트 설정
            val modalDelegate = object : AppKit.ModalDelegate {
                override fun onSessionApproved(approvedSession: Modal.Model.ApprovedSession) {
                    connectionStatus = "연결 성공!"
                    try {
                        val account = AppKit.getAccount()
                        if (account != null) {
                            walletAddress = account.address
                        }
                    } catch (e: Exception) {
                        connectionStatus += " - 주소 설정 실패"
                    }
                    isConnected = true
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        Toast.makeText(context, "Burrito Wallet 연결 성공!", Toast.LENGTH_LONG).show()
                    }
                }
                
                override fun onSessionRejected(rejectedSession: Modal.Model.RejectedSession) {
                    connectionStatus = "연결 거부됨"
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        Toast.makeText(context, "지갑 연결이 거부되었습니다", Toast.LENGTH_SHORT).show()
                    }
                }
                
                override fun onError(error: Modal.Model.Error) {
                    connectionStatus = "연결 오류"
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        Toast.makeText(context, "연결 오류: ${error.throwable.message}", Toast.LENGTH_SHORT).show()
                    }
                }
                
                override fun onConnectionStateChange(state: Modal.Model.ConnectionState) {}
                override fun onProposalExpired(proposal: Modal.Model.ExpiredProposal) { 
                    connectionStatus = "연결 제안 만료" 
                }
                override fun onRequestExpired(request: Modal.Model.ExpiredRequest) {}
                override fun onSessionDelete(deletedSession: Modal.Model.DeletedSession) {
                    connectionStatus = "연결 해제됨"
                    walletAddress = ""
                    isConnected = false
                }
                override fun onSessionEvent(sessionEvent: Modal.Model.SessionEvent) {}
                override fun onSessionExtend(session: Modal.Model.Session) {}
                override fun onSessionRequestResponse(response: Modal.Model.SessionRequestResponse) {}
                override fun onSessionUpdate(updatedSession: Modal.Model.UpdatedSession) {}
            }
            
            AppKit.setDelegate(modalDelegate)
            
            // Solana 체인 설정 및 기존 연결 확인
            try {
                val solanaChain = Modal.Model.Chain(
                    chainNamespace = "solana",
                    chainReference = "4sGjMW1sUnHzSxGspuhpqLDx6wiyjNtZ",
                    requiredMethods = listOf("solana_signTransaction", "solana_signMessage"),
                    optionalMethods = listOf(),
                    events = listOf(),
                    chainName = "Solana",
                    token = Modal.Model.Token(
                        name = "SOL",
                        symbol = "SOL",
                        decimal = 9
                    )
                )
                
                AppKit.setChains(listOf(solanaChain))
                connectionStatus = "준비됨"
                
                // 기존 연결 확인
                val existingAccount = AppKit.getAccount()
                val existingSession = AppKit.getSession()
                
                if (existingAccount != null && existingSession != null) {
                    connectionStatus = "이미 연결됨"
                    walletAddress = existingAccount.address
                    isConnected = true
                    Toast.makeText(context, "기존 Burrito Wallet 연결 복원됨!", Toast.LENGTH_SHORT).show()
                }
                
            } catch (e: Exception) {
                connectionStatus = "준비됨"
            }
            
        } catch (e: Exception) {
            connectionStatus = "초기화 오류"
        }
    }
    
    fun disconnectWallet() {
        try {
            AppKit.disconnect(
                onSuccess = {
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        connectionStatus = "연결 해제됨"
                        walletAddress = ""
                        isConnected = false
                        Toast.makeText(context, "Burrito Wallet 연결이 해제되었습니다", Toast.LENGTH_SHORT).show()
                    }
                },
                onError = { error ->
                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                        Toast.makeText(context, "연결 해제 실패", Toast.LENGTH_SHORT).show()
                    }
                }
            )
        } catch (e: Exception) {
            Toast.makeText(context, "연결 해제 실패: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun connectBurritoWallet() {
        try {
            connectionStatus = "연결 시작..."
            Toast.makeText(context, "Burrito Wallet 연결 중...", Toast.LENGTH_SHORT).show()
            
            val pairing = CoreClient.Pairing.create { error ->
                connectionStatus = "연결 실패"
                Toast.makeText(context, "연결 실패: ${error.throwable.message}", Toast.LENGTH_SHORT).show()
            }
            
            if (pairing?.uri?.isNotEmpty() == true) {
                connectionStatus = "Session 제안 전송 중"
                
                try {
                    val signNamespaces = mapOf(
                        "solana" to Sign.Model.Namespace.Proposal(
                            chains = listOf("solana:4sGjMW1sUnHzSxGspuhpqLDx6wiyjNtZ"),
                            methods = listOf("solana_signTransaction", "solana_signMessage"),
                            events = listOf()
                        )
                    )
                    
                    val connectParams = Sign.Params.Connect(
                        namespaces = signNamespaces,
                        pairing = pairing
                    )
                    
                    SignClient.connect(
                        connectParams,
                        onSuccess = {
                            connectionStatus = "지갑에서 승인 대기 중"
                            
                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(pairing.uri))
                                    intent.setPackage("com.burritowallet.app")
                                    context.startActivity(intent)
                                    Toast.makeText(context, "Burrito Wallet에서 연결을 승인해주세요", Toast.LENGTH_LONG).show()
                                    
                                    // 5초 후 연결 상태 확인
                                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                        try {
                                            val account = AppKit.getAccount()
                                            val session = AppKit.getSession()
                                            
                                            if (account != null && session != null && account.address.isNotEmpty()) {
                                                // 실제로 연결됨
                                                connectionStatus = "연결 성공!"
                                                walletAddress = account.address
                                                isConnected = true
                                                Toast.makeText(context, "Burrito Wallet 연결 완료!", Toast.LENGTH_LONG).show()
                                            } else {
                                                // 연결되지 않음
                                                connectionStatus = "연결 실패 - 승인되지 않음"
                                                walletAddress = ""
                                                isConnected = false
                                            }
                                        } catch (e: Exception) {
                                            connectionStatus = "연결 상태 확인 실패"
                                            walletAddress = ""
                                            isConnected = false
                                        }
                                    }, 5000)
                                    
                                } catch (e: Exception) {
                                    connectionStatus = "지갑 실행 실패"
                                    Toast.makeText(context, "지갑 실행 실패", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        onError = { error: Sign.Model.Error ->
                            connectionStatus = "Session 제안 실패"
                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                Toast.makeText(context, "Session 제안 실패: ${error.throwable.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                } catch (e: Exception) {
                    connectionStatus = "연결 설정 실패"
                    Toast.makeText(context, "연결 설정 실패", Toast.LENGTH_SHORT).show()
                }
                
            } else {
                connectionStatus = "연결 URI 생성 실패"
                Toast.makeText(context, "연결 URI 생성 실패", Toast.LENGTH_SHORT).show()
            }
            
        } catch (e: Exception) {
            connectionStatus = "연결 오류"
            Toast.makeText(context, "연결 오류: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun toggleConnect() {
        if (isConnected) {
            disconnectWallet()
        } else {
            connectBurritoWallet()
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "상태: $connectionStatus",
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        if (walletAddress.isNotEmpty()) {
            Text(
                text = "주소: ${if (walletAddress.length >= 16) "${walletAddress.take(8)}...${walletAddress.takeLast(8)}" else walletAddress}",
                modifier = Modifier.padding(bottom = 16.dp)
            )
        } else {
            Text(
                text = "Burrito Wallet 연결 준비",
                modifier = Modifier.padding(bottom = 16.dp)
            )
        }
        
        Button(
            onClick = { toggleConnect() }
        ) {
            val buttonText = if (isConnected) {
                "연결 해제"
            } else {
                stringResource(R.string.connect_wallet)
            }
            Text(text = buttonText)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    WCTestTheme {
        MainScreen()
    }
}