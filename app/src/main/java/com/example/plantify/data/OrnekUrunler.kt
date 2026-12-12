package com.example.plantify.data

// uygulamanın ilk 21 ürünü admin panelde örnek ürünleri yükle butonuna basınca firestorea yazılıyor
// ödevde en az 10 kayıt istendiği için ekledim
// id ler sabit olduğu için butona iki kere basılsa da ürünler çoğalmıyor üstüne yazılıyor
val ornekUrunler = listOf(
    // ev bitkileri
    Plant("monstera-deliciosa", "Monstera Deliciosa", KATEGORI_EV_BITKILERI, 500.0, 12,
        "Delikli büyük yapraklarıyla bilinen, aydınlık ama direkt güneş almayan yerleri seven tropik bitki.", true, "monstera"),
    Plant("pasa-kilici", "Paşa Kılıcı", KATEGORI_EV_BITKILERI, 400.0, 15,
        "Az ışıkta da yaşayan, haftada bir sulanması yeten dayanıklı bir salon bitkisi.", true, "pasa_kilici"),
    Plant("orkide", "Orkide", KATEGORI_EV_BITKILERI, 1200.0, 8,
        "Uzun süre açan zarif çiçekleri olan, dolaylı ışık ve haftalık daldırma sulama isteyen bitki.", true, "orkide"),
    Plant("baris-cicegi", "Barış Çiçeği", KATEGORI_EV_BITKILERI, 450.0, 10,
        "Beyaz çiçekler açan, havayı temizlediği bilinen ve gölgeye dayanıklı bir bitki.", true, "baris_cicegi"),
    Plant("kaucuk-bitkisi", "Kauçuk Bitkisi", KATEGORI_EV_BITKILERI, 550.0, 9,
        "Parlak koyu yeşil yaprakları olan, boylanarak küçük bir ağaca dönüşen ev bitkisi.", true, "kaucuk"),

    // sukulentler
    Plant("sukulent-seti", "Sukulent Seti", KATEGORI_SUKULENTLER, 400.0, 20,
        "Farklı şekil ve renklerde üç küçük sukulentten oluşan set, az suyla mutlu olur.", true, "sukulent_seti"),
    Plant("aloe-vera", "Aloe Vera", KATEGORI_SUKULENTLER, 500.0, 14,
        "Etli yaprakları jel dolu, güneşli pencere önünü seven şifalı sukulent.", true, "aloe_vera"),
    Plant("kaktus", "Kaktüs", KATEGORI_SUKULENTLER, 250.0, 25,
        "Neredeyse hiç bakım istemeyen, ayda bir sulanması yeten dikenli dost.", true, "kaktus"),
    Plant("para-agaci", "Para Ağacı", KATEGORI_SUKULENTLER, 210.0, 18,
        "Yuvarlak etli yaprakları olan, bolluk getirdiğine inanılan sukulent.", true, "para_agaci"),
    Plant("yasayan-tas", "Yaşayan Taş", KATEGORI_SUKULENTLER, 195.0, 16,
        "Çakıl taşına benzeyen, sonbaharda ortasından çiçek açan ilginç sukulent.", true, "yasayan_tas"),

    // saksılar
    Plant("seramik-saksi", "Seramik Saksı", KATEGORI_SAKSILAR, 220.0, 30,
        "Altında su deliği olan, sırlı seramikten orta boy saksı.", true, "seramik_saksi"),
    Plant("terracotta-saksi", "Terracotta Saksı", KATEGORI_SAKSILAR, 190.0, 30,
        "Pişmiş topraktan, nefes alan yapısıyla kökleri çürümekten koruyan klasik saksı.", true, "terracotta_saksi"),
    Plant("beton-saksi", "Beton Saksı", KATEGORI_SAKSILAR, 260.0, 20,
        "Sade ve modern görünümlü, sukulent ve kaktüslere çok yakışan beton saksı.", true, "beton_saksi"),
    Plant("ayakli-saksi", "Ayaklı Saksı", KATEGORI_SAKSILAR, 450.0, 12,
        "Ahşap ayaklı, büyük bitkileri yerden yükselten şık saksı.", true, "ayakli_saksi"),
    Plant("askili-saksi", "Askılı Saksı", KATEGORI_SAKSILAR, 240.0, 15,
        "Sarkan bitkiler için tavana ya da balkona asılan ipli saksı.", true, "askili_saksi"),

    // bitki vitaminleri
    Plant("sivi-bitki-besini", "Sıvı Bitki Besini (NPK)", KATEGORI_VITAMINLER, 120.0, 40,
        "Sulama suyuna karıştırılan, yeşil yapraklı bitkiler için genel amaçlı besin.", true, "sivi_besin"),
    Plant("sukulent-kaktus-besini", "Sukulent & Kaktüs Özel Besini", KATEGORI_VITAMINLER, 135.0, 35,
        "Az azotlu formülüyle sukulent ve kaktüsler için hazırlanmış besin.", true, "kaktus_besini"),
    Plant("orkide-besin-solusyonu", "Orkide Besin Solüsyonu", KATEGORI_VITAMINLER, 145.0, 30,
        "Orkidelerin daha uzun ve bol çiçek açması için damla şeklinde besin.", true, "orkide_besini"),
    Plant("organik-solucan-gubresi", "Organik Solucan Gübresi", KATEGORI_VITAMINLER, 95.0, 50,
        "Toprağı zenginleştiren, kokusuz ve tamamen doğal solucan gübresi.", true, "solucan_gubresi"),
    Plant("yaprak-parlatici-sprey", "Yaprak Parlatıcı ve Besleyici Sprey", KATEGORI_VITAMINLER, 160.0, 25,
        "Yaprakların tozunu alıp parlatan, aynı zamanda besleyen sprey.", true, "yaprak_spreyi"),
    Plant("kok-gelistirici-vitamin", "Kök Geliştirici Vitamin", KATEGORI_VITAMINLER, 150.0, 28,
        "Saksı değişiminden sonra köklerin hızlı tutunmasına yardım eden vitamin.", true, "kok_vitamini")
)
