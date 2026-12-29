package com.kyro.game.space.gs.i18n

/**
 * Game Space translations. One row per line: English || Bahasa Indonesia || Bahasa Melayu || Filipino.
 * {0}, {1}… are values filled in at runtime and may appear in any order in a translation.
 */
internal object GsStrings {
    fun rows(): List<Array<String>> = listOf(HOME, SETTINGS, SPACE, PAGES, TUNE, FEATURES, TOOLS, SERVICES, EXTRAS)
        .flatMap { block ->
            block.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.mapNotNull { line ->
                val p = line.split(" || ")
                if (p.size == 4) p.toTypedArray() else null
            }.toList()
        }

    private const val HOME = """
List Apps || Daftar Aplikasi || Senarai Aplikasi || Listahan ng Apps
Home || Beranda || Utama || Home
Settings || Pengaturan || Tetapan || Settings
Grant a core permission first (Shizuku, Root or LibADB) || Berikan izin core dulu (Shizuku, Root atau LibADB) || Berikan kebenaran core dahulu (Shizuku, Root atau LibADB) || Magbigay muna ng core permission (Shizuku, Root o LibADB)
booster || booster || penggalak || booster
Grant a core to start || Berikan izin core untuk mulai || Berikan kebenaran core untuk mula || Magbigay ng core para makapagsimula
Ready to play || Siap bermain || Sedia untuk bermain || Handa nang maglaro
Enter Game Space || Masuk Game Space || Masuk Game Space || Pumasok sa Game Space
Checking core… || Memeriksa core… || Menyemak core… || Sinusuri ang core…
No core permission || Belum ada izin core || Tiada kebenaran core || Walang core permission
Core: {0} || Core: {0} || Core: {0} || Core: {0}
ready || siap || sedia || handa
Session || Sesi || Sesi || Session
+1 in {0} || +1 dalam {0} || +1 dalam {0} || +1 sa loob ng {0}
or watch an ad for +{0} || atau tonton iklan untuk +{0} || atau tonton iklan untuk +{0} || o manood ng ad para sa +{0}
Core permission || Izin core || Kebenaran core || Core permission
ready ✔ || siap ✔ || sedia ✔ || handa ✔
grant one || berikan salah satu || berikan satu || magbigay ng isa
Game library || Pustaka game || Pustaka permainan || Game library
+ ADD || + TAMBAH || + TAMBAH || + IDAGDAG
No games yet || Belum ada game || Belum ada permainan || Wala pang laro
Add your games from List Apps. || Tambahkan game dari Daftar Aplikasi. || Tambah permainan anda dari Senarai Aplikasi. || Idagdag ang mga laro mo mula sa Listahan ng Apps.
LAST PLAYED || TERAKHIR DIMAINKAN || TERAKHIR DIMAINKAN || HULING NILARO
Tap to add games to Game Space || Ketuk untuk menambah game ke Game Space || Ketik untuk menambah permainan ke Game Space || I-tap para idagdag ang laro sa Game Space
{0}/{1} added || {0}/{1} ditambahkan || {0}/{1} ditambah || {0}/{1} naidagdag
Search apps… || Cari aplikasi… || Cari aplikasi… || Maghanap ng apps…
All || Semua || Semua || Lahat
Games || Game || Permainan || Mga Laro
GAME || GAME || PERMAINAN || LARO
Game Library is full ({0}) || Pustaka game penuh ({0}) || Pustaka permainan penuh ({0}) || Puno na ang Game Library ({0})
Player {0} || Pemain {0} || Pemain {0} || Player {0}
"""

    private const val SETTINGS = """
App permissions || Izin aplikasi || Kebenaran aplikasi || Mga permission ng app
Requested through Android's own dialogs and settings pages. || Diminta lewat dialog dan halaman pengaturan Android sendiri. || Diminta melalui dialog dan halaman tetapan Android sendiri. || Hinihingi sa pamamagitan ng sariling dialog at settings ng Android.
Notifications || Notifikasi || Pemberitahuan || Mga notification
Shows active features and the DISABLE ALL button || Menampilkan fitur aktif dan tombol MATIKAN SEMUA || Menunjukkan ciri aktif dan butang MATIKAN SEMUA || Ipinapakita ang aktibong features at ang button na I-OFF LAHAT
Display over other apps || Tampil di atas aplikasi lain || Papar di atas aplikasi lain || Ipakita sa ibabaw ng ibang apps
Needed only for the in-game Floating monitor (HUD) || Hanya untuk monitor mengambang dalam game (HUD) || Hanya untuk monitor terapung dalam permainan (HUD) || Kailangan lang para sa in-game Floating monitor (HUD)
Unrestricted battery || Baterai tanpa batasan || Bateri tanpa had || Walang limitasyon sa baterya
Keeps the session alive while you play (optional) || Menjaga sesi tetap aktif saat bermain (opsional) || Mengekalkan sesi semasa bermain (pilihan) || Pinapanatiling buhay ang session habang naglalaro (opsyonal)
Preferred core || Core pilihan || Core pilihan || Gustong core
active: {0} || aktif: {0} || aktif: {0} || aktibo: {0}
none || tidak ada || tiada || wala
Auto || Auto || Auto || Auto
Auto uses Root › Shizuku › LibADB, whichever is granted. || Auto memakai Root › Shizuku › LibADB, mana yang diizinkan. || Auto menggunakan Root › Shizuku › LibADB, mana-mana yang dibenarkan. || Gagamitin ng Auto ang Root › Shizuku › LibADB, alinman ang may permission.
Auto-off when game is in background || Mati otomatis saat game di latar belakang || Mati automatik apabila permainan di latar belakang || Auto-off kapag nasa background ang laro
Turns features off after 30s outside the game (default: only when the game is closed). || Mematikan fitur setelah 30 detik di luar game (default: hanya saat game ditutup). || Mematikan ciri selepas 30s di luar permainan (lalai: hanya apabila permainan ditutup). || Ino-off ang features pagkalipas ng 30s sa labas ng laro (default: kapag isinara lang ang laro).
Visual effects || Efek visual || Kesan visual || Visual effects
Animated background, glow and sparks. Turn off on low-end devices. || Latar animasi, cahaya dan percikan. Matikan di HP spesifikasi rendah. || Latar animasi, cahaya dan percikan. Matikan pada peranti rendah. || Animated na background, glow at sparks. I-off sa mga low-end na device.
Language || Bahasa || Bahasa || Wika
Game Space and NOX tools || Game Space dan alat NOX || Game Space dan alatan NOX || Game Space at mga tool ng NOX
Tools || Alat || Alatan || Mga Tool
Shell console || Konsol shell || Konsol shell || Shell console
Run any command through the active core || Jalankan perintah apa pun lewat core aktif || Jalankan sebarang arahan melalui core aktif || Magpatakbo ng anumang command gamit ang aktibong core
LibADB / Wireless debugging || LibADB / Debugging nirkabel || LibADB / Penyahpepijatan wayarles || LibADB / Wireless debugging
Pair, connect or disconnect || Pasangkan, hubungkan atau putuskan || Gandingkan, sambung atau putuskan || I-pair, ikonekta o idiskonekta
Ad privacy options || Opsi privasi iklan || Pilihan privasi iklan || Mga opsyon sa privacy ng ad
Review or change your ad consent || Tinjau atau ubah persetujuan iklan || Semak atau ubah persetujuan iklan || Suriin o baguhin ang ad consent mo
Emergency restore || Pemulihan darurat || Pemulihan kecemasan || Emergency restore
Undo any leftover tweaks + reset resolution/density || Batalkan sisa tweak + reset resolusi/density || Batalkan tweak yang tinggal + tetap semula resolusi/ketumpatan || I-undo ang natirang tweaks + i-reset ang resolution/density
Restored || Dipulihkan || Dipulihkan || Naibalik
About || Tentang || Perihal || Tungkol
Tweaks are applied only while your game runs and restored automatically when it closes. Results depend on your device and Android version. || Tweak hanya diterapkan saat game berjalan dan dipulihkan otomatis saat ditutup. Hasil tergantung perangkat dan versi Android. || Tweak hanya digunakan semasa permainan berjalan dan dipulihkan secara automatik apabila ditutup. Hasil bergantung pada peranti dan versi Android. || Ina-apply lang ang tweaks habang tumatakbo ang laro at awtomatikong ibinabalik pag isinara. Depende ang resulta sa device at bersyon ng Android.
Allowed || Diizinkan || Dibenarkan || Pinayagan
ALLOW || IZINKAN || BENARKAN || PAYAGAN
NOX tools || Alat NOX || Alatan NOX || Mga tool ng NOX
Network Optimizer || Pengoptimal Jaringan || Pengoptimum Rangkaian || Network Optimizer
DNS presets, ping test, Wi-Fi low latency, mobile data boost || Preset DNS, tes ping, Wi-Fi latensi rendah, boost data seluler || Pratetap DNS, ujian ping, Wi-Fi kependaman rendah, rangsangan data mudah alih || DNS presets, ping test, Wi-Fi low latency, mobile data boost
Resolution Changer || Pengubah Resolusi || Penukar Resolusi || Resolution Changer
Screen resolution with a 10s safety rollback || Resolusi layar dengan pemulihan aman 10 detik || Resolusi skrin dengan pemulihan selamat 10s || Screen resolution na may 10s safety rollback
Lightweight Texture Tuner || Penyetel Tekstur Ringan || Penala Tekstur Ringan || Lightweight Texture Tuner
ANGLE texture presets and GPU compatibility probe || Preset tekstur ANGLE dan cek kompatibilitas GPU || Pratetap tekstur ANGLE dan semakan keserasian GPU || ANGLE texture presets at GPU compatibility check
AOT Game DEX Compiler || Kompiler DEX Game AOT || Pengkompil DEX Permainan AOT || AOT Game DEX Compiler
Compile games ahead of time for smoother starts || Kompilasi game lebih awal agar mulai lebih mulus || Kompil permainan lebih awal supaya mula lebih lancar || I-compile nang maaga ang laro para mas smooth ang simula
NOX settings || Pengaturan NOX || Tetapan NOX || Settings ng NOX
Language, floating HUD, terminal, ADB pairing, privacy policy || Bahasa, HUD mengambang, terminal, pairing ADB, kebijakan privasi || Bahasa, HUD terapung, terminal, gandingan ADB, dasar privasi || Wika, floating HUD, terminal, ADB pairing, privacy policy
Granted || Diizinkan || Dibenarkan || Pinayagan
root mode || mode root || mod root || root mode
adb/shell mode || mode adb/shell || mod adb/shell || adb/shell mode
Shizuku too old, please update || Shizuku terlalu lama, perbarui dulu || Shizuku terlalu lama, sila kemas kini || Luma na ang Shizuku, paki-update
Running || Berjalan || Berjalan || Tumatakbo
permission needed || izin diperlukan || kebenaran diperlukan || kailangan ng permission
Installed || Terpasang || Dipasang || Naka-install
not running || tidak berjalan || tidak berjalan || hindi tumatakbo
Not installed || Belum terpasang || Belum dipasang || Hindi naka-install
full power || kekuatan penuh || kuasa penuh || full power
Denied or not rooted || Ditolak atau belum root || Ditolak atau tiada root || Tinanggihan o hindi rooted
Connected || Terhubung || Disambung || Nakakonekta
Connected {0} || Terhubung {0} || Disambung {0} || Nakakonekta {0}
Working… || Memproses… || Sedang diproses… || Pinoproseso…
Wireless debugging (no PC needed) || Debugging nirkabel (tanpa PC) || Penyahpepijatan wayarles (tanpa PC) || Wireless debugging (hindi kailangan ng PC)
Wireless debugging || Debugging nirkabel || Penyahpepijatan wayarles || Wireless debugging
1. Developer options › turn on Wireless debugging (Wi-Fi required). || 1. Opsi pengembang › aktifkan Debugging nirkabel (perlu Wi-Fi). || 1. Pilihan pembangun › hidupkan Penyahpepijatan wayarles (perlu Wi-Fi). || 1. Developer options › i-on ang Wireless debugging (kailangan ng Wi-Fi).
2. Tap PAIR VIA NOTIFICATION, then in Settings choose "Pair device with pairing code" and type the code in the notification. || 2. Ketuk PASANGKAN LEWAT NOTIFIKASI, lalu di Pengaturan pilih "Sambungkan perangkat dengan kode penyambungan" dan ketik kodenya di notifikasi. || 2. Ketik GANDING MELALUI PEMBERITAHUAN, kemudian dalam Tetapan pilih "Gandingkan peranti dengan kod gandingan" dan taip kod dalam pemberitahuan. || 2. I-tap ang I-PAIR GAMIT ANG NOTIFICATION, tapos sa Settings piliin ang "Pair device with pairing code" at i-type ang code sa notification.
3. Game Space connects automatically. Repeat pairing only after reinstalling. || 3. Game Space terhubung otomatis. Ulangi pairing hanya setelah instal ulang. || 3. Game Space bersambung secara automatik. Ulang gandingan hanya selepas pasang semula. || 3. Awtomatikong kokonekta ang Game Space. Ulitin lang ang pairing pagkatapos mag-reinstall.
Not connected || Tidak terhubung || Tidak disambung || Hindi nakakonekta
PAIR VIA NOTIFICATION || PASANGKAN LEWAT NOTIFIKASI || GANDING MELALUI PEMBERITAHUAN || I-PAIR GAMIT ANG NOTIFICATION
DEVELOPER OPTIONS || OPSI PENGEMBANG || PILIHAN PEMBANGUN || DEVELOPER OPTIONS
Manual pairing || Pairing manual || Gandingan manual || Manual na pairing
Pair port || Port pairing || Port gandingan || Pair port
6-digit code || Kode 6 digit || Kod 6 digit || 6-digit na code
Paired || Berhasil dipasangkan || Berjaya digandingkan || Na-pair na
Pairing failed || Pairing gagal || Gandingan gagal || Nabigo ang pairing
Connect || Hubungkan || Sambung || Ikonekta
Port (auto) || Port (otomatis) || Port (auto) || Port (auto)
Shell Console || Konsol Shell || Konsol Shell || Shell Console
command… || perintah… || arahan… || command…
Output appears here || Hasil muncul di sini || Output dipaparkan di sini || Dito lalabas ang output
Tap "Build number" 7 times to enable Developer options || Ketuk "Nomor bentukan" 7 kali untuk mengaktifkan Opsi pengembang || Ketik "Nombor binaan" 7 kali untuk mendayakan Pilihan pembangun || I-tap ang "Build number" nang 7 beses para ma-enable ang Developer options
"""

    private const val SPACE = """
Performance || Performa || Prestasi || Performance
Battery || Baterai || Bateri || Baterya
Tuning || Penyetelan || Penalaan || Tuning
{0} features active || {0} fitur aktif || {0} ciri aktif || {0} feature ang aktibo
launching {0} || membuka {0} || melancarkan {0} || binubuksan ang {0}
Cannot launch this app || Tidak bisa membuka aplikasi ini || Tidak dapat membuka aplikasi ini || Hindi mabuksan ang app na ito
Add a game first || Tambahkan game dulu || Tambah permainan dahulu || Magdagdag muna ng laro
{0} features || {0} fitur || {0} ciri || {0} features
Exit Game Space? || Keluar dari Game Space? || Keluar dari Game Space? || Lumabas sa Game Space?
You can come back any time from Home. || Kamu bisa kembali kapan saja dari Beranda. || Anda boleh kembali bila-bila masa dari Utama. || Pwede kang bumalik anumang oras mula sa Home.
{0} is still boosted: its features stay on until the game is closed or you press DISABLE ALL in the notification. || {0} masih di-boost: fiturnya tetap aktif sampai game ditutup atau kamu menekan MATIKAN SEMUA di notifikasi. || {0} masih dirangsang: cirinya kekal aktif sehingga permainan ditutup atau anda menekan MATIKAN SEMUA dalam pemberitahuan. || Naka-boost pa ang {0}: naka-on ang features nito hanggang isara ang laro o pindutin mo ang I-OFF LAHAT sa notification.
Core permission needed || Izin core diperlukan || Kebenaran core diperlukan || Kailangan ng core permission
Game Space could not reach Shizuku, Root or LibADB. Grant one again to use the features. || Game Space tidak bisa menjangkau Shizuku, Root atau LibADB. Berikan salah satu lagi untuk memakai fitur. || Game Space tidak dapat mencapai Shizuku, Root atau LibADB. Berikan salah satu semula untuk menggunakan ciri. || Hindi maabot ng Game Space ang Shizuku, Root o LibADB. Magbigay ulit ng isa para magamit ang features.
CHECK AGAIN || CEK LAGI || SEMAK SEMULA || SURIIN ULIT
Exit || Keluar || Keluar || Lumabas
CANCEL || BATAL || BATAL || KANSELAHIN
LATER || NANTI || NANTI || MAMAYA
CLOSE || TUTUP || TUTUP || ISARA
CONNECT || HUBUNGKAN || SAMBUNG || IKONEKTA
DISCONNECT || PUTUSKAN || PUTUSKAN || IDISKONEKTA
DONE || SELESAI || SELESAI || TAPOS
FAILED || GAGAL || GAGAL || NABIGO
GRANT || IZINKAN || BENARKAN || IBIGAY
HIDE || SEMBUNYIKAN || SEMBUNYI || ITAGO
INSTALL || PASANG || PASANG || I-INSTALL
MANAGE || KELOLA || URUS || PAMAHALAAN
NOW || SEKARANG || SEKARANG || NGAYON
PAIR || PASANGKAN || GANDING || I-PAIR
REQUEST || MINTA || MINTA || MAG-REQUEST
RESETTING || MERESET || MENETAPKAN SEMULA || NIRE-RESET
RETRY || COBA LAGI || CUBA LAGI || SUBUKAN ULIT
RUN || JALANKAN || JALANKAN || PATAKBUHIN
SAVE || SIMPAN || SIMPAN || I-SAVE
SETUP || ATUR || TETAPKAN || I-SETUP
STEPS || LANGKAH || LANGKAH || MGA HAKBANG
WATCH || TONTON || TONTON || MANOOD
Select Game || Pilih Game || Pilih Permainan || Pumili ng Laro
Not played yet || Belum dimainkan || Belum dimainkan || Hindi pa nalalaro
ACTIVE || AKTIF || AKTIF || AKTIBO
Add your games || Tambahkan game kamu || Tambah permainan anda || Idagdag ang mga laro mo
Add || Tambah || Tambah || Idagdag
ACTIVE on {0} || AKTIF di {0} || AKTIF pada {0} || AKTIBO sa {0}
auto-off when the game closes || mati otomatis saat game ditutup || mati automatik apabila permainan ditutup || auto-off kapag isinara ang laro
DISABLE ALL || MATIKAN SEMUA || MATIKAN SEMUA || I-OFF LAHAT
Temp || Suhu || Suhu || Temp
Score || Skor || Skor || Score
Light Texture || Tekstur Ringan || Tekstur Ringan || Light Texture
Off || Mati || Mati || Off
On || Aktif || Hidup || On
tap to set || ketuk untuk atur || ketik untuk tetapkan || i-tap para i-set
NEW || BARU || BARU || BAGO
No game || Tidak ada game || Tiada permainan || Walang laro
SETUP CORE || ATUR CORE || TETAPKAN CORE || I-SETUP ANG CORE
OPEN || BUKA || BUKA || BUKSAN
PLAY || MAIN || MAIN || LARO
Low stamina || Stamina rendah || Stamina rendah || Mababa ang stamina
get more || tambah lagi || dapatkan lagi || kumuha pa
ACTIVATING || MENGAKTIFKAN || MENGAKTIFKAN || INA-ACTIVATE
Restore & exit game? || Pulihkan & keluar dari game? || Pulihkan & keluar permainan? || I-restore at lumabas sa laro?
All {0} active features will be reset to their original values and {1} will be closed. || Semua {0} fitur aktif akan dikembalikan ke nilai asli dan {1} akan ditutup. || Semua {0} ciri aktif akan ditetapkan semula ke nilai asal dan {1} akan ditutup. || Ire-reset ang lahat ng {0} aktibong features sa orihinal na value at isasara ang {1}.
No game session is active right now. || Tidak ada sesi game yang aktif saat ini. || Tiada sesi permainan aktif sekarang. || Walang aktibong game session ngayon.
RESTORE || PULIHKAN || PULIHKAN || I-RESTORE
Full || Penuh || Penuh || Puno
full in {0} || penuh dalam {0} || penuh dalam {0} || puno sa loob ng {0}
Each PLAY uses {0}. Stamina refills by itself (+1 every {1} min), or watch a short ad to get +{2} now. || Setiap MAIN memakai {0}. Stamina terisi sendiri (+1 tiap {1} menit), atau tonton iklan singkat untuk dapat +{2} sekarang. || Setiap MAIN menggunakan {0}. Stamina diisi sendiri (+1 setiap {1} minit), atau tonton iklan pendek untuk dapat +{2} sekarang. || Bawat LARO ay gumagamit ng {0}. Kusang napupuno ang stamina (+1 kada {1} min), o manood ng maikling ad para sa +{2} ngayon.
Watch ad || Tonton iklan || Tonton iklan || Manood ng ad
Stamina is already full || Stamina sudah penuh || Stamina sudah penuh || Puno na ang stamina
Ready || Siap || Sedia || Handa
you can skip, no reward then || boleh dilewati, tapi tanpa hadiah || boleh langkau, tetapi tiada ganjaran || pwedeng i-skip, pero walang reward
Loading ad… || Memuat iklan… || Memuatkan iklan… || Naglo-load ng ad…
No ad available right now, try later || Belum ada iklan, coba lagi nanti || Tiada iklan buat masa ini, cuba lagi nanti || Walang ad ngayon, subukan mamaya
Preparing… || Menyiapkan… || Menyediakan… || Inihahanda…
"""

    private const val PAGES = """
Hidden || Tersembunyi || Tersembunyi || Nakatago
This phone does not let apps read GPU load || HP ini tidak mengizinkan aplikasi membaca beban GPU || Telefon ini tidak membenarkan aplikasi membaca beban GPU || Hindi pinapayagan ng phone na ito na mabasa ng apps ang GPU load
GPU clock {0} MHz || Clock GPU {0} MHz || Jam GPU {0} MHz || GPU clock {0} MHz
With Root it can usually be read. || Dengan Root biasanya bisa dibaca. || Dengan Root biasanya boleh dibaca. || Karaniwang nababasa ito gamit ang Root.
Collecting… || Mengumpulkan… || Mengumpul… || Kinokolekta…
Grant a core permission to read {0} || Berikan izin core untuk membaca {0} || Berikan kebenaran core untuk membaca {0} || Magbigay ng core permission para mabasa ang {0}
60 SEC || 60 DTK || 60 SAAT || 60 SEG
Clear RAM || Bersihkan RAM || Kosongkan RAM || Linisin ang RAM
RAM cleared || RAM dibersihkan || RAM dikosongkan || Nalinis ang RAM
HEAVY BACKGROUND APPS || APLIKASI LATAR YANG BERAT || APLIKASI LATAR BELAKANG BERAT || MABIBIGAT NA BACKGROUND APPS
Needs Shizuku, Root or LibADB. || Perlu Shizuku, Root atau LibADB. || Perlu Shizuku, Root atau LibADB. || Kailangan ng Shizuku, Root o LibADB.
Needs Shizuku, Root or LibADB || Perlu Shizuku, Root atau LibADB || Perlu Shizuku, Root atau LibADB || Kailangan ng Shizuku, Root o LibADB
Nothing heavy running in the background. || Tidak ada aplikasi berat di latar belakang. || Tiada aplikasi berat di latar belakang. || Walang mabigat na tumatakbo sa background.
Stop || Hentikan || Hentikan || Itigil
ⓘ Games & system apps not shown || ⓘ Game & aplikasi sistem tidak ditampilkan || ⓘ Permainan & aplikasi sistem tidak ditunjukkan || ⓘ Hindi ipinapakita ang games at system apps
Hot || Panas || Panas || Mainit
Warm || Hangat || Hangat || Maligamgam
Charging || Mengisi daya || Mengecas || Nagcha-charge
On battery || Pakai baterai || Guna bateri || Naka-baterya
UNTIL FULL || SAMPAI PENUH || SEHINGGA PENUH || HANGGANG MAPUNO
TIME REMAINING || SISA WAKTU || BAKI MASA || NATITIRANG ORAS
Voltage || Tegangan || Voltan || Boltahe
Current in || Arus masuk || Arus masuk || Kuryenteng pumapasok
Current out || Arus keluar || Arus keluar || Kuryenteng lumalabas
Health || Kesehatan || Kesihatan || Kalusugan
Good || Baik || Baik || Maayos
Overheat || Terlalu panas || Terlampau panas || Sobrang init
Dead || Rusak || Rosak || Sira
Over voltage || Tegangan berlebih || Voltan berlebihan || Sobrang boltahe
Cold || Dingin || Sejuk || Malamig
Unknown || Tidak diketahui || Tidak diketahui || Hindi alam
AC adapter || Adaptor AC || Penyesuai AC || AC adapter
Wireless || Nirkabel || Wayarles || Wireless
BATTERY TEMP · {0} MIN SESSION || SUHU BATERAI · SESI {0} MNT || SUHU BATERI · SESI {0} MIN || TEMP NG BATERYA · {0} MIN NA SESSION
Start || Awal || Mula || Simula
Avg || Rata-rata || Purata || Avg
Max || Maks || Maks || Max
Battery Saver || Penghemat Baterai || Penjimat Bateri || Battery Saver
On while playing || Aktif saat bermain || Hidup semasa bermain || Naka-on habang naglalaro
Lower brightness, limit refresh rate, pause background sync while playing. || Turunkan kecerahan, batasi refresh rate, jeda sinkronisasi latar saat bermain. || Kurangkan kecerahan, hadkan kadar segar semula, jeda penyegerakan latar semasa bermain. || Babaan ang brightness, limitahan ang refresh rate, i-pause ang background sync habang naglalaro.
Lower brightness, limit refresh rate, pause background sync while playing (add a game first). || Turunkan kecerahan, batasi refresh rate, jeda sinkronisasi latar saat bermain (tambahkan game dulu). || Kurangkan kecerahan, hadkan kadar segar semula, jeda penyegerakan latar semasa bermain (tambah permainan dahulu). || Babaan ang brightness, limitahan ang refresh rate, i-pause ang background sync habang naglalaro (magdagdag muna ng laro).
Not charging || Tidak mengisi daya || Tidak mengecas || Hindi nagcha-charge
Charger || Pengisi daya || Pengecas || Charger
Speed || Kecepatan || Kelajuan || Bilis
Fast || Cepat || Pantas || Mabilis
Power = current × voltage, measured live. || Daya = arus × tegangan, diukur langsung. || Kuasa = arus × voltan, diukur secara langsung. || Power = kuryente × boltahe, sinusukat nang live.
Plug in a charger to see charging speed. || Colokkan charger untuk melihat kecepatan pengisian. || Pasang pengecas untuk melihat kelajuan mengecas. || Magsaksak ng charger para makita ang bilis ng pag-charge.
Saved for {0} || Disimpan untuk {0} || Disimpan untuk {0} || Na-save para sa {0}
applies on next RUN || berlaku saat MAIN berikutnya || berkuat kuasa pada MAIN seterusnya || ia-apply sa susunod na RUN
Texture || Tekstur || Tekstur || Texture
Lite Mode || Mode Ringan || Mod Ringan || Lite Mode
Enable Light Texture || Aktifkan Tekstur Ringan || Dayakan Tekstur Ringan || I-enable ang Light Texture
Enable Lite Mode || Aktifkan Mode Ringan || Dayakan Mod Ringan || I-enable ang Lite Mode
↺ Reset to original || ↺ Kembalikan ke asli || ↺ Tetapkan semula ke asal || ↺ Ibalik sa orihinal
QUICK PRESET || PRESET CEPAT || PRATETAP PANTAS || QUICK PRESET
Smooth || Halus || Licin || Smooth
Full Blocky || Kotak Penuh || Bersegi Penuh || Full Blocky
Custom || Kustom || Tersuai || Custom
Texture detail || Detail tekstur || Perincian tekstur || Detalye ng texture
Original || Asli || Asal || Orihinal
Sharp pixels || Piksel tajam || Piksel tajam || Matalas na pixels
Blocky texture edges. Off = soft blur. || Tepi tekstur kotak-kotak. Mati = blur halus. || Tepi tekstur bersegi. Mati = kabur lembut. || Blocky na gilid ng texture. Off = malambot na blur.
Hard distance steps || Tahapan jarak tegas || Langkah jarak keras || Hard distance steps
Near-to-far detail changes become stepped. || Perubahan detail dekat-ke-jauh jadi bertahap. || Perubahan perincian dekat-ke-jauh menjadi berperingkat. || Nagiging stepped ang pagbabago ng detalye mula malapit hanggang malayo.
Changed it while playing? Close the game and open it again. || Mengubah saat bermain? Tutup game lalu buka lagi. || Ubah semasa bermain? Tutup permainan dan buka semula. || Binago habang naglalaro? Isara ang laro at buksan ulit.
Looks best with the game's own graphics on the lowest setting. || Paling bagus jika grafis game diatur ke paling rendah. || Paling cantik dengan grafik permainan pada tetapan paling rendah. || Pinakamaganda kapag nasa pinakamababang setting ang graphics ng laro.
Needs Android 10 or newer. || Perlu Android 10 atau lebih baru. || Perlu Android 10 atau lebih baharu. || Kailangan ng Android 10 o mas bago.
ANGLE found on this phone. Works with OpenGL ES games (not Vulkan). || ANGLE ditemukan di HP ini. Bekerja untuk game OpenGL ES (bukan Vulkan). || ANGLE dijumpai pada telefon ini. Berfungsi dengan permainan OpenGL ES (bukan Vulkan). || May ANGLE sa phone na ito. Gumagana sa OpenGL ES na laro (hindi Vulkan).
Lower render resolution and a steady FPS cap: less heat, longer battery, smoother on low-end phones. || Resolusi render lebih rendah dan batas FPS stabil: lebih dingin, baterai lebih awet, lebih mulus di HP spesifikasi rendah. || Resolusi render lebih rendah dan had FPS stabil: kurang panas, bateri lebih tahan, lebih lancar pada telefon rendah. || Mas mababang render resolution at steady na FPS cap: mas kaunting init, mas matagal ang baterya, mas smooth sa low-end na phone.
Render scale || Skala render || Skala render || Render scale
FPS cap || Batas FPS || Had FPS || FPS cap
FPS cap (Android 13+) || Batas FPS (Android 13+) || Had FPS (Android 13+) || FPS cap (Android 13+)
Turn off animations || Matikan animasi || Matikan animasi || I-off ang animations
System animations off while playing. || Animasi sistem mati saat bermain. || Animasi sistem dimatikan semasa bermain. || Naka-off ang system animations habang naglalaro.
Uses Android game downscaling: only the game renders at lower resolution. || Memakai downscaling game Android: hanya game yang dirender di resolusi lebih rendah. || Menggunakan penskalaan bawah permainan Android: hanya permainan dirender pada resolusi lebih rendah. || Gumagamit ng Android game downscaling: ang laro lang ang naka-render sa mas mababang resolution.
Android < 13: the whole screen resolution is lowered during the session and restored after. || Android < 13: resolusi seluruh layar diturunkan selama sesi lalu dipulihkan setelahnya. || Android < 13: resolusi seluruh skrin direndahkan semasa sesi dan dipulihkan selepas itu. || Android < 13: ibinababa ang resolution ng buong screen habang session at ibinabalik pagkatapos.
"""

    private const val TUNE = """
Compile || Kompilasi || Kompil || Compile
Clean || Bersihkan || Bersihkan || Linisin
Storage || Penyimpanan || Storan || Storage
Grant Shizuku, Root or LibADB first || Berikan izin Shizuku, Root atau LibADB dulu || Berikan Shizuku, Root atau LibADB dahulu || Magbigay muna ng Shizuku, Root o LibADB
Another tool is running || Alat lain sedang berjalan || Alat lain sedang berjalan || May ibang tool na tumatakbo
Another tool is running: {0} || Alat lain sedang berjalan: {0} || Alat lain sedang berjalan: {0} || May ibang tool na tumatakbo: {0}
{0} TOOLS IN ONE || {0} ALAT DALAM SATU || {0} ALAT DALAM SATU || {0} TOOLS SA ISA
CURRENT STATUS || STATUS SAAT INI || STATUS SEMASA || KASALUKUYANG STATUS
Reading… || Membaca… || Membaca… || Binabasa…
Core off || Core mati || Core mati || Naka-off ang core
live data unavailable || data langsung tidak tersedia || data langsung tidak tersedia || walang live data
Updated {0} || Diperbarui {0} || Dikemas kini {0} || Na-update {0}
LAST RESULT || HASIL TERAKHIR || KEPUTUSAN TERAKHIR || HULING RESULTA
PER GAME || PER GAME || IKUT PERMAINAN || BAWAT LARO
You can close this page, it keeps running || Halaman ini boleh ditutup, proses tetap berjalan || Anda boleh tutup halaman ini, ia terus berjalan || Pwede mong isara ang page na ito, tuloy pa rin ito
RUN AGAIN || JALANKAN LAGI || JALANKAN SEMULA || PATAKBUHIN ULIT
START {0} || MULAI {0} || MULA {0} || SIMULAN ANG {0}
Per-game settings || Pengaturan per game || Tetapan ikut permainan || Settings bawat laro
↺ Reset to default || ↺ Reset ke default || ↺ Tetapkan semula ke lalai || ↺ I-reset sa default
Reset to default || Reset ke default || Tetapkan semula ke lalai || I-reset sa default
All features || Semua fitur || Semua ciri || Lahat ng features
Graphics || Grafis || Grafik || Graphics
Refresh rate || Refresh rate || Kadar segar semula || Refresh rate
{0} Hz max on this phone || Maks {0} Hz di HP ini || Maks {0} Hz pada telefon ini || {0} Hz max sa phone na ito
Color saturation || Saturasi warna || Ketepuan warna || Color saturation
Color mode || Mode warna || Mod warna || Color mode
Depends on your screen || Tergantung layarmu || Bergantung pada skrin anda || Depende sa screen mo
Natural || Natural || Semula jadi || Natural
Vivid || Cerah || Terang || Vivid
Contrast || Kontras || Kontras || Contrast
High contrast || Kontras tinggi || Kontras tinggi || High contrast
Game resolution || Resolusi game || Resolusi permainan || Game resolution
Native || Asli || Asli || Native
FPS limit || Batas FPS || Had FPS || FPS limit
Android 13+ only || Hanya Android 13+ || Android 13+ sahaja || Android 13+ lang
Applies after the game restarts || Berlaku setelah game dimulai ulang || Berkuat kuasa selepas permainan dimulakan semula || Mag-a-apply pagkatapos i-restart ang laro
Graphics driver || Driver grafis || Pemacu grafik || Graphics driver
Android 10+ only || Hanya Android 10+ || Android 10+ sahaja || Android 10+ lang
Default || Default || Lalai || Default
System || Sistem || Sistem || System
Brightness lock || Kunci kecerahan || Kunci kecerahan || Brightness lock
Game Mode || Mode Game || Mod Permainan || Game Mode
Android 12+ only || Hanya Android 12+ || Android 12+ sahaja || Android 12+ lang
Standard || Standar || Standard || Standard
Saver || Hemat || Jimat || Saver
System animation || Animasi sistem || Animasi sistem || System animation
Normal || Normal || Normal || Normal
All settings are restored when you exit the game. || Semua pengaturan dipulihkan saat kamu keluar dari game. || Semua tetapan dipulihkan apabila anda keluar dari permainan. || Ibinabalik ang lahat ng settings paglabas mo sa laro.
Similar tools share one page with live status, steps and the result. || Alat serupa digabung dalam satu halaman dengan status langsung, langkah dan hasil. || Alat serupa berkongsi satu halaman dengan status langsung, langkah dan keputusan. || Iisang page para sa magkakatulad na tools, may live status, mga hakbang at resulta.
Reading status… || Membaca status… || Membaca status… || Binabasa ang status…
Running {0}… || Menjalankan {0}… || Menjalankan {0}… || Pinapatakbo ang {0}…
Last: {0} || Terakhir: {0} || Terakhir: {0} || Huli: {0}
"""

    private const val FEATURES = """
Network || Jaringan || Rangkaian || Network
Focus || Fokus || Fokus || Focus
Light || Ringan || Ringan || Light
Blocky || Kotak || Bersegi || Blocky
Extreme || Ekstrem || Ekstrem || Extreme
Compact || Ringkas || Padat || Compact
Locks the display refresh rate while you play. || Mengunci refresh rate layar saat bermain. || Mengunci kadar segar semula paparan semasa bermain. || Ini-lock ang refresh rate ng display habang naglalaro.
SurfaceFlinger color saturation boost (1.0 = normal). || Peningkatan saturasi warna SurfaceFlinger (1.0 = normal). || Peningkatan ketepuan warna SurfaceFlinger (1.0 = normal). || SurfaceFlinger color saturation boost (1.0 = normal).
Display color profile, if your screen supports it. || Profil warna layar, jika layarmu mendukung. || Profil warna paparan, jika skrin anda menyokong. || Color profile ng display, kung suportado ng screen mo.
Game intervention FPS cap (Android 13+). || Batas FPS lewat game intervention (Android 13+). || Had FPS melalui game intervention (Android 13+). || FPS cap gamit ang game intervention (Android 13+).
Sharper edges in OpenGL ES games. Applies after the game restarts. || Tepi lebih tajam di game OpenGL ES. Berlaku setelah game dimulai ulang. || Tepi lebih tajam dalam permainan OpenGL ES. Berkuat kuasa selepas permainan dimulakan semula. || Mas matalas na gilid sa OpenGL ES na laro. Mag-a-apply pagkatapos i-restart ang laro.
Updatable game driver, or ANGLE (OpenGL on Vulkan). || Driver game yang bisa diperbarui, atau ANGLE (OpenGL di atas Vulkan). || Pemacu permainan boleh dikemas kini, atau ANGLE (OpenGL atas Vulkan). || Updatable na game driver, o ANGLE (OpenGL sa Vulkan).
Vulkan pipeline for app UI rendering. || Pipeline Vulkan untuk render UI aplikasi. || Saluran Vulkan untuk pemaparan UI aplikasi. || Vulkan pipeline para sa pag-render ng app UI.
Lock landscape || Kunci landscape || Kunci landskap || I-lock sa landscape
Disables auto-rotate and locks the screen to landscape. || Mematikan rotasi otomatis dan mengunci layar ke landscape. || Mematikan autoputar dan mengunci skrin ke landskap. || Dini-disable ang auto-rotate at ini-lock ang screen sa landscape.
Disables adaptive brightness and locks the level. || Mematikan kecerahan adaptif dan mengunci levelnya. || Mematikan kecerahan mudah suai dan mengunci tahapnya. || Dini-disable ang adaptive brightness at ini-lock ang level.
Fixed performance mode || Mode performa tetap || Mod prestasi tetap || Fixed performance mode
Locks CPU/GPU clocks for stability. || Mengunci clock CPU/GPU agar stabil. || Mengunci jam CPU/GPU untuk kestabilan. || Ini-lock ang CPU/GPU clocks para sa stability.
Window, transition and animator speed. || Kecepatan jendela, transisi dan animator. || Kelajuan tetingkap, peralihan dan animator. || Bilis ng window, transition at animator.
Thermal limit unlock || Buka batas termal || Buka had terma || Thermal limit unlock
Overrides thermal status so throttling starts later. || Mengganti status termal agar throttling mulai lebih lambat. || Mengatasi status terma supaya pendikitan bermula lebih lewat. || Ino-override ang thermal status para mas huli magsimula ang throttling.
Clear RAM on launch || Bersihkan RAM saat mulai || Kosongkan RAM semasa mula || Linisin ang RAM sa pag-launch
Kills cached background processes before the game starts. || Menghentikan proses latar yang di-cache sebelum game dimulai. || Menamatkan proses latar belakang yang dicache sebelum permainan bermula. || Pinapatay ang cached na background processes bago magsimula ang laro.
Protect game process || Lindungi proses game || Lindungi proses permainan || Protektahan ang game process
Keeps the game out of Doze, standby buckets and app-idle. || Menjauhkan game dari Doze, standby bucket dan app-idle. || Mengecualikan permainan daripada Doze, standby bucket dan app-idle. || Inilalayo ang laro sa Doze, standby buckets at app-idle.
Disable Doze || Matikan Doze || Matikan Doze || I-disable ang Doze
Turns device idle (Doze) off while playing. || Mematikan mode idle perangkat (Doze) saat bermain. || Mematikan mod melahu peranti (Doze) semasa bermain. || Ino-off ang device idle (Doze) habang naglalaro.
Force battery saver off || Paksa matikan penghemat baterai || Paksa matikan penjimat bateri || Pilitin i-off ang battery saver
Full clocks even if battery saver was on. || Clock penuh walau penghemat baterai aktif. || Jam penuh walaupun penjimat bateri dihidupkan. || Full clocks kahit naka-on ang battery saver.
Battery saver while playing || Penghemat baterai saat bermain || Penjimat bateri semasa bermain || Battery saver habang naglalaro
Lower brightness, limit refresh rate, pause background sync. || Turunkan kecerahan, batasi refresh rate, jeda sinkronisasi latar. || Kurangkan kecerahan, hadkan kadar segar semula, jeda penyegerakan latar. || Babaan ang brightness, limitahan ang refresh rate, i-pause ang background sync.
Wi-Fi low latency || Wi-Fi latensi rendah || Wi-Fi kependaman rendah || Wi-Fi low latency
Forces Wi-Fi low-latency + high-performance mode. || Memaksa mode Wi-Fi latensi rendah + performa tinggi. || Memaksa mod Wi-Fi kependaman rendah + prestasi tinggi. || Pinipilit ang Wi-Fi low-latency + high-performance mode.
Stop background scans || Hentikan pemindaian latar || Hentikan imbasan latar || Itigil ang background scans
Stops always-on Wi-Fi/Bluetooth scanning that causes ping spikes. || Menghentikan pemindaian Wi-Fi/Bluetooth yang selalu aktif penyebab lonjakan ping. || Menghentikan imbasan Wi-Fi/Bluetooth sentiasa aktif yang menyebabkan lonjakan ping. || Itinitigil ang laging-on na Wi-Fi/Bluetooth scanning na nagdudulot ng ping spikes.
Fast Private DNS || DNS Pribadi cepat || DNS Peribadi pantas || Mabilis na Private DNS
Switches Private DNS to a fast resolver. || Mengganti DNS Pribadi ke resolver yang cepat. || Menukar DNS Peribadi kepada penyelesai pantas. || Inililipat ang Private DNS sa mabilis na resolver.
Disable data saver || Matikan penghemat data || Matikan penjimat data || I-disable ang data saver
Lifts background data restriction during the session. || Mencabut pembatasan data latar selama sesi. || Menarik balik sekatan data latar semasa sesi. || Inaalis ang background data restriction habang session.
Do Not Disturb || Jangan Ganggu || Jangan Ganggu || Do Not Disturb
Priority-only DND while you play. || Jangan Ganggu khusus prioritas saat bermain. || Jangan Ganggu keutamaan sahaja semasa bermain. || Priority-only DND habang naglalaro.
Block heads-up || Blokir notifikasi pop-up || Sekat pemberitahuan timbul || I-block ang heads-up
No floating notification pop-ups over the game. || Tanpa notifikasi melayang di atas game. || Tiada pemberitahuan timbul di atas permainan. || Walang floating notification pop-up sa ibabaw ng laro.
Screen always on || Layar selalu menyala || Skrin sentiasa hidup || Laging naka-on ang screen
Screen timeout set to 30 minutes. || Batas waktu layar diatur ke 30 menit. || Tamat masa skrin ditetapkan kepada 30 minit. || Naka-set sa 30 minuto ang screen timeout.
Touch boost || Boost sentuhan || Rangsangan sentuhan || Touch boost
Shorter long-press / multi-press timeouts (+ vendor touch game mode with root). || Waktu tekan-lama / multi-tekan lebih singkat (+ mode game sentuh vendor dengan root). || Tamat masa tekan lama / tekan berbilang lebih pendek (+ mod permainan sentuh vendor dengan root). || Mas maikling long-press / multi-press timeouts (+ vendor touch game mode gamit ang root).
Disable haptics || Matikan getaran haptik || Matikan haptik || I-disable ang haptics
Turns off system haptic feedback. || Mematikan umpan balik haptik sistem. || Mematikan maklum balas haptik sistem. || Ino-off ang system haptic feedback.
CPU performance governor || Governor CPU performa || Governor CPU prestasi || CPU performance governor
All CPU clusters on the 'performance' governor. || Semua cluster CPU memakai governor 'performance'. || Semua kluster CPU pada governor 'performance'. || Lahat ng CPU clusters sa 'performance' governor.
GPU max clock || Clock GPU maksimum || Jam GPU maksimum || GPU max clock
GPU devfreq governor to performance, Adreno clocks/bus forced on. || Governor devfreq GPU ke performance, clock/bus Adreno dipaksa aktif. || Governor devfreq GPU ke performance, jam/bas Adreno dipaksa hidup. || GPU devfreq governor sa performance, pilit na naka-on ang Adreno clocks/bus.
Top-app boost || Boost aplikasi teratas || Rangsangan aplikasi teratas || Top-app boost
Raises schedtune/uclamp boost for the foreground app. || Menaikkan boost schedtune/uclamp untuk aplikasi di depan. || Menaikkan rangsangan schedtune/uclamp untuk aplikasi latar depan. || Itinataas ang schedtune/uclamp boost para sa foreground app.
Big-core affinity || Afinitas core besar || Afiniti teras besar || Big-core affinity
Big-Core Affinity || Afinitas Core Besar || Afiniti Teras Besar || Big-Core Affinity
Pins the game's threads to the big/prime CPU cores. || Menempatkan thread game di core CPU besar/prime. || Menyematkan thread permainan pada teras CPU besar/prime. || Ini-pin ang threads ng laro sa big/prime CPU cores.
High process priority || Prioritas proses tinggi || Keutamaan proses tinggi || Mataas na process priority
High Priority || Prioritas Tinggi || Keutamaan Tinggi || Mataas na Priority
renice -10 and real-time I/O class for the game. || renice -10 dan kelas I/O real-time untuk game. || renice -10 dan kelas I/O masa nyata untuk permainan. || renice -10 at real-time I/O class para sa laro.
Deep RAM clean || Pembersihan RAM mendalam || Pembersihan RAM mendalam || Malalim na paglinis ng RAM
sync + drop page caches + compact memory before launch. || sync + buang page cache + padatkan memori sebelum mulai. || sync + buang cache halaman + padatkan memori sebelum mula. || sync + i-drop ang page caches + i-compact ang memory bago mag-launch.
I/O boost || Boost I/O || Rangsangan I/O || I/O boost
Larger read-ahead and no I/O stats on storage queues. || Read-ahead lebih besar dan tanpa statistik I/O di antrean penyimpanan. || Baca-awal lebih besar dan tiada statistik I/O pada baris gilir storan. || Mas malaking read-ahead at walang I/O stats sa storage queues.
Floating monitor || Monitor mengambang || Monitor terapung || Floating monitor
In-game overlay with FPS, CPU, GPU, temperature, battery and ping. || Overlay dalam game dengan FPS, CPU, GPU, suhu, baterai dan ping. || Tindanan dalam permainan dengan FPS, CPU, GPU, suhu, bateri dan ping. || In-game overlay na may FPS, CPU, GPU, temperatura, baterya at ping.
Lower texture detail through ANGLE (texture LOD offset). OpenGL ES games only. || Turunkan detail tekstur lewat ANGLE (texture LOD offset). Hanya game OpenGL ES. || Kurangkan perincian tekstur melalui ANGLE (texture LOD offset). Permainan OpenGL ES sahaja. || Babaan ang texture detail gamit ang ANGLE (texture LOD offset). OpenGL ES na laro lang.
Blocky texture edges (nearest filtering). || Tepi tekstur kotak (nearest filtering). || Tepi tekstur bersegi (nearest filtering). || Blocky na gilid ng texture (nearest filtering).
Near-to-far detail changes become stepped (nearest mip). || Perubahan detail dekat-ke-jauh jadi bertahap (nearest mip). || Perubahan perincian dekat-ke-jauh menjadi berperingkat (nearest mip). || Nagiging stepped ang detalye mula malapit hanggang malayo (nearest mip).
not found || tidak ditemukan || tidak dijumpai || hindi nakita
needs root || perlu root || perlu root || kailangan ng root
Android too old || Android terlalu lama || Android terlalu lama || Masyadong luma ang Android
{0} via ANGLE || {0} lewat ANGLE || {0} melalui ANGLE || {0} gamit ang ANGLE
{0} clusters || {0} cluster || {0} kluster || {0} clusters
no GPU nodes found || node GPU tidak ditemukan || nod GPU tidak dijumpai || walang nakitang GPU nodes
{0} nodes || {0} node || {0} nod || {0} nodes
kernel has no stune/uclamp || kernel tidak punya stune/uclamp || kernel tiada stune/uclamp || walang stune/uclamp ang kernel
applied when the game starts || diterapkan saat game dimulai || digunakan apabila permainan bermula || ina-apply pagsimula ng laro
global {0}% resolution || resolusi global {0}% || resolusi global {0}% || global {0}% resolution
"""

    private const val TOOLS = """
Select a game first || Pilih game dulu || Pilih permainan dahulu || Pumili muna ng laro
a few seconds || beberapa detik || beberapa saat || ilang segundo
Free: {0} || Kosong: {0} || Kosong: {0} || Libre: {0}
Measure again || Ukur lagi || Ukur semula || Sukatin ulit
Free storage || Penyimpanan kosong || Storan kosong || Libreng storage
Read compile state || Baca status kompilasi || Baca status kompil || Basahin ang compile state
Close the game || Tutup game || Tutup permainan || Isara ang laro
Closed || Ditutup || Ditutup || Nakasara
Compile with dex2oat ({0}) || Kompilasi dengan dex2oat ({0}) || Kompil dengan dex2oat ({0}) || I-compile gamit ang dex2oat ({0})
Failure || Gagal || Gagal || Nabigo
Error || Galat || Ralat || Error
Success || Berhasil || Berjaya || Tagumpay
Verify result || Verifikasi hasil || Sahkan keputusan || I-verify ang resulta
Compiler filter || Filter kompiler || Penapis pengkompil || Compiler filter
Compiled in {0} || Dikompilasi dalam {0} || Dikompil dalam {0} || Na-compile sa loob ng {0}
now {0} || sekarang {0} || kini {0} || ngayon {0}
Optimize game (AOT) || Optimalkan game (AOT) || Optimumkan permainan (AOT) || I-optimize ang laro (AOT)
Full ahead-of-time compile (dex2oat speed): faster loading and fewer stutters. Uses more storage. || Kompilasi penuh lebih awal (dex2oat speed): loading lebih cepat dan lebih jarang patah-patah. Memakai lebih banyak penyimpanan. || Kompil penuh lebih awal (dex2oat speed): muatan lebih pantas dan kurang tersekat. Menggunakan lebih banyak storan. || Full ahead-of-time compile (dex2oat speed): mas mabilis mag-load at mas kaunting stutter. Mas maraming storage ang gamit.
Full (speed) || Penuh (speed) || Penuh (speed) || Full (speed)
Balanced compile || Kompilasi seimbang || Kompil seimbang || Balanced compile
Compile only the code the game really uses (speed-profile). Good balance of speed and size. || Kompilasi hanya kode yang benar-benar dipakai game (speed-profile). Seimbang antara kecepatan dan ukuran. || Kompil hanya kod yang benar-benar digunakan permainan (speed-profile). Seimbang antara kelajuan dan saiz. || I-compile lang ang code na talagang ginagamit ng laro (speed-profile). Balanse ng bilis at laki.
Balanced || Seimbang || Seimbang || Balanced
Clear game cache || Hapus cache game || Kosongkan cache permainan || I-clear ang game cache
Deletes only the game's cache files. Your progress, login and data stay. || Hanya menghapus file cache game. Progres, login dan data tetap aman. || Memadam fail cache permainan sahaja. Kemajuan, log masuk dan data kekal. || Cache files lang ng laro ang binubura. Hindi nagagalaw ang progress, login at data mo.
Measure storage || Ukur penyimpanan || Ukur storan || Sukatin ang storage
Delete cache || Hapus cache || Padam cache || Burahin ang cache
Done || Selesai || Selesai || Tapos
Freed {0} in {1} || Membebaskan {0} dalam {1} || Membebaskan {0} dalam {1} || Nag-free ng {0} sa loob ng {1}
Game cache || Cache game || Cache permainan || Game cache
Trim all caches || Pangkas semua cache || Pangkas semua cache || I-trim ang lahat ng cache
Asks Android to free the cache of every app. || Meminta Android mengosongkan cache semua aplikasi. || Meminta Android mengosongkan cache setiap aplikasi. || Hinihiling sa Android na i-free ang cache ng bawat app.
Trim caches of all apps || Pangkas cache semua aplikasi || Pangkas cache semua aplikasi || I-trim ang cache ng lahat ng apps
All caches || Semua cache || Semua cache || Lahat ng cache
Clean RAM || Bersihkan RAM || Bersihkan RAM || Linisin ang RAM
Stops background apps (and drops kernel caches with root) to give the game more memory. || Menghentikan aplikasi latar (dan membuang cache kernel dengan root) agar game dapat memori lebih. || Menghentikan aplikasi latar belakang (dan membuang cache kernel dengan root) untuk memberi lebih memori kepada permainan. || Itinitigil ang background apps (at dina-drop ang kernel caches gamit ang root) para mas maraming memory ang laro.
Measure memory || Ukur memori || Ukur memori || Sukatin ang memory
Available: {0} || Tersedia: {0} || Tersedia: {0} || Available: {0}
Stop background apps || Hentikan aplikasi latar || Hentikan aplikasi latar belakang || Itigil ang background apps
Drop kernel caches || Buang cache kernel || Buang cache kernel || I-drop ang kernel caches
Skipped (needs root) || Dilewati (perlu root) || Dilangkau (perlu root) || Nilaktawan (kailangan ng root)
Available RAM || RAM tersedia || RAM tersedia || Available na RAM
+{0} RAM in {1} || +{0} RAM dalam {1} || +{0} RAM dalam {1} || +{0} RAM sa loob ng {1}
Storage TRIM || TRIM Penyimpanan || TRIM Storan || Storage TRIM
Request TRIM || Minta TRIM || Minta TRIM || Mag-request ng TRIM
Requested || Diminta || Diminta || Na-request
Run idle maintenance || Jalankan perawatan idle || Jalankan penyelenggaraan melahu || Patakbuhin ang idle maintenance
Started || Dimulai || Dimulakan || Nagsimula
Not available || Tidak tersedia || Tidak tersedia || Hindi available
TRIM requested in {0} || TRIM diminta dalam {0} || TRIM diminta dalam {0} || Na-request ang TRIM sa loob ng {0}
finishing in background || selesai di latar belakang || selesai di latar belakang || tinatapos sa background
Force stop game || Paksa berhenti game || Paksa henti permainan || Force stop ang laro
Kills the selected game completely. || Menghentikan game yang dipilih sepenuhnya. || Menamatkan permainan yang dipilih sepenuhnya. || Tuluyang pinapatay ang napiling laro.
Game || Game || Permainan || Laro
Check process || Cek proses || Semak proses || Suriin ang process
Running (pid {0}) || Berjalan (pid {0}) || Berjalan (pid {0}) || Tumatakbo (pid {0})
Not running || Tidak berjalan || Tidak berjalan || Hindi tumatakbo
Force stop || Paksa berhenti || Paksa henti || Force stop
Verify || Verifikasi || Sahkan || I-verify
Still running || Masih berjalan || Masih berjalan || Tumatakbo pa
Process || Proses || Proses || Process
Stopped || Dihentikan || Dihentikan || Nahinto
Game stopped in {0} || Game dihentikan dalam {0} || Permainan dihentikan dalam {0} || Nahinto ang laro sa loob ng {0}
Stop game || Hentikan game || Hentikan permainan || Itigil ang laro
Reset battery stats || Reset statistik baterai || Tetap semula statistik bateri || I-reset ang battery stats
Clears Android's battery usage history so you can measure a game's drain from zero. It does not make the battery healthier or faster. || Menghapus riwayat pemakaian baterai Android agar kamu bisa mengukur konsumsi game dari nol. Ini tidak membuat baterai lebih sehat atau cepat. || Mengosongkan sejarah penggunaan bateri Android supaya anda boleh mengukur penggunaan permainan dari kosong. Ia tidak menjadikan bateri lebih sihat atau pantas. || Binubura ang battery usage history ng Android para masukat mo ang konsumo ng laro mula sa zero. Hindi nito pinapalusog o pinapabilis ang baterya.
Reset battery history || Reset riwayat baterai || Tetap semula sejarah bateri || I-reset ang battery history
Battery stats reset in {0} || Statistik baterai direset dalam {0} || Statistik bateri ditetapkan semula dalam {0} || Na-reset ang battery stats sa loob ng {0}
Battery stats || Statistik baterai || Statistik bateri || Battery stats
Failed: {0} || Gagal: {0} || Gagal: {0} || Nabigo: {0}
Not run || Belum dijalankan || Belum dijalankan || Hindi pa napapatakbo
Fully compiled (fastest) || Terkompilasi penuh (tercepat) || Dikompil penuh (terpantas) || Fully compiled (pinakamabilis)
Balanced — hot code compiled || Seimbang — kode utama terkompilasi || Seimbang — kod utama dikompil || Balanced — naka-compile ang hot code
Android default (not compiled) || Default Android (tidak dikompilasi) || Lalai Android (tidak dikompil) || Android default (hindi naka-compile)
Compile error || Galat kompilasi || Ralat kompil || Compile error
None selected || Belum dipilih || Tiada dipilih || Walang napili
Last compile reason || Alasan kompilasi terakhir || Sebab kompil terakhir || Huling dahilan ng compile
Android did not answer || Android tidak menjawab || Android tidak menjawab || Hindi sumagot ang Android
No dexopt info found || Info dexopt tidak ditemukan || Maklumat dexopt tidak dijumpai || Walang nakitang dexopt info
Compiled manually (by a tool) || Dikompilasi manual (oleh alat) || Dikompil secara manual (oleh alat) || Manual na na-compile (gamit ang tool)
Compiled when installed || Dikompilasi saat dipasang || Dikompil semasa dipasang || Na-compile nang i-install
Android background optimisation || Optimasi latar Android || Pengoptimuman latar Android || Background optimization ng Android
System update / first boot || Pembaruan sistem / boot pertama || Kemas kini sistem / but pertama || System update / unang boot
Preinstalled app || Aplikasi bawaan || Aplikasi prapasang || Preinstalled na app
Internal storage || Penyimpanan internal || Storan dalaman || Internal storage
Game process || Proses game || Proses permainan || Game process
Could not read || Tidak bisa dibaca || Tidak dapat dibaca || Hindi mabasa
Internal + external cache || Cache internal + eksternal || Cache dalaman + luaran || Internal + external cache
Estimate (Android disk stats) || Perkiraan (statistik disk Android) || Anggaran (statistik cakera Android) || Tantya (Android disk stats)
Not in memory || Tidak di memori || Tiada dalam memori || Wala sa memory
Resolution || Resolusi || Resolusi || Resolution
Density || Kerapatan || Ketumpatan || Density
Last maintenance || Perawatan terakhir || Penyelenggaraan terakhir || Huling maintenance
Battery history || Riwayat baterai || Sejarah bateri || Battery history
Changed || Diubah || Diubah || Binago
Reset to default restores {0} || Reset ke default memulihkan {0} || Tetapkan semula ke lalai memulihkan {0} || Ibabalik ng Reset to default ang {0}
Idle maintenance / TRIM || Perawatan idle / TRIM || Penyelenggaraan melahu / TRIM || Idle maintenance / TRIM
{0}% used || {0}% terpakai || {0}% digunakan || {0}% nagamit
Usage history buffer || Buffer riwayat pemakaian || Penimbal sejarah penggunaan || Usage history buffer
Game compile || Kompilasi game || Kompil permainan || Game compile
Compile the game ahead of time with dex2oat. Full = fastest, Balanced = only the code the game uses. Tuning › Reset to default returns it to Android's default. || Kompilasi game lebih awal dengan dex2oat. Penuh = tercepat, Seimbang = hanya kode yang dipakai game. Penyetelan › Reset ke default mengembalikannya ke default Android. || Kompil permainan lebih awal dengan dex2oat. Penuh = terpantas, Seimbang = hanya kod yang digunakan permainan. Penalaan › Tetapkan semula ke lalai mengembalikannya ke lalai Android. || I-compile nang maaga ang laro gamit ang dex2oat. Full = pinakamabilis, Balanced = code lang na ginagamit ng laro. Ibinabalik ito ng Tuning › Reset to default sa default ng Android.
Cleaner || Pembersih || Pembersih || Cleaner
Free storage and memory before you play: the game's cache, every app's cache, background apps, or stop the game completely. || Kosongkan penyimpanan dan memori sebelum bermain: cache game, cache semua aplikasi, aplikasi latar, atau hentikan game sepenuhnya. || Kosongkan storan dan memori sebelum bermain: cache permainan, cache setiap aplikasi, aplikasi latar belakang, atau hentikan permainan sepenuhnya. || Mag-free ng storage at memory bago maglaro: cache ng laro, cache ng bawat app, background apps, o tuluyang itigil ang laro.
System maintenance || Perawatan sistem || Penyelenggaraan sistem || System maintenance
Maintenance, not a boost: keep storage fast (TRIM) or restart battery usage measurement. A changed resolution/density is restored by Tuning › Reset to default. || Perawatan, bukan boost: menjaga penyimpanan tetap cepat (TRIM) atau memulai ulang pengukuran pemakaian baterai. Resolusi/density yang diubah dipulihkan lewat Penyetelan › Reset ke default. || Penyelenggaraan, bukan rangsangan: kekalkan storan pantas (TRIM) atau mulakan semula pengukuran penggunaan bateri. Resolusi/ketumpatan yang diubah dipulihkan melalui Penalaan › Tetapkan semula ke lalai. || Maintenance, hindi boost: panatilihing mabilis ang storage (TRIM) o i-restart ang pagsukat ng battery usage. Ibinabalik ng Tuning › Reset to default ang binagong resolution/density.
Settings reset || Pengaturan direset || Tetapan ditetapkan semula || Na-reset ang settings
system restore failed: {0} || pemulihan sistem gagal: {0} || pemulihan sistem gagal: {0} || nabigo ang system restore: {0}
no core, system not touched || tanpa core, sistem tidak diubah || tiada core, sistem tidak disentuh || walang core, hindi ginalaw ang system
All features reset to default || Semua fitur direset ke default || Semua ciri ditetapkan semula ke lalai || Na-reset sa default ang lahat ng features
Light Texture reset to original || Tekstur Ringan dikembalikan ke asli || Tekstur Ringan dikembalikan ke asal || Ibinalik sa orihinal ang Light Texture
Lite Mode reset to original || Mode Ringan dikembalikan ke asli || Mod Ringan dikembalikan ke asal || Ibinalik sa orihinal ang Lite Mode
"""

    private const val SERVICES = """
Connecting… || Menghubungkan… || Menyambung… || Kumokonekta…
Not connected. Enable Wireless debugging and pair first. || Tidak terhubung. Aktifkan Debugging nirkabel dan pairing dulu. || Tidak disambung. Hidupkan Penyahpepijatan wayarles dan gandingkan dahulu. || Hindi nakakonekta. I-on ang Wireless debugging at mag-pair muna.
Disconnected || Terputus || Terputus || Nadiskonekta
No core permission available (Shizuku, Root or LibADB) || Tidak ada izin core (Shizuku, Root atau LibADB) || Tiada kebenaran core (Shizuku, Root atau LibADB) || Walang available na core permission (Shizuku, Root o LibADB)
Open Developer options › Wireless debugging › Pair device with pairing code || Buka Opsi pengembang › Debugging nirkabel › Sambungkan perangkat dengan kode penyambungan || Buka Pilihan pembangun › Penyahpepijatan wayarles › Gandingkan peranti dengan kod gandingan || Buksan ang Developer options › Wireless debugging › Pair device with pairing code
Pairing service found on port {0} — enter the code in the notification || Layanan pairing ditemukan di port {0} — masukkan kode di notifikasi || Perkhidmatan gandingan dijumpai pada port {0} — masukkan kod dalam pemberitahuan || Nakita ang pairing service sa port {0} — ilagay ang code sa notification
Pairing service found (port {0}) || Layanan pairing ditemukan (port {0}) || Perkhidmatan gandingan dijumpai (port {0}) || Nakita ang pairing service (port {0})
Tap ENTER CODE and type the 6-digit pairing code || Ketuk MASUKKAN KODE dan ketik kode pairing 6 digit || Ketik MASUKKAN KOD dan taip kod gandingan 6 digit || I-tap ang ILAGAY ANG CODE at i-type ang 6-digit na pairing code
Pairing service not found || Layanan pairing tidak ditemukan || Perkhidmatan gandingan tidak dijumpai || Hindi nakita ang pairing service
Wireless debugging must be on and the pairing dialog open. || Debugging nirkabel harus aktif dan dialog pairing terbuka. || Penyahpepijatan wayarles mesti hidup dan dialog gandingan dibuka. || Dapat naka-on ang Wireless debugging at bukas ang pairing dialog.
Pairing… || Memasangkan… || Menggandingkan… || Nagpa-pair…
Wrong code? || Kode salah? || Kod salah? || Maling code?
Paired ✔ Connecting… || Berhasil pairing ✔ Menghubungkan… || Berjaya digandingkan ✔ Menyambung… || Na-pair ✔ Kumokonekta…
LibADB connected ✔ || LibADB terhubung ✔ || LibADB disambung ✔ || Nakakonekta ang LibADB ✔
Paired, but not connected || Sudah pairing, tapi belum terhubung || Sudah digandingkan, tetapi tidak disambung || Na-pair, pero hindi nakakonekta
Return to Game Space and tap Connect. || Kembali ke Game Space dan ketuk Hubungkan. || Kembali ke Game Space dan ketik Sambung. || Bumalik sa Game Space at i-tap ang Ikonekta.
Paired. Tap Connect. || Sudah pairing. Ketuk Hubungkan. || Sudah digandingkan. Ketik Sambung. || Na-pair. I-tap ang Ikonekta.
Pairing code || Kode pairing || Kod gandingan || Pairing code
ENTER CODE || MASUKKAN KODE || MASUKKAN KOD || ILAGAY ANG CODE
Restoring || Memulihkan || Memulihkan || Ibinabalik
Disabled || Dimatikan || Dimatikan || Naka-disable
All features turned off and settings restored. || Semua fitur dimatikan dan pengaturan dipulihkan. || Semua ciri dimatikan dan tetapan dipulihkan. || Na-off ang lahat ng features at naibalik ang settings.
All features reset and the game was closed. || Semua fitur direset dan game ditutup. || Semua ciri ditetapkan semula dan permainan ditutup. || Na-reset ang lahat ng features at naisara ang laro.
No core permission (Shizuku / Root / LibADB) is available. || Tidak ada izin core (Shizuku / Root / LibADB). || Tiada kebenaran core (Shizuku / Root / LibADB). || Walang available na core permission (Shizuku / Root / LibADB).
Game Space turned every feature off and restored your settings. || Game Space mematikan semua fitur dan memulihkan pengaturanmu. || Game Space mematikan setiap ciri dan memulihkan tetapan anda. || In-off ng Game Space ang bawat feature at ibinalik ang settings mo.
Game in background || Game di latar belakang || Permainan di latar belakang || Nasa background ang laro
Features disabled after 30s in the background. || Fitur dimatikan setelah 30 detik di latar belakang. || Ciri dimatikan selepas 30s di latar belakang. || Na-disable ang features pagkalipas ng 30s sa background.
Active game session || Sesi game aktif || Sesi permainan aktif || Aktibong game session
Shows which Game Space features are active || Menampilkan fitur Game Space yang aktif || Menunjukkan ciri Game Space yang aktif || Ipinapakita kung aling Game Space features ang aktibo
Session alerts || Peringatan sesi || Amaran sesi || Mga alerto ng session
Wireless debugging pairing || Pairing debugging nirkabel || Gandingan penyahpepijatan wayarles || Wireless debugging pairing
Activating selected features… || Mengaktifkan fitur terpilih… || Mengaktifkan ciri yang dipilih… || Ina-activate ang mga napiling features…
Game Space active || Game Space aktif || Game Space aktif || Aktibo ang Game Space
RESTORE resets all and closes the game || PULIHKAN mereset semua dan menutup game || PULIHKAN menetapkan semula semua dan menutup permainan || Nire-reset ng I-RESTORE ang lahat at isinasara ang laro
No features selected || Belum ada fitur dipilih || Tiada ciri dipilih || Walang napiling features
Waiting for your root manager… || Menunggu root manager kamu… || Menunggu pengurus root anda… || Hinihintay ang root manager mo…
libadb.so not bundled in this build || libadb.so tidak disertakan di build ini || libadb.so tidak disertakan dalam binaan ini || Walang libadb.so sa build na ito
ANGLE not found in /system. It may still work if your ROM ships ANGLE as an app; OpenGL ES games only. || ANGLE tidak ditemukan di /system. Mungkin tetap berfungsi jika ROM kamu menyertakan ANGLE sebagai aplikasi; hanya game OpenGL ES. || ANGLE tidak dijumpai dalam /system. Ia mungkin masih berfungsi jika ROM anda menyertakan ANGLE sebagai aplikasi; permainan OpenGL ES sahaja. || Walang ANGLE sa /system. Baka gumana pa rin kung may ANGLE app ang ROM mo; OpenGL ES na laro lang.
{0} stamina || {0} stamina || {0} stamina || {0} stamina
+{0} stamina || +{0} stamina || +{0} stamina || +{0} stamina
Ad closed early, no reward || Iklan ditutup terlalu cepat, tanpa hadiah || Iklan ditutup terlalu awal, tiada ganjaran || Maagang isinara ang ad, walang reward
Needs Root (su) or Shizuku in root mode. || Perlu Root (su) atau Shizuku dalam mode root. || Perlu Root (su) atau Shizuku dalam mod root. || Kailangan ng Root (su) o Shizuku sa root mode.
Global || Global || Global || Global
Updatable || Bisa diperbarui || Boleh dikemas kini || Updatable
Renders the game below native resolution for higher FPS and less heat (Android 13+ downscale, global resolution on older Android). || Merender game di bawah resolusi asli untuk FPS lebih tinggi dan lebih dingin (downscale Android 13+, resolusi global di Android lama). || Merender permainan di bawah resolusi asli untuk FPS lebih tinggi dan kurang panas (penskalaan Android 13+, resolusi global pada Android lama). || Nire-render ang laro sa ilalim ng native resolution para sa mas mataas na FPS at mas kaunting init (Android 13+ downscale, global resolution sa lumang Android).
The game is closed while it compiles. || Game ditutup selama proses kompilasi. || Permainan ditutup semasa dikompil. || Isinasara ang laro habang nagko-compile.
Filter: {0} || Filter: {0} || Penapis: {0} || Filter: {0}
Tells the storage chip which blocks are free so loading and saving stay fast. Android does it by itself about once a day while charging; run it after deleting or updating big games. || Memberi tahu chip penyimpanan blok mana yang kosong agar loading dan penyimpanan tetap cepat. Android melakukannya sendiri sekitar sekali sehari saat mengisi daya; jalankan setelah menghapus atau memperbarui game besar. || Memberitahu cip storan blok mana yang kosong supaya muatan dan simpanan kekal pantas. Android melakukannya sendiri lebih kurang sekali sehari semasa mengecas; jalankan selepas memadam atau mengemas kini permainan besar. || Sinasabi sa storage chip kung aling blocks ang libre para manatiling mabilis ang pag-load at pag-save. Kusa itong ginagawa ng Android mga isang beses kada araw habang nagcha-charge; patakbuhin ito pagkatapos magbura o mag-update ng malalaking laro.
Unrecognised state || Status tidak dikenali || Status tidak dikenali || Hindi kilalang state
Memory free for apps || Memori kosong untuk aplikasi || Memori kosong untuk aplikasi || Libreng memory para sa apps
Package Names || Nama Paket || Nama Pakej || Mga Package Name
Cache Sizes || Ukuran Cache || Saiz Cache || Laki ng Cache
Status || Status || Status || Status
Searching for pairing service… || Mencari layanan pairing… || Mencari perkhidmatan gandingan… || Hinahanap ang pairing service…
Looking for the Wireless debugging port || Mencari port Debugging nirkabel || Mencari port Penyahpepijatan wayarles || Hinahanap ang Wireless debugging port
Port {0} || Port {0} || Port {0} || Port {0}
Game closed || Game ditutup || Permainan ditutup || Isinara ang laro
Monitor || Monitor || Monitor || Monitor
10 s – 3 min || 10 dtk – 3 mnt || 10 saat – 3 min || 10 seg – 3 min
5 s – 1 min || 5 dtk – 1 mnt || 5 saat – 1 min || 5 seg – 1 min
LIVE || LIVE || LANGSUNG || LIVE
Changes apply to the running game right away || Perubahan langsung diterapkan ke game yang sedang berjalan || Perubahan terus digunakan pada permainan yang sedang berjalan || Agad na ina-apply ang mga pagbabago sa tumatakbong laro
{0} features on || {0} fitur aktif || {0} ciri hidup || {0} feature ang naka-on
saved for this game, applied when you press PLAY || tersimpan untuk game ini, diterapkan saat kamu menekan MAIN || disimpan untuk permainan ini, digunakan apabila anda menekan MAIN || naka-save para sa larong ito, ina-apply pag pinindot mo ang LARO
Quick tools || Alat cepat || Alatan pantas || Mga mabilis na tool
Ping test || Tes ping || Ujian ping || Ping test
Measures latency to public DNS servers. Lower is better for online games. || Mengukur latensi ke server DNS publik. Makin rendah makin bagus untuk game online. || Mengukur kependaman ke pelayan DNS awam. Lebih rendah lebih baik untuk permainan dalam talian. || Sinusukat ang latency papunta sa mga public DNS server. Mas mababa, mas maganda para sa online games.
Testing… {0}/{1} || Menguji… {0}/{1} || Menguji… {0}/{1} || Sinusubok… {0}/{1}
Fastest: {0} || Tercepat: {0} || Terpantas: {0} || Pinakamabilis: {0}
Use it in Tuning › Fast Private DNS. || Pakai di Penyetelan › DNS Pribadi cepat. || Gunakan dalam Penalaan › DNS Peribadi pantas. || Gamitin ito sa Tuning › Mabilis na Private DNS.
No server answered. Check your connection. || Tidak ada server yang menjawab. Periksa koneksimu. || Tiada pelayan menjawab. Semak sambungan anda. || Walang sumagot na server. Tingnan ang koneksyon mo.
TESTING || MENGUJI || MENGUJI || SINUSUBOK
TEST AGAIN || TES LAGI || UJI SEMULA || SUBUKAN ULIT
TEST PING || TES PING || UJI PING || I-TEST ANG PING
FASTEST || TERCEPAT || TERPANTAS || PINAKAMABILIS
jitter {0} ms || jitter {0} ms || jitter {0} ms || jitter {0} ms
loss {0}% || hilang {0}% || hilang {0}% || loss {0}%
Offline || Offline || Luar talian || Offline
Mobile data || Data seluler || Data mudah alih || Mobile data
Online || Online || Dalam talian || Online
Resolution changer || Pengubah resolusi || Penukar resolusi || Resolution changer
Lower the whole screen resolution for more FPS and less heat. || Turunkan resolusi seluruh layar untuk FPS lebih tinggi dan suhu lebih rendah. || Rendahkan resolusi seluruh skrin untuk FPS lebih tinggi dan kurang panas. || Babaan ang resolution ng buong screen para sa mas mataas na FPS at mas kaunting init.
Native: {0} || Asli: {0} || Asli: {0} || Native: {0}
CHANGED {0}% || DIUBAH {0}% || DIUBAH {0}% || BINAGO {0}%
NATIVE || ASLI || ASLI || NATIVE
Every change is a 10 s test: it reverts by itself unless you press KEEP. || Setiap perubahan diuji 10 detik: kembali otomatis kecuali kamu menekan SIMPAN. || Setiap perubahan diuji 10 saat: ia kembali sendiri melainkan anda menekan KEKALKAN. || Bawat pagbabago ay 10 s na test: kusa itong babalik maliban kung pindutin mo ang PANATILIHIN.
RESET || RESET || TETAP SEMULA || I-RESET
APPLY || TERAPKAN || GUNAKAN || I-APPLY
Keep this resolution? || Simpan resolusi ini? || Kekalkan resolusi ini? || Panatilihin ang resolution na ito?
Testing {0} || Menguji {0} || Menguji {0} || Sinusubok ang {0}
Reverting in {0} s || Kembali dalam {0} dtk || Kembali dalam {0} saat || Babalik sa loob ng {0} s
If the screen looks wrong, wait: it goes back by itself. || Jika layar terlihat aneh, tunggu saja: akan kembali sendiri. || Jika skrin kelihatan pelik, tunggu: ia akan kembali sendiri. || Kung mukhang mali ang screen, maghintay lang: kusa itong babalik.
REVERT || KEMBALIKAN || KEMBALIKAN || IBALIK
KEEP || SIMPAN || KEKALKAN || PANATILIHIN
Resolution saved || Resolusi disimpan || Resolusi disimpan || Na-save ang resolution
Restored the previous resolution || Resolusi sebelumnya dipulihkan || Resolusi sebelumnya dipulihkan || Naibalik ang dating resolution
Native resolution restored || Resolusi asli dipulihkan || Resolusi asli dipulihkan || Naibalik ang native resolution
Could not read the screen size || Tidak bisa membaca ukuran layar || Tidak dapat membaca saiz skrin || Hindi mabasa ang laki ng screen
Mobile data boost || Boost data seluler || Rangsangan data mudah alih || Mobile data boost
Keeps mobile data (4G/5G) ready as a backup link so a weak Wi-Fi does not drop the game. || Menjaga data seluler (4G/5G) tetap siap sebagai cadangan agar Wi-Fi lemah tidak memutus game. || Mengekalkan data mudah alih (4G/5G) sedia sebagai talian sandaran supaya Wi-Fi lemah tidak memutuskan permainan. || Pinapanatiling handa ang mobile data (4G/5G) bilang backup para hindi maputol ang laro kapag mahina ang Wi-Fi.
Privacy policy || Kebijakan privasi || Dasar privasi || Privacy policy
How NOX - Game Space handles your data || Cara NOX - Game Space menangani datamu || Cara NOX - Game Space mengendalikan data anda || Paano hinahawakan ng NOX - Game Space ang data mo
COPY || SALIN || SALIN || KOPYAHIN
Copied || Disalin || Disalin || Nakopya
Google Play || Google Play || Google Play || Google Play
App update || Pembaruan aplikasi || Kemas kini aplikasi || Update ng app
Check Google Play for a newer version || Cek versi terbaru di Google Play || Semak versi baharu di Google Play || Tingnan sa Google Play kung may bagong bersyon
Checking for updates… || Memeriksa pembaruan… || Menyemak kemas kini… || Tinitingnan kung may update…
Up to date || Sudah versi terbaru || Sudah versi terkini || Pinakabagong bersyon na
Update available || Pembaruan tersedia || Kemas kini tersedia || May update
build {0} || build {0} || binaan {0} || build {0}
Downloading update… {0}% || Mengunduh pembaruan… {0}% || Memuat turun kemas kini… {0}% || Dina-download ang update… {0}%
Downloading update || Mengunduh pembaruan || Memuat turun kemas kini || Dina-download ang update
Update downloaded || Pembaruan sudah diunduh || Kemas kini sudah dimuat turun || Na-download na ang update
restart to install || mulai ulang untuk memasang || mulakan semula untuk memasang || i-restart para ma-install
Couldn't check for updates || Gagal memeriksa pembaruan || Gagal menyemak kemas kini || Hindi matingnan ang update
CHECK || CEK || SEMAK || TINGNAN
CHECKING || MEMERIKSA || MENYEMAK || TINITINGNAN
UPDATE || PERBARUI || KEMAS KINI || I-UPDATE
RESTART || MULAI ULANG || MULA SEMULA || I-RESTART
RATE || BERI RATING || BERI PENILAIAN || I-RATE
Rate NOX - Game Space || Beri rating NOX - Game Space || Nilai NOX - Game Space || I-rate ang NOX - Game Space
Enjoying the app? Leave a quick rating || Suka aplikasinya? Beri rating singkat || Suka aplikasi ini? Beri penilaian ringkas || Nagustuhan mo ba ang app? Mag-iwan ng mabilis na rating
Review on Google Play || Ulas di Google Play || Ulasan di Google Play || Mag-review sa Google Play
Open the store page to write a review or update manually || Buka halaman toko untuk menulis ulasan atau memperbarui manual || Buka halaman gedung untuk menulis ulasan atau kemas kini secara manual || Buksan ang store page para mag-review o mag-update nang mano-mano
Update ready || Pembaruan siap || Kemas kini sedia || Handa na ang update
Restart to finish installing || Mulai ulang untuk menyelesaikan pemasangan || Mulakan semula untuk selesaikan pemasangan || I-restart para matapos ang pag-install
A new version (build {0}) is ready on Google Play || Versi baru (build {0}) sudah ada di Google Play || Versi baharu (binaan {0}) sudah ada di Google Play || May bagong bersyon (build {0}) na sa Google Play
Could not start the update, opening Google Play || Tidak bisa memulai pembaruan, membuka Google Play || Tidak dapat memulakan kemas kini, membuka Google Play || Hindi masimulan ang update, binubuksan ang Google Play
Thank you for rating NOX - Game Space! || Terima kasih sudah memberi rating NOX - Game Space! || Terima kasih kerana menilai NOX - Game Space! || Salamat sa pag-rate sa NOX - Game Space!
"""

    private const val EXTRAS = """
Heat guard || Pelindung suhu || Pelindung suhu || Heat guard
Warns you and holds the screen at 60 Hz when the battery reaches 43°C, lifts Thermal limit unlock, and restores both at 40°C. || Memberi peringatan dan menahan layar di 60 Hz saat baterai mencapai 43°C, membatalkan Buka batas termal, lalu memulihkan keduanya di 40°C. || Memberi amaran dan menahan skrin pada 60 Hz apabila bateri mencapai 43°C, membatalkan Buka had terma, dan memulihkan kedua-duanya pada 40°C. || Nagbababala at pinapanatili ang screen sa 60 Hz kapag umabot sa 43°C ang baterya, inaalis ang Thermal limit unlock, at ibinabalik ang dalawa sa 40°C.
Block background data || Blokir data latar || Sekat data latar || I-block ang background data
Other apps cannot use mobile data in the background while you play (also metered Wi-Fi). Keyboards, music and VPN keep working. || Aplikasi lain tidak bisa memakai data seluler di latar belakang saat kamu bermain (juga Wi-Fi terukur). Keyboard, musik dan VPN tetap jalan. || Aplikasi lain tidak boleh menggunakan data mudah alih di latar belakang semasa anda bermain (juga Wi-Fi bermeter). Papan kekunci, muzik dan VPN tetap berfungsi. || Hindi magagamit ng ibang apps ang mobile data sa background habang naglalaro ka (pati metered Wi-Fi). Gumagana pa rin ang keyboard, musika at VPN.
{0} apps || {0} aplikasi || {0} aplikasi || {0} apps
no other apps || tidak ada aplikasi lain || tiada aplikasi lain || walang ibang apps
could not list apps || tidak bisa membaca daftar aplikasi || tidak dapat membaca senarai aplikasi || hindi mabasa ang listahan ng apps
Heat guard: cooling down at 60 Hz || Pelindung suhu: mendinginkan di 60 Hz || Pelindung suhu: menyejukkan pada 60 Hz || Heat guard: nagpapalamig sa 60 Hz
Session report • {0} || Laporan sesi • {0} || Laporan sesi • {0} || Ulat ng session • {0}
Played: {0} || Dimainkan: {0} || Dimainkan: {0} || Nilaro: {0}
Average FPS: {0} || FPS rata-rata: {0} || Purata FPS: {0} || Average FPS: {0}
Max battery temp: {0}°C || Suhu baterai maks: {0}°C || Suhu bateri maks: {0}°C || Max na temp ng baterya: {0}°C
Battery: {0}% → {1}% (charging) || Baterai: {0}% → {1}% (mengisi daya) || Bateri: {0}% → {1}% (mengecas) || Baterya: {0}% → {1}% (nagcha-charge)
Battery: {0}% → {1}% || Baterai: {0}% → {1}% || Bateri: {0}% → {1}% || Baterya: {0}% → {1}%
Average ping: {0} ms || Ping rata-rata: {0} ms || Purata ping: {0} ms || Average ping: {0} ms
Data used: {0} || Data terpakai: {0} || Data digunakan: {0} || Nagamit na data: {0}
Heat guard cooled the phone {0}× || Pelindung suhu mendinginkan HP {0}× || Pelindung suhu menyejukkan telefon {0}× || Pinalamig ng Heat guard ang phone nang {0}×
Phone is hot • {0}°C || HP panas • {0}°C || Telefon panas • {0}°C || Mainit ang phone • {0}°C
Heat guard set the screen to 60 Hz to cool {0} down. It goes back at 40°C. || Pelindung suhu menurunkan layar ke 60 Hz agar {0} lebih dingin. Kembali normal di 40°C. || Pelindung suhu menetapkan skrin ke 60 Hz untuk menyejukkan {0}. Kembali normal pada 40°C. || Ibinaba ng Heat guard ang screen sa 60 Hz para lumamig ang {0}. Babalik ito sa 40°C.
Press USE to make it the Private DNS of your games. || Tekan PAKAI untuk menjadikannya Private DNS game kamu. || Tekan GUNA untuk menjadikannya Private DNS permainan anda. || Pindutin ang GAMITIN para gawin itong Private DNS ng mga laro mo.
USE || PAKAI || GUNA || GAMITIN
Use fastest DNS || Pakai DNS tercepat || Guna DNS terpantas || Gamitin ang pinakamabilis na DNS
{0} becomes the Private DNS while you play the games you pick. || {0} menjadi Private DNS saat kamu memainkan game yang dipilih. || {0} menjadi Private DNS semasa anda bermain permainan yang dipilih. || Magiging Private DNS ang {0} habang nilalaro mo ang mga larong pinili mo.
{0}/{1} selected || {0}/{1} dipilih || {0}/{1} dipilih || {0}/{1} ang napili
NONE || TIDAK ADA || TIADA || WALA
ALL GAMES || SEMUA GAME || SEMUA PERMAINAN || LAHAT NG LARO
Now: {0} || Sekarang: {0} || Sekarang: {0} || Ngayon: {0}
Fast Private DNS set for {0} games || Fast Private DNS dipasang untuk {0} game || Fast Private DNS ditetapkan untuk {0} permainan || Naitakda ang Fast Private DNS sa {0} laro
Session report || Laporan sesi || Laporan sesi || Ulat ng session
Play a game from Game Space and its report shows up here: FPS, temperature, battery and data used. || Mainkan game dari Game Space dan laporannya muncul di sini: FPS, suhu, baterai dan data terpakai. || Mainkan permainan dari Game Space dan laporannya dipaparkan di sini: FPS, suhu, bateri dan data digunakan. || Maglaro mula sa Game Space at lalabas dito ang ulat: FPS, temperatura, baterya at nagamit na data.
HEAT ×{0} || PANAS ×{0} || PANAS ×{0} || INIT ×{0}
{0} sessions saved on this phone || {0} sesi tersimpan di HP ini || {0} sesi disimpan dalam telefon ini || {0} session ang naka-save sa phone na ito
HISTORY || RIWAYAT || SEJARAH || KASAYSAYAN
Avg FPS || FPS rata-rata || Purata FPS || Avg FPS
Max temp || Suhu maks || Suhu maks || Max na temp
Ping || Ping || Ping || Ping
Data used || Data terpakai || Data digunakan || Nagamit na data
Time || Waktu || Masa || Oras
Session history || Riwayat sesi || Sejarah sesi || Kasaysayan ng session
Sessions || Sesi || Sesi || Mga session
Total time || Total waktu || Jumlah masa || Kabuuang oras
Total data || Total data || Jumlah data || Kabuuang data
{0} FPS || {0} FPS || {0} FPS || {0} FPS
— = Android did not allow reading data usage. Grant usage access to Game Space. || — = Android tidak mengizinkan membaca pemakaian data. Berikan akses penggunaan ke Game Space. || — = Android tidak membenarkan membaca penggunaan data. Berikan akses penggunaan kepada Game Space. || — = Hindi pinayagan ng Android na basahin ang paggamit ng data. Bigyan ng usage access ang Game Space.
CLEAR ALL || HAPUS SEMUA || PADAM SEMUA || BURAHIN LAHAT
Color check || Cek warna || Semakan warna || Color check
See which screen color controls work on this phone || Lihat kontrol warna layar mana yang berfungsi di HP ini || Lihat kawalan warna skrin mana yang berfungsi pada telefon ini || Tingnan kung aling kontrol ng kulay ng screen ang gumagana sa phone na ito
Tests which ways of changing the screen colors this phone allows. Only neutral values are sent, so the screen does not change. || Menguji cara mengubah warna layar yang diizinkan HP ini. Hanya nilai netral yang dikirim, jadi layar tidak berubah. || Menguji cara menukar warna skrin yang dibenarkan telefon ini. Hanya nilai neutral dihantar, jadi skrin tidak berubah. || Sinusubok kung aling paraan ng pagpapalit ng kulay ng screen ang pinapayagan ng phone na ito. Neutral na value lang ang ipinapadala, kaya hindi nagbabago ang screen.
Color matrix (full grading) || Matriks warna (grading penuh) || Matriks warna (grading penuh) || Color matrix (buong grading)
Not tested while a game session runs || Tidak diuji saat sesi game berjalan || Tidak diuji semasa sesi permainan berjalan || Hindi sinubok habang may tumatakbong game session
Blocked by Android on this phone || Diblokir Android di HP ini || Disekat oleh Android pada telefon ini || Hinarang ng Android sa phone na ito
Saturation || Saturasi || Ketepuan || Saturation
Available || Tersedia || Tersedia || Available
the screen decides which modes it shows || layar yang menentukan mode yang tampil || skrin yang menentukan mod yang dipaparkan || ang screen ang nagpapasya kung aling mode ang ipapakita
Night light (warm screen) || Night light (layar hangat) || Night light (skrin hangat) || Night light (mainit na screen)
Not found on this phone || Tidak ditemukan di HP ini || Tidak dijumpai pada telefon ini || Hindi nakita sa phone na ito
Phone color settings || Pengaturan warna HP || Tetapan warna telefon || Mga setting ng kulay ng phone
{0} found || {0} ditemukan || {0} dijumpai || {0} ang nakita
in Copy details || ada di Copy details || dalam Copy details || nasa Copy details
None found || Tidak ada || Tiada || Wala
Full color grading works: open the COLOR tab in the in-game floating panel. || Grading warna penuh berfungsi: buka tab COLOR di floating panel dalam game. || Grading warna penuh berfungsi: buka tab COLOR dalam panel terapung semasa bermain. || Gumagana ang buong color grading: buksan ang COLOR tab sa floating panel habang naglalaro.
Full grading is blocked on this phone. The COLOR tab offers color mode and Night light instead. || Grading penuh diblokir di HP ini. Tab COLOR menyediakan mode warna dan Night light sebagai gantinya. || Grading penuh disekat pada telefon ini. Tab COLOR menawarkan mod warna dan Night light sebagai ganti. || Naka-block ang buong grading sa phone na ito. Nag-aalok ang COLOR tab ng color mode at Night light bilang kapalit.
Close the game session and check again to test full grading. || Tutup sesi game lalu cek lagi untuk menguji grading penuh. || Tutup sesi permainan dan semak semula untuk menguji grading penuh. || Isara ang game session at mag-check ulit para masubok ang buong grading.
Color grading || Grading warna || Grading warna || Color grading
Warmth || Kehangatan || Kehangatan || Init ng kulay
Shadows || Bayangan || Bayang || Anino
Neutral || Netral || Neutral || Neutral
Warm {0} || Hangat {0} || Hangat {0} || Mainit {0}
Cool {0} || Dingin {0} || Sejuk {0} || Malamig {0}
Very high values can wash out bright areas. || Nilai terlalu tinggi bisa membuat area terang jadi pudar. || Nilai terlalu tinggi boleh memudarkan kawasan terang. || Ang sobrang taas na value ay puwedeng magpaputi sa maliliwanag na bahagi.
Full color grading is blocked on this phone || Grading warna penuh diblokir di HP ini || Grading warna penuh disekat pada telefon ini || Naka-block ang buong color grading sa phone na ito
Android on this phone does not let apps change the screen colors directly. These options use the phone's own color settings instead. || Android di HP ini tidak mengizinkan aplikasi mengubah warna layar secara langsung. Opsi ini memakai pengaturan warna bawaan HP. || Android pada telefon ini tidak membenarkan aplikasi menukar warna skrin secara terus. Pilihan ini menggunakan tetapan warna telefon sendiri. || Hindi pinapayagan ng Android sa phone na ito na direktang baguhin ng apps ang kulay ng screen. Ginagamit ng mga opsyong ito ang sariling color settings ng phone.
Saturated || Pekat || Pekat || Saturated
Warm screen (Night light) || Layar hangat (Night light) || Skrin hangat (Night light) || Mainit na screen (Night light)
TRY FULL GRADING AGAIN || COBA GRADING PENUH LAGI || CUBA GRADING PENUH SEMULA || SUBUKAN ULIT ANG BUONG GRADING
HDR look || Tampilan HDR || Rupa HDR || HDR look
Cinematic || Sinematik || Sinematik || Cinematic
Bright shadows || Bayangan terang || Bayang terang || Maliwanag na anino
Color || Warna || Warna || Kulay
Color grading for the whole screen while you play: HDR look, cinematic, vivid, brighter shadows, warm or cool, or your own mix of saturation, contrast, warmth and shadows. Removed when the game closes. || Grading warna untuk seluruh layar saat bermain: tampilan HDR, sinematik, vivid, bayangan lebih terang, hangat atau dingin, atau racikan sendiri dari saturasi, kontras, kehangatan dan bayangan. Dihapus saat game ditutup. || Grading warna untuk seluruh skrin semasa bermain: rupa HDR, sinematik, terang, bayang lebih cerah, hangat atau sejuk, atau campuran sendiri ketepuan, kontras, kehangatan dan bayang. Dibuang apabila permainan ditutup. || Color grading para sa buong screen habang naglalaro: HDR look, cinematic, vivid, mas maliwanag na anino, mainit o malamig, o sarili mong timpla ng saturation, contrast, init at anino. Inaalis kapag isinara ang laro.
Warmer colors through Android's Night light, for phones where Game filter is blocked. Removed when the game closes. || Warna lebih hangat lewat Night light Android, untuk HP yang memblokir Game filter. Dihapus saat game ditutup. || Warna lebih hangat melalui Night light Android, untuk telefon yang menyekat Game filter. Dibuang apabila permainan ditutup. || Mas mainit na kulay sa pamamagitan ng Night light ng Android, para sa phones na naka-block ang Game filter. Inaalis kapag isinara ang laro.
blocked on this phone || diblokir di HP ini || disekat pada telefon ini || naka-block sa phone na ito
Daily refill done || Isi ulang harian selesai || Isian semula harian selesai || Tapos na ang araw-araw na refill
watch ads for more || tonton iklan untuk tambah || tonton iklan untuk tambah || manood ng ads para sa dagdag
Watch an ad for +{0} || Tonton iklan untuk +{0} || Tonton iklan untuk +{0} || Manood ng ad para sa +{0}
Each PLAY uses {0}. Once a day stamina refills +{1}, up to {2} only. Above {3} (up to {4}) only by watching ads. || Setiap MAIN memakai {0}. Sekali sehari stamina terisi +{1}, hanya sampai {2}. Di atas {3} (sampai {4}) hanya dengan menonton iklan. || Setiap MAIN menggunakan {0}. Sekali sehari stamina diisi +{1}, hanya sehingga {2}. Melebihi {3} (sehingga {4}) hanya dengan menonton iklan. || Bawat LARO ay gumagamit ng {0}. Isang beses kada araw napupuno ang stamina ng +{1}, hanggang {2} lang. Higit sa {3} (hanggang {4}) sa panonood lang ng ads.
+{0} once a day, up to {1} only. Above {2} (up to {3}) only by watching ads. || +{0} sekali sehari, hanya sampai {1}. Di atas {2} (sampai {3}) hanya dengan menonton iklan. || +{0} sekali sehari, hanya sehingga {1}. Melebihi {2} (sehingga {3}) hanya dengan menonton iklan. || +{0} isang beses kada araw, hanggang {1} lang. Higit sa {2} (hanggang {3}) sa panonood lang ng ads.
Minimum session length || Durasi minimum sesi || Tempoh minimum sesi || Pinakamaikling haba ng session
Shorter sessions are not saved in the Session report. || Sesi yang lebih pendek tidak disimpan di Laporan sesi. || Sesi yang lebih pendek tidak disimpan dalam Laporan sesi. || Hindi sine-save sa Session report ang mas maiikling session.
Frame timeline || Linimasa frame || Garis masa bingkai || Frame timeline
COPY DETAILS || SALIN DETAIL || SALIN BUTIRAN || KOPYAHIN ANG DETALYE
COLLECTING… || MENGUMPULKAN… || MENGUMPUL… || KINOKOLEKTA…
Copied. Paste it in a message to the developer. || Disalin. Tempel di pesan ke pengembang. || Disalin. Tampal dalam mesej kepada pembangun. || Nakopya. I-paste ito sa mensahe sa developer.
FPS listener || Pendengar FPS || Pendengar FPS || FPS listener
FPS reader check || Cek pembacaan FPS || Semak bacaan FPS || Suriin ang pagbasa ng FPS
See which way of reading FPS works on this phone || Lihat cara membaca FPS yang berfungsi di HP ini || Lihat cara membaca FPS yang berfungsi pada telefon ini || Tingnan kung aling paraan ng pagbasa ng FPS ang gumagana sa phone na ito
Tries each way of reading FPS on this phone. The first one that works is used in game. || Mencoba setiap cara membaca FPS di HP ini. Cara pertama yang berfungsi dipakai saat bermain. || Mencuba setiap cara membaca FPS pada telefon ini. Cara pertama yang berfungsi digunakan semasa bermain. || Sinusubukan ang bawat paraan ng pagbasa ng FPS sa phone na ito. Ang unang gumagana ang gagamitin sa laro.
Checking… || Memeriksa… || Menyemak… || Sinusuri…
Page-flip counter || Penghitung page-flip || Pembilang page-flip || Page-flip counter
Frame timestamps || Waktu frame || Masa bingkai || Oras ng frame
TimeStats || TimeStats || TimeStats || TimeStats
Not supported on this phone || Tidak didukung di HP ini || Tidak disokong pada telefon ini || Hindi suportado sa phone na ito
No answer || Tidak ada jawaban || Tiada jawapan || Walang sagot
The counter does not move || Penghitung tidak bergerak || Pembilang tidak bergerak || Hindi gumagalaw ang counter
Working || Berfungsi || Berfungsi || Gumagana
No layer found || Layer tidak ditemukan || Lapisan tidak dijumpai || Walang nahanap na layer
The layer has no frame times || Layer tidak punya waktu frame || Lapisan tiada masa bingkai || Walang oras ng frame ang layer
Nothing drawn || Tidak ada yang digambar || Tiada yang dilukis || Walang iginuhit
No data || Tidak ada data || Tiada data || Walang data
FPS can be read on this phone. || FPS bisa dibaca di HP ini. || FPS boleh dibaca pada telefon ini. || Nababasa ang FPS sa phone na ito.
This phone does not share frame data with apps, so FPS shows —. Other stats still work. || HP ini tidak membagikan data frame ke aplikasi, jadi FPS tampil —. Statistik lain tetap berfungsi. || Telefon ini tidak berkongsi data bingkai dengan aplikasi, jadi FPS dipaparkan —. Statistik lain masih berfungsi. || Hindi ibinabahagi ng phone na ito ang frame data sa mga app, kaya — ang FPS. Gumagana pa rin ang ibang stats.
AGAIN || ULANGI || ULANG || ULIT
Checking the LibADB daemon… || Memeriksa daemon LibADB… || Menyemak daemon LibADB… || Sinusuri ang LibADB daemon…
Trying the existing pairing… || Mencoba pairing yang sudah ada… || Mencuba pairing sedia ada… || Sinusubukan ang dating pairing…
Paired before. Turn on Wireless debugging, then tap CONNECT. || Sudah pernah pairing. Nyalakan Wireless debugging, lalu ketuk CONNECT. || Pernah pairing. Hidupkan Wireless debugging, kemudian ketik CONNECT. || Naka-pair na dati. I-on ang Wireless debugging, tapos i-tap ang CONNECT.
Daemon running || Daemon berjalan || Daemon sedang berjalan || Tumatakbo ang daemon
Record game sessions || Rekam sesi game || Rekod sesi permainan || I-record ang mga game session
Save a Session report (FPS, temperature, battery, data used) after each game. || Simpan Laporan sesi (FPS, suhu, baterai, data terpakai) setelah setiap game. || Simpan Laporan sesi (FPS, suhu, bateri, data digunakan) selepas setiap permainan. || Mag-save ng Session report (FPS, temperatura, baterya, nagamit na data) pagkatapos ng bawat laro.
Recording is off — new sessions are not saved. Turn it on in Settings › Session. || Perekaman mati — sesi baru tidak disimpan. Nyalakan di Pengaturan › Sesi. || Rakaman dimatikan — sesi baharu tidak disimpan. Hidupkan dalam Tetapan › Sesi. || Naka-off ang pag-record — hindi sine-save ang mga bagong session. I-on ito sa Settings › Session.
A new version of NOX - Game Space is available on Google Play. Tap to update. || Versi baru NOX - Game Space tersedia di Google Play. Ketuk untuk memperbarui. || Versi baharu NOX - Game Space tersedia di Google Play. Ketik untuk mengemas kini. || May bagong bersyon ng NOX - Game Space sa Google Play. I-tap para mag-update.
Downloading the update… {0}% || Mengunduh pembaruan… {0}% || Memuat turun kemas kini… {0}% || Dina-download ang update… {0}%
Update downloaded. Tap to restart and install. || Pembaruan terunduh. Ketuk untuk memulai ulang dan memasang. || Kemas kini dimuat turun. Ketik untuk mula semula dan memasang. || Na-download na ang update. I-tap para mag-restart at mag-install.
Turn on notifications for NOX so it can find the pairing code automatically || Nyalakan notifikasi untuk NOX agar kode pairing bisa dicari otomatis || Hidupkan pemberitahuan untuk NOX supaya kod pairing boleh dicari secara automatik || I-on ang notifications para sa NOX para awtomatiko nitong mahanap ang pairing code
What each page of Game Space does || Fungsi setiap halaman Game Space || Fungsi setiap halaman Game Space || Ano ang ginagawa ng bawat page ng Game Space
STAY || TETAP || KEKAL || MANATILI
Close NOX - Game Space? || Tutup NOX - Game Space? || Tutup NOX - Game Space? || Isara ang NOX - Game Space?
Your games and settings are saved. You can open NOX again any time. || Game dan pengaturan Anda tersimpan. Anda bisa membuka NOX lagi kapan saja. || Permainan dan tetapan anda disimpan. Anda boleh buka NOX semula bila-bila masa. || Nakasave ang iyong mga laro at setting. Maaari mong buksan muli ang NOX anumang oras.
TAP TO SKIP || KETUK UNTUK LEWATI || KETIK UNTUK LANGKAU || I-TAP PARA LAKTAWAN
INTRO || INTRO || INTRO || INTRO
Intro animation || Animasi intro || Animasi intro || Animasyon ng intro
Plays the NOX intro when you open Game Space from Home. Tap the intro to skip it. || Memutar intro NOX saat Anda membuka Game Space dari Beranda. Ketuk intro untuk melewatinya. || Memainkan intro NOX apabila anda membuka Game Space dari Laman Utama. Ketik intro untuk melangkaunya. || Pinapatugtog ang NOX intro kapag binuksan mo ang Game Space mula sa Home. I-tap ang intro para laktawan ito.
Intro sound || Suara intro || Bunyi intro || Tunog ng intro
Always silent when the phone is on silent or vibrate, or music is playing. || Selalu tanpa suara saat ponsel dalam mode senyap atau getar, atau musik sedang diputar. || Sentiasa senyap apabila telefon dalam mod senyap atau getar, atau muzik sedang dimainkan. || Laging tahimik kapag naka-silent o vibrate ang phone, o may tumutugtog na musika.
Checking stamina || Memeriksa stamina || Menyemak stamina || Sinusuri ang stamina
Checking your saved stamina… This takes a moment. || Memeriksa stamina yang tersimpan… Tunggu sebentar. || Menyemak stamina yang disimpan… Tunggu sebentar. || Sinusuri ang naka-save mong stamina… Sandali lang.
Each session keeps FPS (average, 1% low, stability and a chart), temperature, battery, ping, data used and the features that were on. || Setiap sesi menyimpan FPS (rata-rata, 1% low, stabilitas dan grafik), suhu, baterai, ping, data terpakai dan fitur yang aktif. || Setiap sesi menyimpan FPS (purata, 1% low, kestabilan dan carta), suhu, bateri, ping, data digunakan dan ciri yang aktif. || Itinatabi ng bawat session ang FPS (average, 1% low, stability at chart), temperatura, baterya, ping, nagamit na data at ang mga feature na naka-on.
1% low is the FPS of the slowest moments. Stability is how much of the time the game stayed within 10% of its usual FPS. || 1% low adalah FPS saat game paling lambat. Stabilitas adalah seberapa sering game bertahan dalam 10% dari FPS biasanya. || 1% low ialah FPS ketika permainan paling perlahan. Kestabilan ialah berapa kerap permainan kekal dalam 10% daripada FPS biasanya. || Ang 1% low ay ang FPS sa pinakamabagal na sandali. Ang stability ay kung gaano kadalas nanatili ang laro sa loob ng 10% ng karaniwang FPS nito.
1% low || 1% low || 1% low || 1% low
Stability || Stabilitas || Kestabilan || Stability
FPS range || Rentang FPS || Julat FPS || Saklaw ng FPS
max {0} FPS • {1}–{2}°C || maks {0} FPS • {1}–{2}°C || maks {0} FPS • {1}–{2}°C || max {0} FPS • {1}–{2}°C
1% low {0} • stability {1} || 1% low {0} • stabilitas {1} || 1% low {0} • kestabilan {1} || 1% low {0} • stability {1}
PRESET || PRESET || PRATETAP || PRESET
Cool || Dingin || Sejuk || Malamig
Max FPS || FPS Maks || FPS Maks || Max FPS
Least heat, 60 Hz || Paling dingin, 60 Hz || Paling sejuk, 60 Hz || Pinakamaliit na init, 60 Hz
Smooth and warm || Lancar, agak hangat || Lancar, agak panas || Smooth at medyo mainit
Highest Hz, more heat || Hz tertinggi, lebih panas || Hz tertinggi, lebih panas || Pinakamataas na Hz, mas mainit
Longest battery || Baterai paling awet || Bateri paling tahan || Pinakamatagal na baterya
⇄ Code || ⇄ Kode || ⇄ Kod || ⇄ Code
{0} preset on • {1} || Preset {0} aktif • {1} || Pratetap {0} aktif • {1} || Naka-on ang preset na {0} • {1}
Profile code || Kode profil || Kod profil || Profile code
The features of {0} as a short code. Send it to a friend or keep it to use on another phone. App blocker is not included. || Fitur {0} dalam bentuk kode pendek. Kirim ke teman atau simpan untuk dipakai di HP lain. Pemblokir aplikasi tidak ikut. || Ciri {0} dalam bentuk kod pendek. Hantar kepada rakan atau simpan untuk digunakan pada telefon lain. Penyekat aplikasi tidak disertakan. || Ang mga feature ng {0} bilang maikling code. Ipadala sa kaibigan o itabi para magamit sa ibang phone. Hindi kasama ang App blocker.
SHARE || BAGIKAN || KONGSI || IBAHAGI
Code copied || Kode disalin || Kod disalin || Nakopya ang code
Use a code || Pakai kode || Guna kod || Gumamit ng code
Paste a code: its features replace the features of {0}. || Tempel kode: fiturnya menggantikan fitur {0}. || Tampal kod: cirinya menggantikan ciri {0}. || I-paste ang code: papalitan ng mga feature nito ang mga feature ng {0}.
PASTE || TEMPEL || TAMPAL || I-PASTE
USE CODE || PAKAI KODE || GUNA KOD || GAMITIN ANG CODE
This is not a NOX profile code || Ini bukan kode profil NOX || Ini bukan kod profil NOX || Hindi ito NOX profile code
{0} features set for {1} || {0} fitur diatur untuk {1} || {0} ciri ditetapkan untuk {1} || {0} feature ang na-set para sa {1}
Show tags on features || Tampilkan tanda pada fitur || Tunjukkan tanda pada ciri || Ipakita ang mga tag sa mga feature
Turn a tag off to hide it in Tuning and the floating window. || Matikan tanda untuk menyembunyikannya di Tuning dan floating window. || Matikan tanda untuk menyembunyikannya dalam Tuning dan tetingkap terapung. || I-off ang tag para itago ito sa Tuning at sa floating window.
SOME PHONES || HP TERTENTU || TELEFON TERTENTU || ILANG PHONE
HEAT || PANAS || PANAS || INIT
{0} Hz screen || Layar {0} Hz || Skrin {0} Hz || Screen {0} Hz
{0}Hz set, phone shows {1}Hz || {0}Hz diatur, HP menunjukkan {1}Hz || {0}Hz ditetapkan, telefon menunjukkan {1}Hz || {0}Hz ang naka-set, {1}Hz ang ipinapakita ng phone
Works only on some phones. The phone maker's system, the screen, the graphics driver or the game decides whether it is used: on other phones the switch turns on but nothing changes. Check the result in the floating window (for example FPS and screen Hz). || Hanya berfungsi di HP tertentu. Sistem pabrikan HP, layar, driver grafis atau game yang menentukan apakah dipakai: di HP lain switch menyala tetapi tidak ada yang berubah. Cek hasilnya di floating window (misalnya FPS dan Hz layar). || Hanya berfungsi pada telefon tertentu. Sistem pengeluar telefon, skrin, pemacu grafik atau permainan yang menentukan sama ada ia digunakan: pada telefon lain suis hidup tetapi tiada apa yang berubah. Semak hasilnya dalam tetingkap terapung (contohnya FPS dan Hz skrin). || Gumagana lang sa ilang phone. Ang system ng gumawa ng phone, ang screen, ang graphics driver o ang laro ang nagpapasya kung gagamitin ito: sa ibang phone, bumubukas ang switch pero walang nagbabago. Tingnan ang resulta sa floating window (halimbawa FPS at Hz ng screen).
Makes the CPU, GPU or screen work harder. The phone gets warmer and uses more battery. Turn it on only when the game really needs it. || Membuat CPU, GPU atau layar bekerja lebih keras. HP jadi lebih hangat dan baterai lebih boros. Nyalakan hanya jika game benar-benar membutuhkannya. || Membuat CPU, GPU atau skrin bekerja lebih keras. Telefon menjadi lebih panas dan bateri lebih cepat habis. Hidupkan hanya jika permainan benar-benar memerlukannya. || Pinapagana nang mas malakas ang CPU, GPU o screen. Umiinit ang phone at mas mabilis maubos ang baterya. I-on lang kapag talagang kailangan ng laro.
One setting shared by every game. || Satu pengaturan untuk semua game. || Satu tetapan untuk semua permainan. || Isang setting para sa lahat ng laro.
Too many features can make the phone hot || Terlalu banyak fitur bisa membuat HP panas || Terlalu banyak ciri boleh membuat telefon panas || Puwedeng uminit ang phone sa sobrang daming feature
Every feature makes the phone do a little more. Turning on many at once can make it hot, drain the battery faster and even lower FPS when the phone slows itself down to cool off. || Setiap fitur membuat HP bekerja sedikit lebih banyak. Menyalakan banyak fitur sekaligus bisa membuat HP panas, baterai cepat habis, bahkan FPS turun saat HP memperlambat diri untuk mendinginkan suhu. || Setiap ciri membuat telefon bekerja sedikit lebih banyak. Menghidupkan banyak ciri serentak boleh membuat telefon panas, bateri cepat habis, malah FPS turun apabila telefon memperlahankan dirinya untuk menyejuk. || Bawat feature ay nagpapatrabaho nang kaunti pa sa phone. Kapag maraming naka-on nang sabay, puwede itong uminit, mas mabilis maubos ang baterya at bumaba pa ang FPS kapag binabagalan ng phone ang sarili para lumamig.
Choose what you really use || Pilih yang benar-benar dipakai || Pilih yang benar-benar digunakan || Piliin ang talagang ginagamit mo
Turn on only the features this game needs. Features tagged HEAT warm the phone; features tagged SOME PHONES may do nothing on yours. Heat guard holds the screen at 60 Hz when the battery reaches 43°C. || Nyalakan hanya fitur yang dibutuhkan game ini. Fitur bertanda PANAS membuat HP hangat; fitur bertanda HP TERTENTU mungkin tidak berpengaruh di HP Anda. Pelindung panas menahan layar di 60 Hz saat baterai mencapai 43°C. || Hidupkan hanya ciri yang diperlukan oleh permainan ini. Ciri bertanda PANAS memanaskan telefon; ciri bertanda TELEFON TERTENTU mungkin tidak berkesan pada telefon anda. Pelindung haba menahan skrin pada 60 Hz apabila bateri mencapai 43°C. || I-on lang ang mga feature na kailangan ng larong ito. Ang mga feature na may tag na INIT ay nagpapainit sa phone; ang may tag na ILANG PHONE ay maaaring walang epekto sa phone mo. Pinapanatili ng Heat guard ang screen sa 60 Hz kapag umabot sa 43°C ang baterya.
Floating window and your game account || Floating window dan akun game Anda || Tetingkap terapung dan akaun permainan anda || Floating window at ang game account mo
NOX Game Space is a third-party app. It is not made by, or linked to, any game or phone maker. Some games' anti-cheat may not like apps that draw over the game or change system settings. Using the floating window and the tweaks is at your own risk: we cannot promise your game account will never be warned or banned. || NOX Game Space adalah aplikasi pihak ketiga, bukan aplikasi resmi, dan tidak dibuat oleh atau terkait dengan pembuat game maupun pabrikan HP mana pun. Anti-cheat beberapa game mungkin tidak menyukai aplikasi yang tampil di atas game atau mengubah pengaturan sistem. Penggunaan floating window dan fitur-fitur ini adalah risiko Anda sendiri: kami tidak bisa menjamin akun game Anda tidak akan diperingatkan atau diblokir. || NOX Game Space ialah aplikasi pihak ketiga, bukan aplikasi rasmi, dan tidak dibuat oleh atau berkaitan dengan mana-mana pembuat permainan atau pengeluar telefon. Anti-tipu sesetengah permainan mungkin tidak menyukai aplikasi yang dipaparkan di atas permainan atau menukar tetapan sistem. Penggunaan tetingkap terapung dan ciri-ciri ini adalah atas risiko anda sendiri: kami tidak dapat menjamin akaun permainan anda tidak akan diberi amaran atau disekat. || Ang NOX Game Space ay third-party app, hindi opisyal, at hindi gawa ng o konektado sa anumang gumagawa ng laro o phone. Maaaring hindi magustuhan ng anti-cheat ng ilang laro ang mga app na lumalabas sa ibabaw ng laro o nagbabago ng system settings. Sa sarili mong panganib ang paggamit ng floating window at mga tweak: hindi namin maipapangako na hindi mawa-warning o mababan ang game account mo.
Before you play || Sebelum bermain || Sebelum bermain || Bago ka maglaro
I UNDERSTAND || SAYA MENGERTI || SAYA FAHAM || NAIINTINDIHAN KO
Game Space settings || Pengaturan Game Space || Tetapan Game Space || Settings ng Game Space
FLOATING WINDOW || FLOATING WINDOW || TETINGKAP TERAPUNG || FLOATING WINDOW
TAGS || TANDA || TANDA || MGA TAG
SCORE || SKOR || SKOR || SCORE
PLAY SAFE || BERMAIN AMAN || BERMAIN DENGAN SELAMAT || MAGLARO NANG LIGTAS
Score shows how ready the phone is for a game right now, out of 100, updated every second: heat 40%, free RAM 25%, CPU load 20% and battery 15%. 75 or more is good; under 50 expect drops. || Skor menunjukkan seberapa siap HP untuk bermain saat ini, dari 100, diperbarui setiap detik: suhu 40%, RAM kosong 25%, beban CPU 20% dan baterai 15%. 75 ke atas bagus; di bawah 50 kemungkinan FPS turun. || Skor menunjukkan sejauh mana telefon sedia untuk bermain sekarang, daripada 100, dikemas kini setiap saat: suhu 40%, RAM kosong 25%, beban CPU 20% dan bateri 15%. 75 ke atas bagus; di bawah 50 jangkakan FPS jatuh. || Ipinapakita ng Score kung gaano kahanda ang phone para maglaro ngayon, mula sa 100, ina-update bawat segundo: init 40%, libreng RAM 25%, load ng CPU 20% at baterya 15%. 75 pataas ay maganda; mababa sa 50, asahan ang pagbaba ng FPS.
Control || Kontrol || Kawalan || Kontrol
While you play, tap the bubble for live FPS, CPU, GPU, RAM, temperature and connection, and to change features without leaving the game. || Saat bermain, ketuk gelembung untuk melihat FPS, CPU, GPU, RAM, suhu dan koneksi secara langsung, serta mengubah fitur tanpa keluar dari game. || Semasa bermain, ketik gelembung untuk melihat FPS, CPU, GPU, RAM, suhu dan sambungan secara langsung, serta menukar ciri tanpa keluar dari permainan. || Habang naglalaro, i-tap ang bubble para sa live na FPS, CPU, GPU, RAM, temperatura at koneksyon, at para baguhin ang mga feature nang hindi umaalis sa laro.
Floating window || Jendela melayang || Tetingkap terapung || Floating window
A small bubble over the game. Tap it for live FPS, CPU, GPU, RAM, temperature and connection, and to change features without leaving the game. Third-party app: use it at your own risk. || Gelembung kecil di atas game. Ketuk untuk melihat FPS, CPU, GPU, RAM, suhu dan koneksi secara langsung, serta mengubah fitur tanpa keluar dari game. Aplikasi pihak ketiga: gunakan dengan risiko sendiri. || Gelembung kecil di atas permainan. Ketik untuk melihat FPS, CPU, GPU, RAM, suhu dan sambungan secara langsung, serta menukar ciri tanpa keluar dari permainan. Aplikasi pihak ketiga: gunakan atas risiko sendiri. || Maliit na bubble sa ibabaw ng laro. I-tap para sa live na FPS, CPU, GPU, RAM, temperatura at koneksyon, at para baguhin ang mga feature nang hindi umaalis sa laro. Third-party app: gamitin sa sarili mong panganib.
Needs "Display over other apps" || Butuh izin "Tampilkan di atas aplikasi lain" || Perlu kebenaran "Papar di atas aplikasi lain" || Kailangan ang "Display over other apps"
Display || Tampilan || Paparan || Display
Root || Root || Root || Root
Connection || Koneksi || Sambungan || Koneksyon
min {0} || min {0} || min {0} || min {0}
avg {1} || rata-rata {1} || purata {1} || avg {1}
Wi-Fi || Wi-Fi || Wi-Fi || Wi-Fi
Ethernet || Ethernet || Ethernet || Ethernet
VPN || VPN || VPN || VPN
Changes apply to the running game right away and are saved for this game. || Perubahan langsung berlaku di game yang berjalan dan disimpan untuk game ini. || Perubahan terus berkuat kuasa pada permainan yang sedang berjalan dan disimpan untuk permainan ini. || Agad na naa-apply ang mga pagbabago sa tumatakbong laro at sine-save para sa larong ito.
Needs Root || Butuh Root || Perlu Root || Kailangan ng Root
Needs Android {0}+ || Butuh Android {0}+ || Perlu Android {0}+ || Kailangan ng Android {0}+
Choose the apps in Game Space › Tuning first || Pilih aplikasinya dulu di Game Space › Tuning || Pilih aplikasinya dahulu di Game Space › Tuning || Piliin muna ang mga app sa Game Space › Tuning
Not applied || Tidak diterapkan || Tidak digunakan || Hindi na-apply
TRIMMING… || MEMBERSIHKAN… || MEMBERSIHKAN… || NAGTA-TRIM…
TRIM RAM || BERSIHKAN RAM || BERSIHKAN RAM || I-TRIM ANG RAM
RAM trimmed || RAM dibersihkan || RAM dibersihkan || Na-trim ang RAM
Turn off all || Matikan semua || Matikan semua || I-off lahat
Tap again to confirm || Ketuk lagi untuk konfirmasi || Ketik sekali lagi untuk sahkan || I-tap ulit para kumpirmahin
Lock notification panel || Kunci panel notifikasi || Kunci panel pemberitahuan || I-lock ang notification panel
The notification panel cannot be pulled down by accident while you play. Use the Game Space floating window instead. || Panel notifikasi tidak bisa tertarik turun tanpa sengaja saat bermain. Gunakan jendela melayang Game Space sebagai gantinya. || Panel pemberitahuan tidak boleh tertarik ke bawah secara tidak sengaja semasa bermain. Gunakan tetingkap terapung Game Space sebagai gantinya. || Hindi mahihila pababa nang hindi sinasadya ang notification panel habang naglalaro. Gamitin ang floating window ng Game Space sa halip.
Block floating pop-ups || Blokir pop-up melayang || Sekat pop-up terapung || I-block ang lumulutang na pop-up
Other apps cannot draw floating windows, chat heads or bubbles over the game. Game Space's own floating window keeps working. || Aplikasi lain tidak bisa menampilkan jendela melayang, chat head atau bubble di atas game. Jendela melayang Game Space tetap berfungsi. || Aplikasi lain tidak boleh memaparkan tetingkap terapung, chat head atau gelembung di atas permainan. Tetingkap terapung Game Space tetap berfungsi. || Hindi makakapaglabas ang ibang app ng floating window, chat head o bubble sa ibabaw ng laro. Gumagana pa rin ang sariling floating window ng Game Space.
not supported on this phone || tidak didukung di HP ini || tidak disokong pada telefon ini || hindi suportado sa phone na ito
Restrict background apps || Batasi aplikasi latar || Hadkan aplikasi latar || Limitahan ang background app
Other apps cannot run in the background while you play (no syncing, jobs or alarms) but still open normally. Apps playing music or running a service are left alone. || Aplikasi lain tidak bisa jalan di latar selama kamu bermain (tanpa sinkronisasi, tugas atau alarm) tapi tetap bisa dibuka seperti biasa. Aplikasi yang memutar musik atau menjalankan layanan dibiarkan. || Aplikasi lain tidak boleh berjalan di latar semasa anda bermain (tiada penyegerakan, tugas atau penggera) tetapi masih boleh dibuka seperti biasa. Aplikasi yang memainkan muzik atau menjalankan perkhidmatan dibiarkan. || Hindi makakatakbo sa background ang ibang app habang naglalaro ka (walang sync, job o alarm) pero nabubuksan pa rin nang normal. Hinahayaan ang mga app na nagpapatugtog ng musika o may tumatakbong serbisyo.
Stop background wakelocks || Hentikan wakelock latar || Hentikan wakelock latar || Itigil ang background wakelock
Other apps cannot keep the CPU awake while you play, so it stays free for the game. Apps playing music or running a service are left alone. || Aplikasi lain tidak bisa menahan CPU tetap bangun selama kamu bermain, jadi CPU tetap lega untuk game. Aplikasi yang memutar musik atau menjalankan layanan dibiarkan. || Aplikasi lain tidak boleh menahan CPU kekal berjaga semasa anda bermain, jadi CPU kekal lapang untuk permainan. Aplikasi yang memainkan muzik atau menjalankan perkhidmatan dibiarkan. || Hindi mapapanatiling gising ng ibang app ang CPU habang naglalaro ka, kaya libre ito para sa laro. Hinahayaan ang mga app na nagpapatugtog ng musika o may tumatakbong serbisyo.
Soft RAM trim || RAM trim lembut || RAM trim lembut || Malambot na RAM trim
Before the game starts, running background apps are asked to free their memory without being closed, so chats and music stay open. || Sebelum game dimulai, aplikasi latar yang berjalan diminta melepas memorinya tanpa ditutup, jadi chat dan musik tetap terbuka. || Sebelum permainan bermula, aplikasi latar yang berjalan diminta melepaskan memorinya tanpa ditutup, jadi sembang dan muzik kekal terbuka. || Bago magsimula ang laro, hinihilingan ang mga tumatakbong background app na magbakante ng memory nang hindi isinasara, kaya bukas pa rin ang chat at musika.
already limited || sudah dibatasi || sudah dihadkan || limitado na
Game filter || Filter game || Penapis permainan || Filter ng laro
Full-screen color filter while you play: brighter shadows to spot enemies, richer colors, sharper contrast or softer warm light. Removed when the game closes. || Filter warna layar penuh saat bermain: bayangan lebih terang untuk melihat musuh, warna lebih kaya, kontras lebih tajam atau cahaya hangat yang lembut. Dilepas saat game ditutup. || Penapis warna skrin penuh semasa bermain: bayang lebih terang untuk melihat musuh, warna lebih kaya, kontras lebih tajam atau cahaya hangat yang lembut. Dibuang apabila permainan ditutup. || Full-screen na color filter habang naglalaro: mas maliwanag na anino para makita ang kalaban, mas matingkad na kulay, mas matalas na contrast o malambot na mainit na ilaw. Inaalis kapag isinara ang laro.
Shadow boost || Terangkan bayangan || Terangkan bayang || Liwanag sa anino
HD contrast || Kontras HD || Kontras HD || HD contrast
Eye comfort || Nyaman di mata || Selesa untuk mata || Ginhawa sa mata
Night || Malam || Malam || Gabi
App blocker || Pemblokir aplikasi || Penyekat aplikasi || Pang-block ng app
Pauses the apps you choose (chats, social, video) while you play: their notifications stop and they cannot be opened. Unpaused when the game closes. || Menjeda aplikasi pilihanmu (chat, sosmed, video) saat bermain: notifikasinya berhenti dan tidak bisa dibuka. Dilepas lagi saat game ditutup. || Menjeda aplikasi pilihan anda (sembang, media sosial, video) semasa bermain: pemberitahuannya berhenti dan tidak boleh dibuka. Dilepaskan semula apabila permainan ditutup. || Ipina-pause ang mga app na pinili mo (chat, social, video) habang naglalaro: humihinto ang notification nila at hindi mabubuksan. Ibinabalik kapag isinara ang laro.
{0} apps paused while playing || {0} aplikasi dijeda saat bermain || {0} aplikasi dijeda semasa bermain || {0} app ang naka-pause habang naglalaro
CHOOSE APPS || PILIH APLIKASI || PILIH APLIKASI || PUMILI NG APP
{0} apps will be paused while you play || {0} aplikasi akan dijeda saat kamu bermain || {0} aplikasi akan dijeda semasa anda bermain || {0} app ang ipa-pause habang naglalaro ka
Chosen apps are paused while {0} runs: no notifications, and they cannot be opened. They are unpaused as soon as the game closes. || Aplikasi yang dipilih dijeda selama {0} berjalan: tanpa notifikasi dan tidak bisa dibuka. Langsung dilepas lagi begitu game ditutup. || Aplikasi yang dipilih dijeda semasa {0} berjalan: tiada pemberitahuan dan tidak boleh dibuka. Dilepaskan semula sebaik permainan ditutup. || Naka-pause ang mga napiling app habang tumatakbo ang {0}: walang notification at hindi mabubuksan. Ibinabalik agad kapag isinara ang laro.
No apps found || Aplikasi tidak ditemukan || Tiada aplikasi dijumpai || Walang nahanap na app
SUGGESTED || DISARANKAN || DICADANGKAN || MUNGKAHI
{0} chosen || {0} dipilih || {0} dipilih || {0} ang napili
no apps chosen || belum ada aplikasi dipilih || tiada aplikasi dipilih || walang napiling app
unknown filter || filter tidak dikenal || penapis tidak dikenali || hindi kilalang filter
Not enough stamina || Stamina kurang || Stamina tidak cukup || Kulang ang stamina
You need at least {0} stamina to enter Game Space || Butuh minimal {0} stamina untuk masuk Game Space || Perlu sekurang-kurangnya {0} stamina untuk masuk Game Space || Kailangan ng hindi bababa sa {0} stamina para makapasok sa Game Space
Needs at least {0} stamina to enter || Butuh minimal {0} stamina untuk masuk || Perlu sekurang-kurangnya {0} stamina untuk masuk || Kailangan ng hindi bababa sa {0} stamina para pumasok
About Game Space || Tentang Game Space || Mengenai Game Space || Tungkol sa Game Space
Game Space applies the tweaks you choose to one game while it runs, and puts every setting back when the game is closed. || Game Space menerapkan tweak yang kamu pilih ke satu game selama game berjalan, dan mengembalikan semua pengaturan saat game ditutup. || Game Space menggunakan tweak yang anda pilih pada satu permainan semasa ia berjalan, dan memulihkan semua tetapan apabila permainan ditutup. || Ina-apply ng Game Space ang mga tweak na pinili mo sa isang laro habang tumatakbo ito, at ibinabalik ang lahat ng setting kapag isinara ang laro.
Pages || Halaman || Halaman || Mga page
Pick a game and press PLAY. The features of that game are turned on, then the game opens. || Pilih game lalu tekan MAIN. Fitur game itu dinyalakan, lalu game dibuka. || Pilih permainan dan tekan MAIN. Ciri permainan itu diaktifkan, kemudian permainan dibuka. || Pumili ng laro at pindutin ang LARO. Ino-on ang mga feature ng larong iyon, saka bubuksan ang laro.
Live FPS, CPU, GPU, RAM and temperature. || FPS, CPU, GPU, RAM dan suhu secara langsung. || FPS, CPU, GPU, RAM dan suhu secara langsung. || Live na FPS, CPU, GPU, RAM at temperatura.
Battery level, temperature, charging speed and time left. || Level baterai, suhu, kecepatan pengisian dan sisa waktu. || Tahap bateri, suhu, kelajuan pengecasan dan baki masa. || Level ng baterya, temperatura, bilis ng pag-charge at natitirang oras.
The features of the selected game. Every game keeps its own choices. || Fitur untuk game yang dipilih. Setiap game menyimpan pilihannya sendiri. || Ciri untuk permainan yang dipilih. Setiap permainan menyimpan pilihannya sendiri. || Ang mga feature ng napiling laro. May sariling pinili ang bawat laro.
Tags || Tanda || Tanda || Mga tag
Experimental. Works on many phones but not all: on some it has no effect or can cause glitches. If the game misbehaves, turn it off. Like every feature, it is undone when the game closes. || Eksperimental. Berfungsi di banyak HP tapi tidak semua: di sebagian HP tidak berpengaruh atau bisa membuat glitch. Kalau game bermasalah, matikan. Seperti semua fitur, dikembalikan saat game ditutup. || Eksperimen. Berfungsi pada banyak telefon tetapi bukan semua: pada sesetengah telefon tiada kesan atau boleh menyebabkan gangguan. Jika permainan bermasalah, matikannya. Seperti semua ciri, ia dipulihkan apabila permainan ditutup. || Experimental. Gumagana sa maraming phone pero hindi lahat: sa ilan walang epekto o puwedeng magka-glitch. Kung nagkakaproblema ang laro, i-off ito. Gaya ng lahat ng feature, ibinabalik ito kapag isinara ang laro.
Needs Root (su) or Shizuku running as root. Without it the switch stays off. || Butuh Root (su) atau Shizuku dalam mode root. Tanpa itu, switch tetap mati. || Perlu Root (su) atau Shizuku dalam mod root. Tanpanya suis kekal mati. || Kailangan ng Root (su) o Shizuku na naka-root. Kung wala, naka-off ang switch.
Needs this Android version or newer (API 29 = Android 10, 31 = Android 12, 33 = Android 13). || Butuh versi Android ini atau lebih baru (API 29 = Android 10, 31 = Android 12, 33 = Android 13). || Perlu versi Android ini atau lebih baharu (API 29 = Android 10, 31 = Android 12, 33 = Android 13). || Kailangan ng bersyong ito ng Android o mas bago (API 29 = Android 10, 31 = Android 12, 33 = Android 13).
Uses the Android 13 game tools; older phones use a global fallback. || Memakai alat game Android 13; HP lama memakai cara global. || Menggunakan alat permainan Android 13; telefon lama menggunakan cara global. || Gumagamit ng game tools ng Android 13; global na paraan sa mas lumang phone.
The selected game is running now: changes apply to it right away. || Game yang dipilih sedang berjalan: perubahan langsung diterapkan. || Permainan yang dipilih sedang berjalan: perubahan digunakan serta-merta. || Tumatakbo ngayon ang napiling laro: agad na ina-apply ang mga pagbabago.
The tool works on the selected game only. || Alat ini hanya bekerja pada game yang dipilih. || Alat ini hanya berfungsi pada permainan yang dipilih. || Sa napiling laro lang gumagana ang tool.
Recently added. || Baru ditambahkan. || Baru ditambah. || Bagong dagdag.
Stamina || Stamina || Stamina || Stamina
ROOT || ROOT || ROOT || ROOT
You need at least {0} stamina to enter Game Space. Entering is free: stamina is only used when you press PLAY ({0} per game). || Butuh minimal {0} stamina untuk masuk Game Space. Masuk tidak memakai stamina: stamina baru terpakai saat kamu menekan MAIN ({0} per game). || Perlu sekurang-kurangnya {0} stamina untuk masuk Game Space. Masuk adalah percuma: stamina hanya digunakan apabila anda menekan MAIN ({0} setiap permainan). || Kailangan ng hindi bababa sa {0} stamina para makapasok sa Game Space. Libre ang pagpasok: nagagamit lang ang stamina pagpindot mo ng LARO ({0} bawat laro).
+{0} every {1} hours, up to {2}. When full, the countdown stops. || +{0} setiap {1} jam, maksimal {2}. Saat penuh, hitung mundur berhenti. || +{0} setiap {1} jam, maksimum {2}. Apabila penuh, kiraan detik berhenti. || +{0} kada {1} oras, hanggang {2}. Kapag puno, humihinto ang countdown.
Watch a short ad to get +{0} right away. || Tonton iklan singkat untuk langsung dapat +{0}. || Tonton iklan pendek untuk terus dapat +{0}. || Manood ng maikling ad para agad makakuha ng +{0}.
A session runs from PLAY until the game is closed. Sessions of {0} minutes or more are saved in Session report on Home. || Sesi berjalan dari MAIN sampai game ditutup. Sesi {0} menit atau lebih disimpan di Laporan sesi di Beranda. || Sesi berjalan dari MAIN sehingga permainan ditutup. Sesi {0} minit atau lebih disimpan dalam Laporan sesi di Utama. || Tumatakbo ang session mula LARO hanggang isara ang laro. Naka-save sa Ulat ng session sa Home ang mga session na {0} minuto o higit pa.
Safety || Keamanan || Keselamatan || Kaligtasan
Puts the selected game back to the recommended features. || Mengembalikan game yang dipilih ke fitur yang disarankan. || Memulihkan permainan yang dipilih kepada ciri yang disyorkan. || Ibinabalik ang napiling laro sa mga inirerekomendang feature.
All settings are restored when you exit the game, or at once with DISABLE ALL or RESTORE in the notification. || Semua pengaturan dikembalikan saat kamu keluar dari game, atau langsung lewat MATIKAN SEMUA atau PULIHKAN di notifikasi. || Semua tetapan dipulihkan apabila anda keluar dari permainan, atau serta-merta dengan MATIKAN SEMUA atau PULIHKAN dalam pemberitahuan. || Ibinabalik ang lahat ng setting paglabas mo sa laro, o agad gamit ang I-OFF LAHAT o I-RESTORE sa notification.
Game Space needs Shizuku, Root or LibADB to change system settings. || Game Space butuh Shizuku, Root atau LibADB untuk mengubah pengaturan sistem. || Game Space perlu Shizuku, Root atau LibADB untuk menukar tetapan sistem. || Kailangan ng Game Space ang Shizuku, Root o LibADB para baguhin ang system settings.
+{0} in {1} || +{0} dalam {1} || +{0} dalam {1} || +{0} sa loob ng {1}
Locked || Terkunci || Dikunci || Naka-lock
countdown stopped || hitung mundur berhenti || kiraan detik berhenti || huminto ang countdown
Stamina is locked || Stamina terkunci || Stamina dikunci || Naka-lock ang stamina
Its saved data was changed outside the app, so it can no longer be used. || Datanya diubah dari luar aplikasi, jadi tidak bisa dipakai lagi. || Datanya diubah dari luar aplikasi, jadi tidak boleh digunakan lagi. || Binago ang naka-save na data nito sa labas ng app, kaya hindi na ito magagamit.
A hooking tool (Xposed, LSPosed, Frida…) or a debugger is attached to NOX. Remove it and reopen the app. || Ada alat hook (Xposed, LSPosed, Frida…) atau debugger yang terpasang ke NOX. Lepaskan lalu buka ulang aplikasi. || Terdapat alat hook (Xposed, LSPosed, Frida…) atau debugger pada NOX. Buangkannya dan buka semula aplikasi. || May hooking tool (Xposed, LSPosed, Frida…) o debugger na nakakabit sa NOX. Alisin ito at buksan ulit ang app.
Each PLAY uses {0}. Stamina refills +{1} every {2} hours, up to {3}. When it is full the countdown stops and starts again after you play. || Setiap MAIN memakai {0}. Stamina terisi +{1} setiap {2} jam, maksimal {3}. Saat penuh, hitung mundur berhenti dan mulai lagi setelah kamu bermain. || Setiap MAIN menggunakan {0}. Stamina diisi +{1} setiap {2} jam, maksimum {3}. Apabila penuh, kiraan detik berhenti dan bermula semula selepas anda bermain. || Bawat LARO ay gumagamit ng {0}. Napupuno ang stamina ng +{1} kada {2} oras, hanggang {3}. Kapag puno, humihinto ang countdown at magsisimula ulit pagkatapos mong maglaro.
Or watch a short ad to get +{0} now. || Atau tonton iklan singkat untuk dapat +{0} sekarang. || Atau tonton iklan pendek untuk dapat +{0} sekarang. || O manood ng maikling ad para sa +{0} ngayon.
Only sessions of {0} minutes or more are saved. || Hanya sesi {0} menit atau lebih yang disimpan. || Hanya sesi {0} minit atau lebih yang disimpan. || Ang mga session na {0} minuto o higit pa lang ang naka-save.
ALL SESSIONS || SEMUA SESI || SEMUA SESI || LAHAT NG SESSION
How sessions work || Cara kerja sesi || Cara sesi berfungsi || Paano gumagana ang session
A session starts when you press PLAY in Game Space and ends when the game is closed or you press DISABLE ALL. || Sesi dimulai saat kamu menekan MAIN di Game Space dan berakhir saat game ditutup atau kamu menekan MATIKAN SEMUA. || Sesi bermula apabila anda menekan MAIN dalam Game Space dan tamat apabila permainan ditutup atau anda menekan MATIKAN SEMUA. || Nagsisimula ang session pagpindot mo ng LARO sa Game Space at natatapos kapag isinara ang laro o pinindot mo ang I-OFF LAHAT.
Only sessions of {0} minutes or more are saved. Shorter sessions are not counted. || Hanya sesi {0} menit atau lebih yang disimpan. Sesi yang lebih singkat tidak dihitung. || Hanya sesi {0} minit atau lebih yang disimpan. Sesi yang lebih pendek tidak dikira. || Ang mga session na {0} minuto o higit pa lang ang naka-save. Hindi binibilang ang mas maiikli.
USE AGAIN turns those features back on for that game. || PAKAI LAGI menyalakan kembali fitur tersebut untuk game itu. || GUNA SEMULA mengaktifkan semula ciri tersebut untuk permainan itu. || Ibinabalik ng GAMITIN ULIT ang mga feature na iyon para sa larong iyon.
The last {0} sessions are kept, on this phone only. || {0} sesi terakhir disimpan, hanya di HP ini. || {0} sesi terakhir disimpan, hanya dalam telefon ini. || Iniingatan ang huling {0} session, sa phone na ito lang.
No sessions yet || Belum ada sesi || Belum ada sesi || Wala pang session
{0} sessions || {0} sesi || {0} sesi || {0} session
Last: {0} || Terakhir: {0} || Terakhir: {0} || Huli: {0}
Active features ({0}) || Fitur aktif ({0}) || Ciri aktif ({0}) || Mga aktibong feature ({0})
USE AGAIN || PAKAI LAGI || GUNA SEMULA || GAMITIN ULIT
IN USE || DIPAKAI || DIGUNAKAN || GINAGAMIT
Features of this session are now active on {0} || Fitur dari sesi ini sekarang aktif di {0} || Ciri daripada sesi ini kini aktif pada {0} || Aktibo na ngayon sa {0} ang mga feature ng session na ito
Features of this session saved for {0}. They turn on when you press PLAY. || Fitur dari sesi ini disimpan untuk {0}. Aktif saat kamu menekan MAIN. || Ciri daripada sesi ini disimpan untuk {0}. Aktif apabila anda menekan MAIN. || Na-save para sa {0} ang mga feature ng session na ito. Mag-o-on ang mga ito pagpindot mo ng LARO.
"""
}
