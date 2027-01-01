package com.movtery.zalithlauncher.ui.activities

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.movtery.zalithlauncher.game.account.Account
import com.movtery.zalithlauncher.game.version.installed.Version
import com.movtery.zalithlauncher.utils.getParcelableSafely

private const val EXTRA_VERSION = "restart_version"
private const val EXTRA_ACCOUNT = "restart_account"

/** Proses terpisah: menunggu proses :game mati lalu menjalankan game yang sama lagi. */
class RestartGameActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val bundle = intent.extras
        val version = bundle?.getParcelableSafely(EXTRA_VERSION, Version::class.java)
        val account = bundle?.getParcelableSafely(EXTRA_ACCOUNT, Account::class.java)
        if (savedInstanceState != null || version == null || account == null) {
            finish()
            return
        }
        Handler(Looper.getMainLooper()).postDelayed({
            runGame(this, version, account)
            finish()
        }, 1500L)
    }

    companion object {
        fun start(context: Context, version: Version, account: Account) {
            context.startActivity(
                Intent(context, RestartGameActivity::class.java)
                    .putExtra(EXTRA_VERSION, version)
                    .putExtra(EXTRA_ACCOUNT, account)
            )
        }
    }
}
