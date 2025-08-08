package com.example.wctest

import android.app.Application
import com.reown.android.Core
import com.reown.android.CoreClient
import com.reown.android.relay.ConnectionType
import com.reown.appkit.client.AppKit
import com.reown.appkit.client.Modal
import com.reown.sign.client.SignClient
import com.reown.sign.client.Sign

class ReownApp : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // https://cloud.reown.com/app 에서 프로젝트를 생성하고 Project ID를 받아서 사용
        val projectId = "235e51c9757797fdd074564b3aa43f47"
        val connectionType = ConnectionType.AUTOMATIC
        
        val appMetaData = Core.Model.AppMetaData(
            name = "WCTest",
            description = "WalletConnect Test App for Solana",
            url = "https://walletconnect.com/",
            icons = listOf("https://gblobscdn.gitbook.com/spaces%2F-LJuCVZ7cFc8ZT2TSbHo%2Favatar.png"),
            redirect = "wctest://wc"
        )
        
        CoreClient.initialize(
            application = this,
            projectId = projectId,
            metaData = appMetaData,
            connectionType = connectionType,
            onError = { error ->
                // 초기화 오류 처리
            }
        )
        
        AppKit.initialize(
            init = Modal.Params.Init(CoreClient),
            onSuccess = {
                // AppKit 초기화 성공
            },
            onError = { error ->
                // AppKit 초기화 오류 처리
            }
        )
        
        SignClient.initialize(
            init = Sign.Params.Init(CoreClient),
            onSuccess = {
                // SignClient 초기화 성공
            },
            onError = { error ->
                // SignClient 초기화 오류 처리
            }
        )
    }
}