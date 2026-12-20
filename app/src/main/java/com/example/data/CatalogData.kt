package com.example.data

import com.example.data.db.BookingEntity
import com.example.data.db.EmergencyContactEntity
import com.example.data.db.NotificationEntity
import com.example.data.db.TravelCardStateEntity
import com.example.data.model.Airport
import com.example.data.model.GlobalCategory
import com.example.data.model.GlobalOffer
import com.example.data.model.LiveTrackedAsset
import com.example.data.model.PrivateJet
import com.example.data.model.RailwayStation
import com.example.data.model.SatelliteLinkStatus
import com.example.data.model.TrainClassAvailability
import com.example.data.model.TrainService
import com.example.data.model.TravelCardDesign
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.sqrt

object CatalogData {

    val airports = listOf(
        Airport("BOM", "Mumbai", "Chhatrapati Shivaji Maharaj Intl", "India", 19.0896, 72.8656, "General Aviation Terminal · Apron G4"),
        Airport("DEL", "New Delhi", "Indira Gandhi Intl", "India", 28.5562, 77.1000, "Private Terminal T3 · Dedicated Customs"),
        Airport("BLR", "Bengaluru", "Kempegowda Intl", "India", 13.1986, 77.7066, "ExecJet Lounge · Bay 12"),
        Airport("GOX", "Goa (Mopa)", "Manohar Intl Airport", "India", 15.7310, 73.8689, "Private Apron · Helicopter Pad"),
        Airport("DXB", "Dubai", "Al Maktoum Intl / DWC", "UAE", 24.8964, 55.1614, "Jetex VIP Terminal · Salon 2"),
        Airport("LHR", "London", "Farnborough / Heathrow VIP", "UK", 51.2758, -0.7763, "Windsor Suite · Private Ramp"),
        Airport("SIN", "Singapore", "Seletar Business Aviation", "Singapore", 1.4169, 103.8679, "JetQuay Private Gate A"),
        Airport("ZRH", "Zurich", "Zurich Airport Exec", "Switzerland", 47.4647, 8.5492, "General Aviation Center · Gate E"),
        Airport("MLE", "Malé", "Velana Intl VIP", "Maldives", 4.1918, 73.5291, "Seaplane & Jet Terminal"),
        Airport("HND", "Tokyo", "Haneda Business Gate", "Japan", 35.5494, 139.7798, "Premier Aviation Lounge 3")
    )

    val stations = listOf(
        RailwayStation("MMCT", "Mumbai Central", "Mumbai Central Terminus", "Maharashtra", 18.9690, 72.8193),
        RailwayStation("NDLS", "New Delhi", "New Delhi Junction", "Delhi", 28.6429, 77.2191),
        RailwayStation("SBC", "Bengaluru", "KSR Bengaluru City", "Karnataka", 12.9781, 77.5697),
        RailwayStation("HWH", "Kolkata", "Howrah Junction", "West Bengal", 22.5839, 88.3426),
        RailwayStation("MAS", "Chennai", "Puratchi Thalaivar Dr. MGR Central", "Tamil Nadu", 13.0827, 80.2750),
        RailwayStation("ADI", "Ahmedabad", "Ahmedabad Junction", "Gujarat", 23.0268, 72.6009),
        RailwayStation("PUNE", "Pune", "Pune Junction", "Maharashtra", 18.5289, 73.8744),
        RailwayStation("HYB", "Hyderabad", "Hyderabad Deccan", "Telangana", 17.3923, 78.4673),
        RailwayStation("JP", "Jaipur", "Jaipur Junction", "Rajasthan", 26.9196, 75.7878)
    )

    val privateJets = listOf(
        PrivateJet(
            id = "jet_phenom",
            model = "Phenom 300E",
            manufacturer = "Embraer",
            category = "Light Jet",
            seats = 8,
            rangeKm = 3723,
            cruiseSpeedKmh = 859,
            baseRatePerHourInr = 345_000L,
            tailNumber = "VT-RIP",
            highlights = "Ideal for domestic India & Maldives hops · High-speed Ka-band Wi-Fi",
            availability = "Ready in 90 min"
        ),
        PrivateJet(
            id = "jet_challenger",
            model = "Challenger 3500",
            manufacturer = "Bombardier",
            category = "Super Midsize",
            seats = 10,
            rangeKm = 6297,
            cruiseSpeedKmh = 882,
            baseRatePerHourInr = 585_000L,
            tailNumber = "VT-RGC",
            highlights = "Zero-gravity Nuage seats · Mumbai to Dubai non-stop · Voice cabin control",
            availability = "Available Today"
        ),
        PrivateJet(
            id = "jet_legacy",
            model = "Praetor 600",
            manufacturer = "Embraer",
            category = "Midsize",
            seats = 9,
            rangeKm = 7441,
            cruiseSpeedKmh = 863,
            baseRatePerHourInr = 490_000L,
            tailNumber = "VT-RGD",
            highlights = "Full fly-by-wire turbulence smoothing · Private lavatory & bespoke dining",
            availability = "Available Today"
        ),
        PrivateJet(
            id = "jet_g650",
            model = "Gulfstream G650ER",
            manufacturer = "Gulfstream",
            category = "Heavy Jet",
            seats = 14,
            rangeKm = 13890,
            cruiseSpeedKmh = 956,
            baseRatePerHourInr = 920_000L,
            tailNumber = "VT-RBK",
            highlights = "Private stateroom · Non-stop Delhi to London or Tokyo · Satellite SOS relay",
            availability = "Standby Crew"
        ),
        PrivateJet(
            id = "jet_global8000",
            model = "Global 8000",
            manufacturer = "Bombardier",
            category = "Ultra Long Range",
            seats = 17,
            rangeKm = 14816,
            cruiseSpeedKmh = 980,
            baseRatePerHourInr = 1_240_000L,
            tailNumber = "VT-RBL",
            highlights = "Four living suites · Sole-suite shower · Lowest cabin altitude in class",
            availability = "Concierge Hold"
        )
    )

    val trains = listOf(
        TrainService(
            number = "12951",
            name = "Mumbai Tejas Rajdhani",
            originCode = "MMCT",
            destinationCode = "NDLS",
            departureTime = "17:00",
            arrivalTime = "08:32",
            duration = "15h 32m",
            runningDays = "Daily",
            classes = listOf(
                TrainClassAvailability("1A", "First AC", 8, 5_185L),
                TrainClassAvailability("2A", "AC 2-Tier", 24, 3_045L),
                TrainClassAvailability("3A", "AC 3-Tier", 46, 2_190L)
            ),
            stops = listOf("MMCT", "ST", "BRC", "RTM", "KOTA", "NDLS")
        ),
        TrainService(
            number = "20901",
            name = "Vande Bharat Express",
            originCode = "MMCT",
            destinationCode = "ADI",
            departureTime = "06:00",
            arrivalTime = "11:25",
            duration = "05h 25m",
            runningDays = "Except Wed",
            classes = listOf(
                TrainClassAvailability("EC", "Exec Chair", 14, 2_595L),
                TrainClassAvailability("CC", "Chair Car", 58, 1_365L)
            ),
            stops = listOf("MMCT", "BVI", "VAPI", "ST", "BRC", "ADI")
        ),
        TrainService(
            number = "12301",
            name = "Howrah Rajdhani Express",
            originCode = "HWH",
            destinationCode = "NDLS",
            departureTime = "16:50",
            arrivalTime = "10:05",
            duration = "17h 15m",
            runningDays = "Daily",
            classes = listOf(
                TrainClassAvailability("1A", "First AC", 6, 5_460L),
                TrainClassAvailability("2A", "AC 2-Tier", 19, 3_210L),
                TrainClassAvailability("3A", "AC 3-Tier", 38, 2_315L)
            ),
            stops = listOf("HWH", "DHN", "GAYA", "DDU", "PRYJ", "CNB", "NDLS")
        ),
        TrainService(
            number = "22691",
            name = "Bengaluru Rajdhani",
            originCode = "SBC",
            destinationCode = "NDLS",
            departureTime = "20:00",
            arrivalTime = "05:30",
            duration = "33h 30m",
            runningDays = "Daily",
            classes = listOf(
                TrainClassAvailability("1A", "First AC", 5, 6_840L),
                TrainClassAvailability("2A", "AC 2-Tier", 16, 4_010L),
                TrainClassAvailability("3A", "AC 3-Tier", 31, 2_890L)
            ),
            stops = listOf("SBC", "HYB", "NGP", "BPL", "VGLJ", "NDLS")
        ),
        TrainService(
            number = "22436",
            name = "New Delhi Vande Bharat",
            originCode = "NDLS",
            destinationCode = "JP",
            departureTime = "06:10",
            arrivalTime = "10:15",
            duration = "04h 05m",
            runningDays = "Except Tue",
            classes = listOf(
                TrainClassAvailability("EC", "Exec Chair", 12, 1_940L),
                TrainClassAvailability("CC", "Chair Car", 49, 1_020L)
            ),
            stops = listOf("NDLS", "GGN", "AWR", "JP")
        ),
        TrainService(
            number = "12123",
            name = "Deccan Queen Express",
            originCode = "MMCT",
            destinationCode = "PUNE",
            departureTime = "17:10",
            arrivalTime = "20:25",
            duration = "03h 15m",
            runningDays = "Daily",
            classes = listOf(
                TrainClassAvailability("CC", "AC Chair", 34, 620L),
                TrainClassAvailability("2A", "Vista Dome", 9, 1_190L)
            ),
            stops = listOf("MMCT", "DR", "KJT", "LNL", "PUNE")
        ),
        TrainService(
            number = "12627",
            name = "Karnataka Express",
            originCode = "SBC",
            destinationCode = "NDLS",
            departureTime = "19:20",
            arrivalTime = "09:00",
            duration = "37h 40m",
            runningDays = "Daily",
            classes = listOf(
                TrainClassAvailability("1A", "First AC", 4, 6_420L),
                TrainClassAvailability("2A", "AC 2-Tier", 15, 3_790L),
                TrainClassAvailability("3A", "AC 3-Tier", 42, 2_610L)
            ),
            stops = listOf("SBC", "DMM", "SC", "BPQ", "NGP", "BPL", "NDLS")
        ),
        TrainService(
            number = "12433",
            name = "Chennai Rajdhani Express",
            originCode = "MAS",
            destinationCode = "NDLS",
            departureTime = "06:05",
            arrivalTime = "10:30",
            duration = "28h 25m",
            runningDays = "Fri, Sun",
            classes = listOf(
                TrainClassAvailability("1A", "First AC", 7, 6_210L),
                TrainClassAvailability("2A", "AC 2-Tier", 21, 3_680L),
                TrainClassAvailability("3A", "AC 3-Tier", 33, 2_590L)
            ),
            stops = listOf("MAS", "BZA", "WL", "NGP", "BPL", "NDLS")
        )
    )

    val globalOffers = listOf(
        GlobalOffer(
            id = "fl_lhr",
            category = GlobalCategory.FLIGHTS,
            title = "DEL → LHR · First Suite",
            subtitle = "Non-stop 9h 30m · Private cabin doors & tarmac transfer",
            originOrCity = "DEL",
            destinationOrArea = "LHR",
            durationOrNights = "9h 30m Non-stop",
            priceInr = 284_000L,
            provider = "Authorized GDS · First",
            tag = "International",
            rating = "4.9",
            imageKey = "jet"
        ),
        GlobalOffer(
            id = "fl_sin",
            category = GlobalCategory.FLIGHTS,
            title = "BOM → SIN · Business Class",
            subtitle = "Lie-flat suite · Book the Cook dining & Changi Fast Track",
            originOrCity = "BOM",
            destinationOrArea = "SIN",
            durationOrNights = "5h 40m Non-stop",
            priceInr = 126_500L,
            provider = "Authorized GDS · Business",
            tag = "Direct",
            rating = "4.8",
            imageKey = "globe"
        ),
        GlobalOffer(
            id = "fl_blr_del",
            category = GlobalCategory.FLIGHTS,
            title = "BLR → DEL · Executive Domestic",
            subtitle = "Priority lounge access · Extra baggage & flex rebooking",
            originOrCity = "BLR",
            destinationOrArea = "DEL",
            durationOrNights = "2h 50m Non-stop",
            priceInr = 21_400L,
            provider = "Authorized Carrier Desk",
            tag = "Domestic",
            rating = "4.7",
            imageKey = "jet"
        ),
        GlobalOffer(
            id = "ht_taj",
            category = GlobalCategory.HOTELS,
            title = "Taj Lake Palace · Royal Suite",
            subtitle = "Lake Pichola, Udaipur · Private boat arrival & butler",
            originOrCity = "Udaipur",
            destinationOrArea = "Lake Pichola",
            durationOrNights = "2 Nights · Breakfast",
            priceInr = 188_000L,
            provider = "Authorized Luxury Hotels",
            tag = "Heritage 5★",
            rating = "5.0",
            imageKey = "hotel"
        ),
        GlobalOffer(
            id = "ht_aman",
            category = GlobalCategory.HOTELS,
            title = "Aman Tokyo · Premier Suite",
            subtitle = "Otemachi Skyline · Thermal onsen & executive concierge",
            originOrCity = "Tokyo",
            destinationOrArea = "Otemachi",
            durationOrNights = "3 Nights · Suite",
            priceInr = 465_000L,
            provider = "Authorized Global Stays",
            tag = "Skyline Suite",
            rating = "4.9",
            imageKey = "hotel"
        ),
        GlobalOffer(
            id = "tr_maybach",
            category = GlobalCategory.TRANSFERS,
            title = "Maybach S680 Tarmac Transfer",
            subtitle = "Airside meet & greet · Direct apron pickup at BOM / DEL",
            originOrCity = "Airport",
            destinationOrArea = "City / Residence",
            durationOrNights = "Up to 60 km",
            priceInr = 28_500L,
            provider = "R India Chauffeur",
            tag = "Meet & Greet",
            rating = "5.0",
            imageKey = "jet"
        ),
        GlobalOffer(
            id = "tr_dxb_rr",
            category = GlobalCategory.TRANSFERS,
            title = "Dubai Jetex · Range Rover SV",
            subtitle = "Flight-tracked private transfer from DWC to Downtown Dubai",
            originOrCity = "DXB / DWC",
            destinationOrArea = "Burj / DIFC",
            durationOrNights = "45 min Ride",
            priceInr = 34_000L,
            provider = "Authorized Transfer Desk",
            tag = "VIP Apron",
            rating = "4.9",
            imageKey = "hotel"
        ),
        GlobalOffer(
            id = "car_bentley",
            category = GlobalCategory.CARS,
            title = "Bentley Flying Spur · Chauffeur",
            subtitle = "Full-day private disposal · 12 hrs / 150 km curated comfort",
            originOrCity = "Mumbai / Delhi",
            destinationOrArea = "Private Charter",
            durationOrNights = "12 Hours",
            priceInr = 68_000L,
            provider = "Authorized Fleet Partner",
            tag = "Chauffeured",
            rating = "4.9",
            imageKey = "jet"
        ),
        GlobalOffer(
            id = "car_porsche",
            category = GlobalCategory.CARS,
            title = "Porsche Cayenne · Executive Taxi",
            subtitle = "Self-drive or driver · Instant airport drop & pickup",
            originOrCity = "Goa / Bengaluru",
            destinationOrArea = "Flexible Drop",
            durationOrNights = "24 Hours",
            priceInr = 31_500L,
            provider = "Authorized Mobility Desk",
            tag = "Luxury SUV",
            rating = "4.8",
            imageKey = "train"
        ),
        GlobalOffer(
            id = "pkg_swiss",
            category = GlobalCategory.PACKAGES,
            title = "Swiss Alps Private Rail & Chalet",
            subtitle = "Zurich VIP arrival, Glacier Express Excellence Class & St. Moritz",
            originOrCity = "ZRH",
            destinationOrArea = "St. Moritz",
            durationOrNights = "5 Nights · All-In",
            priceInr = 890_000L,
            provider = "R India Curated",
            tag = "Signature",
            rating = "5.0",
            imageKey = "train"
        ),
        GlobalOffer(
            id = "pkg_maldives",
            category = GlobalCategory.PACKAGES,
            title = "Maldives Private Atoll Escape",
            subtitle = "Return seaplane transfer, overwater reserve villa & sunset yacht",
            originOrCity = "MLE",
            destinationOrArea = "Baa Atoll",
            durationOrNights = "4 Nights · Villa",
            priceInr = 740_000L,
            provider = "R India Curated",
            tag = "Island Private",
            rating = "4.9",
            imageKey = "hotel"
        ),
        GlobalOffer(
            id = "pkg_royal_rajasthan",
            category = GlobalCategory.PACKAGES,
            title = "Royal Rajasthan Heritage Circuit",
            subtitle = "Jaipur, Jodhpur & Udaipur luxury stays with private rail leg",
            originOrCity = "DEL",
            destinationOrArea = "Udaipur",
            durationOrNights = "6 Nights · Palace",
            priceInr = 425_000L,
            provider = "R India Curated",
            tag = "India Royal",
            rating = "4.9",
            imageKey = "train"
        )
    )

    val travelCards = listOf(
        TravelCardDesign(
            id = "card_black",
            name = "R INDIA BLACK CARD",
            tierSubtitle = "FLAGSHIP AVIATION · DEMO",
            maskedNumber = "••••  ••••  ••••  9042",
            fullDemoNumber = "5419  8820  4410  9042",
            holderName = "ARJUN MALHOTRA",
            expiry = "11/29",
            networkLabel = "GLOBAL CONCIERGE",
            annualLimitLabel = "Demo Travel Limit: ₹5.00 Cr",
            benefits = listOf(
                "Priority empty-leg & Gulfstream fleet access worldwide",
                "Complimentary satellite SOS hardware pairing plan",
                "24/7 dedicated aviation flight dispatcher",
                "Global tarmac Maybach transfers (6x per year)"
            ),
            styleKey = "BLACK"
        ),
        TravelCardDesign(
            id = "card_gold",
            name = "R INDIA GOLD CARD",
            tierSubtitle = "PRIVILEGE RAIL & LOUNGE · DEMO",
            maskedNumber = "••••  ••••  ••••  3187",
            fullDemoNumber = "4921  7705  1289  3187",
            holderName = "ARJUN MALHOTRA",
            expiry = "08/29",
            networkLabel = "EXECUTIVE PRIVILEGE",
            annualLimitLabel = "Demo Travel Limit: ₹1.50 Cr",
            benefits = listOf(
                "Confirmed concierge desk for 1A Rajdhani & Vande Bharat EC",
                "Unlimited international & domestic executive lounges",
                "Zero cancellation handling fee on hotel reservations",
                "2x R India Miles on every curated luxury booking"
            ),
            styleKey = "GOLD"
        ),
        TravelCardDesign(
            id = "card_travel",
            name = "R INDIA TRAVEL CARD",
            tierSubtitle = "SEAMLESS ITINERARY · DEMO",
            maskedNumber = "••••  ••••  ••••  6410",
            fullDemoNumber = "5280  3341  7802  6410",
            holderName = "ARJUN MALHOTRA",
            expiry = "05/28",
            networkLabel = "TRAVEL EXCLUSIVE",
            annualLimitLabel = "Demo Travel Limit: ₹75 L",
            benefits = listOf(
                "Unified flight, train, hotel & airport transfer checkout",
                "Automatic live GPS route sharing with trusted contacts",
                "Comprehensive trip delay & medical evacuation cover",
                "Zero UPI or bank-link exposure — travel desk only"
            ),
            styleKey = "TRAVEL"
        ),
        TravelCardDesign(
            id = "card_global",
            name = "R INDIA GLOBAL CARD",
            tierSubtitle = "WORLDWIDE HORIZON · DEMO",
            maskedNumber = "••••  ••••  ••••  7725",
            fullDemoNumber = "4539  6104  9930  7725",
            holderName = "ARJUN MALHOTRA",
            expiry = "02/30",
            networkLabel = "MULTI-CURRENCY DESK",
            annualLimitLabel = "Demo Travel Limit: ₹2.50 Cr",
            benefits = listOf(
                "Direct settlement across 140+ countries with authorized GDS",
                "Private butler service at 300+ partner luxury hotels",
                "Complimentary Farnborough & Jetex VIP salon access",
                "Priority satellite beacon relay on oceanic routes"
            ),
            styleKey = "GLOBAL"
        )
    )

    val liveTrackedAssets = listOf(
        LiveTrackedAsset(
            id = "track_jet_1",
            type = "JET",
            code = "VT-RGC · CH3500",
            title = "Private Charter · Mumbai to Dubai",
            originCode = "BOM",
            destinationCode = "DXB",
            originLat = 19.0896,
            originLon = 72.8656,
            destLat = 24.8964,
            destLon = 55.1614,
            progress = 0.62f,
            etaText = "1h 12m · 21:40 GST",
            speedText = "878 km/h",
            altitudeOrPlatform = "FL 430 · 43,000 ft",
            currentLocationName = "Over Arabian Sea (22.8°N, 61.7°E)",
            statusText = "Cruise · On Schedule",
            navSteps = listOf(
                "BOM General Aviation Terminal · Cleared",
                "Apron G4 Boarding · Completed",
                "Arabian Sea Waypoint DARAX · En Route",
                "DXB Jetex VIP Terminal · Salon 2 Assigned",
                "Range Rover SV Transfer · Confirmed"
            )
        ),
        LiveTrackedAsset(
            id = "track_train_1",
            type = "TRAIN",
            code = "12951 · PNR 4829104521",
            title = "Mumbai Tejas Rajdhani Express",
            originCode = "MMCT",
            destinationCode = "NDLS",
            originLat = 18.9690,
            originLon = 72.8193,
            destLat = 28.6429,
            destLon = 77.2191,
            progress = 0.48f,
            etaText = "08:32 IST (+4 min)",
            speedText = "118 km/h",
            altitudeOrPlatform = "Coach H1 · Berth 04 (1A)",
            currentLocationName = "Approaching Ratlam Jn (RTM)",
            statusText = "Running Live · Next Stop RTM",
            navSteps = listOf(
                "Mumbai Central (MMCT) Platform 5 · Departed 17:00",
                "Vadodara Jn (BRC) · Passed On Time",
                "Ratlam Jn (RTM) · Next Halt in 18 min",
                "Kota Jn (KOTA) · Scheduled 03:20 IST",
                "New Delhi (NDLS) Platform 3 · Arrival 08:32 IST"
            )
        ),
        LiveTrackedAsset(
            id = "track_flight_1",
            type = "FLIGHT",
            code = "RI-101 · FIRST",
            title = "Global Flight · Delhi to London",
            originCode = "DEL",
            destinationCode = "LHR",
            originLat = 28.5562,
            originLon = 77.1000,
            destLat = 51.2758,
            destLon = -0.7763,
            progress = 0.34f,
            etaText = "6h 08m · 14:15 GMT",
            speedText = "912 km/h",
            altitudeOrPlatform = "FL 380 · Terminal 3 Gate A4",
            currentLocationName = "Crossing Caspian Corridor",
            statusText = "Airborne · Satellite Telemetry",
            navSteps = listOf(
                "DEL Terminal 3 VIP Check-In · Cleared",
                "Lounge Horizon Private Gate · Departed",
                "Caspian Airspace Sector 4 · En Route",
                "LHR Windsor Suite Fast Track · Standby",
                "Chauffeur Pickup · Bay 2 West"
            )
        )
    )

    val defaultSatelliteStatus = SatelliteLinkStatus(
        hardwareCompatible = true,
        providerName = "Authorized LEO Satellite Relay (Demo)",
        modeLabel = "Standby · Ready for Emergency Relay",
        signalBars = 4,
        elevationDeg = 54,
        latencyMs = 42,
        constellation = "LEO-Band L/S · 6 Satellites in View",
        lastSyncLabel = "Just now"
    )

    fun seedBookings(): List<BookingEntity> = listOf(
        BookingEntity(
            id = "bk_jet_seed",
            category = "PRIVATE_JET",
            title = "Challenger 3500 · VT-RGC",
            subtitle = "Private Jet · One-Way · Super Midsize",
            routeOrLocation = "BOM → DXB",
            departureDate = "21 Dec 2026 · 18:30",
            passengerName = "Arjun Malhotra",
            passengerCount = 4,
            referenceCode = "RJ-88412",
            cardUsedId = "card_black",
            totalAmountInr = 1_755_000L,
            status = "IN_TRANSIT",
            seatOrTailInfo = "Tail VT-RGC · Full Cabin",
            gateOrPlatform = "BOM GA Apron G4",
            createdAt = System.currentTimeMillis() - 3_600_000L
        ),
        BookingEntity(
            id = "bk_train_seed",
            category = "TRAIN",
            title = "12951 Mumbai Tejas Rajdhani",
            subtitle = "Indian Railways · First AC (1A)",
            routeOrLocation = "MMCT → NDLS",
            departureDate = "24 Dec 2026 · 17:00",
            passengerName = "Arjun Malhotra",
            passengerCount = 2,
            referenceCode = "4829104521",
            cardUsedId = "card_gold",
            totalAmountInr = 10_370L,
            status = "CONFIRMED",
            seatOrTailInfo = "Coach H1 · Berth 04, 06",
            gateOrPlatform = "Platform 5",
            createdAt = System.currentTimeMillis() - 7_200_000L
        ),
        BookingEntity(
            id = "bk_hotel_seed",
            category = "HOTEL",
            title = "Taj Lake Palace · Royal Suite",
            subtitle = "Authorized Luxury Hotels · 2 Nights",
            routeOrLocation = "Udaipur · Lake Pichola",
            departureDate = "28 Dec 2026 · Check-in 14:00",
            passengerName = "Arjun Malhotra",
            passengerCount = 2,
            referenceCode = "RH-55209",
            cardUsedId = "card_global",
            totalAmountInr = 188_000L,
            status = "CONFIRMED",
            seatOrTailInfo = "Lake Facing Suite 302",
            gateOrPlatform = "Private Boat Jetty B",
            createdAt = System.currentTimeMillis() - 86_400_000L
        )
    )

    fun seedContacts(): List<EmergencyContactEntity> = listOf(
        EmergencyContactEntity(
            name = "Priya Malhotra",
            relation = "Spouse",
            phoneNumber = "+91 98201 77430",
            shareLiveLocation = true
        ),
        EmergencyContactEntity(
            name = "Vikram Nair",
            relation = "Executive Security",
            phoneNumber = "+91 98110 55902",
            shareLiveLocation = true
        )
    )

    fun seedCardStates(): List<TravelCardStateEntity> = listOf(
        TravelCardStateEntity("card_black", isFrozen = false, demoSpendInr = 2_480_000L, rewardPoints = 48_200),
        TravelCardStateEntity("card_gold", isFrozen = false, demoSpendInr = 342_500L, rewardPoints = 12_900),
        TravelCardStateEntity("card_travel", isFrozen = false, demoSpendInr = 128_000L, rewardPoints = 5_640),
        TravelCardStateEntity("card_global", isFrozen = false, demoSpendInr = 615_000L, rewardPoints = 19_450)
    )

    fun seedNotifications(): List<NotificationEntity> = listOf(
        NotificationEntity(
            title = "Charter VT-RGC In Transit",
            message = "Challenger 3500 (BOM → DXB) is cruising at FL 430. ETA 21:40 GST at Jetex VIP Terminal.",
            category = "LIVE",
            timestampLabel = "4 min ago",
            isUnread = true,
            createdAt = System.currentTimeMillis() - 240_000L
        ),
        NotificationEntity(
            title = "Rajdhani PNR Confirmed",
            message = "PNR 4829104521 assigned Coach H1, Berths 04 & 06 for 12951 Mumbai Tejas Rajdhani.",
            category = "BOOKING",
            timestampLabel = "2h ago",
            isUnread = true,
            createdAt = System.currentTimeMillis() - 7_200_000L
        ),
        NotificationEntity(
            title = "Satellite Constellation Ready",
            message = "Demo LEO relay link locked at 54° elevation. Emergency SOS beacon is in standby.",
            category = "SATELLITE",
            timestampLabel = "Today",
            isUnread = false,
            createdAt = System.currentTimeMillis() - 18_000_000L
        )
    )

    fun estimateDistanceKm(origin: Airport, dest: Airport): Int {
        val r = 6371.0
        val dLat = Math.toRadians(dest.lat - origin.lat)
        val dLon = Math.toRadians(dest.lon - origin.lon)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(origin.lat)) * cos(Math.toRadians(dest.lat)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (r * c).toInt().coerceAtLeast(320)
    }

    fun calculateJetCharterPrice(
        jet: PrivateJet,
        origin: Airport,
        dest: Airport,
        roundTrip: Boolean
    ): Pair<Int, Long> {
        val distanceKm = estimateDistanceKm(origin, dest)
        val flightHours = (distanceKm.toDouble() / jet.cruiseSpeedKmh.toDouble()).coerceAtLeast(1.2)
        val legPrice = (flightHours * jet.baseRatePerHourInr).roundToLong()
        val total = if (roundTrip) (legPrice * 1.85).roundToLong() else legPrice
        return distanceKm to total
    }

    fun calculateTrainRefund(totalInr: Long): Long {
        // Authorized Indian Railways demo refund policy: 80% refund prior to chart preparation
        return (totalInr * 0.80).roundToLong()
    }

    fun formatInr(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
        return "₹${formatter.format(amount)}"
    }
}
