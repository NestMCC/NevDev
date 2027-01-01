package com.movtery.zalithlauncher.game.launch

import com.movtery.zalithlauncher.game.account.Account

/** Data sesi game yang sedang berjalan (hanya proses :game), dipakai menu Konten. */
object InGameSession {
    /** Akun yang diminta saat meluncurkan (untuk mulai ulang game) */
    var launchAccount: Account? = null
    /** Akun yang benar-benar dipakai sesi ini */
    var account: Account? = null
    /** Perbarui skin di server offline sesi ini; false = server tidak jalan (perlu mulai ulang) */
    var applyOfflineSkin: ((Account) -> Boolean)? = null
}
