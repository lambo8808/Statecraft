package com.example.simulation

object SimulationContent {

    fun initialRegions(party: PoliticalParty): List<ElectoralRegion> {
        val reformBias = when (party) {
            PoliticalParty.REFORMIST -> 3.5
            PoliticalParty.CENTRIST -> 0.5
            PoliticalParty.CONSERVATIVE -> -3.0
        }
        return listOf(
            ElectoralRegion(
                id = "capital_metro",
                name = "Capital Metro",
                shortCode = "CAP",
                electoralVotes = 48,
                topIssue = "Housing & Transit",
                demographicProfile = "Urban Professionals & Civil Service",
                incumbentSupport = (53.0 + reformBias).coerceIn(36.0, 66.0)
            ),
            ElectoralRegion(
                id = "north_belt",
                name = "Northern Belt",
                shortCode = "NBL",
                electoralVotes = 56,
                topIssue = "Manufacturing & Wages",
                demographicProfile = "Industrial Labor & Suburban Swing",
                incumbentSupport = (50.0 + reformBias * 0.4).coerceIn(36.0, 66.0)
            ),
            ElectoralRegion(
                id = "heartland",
                name = "Heartland Plains",
                shortCode = "HLP",
                electoralVotes = 42,
                topIssue = "Inflation & Farm Exports",
                demographicProfile = "Agrarian & Small Enterprise",
                incumbentSupport = (49.5 - reformBias * 0.9).coerceIn(36.0, 66.0)
            ),
            ElectoralRegion(
                id = "sunbelt_coast",
                name = "Sunbelt Coast",
                shortCode = "SBC",
                electoralVotes = 52,
                topIssue = "Tech Growth & Energy Grid",
                demographicProfile = "Fast-Growing Tech & Coastal Suburbs",
                incumbentSupport = (51.5 + reformBias * 0.5).coerceIn(36.0, 66.0)
            ),
            ElectoralRegion(
                id = "mountain_west",
                name = "Mountain Frontier",
                shortCode = "MNF",
                electoralVotes = 30,
                topIssue = "Energy Independence & Taxes",
                demographicProfile = "Resource Extraction & Independents",
                incumbentSupport = (49.0 - reformBias * 0.8).coerceIn(36.0, 66.0)
            ),
            ElectoralRegion(
                id = "southern_ports",
                name = "Southern Ports",
                shortCode = "SPT",
                electoralVotes = 42,
                topIssue = "Maritime Trade & Healthcare",
                demographicProfile = "Port Logistics & Retiree Communities",
                incumbentSupport = (50.5 - reformBias * 0.2).coerceIn(36.0, 66.0)
            )
        )
    }

    val billCatalog: List<PolicyBill> = listOf(
        PolicyBill(
            id = "grid_modernization",
            billCode = "H.R. 104",
            title = "Sovereign Power Grid Modernization Act",
            domain = PolicyDomain.ENERGY,
            sponsor = "Sen. Mara Lindqvist (Energy Chair)",
            summary = "Funds high-voltage regional interconnects, battery storage corridors, and industrial grid hardening across Aurelia.",
            senateVotesFor = 61,
            capitalCost = 8,
            immediateTreasury = -18.0,
            monthlyTreasuryDelta = -0.9,
            gdpDelta = 0.45,
            inflationDelta = -0.25,
            approvalDelta = 2.6,
            stabilityDelta = 3.0,
            congressDelta = 2.0,
            regionalBoosts = mapOf("sunbelt_coast" to 3.2, "north_belt" to 2.0, "mountain_west" to 1.5)
        ),
        PolicyBill(
            id = "semiconductor_shield",
            billCode = "S. 219",
            title = "Aurelian Semiconductor & Foundry Shield",
            domain = PolicyDomain.ECONOMY,
            sponsor = "Rep. Devon Brooks (Commerce)",
            summary = "Provides matching fab construction credits and domestic supply-chain guarantees to insulate high-tech exports.",
            senateVotesFor = 66,
            capitalCost = 10,
            immediateTreasury = -24.0,
            monthlyTreasuryDelta = -0.7,
            gdpDelta = 0.65,
            inflationDelta = -0.15,
            approvalDelta = 3.1,
            stabilityDelta = 2.2,
            congressDelta = 3.5,
            regionalBoosts = mapOf("sunbelt_coast" to 4.0, "capital_metro" to 2.4, "north_belt" to 2.8)
        ),
        PolicyBill(
            id = "clinic_access_compact",
            billCode = "H.R. 312",
            title = "Community Clinic & Prescription Cap Act",
            domain = PolicyDomain.HEALTHCARE,
            sponsor = "Sen. Priya Nair (Health Committee)",
            summary = "Caps essential chronic medication prices and expands rural emergency clinics via negotiated federal pools.",
            senateVotesFor = 54,
            capitalCost = 11,
            immediateTreasury = -14.0,
            monthlyTreasuryDelta = -1.6,
            gdpDelta = 0.12,
            inflationDelta = -0.35,
            approvalDelta = 4.5,
            stabilityDelta = 3.5,
            congressDelta = -1.5,
            regionalBoosts = mapOf("southern_ports" to 4.2, "north_belt" to 3.0, "capital_metro" to 2.5)
        ),
        PolicyBill(
            id = "freight_corridor_bond",
            billCode = "S. 340",
            title = "Inter-Regional Freight & Port Rail Bill",
            domain = PolicyDomain.ECONOMY,
            sponsor = "Rep. Hector Alvarez (Transport)",
            summary = "Upgrades deep-water terminals in the Southern Ports and electrifies heavy freight lines through the Heartland.",
            senateVotesFor = 64,
            capitalCost = 9,
            immediateTreasury = -20.0,
            monthlyTreasuryDelta = -0.6,
            gdpDelta = 0.55,
            inflationDelta = -0.30,
            approvalDelta = 2.8,
            stabilityDelta = 2.0,
            congressDelta = 3.0,
            regionalBoosts = mapOf("southern_ports" to 3.8, "heartland" to 3.4, "north_belt" to 2.2)
        ),
        PolicyBill(
            id = "corporate_minimum_tax",
            billCode = "H.R. 418",
            title = "Multinational Corporate Minimum Levy",
            domain = PolicyDomain.ECONOMY,
            sponsor = "Rep. Naomi Chen (Ways & Means)",
            summary = "Closes offshore profit-shifting loopholes with a 15% floor on book profits, replenishing the federal treasury.",
            senateVotesFor = 52,
            capitalCost = 12,
            immediateTreasury = 22.0,
            monthlyTreasuryDelta = 2.4,
            gdpDelta = -0.25,
            inflationDelta = -0.20,
            approvalDelta = 1.9,
            stabilityDelta = 1.2,
            congressDelta = -3.0,
            regionalBoosts = mapOf("capital_metro" to 2.6, "north_belt" to 2.2, "sunbelt_coast" to -2.2)
        ),
        PolicyBill(
            id = "maritime_deterrence",
            billCode = "S. 455",
            title = "Maritime Patrol & Cyber Command Act",
            domain = PolicyDomain.DEFENSE,
            sponsor = "Sen. Arthur Vance-Kerr (Armed Services)",
            summary = "Modernizes autonomous naval reconnaissance and establishes an executive cyber defense shield for banks and utilities.",
            senateVotesFor = 68,
            capitalCost = 8,
            immediateTreasury = -16.0,
            monthlyTreasuryDelta = -1.2,
            gdpDelta = 0.15,
            inflationDelta = 0.10,
            approvalDelta = 1.6,
            stabilityDelta = 4.0,
            congressDelta = 3.5,
            regionalBoosts = mapOf("mountain_west" to 3.5, "southern_ports" to 2.8, "heartland" to 1.8)
        ),
        PolicyBill(
            id = "small_business_relief",
            billCode = "H.R. 502",
            title = "Main Street Payroll Credit & Licensing Reform",
            domain = PolicyDomain.ECONOMY,
            sponsor = "Rep. Caleb Mercer (Small Business)",
            summary = "Streamlines inter-regional business licensing and cuts first-year payroll levies for employers under 100 staff.",
            senateVotesFor = 59,
            capitalCost = 9,
            immediateTreasury = -12.0,
            monthlyTreasuryDelta = -1.1,
            gdpDelta = 0.50,
            inflationDelta = 0.15,
            approvalDelta = 3.2,
            stabilityDelta = 1.5,
            congressDelta = 2.5,
            regionalBoosts = mapOf("heartland" to 4.0, "mountain_west" to 3.4, "sunbelt_coast" to 2.4)
        ),
        PolicyBill(
            id = "vocational_stem_compact",
            billCode = "S. 588",
            title = "National Apprenticeship & Applied STEM Compact",
            domain = PolicyDomain.EDUCATION,
            sponsor = "Sen. Tessa Holloway (Education)",
            summary = "Co-funds tuition-free industrial robotics, nursing, and grid-engineering fellowships in partnership with regional colleges.",
            senateVotesFor = 65,
            capitalCost = 8,
            immediateTreasury = -10.0,
            monthlyTreasuryDelta = -0.8,
            gdpDelta = 0.40,
            inflationDelta = -0.10,
            approvalDelta = 3.4,
            stabilityDelta = 2.6,
            congressDelta = 3.0,
            regionalBoosts = mapOf("north_belt" to 3.6, "capital_metro" to 2.5, "heartland" to 2.0)
        ),
        PolicyBill(
            id = "housing_supply_charter",
            billCode = "H.R. 614",
            title = "Metropolitan Transit-Oriented Housing Charter",
            domain = PolicyDomain.ECONOMY,
            sponsor = "Rep. Sofia Delgado (Urban Policy)",
            summary = "Rewards municipalities that fast-track multifamily permits near transit corridors with federal infrastructure bonuses.",
            senateVotesFor = 55,
            capitalCost = 10,
            immediateTreasury = -11.0,
            monthlyTreasuryDelta = -0.5,
            gdpDelta = 0.35,
            inflationDelta = -0.45,
            approvalDelta = 3.0,
            stabilityDelta = 2.2,
            congressDelta = -1.0,
            regionalBoosts = mapOf("capital_metro" to 4.5, "sunbelt_coast" to 3.6, "heartland" to -1.2)
        ),
        PolicyBill(
            id = "clean_nuclear_baseload",
            billCode = "S. 672",
            title = "Next-Gen Modular Nuclear & Hydro Licensing",
            domain = PolicyDomain.ENERGY,
            sponsor = "Sen. Graham Sterling (Science)",
            summary = "Cuts approval timelines for small modular reactors and pumped-hydro reservoirs to lower wholesale electricity prices.",
            senateVotesFor = 60,
            capitalCost = 9,
            immediateTreasury = -15.0,
            monthlyTreasuryDelta = -0.4,
            gdpDelta = 0.42,
            inflationDelta = -0.40,
            approvalDelta = 2.2,
            stabilityDelta = 2.5,
            congressDelta = 2.2,
            regionalBoosts = mapOf("mountain_west" to 4.0, "north_belt" to 2.5, "sunbelt_coast" to 1.8)
        ),
        PolicyBill(
            id = "judicial_transparency_act",
            billCode = "H.R. 719",
            title = "Public Procurement & Ethics Transparency Act",
            domain = PolicyDomain.JUSTICE,
            sponsor = "Rep. Miriam Okafor (Oversight)",
            summary = "Mandates open real-time ledgers for federal contractors and strengthens independent inspector-general audits.",
            senateVotesFor = 63,
            capitalCost = 7,
            immediateTreasury = 6.0,
            monthlyTreasuryDelta = 0.8,
            gdpDelta = 0.08,
            inflationDelta = -0.05,
            approvalDelta = 3.6,
            stabilityDelta = 4.2,
            congressDelta = -1.2,
            regionalBoosts = mapOf("capital_metro" to 3.2, "heartland" to 2.5, "southern_ports" to 2.2)
        ),
        PolicyBill(
            id = "agri_export_stabilizer",
            billCode = "S. 780",
            title = "Heartland Grain Reserve & Export Credit Act",
            domain = PolicyDomain.ECONOMY,
            sponsor = "Sen. Wyatt Boone (Agriculture)",
            summary = "Creates a strategic drought insurance pool and opens export credit lines for Aurelian agricultural cooperatives.",
            senateVotesFor = 58,
            capitalCost = 8,
            immediateTreasury = -9.0,
            monthlyTreasuryDelta = -0.6,
            gdpDelta = 0.25,
            inflationDelta = -0.25,
            approvalDelta = 2.1,
            stabilityDelta = 2.0,
            congressDelta = 2.0,
            regionalBoosts = mapOf("heartland" to 5.0, "mountain_west" to 2.5, "capital_metro" to -0.8)
        ),
        PolicyBill(
            id = "digital_privacy_rights",
            billCode = "H.R. 825",
            title = "Citizen Digital Privacy & Algorithmic Audit Bill",
            domain = PolicyDomain.JUSTICE,
            sponsor = "Rep. Owen Park (Judiciary)",
            summary = "Establishes data portability, strict broker consent rules, and transparency standards for automated credit scoring.",
            senateVotesFor = 62,
            capitalCost = 9,
            immediateTreasury = -2.0,
            monthlyTreasuryDelta = -0.1,
            gdpDelta = -0.08,
            inflationDelta = 0.0,
            approvalDelta = 3.5,
            stabilityDelta = 3.4,
            congressDelta = 1.5,
            regionalBoosts = mapOf("capital_metro" to 3.4, "sunbelt_coast" to 2.0, "north_belt" to 2.4)
        ),
        PolicyBill(
            id = "sovereign_debt_brake",
            billCode = "S. 891",
            title = "Fiscal Consolidation & Bond Confidence Pact",
            domain = PolicyDomain.ECONOMY,
            sponsor = "Sen. Evelyn Vance-Holt (Finance)",
            summary = "Trims discretionary overhead by 6% and locks automatic surplus triggers to calm sovereign bond markets.",
            senateVotesFor = 53,
            capitalCost = 11,
            immediateTreasury = 28.0,
            monthlyTreasuryDelta = 2.2,
            gdpDelta = -0.30,
            inflationDelta = -0.55,
            approvalDelta = -1.8,
            stabilityDelta = 2.4,
            congressDelta = 1.8,
            regionalBoosts = mapOf("heartland" to 2.6, "mountain_west" to 2.8, "capital_metro" to -2.6)
        )
    )

    val crisisCatalog: List<HotlineCrisis> = listOf(
        HotlineCrisis(
            id = "central_bank_standoff",
            callerName = "Chairwoman Helen Kowalski",
            department = "CENTRAL BANK OF AURELIA",
            urgencyCode = "FLASH • MONETARY",
            title = "Emergency Rate Hike Warning",
            transcript = "\"Mr./Madam President, core services inflation just printed hot. The Board meets in six hours—if we hike 75 basis points, mortgages freeze; if we hold, bond yields may spike. What signal is the Executive sending?\"",
            options = listOf(
                CrisisOption(
                    id = "back_independence",
                    label = "Back Central Bank Independence",
                    doctrine = "Market Credibility",
                    capitalCost = 4,
                    approvalDelta = -2.2,
                    treasuryDelta = 10.0,
                    gdpDelta = -0.35,
                    inflationDelta = -0.9,
                    stabilityDelta = 4.0,
                    congressDelta = 2.5,
                    standingDelta = 4.0,
                    outcomeHeadline = "President backs Central Bank tightening; inflation expectations cool sharply."
                ),
                CrisisOption(
                    id = "supply_accord",
                    label = "Co-Announce Supply-Side Tariff Relief",
                    doctrine = "Pragmatic Coordination",
                    capitalCost = 9,
                    approvalDelta = 2.4,
                    treasuryDelta = -12.0,
                    gdpDelta = 0.25,
                    inflationDelta = -0.55,
                    stabilityDelta = 2.0,
                    congressDelta = 1.0,
                    standingDelta = 2.0,
                    outcomeHeadline = "Treasury & Central Bank unveil joint supply-cost package to tame prices."
                ),
                CrisisOption(
                    id = "public_pressure",
                    label = "Publicly Urge Rate Pause for Workers",
                    doctrine = "Populist Pressure",
                    capitalCost = 0,
                    approvalDelta = 3.2,
                    treasuryDelta = -8.0,
                    gdpDelta = 0.20,
                    inflationDelta = 0.65,
                    stabilityDelta = -3.8,
                    congressDelta = -2.0,
                    standingDelta = -4.0,
                    outcomeHeadline = "White House clashes with Central Bank; equities rally as bond yields jump."
                )
            )
        ),
        HotlineCrisis(
            id = "strait_shipping_crisis",
            callerName = "Admiral Dana Vance",
            department = "JOINT DEFENSE COMMAND",
            urgencyCode = "RED LINE • MARITIME",
            title = "Northern Strait Freighter Seizure",
            transcript = "\"Two Aurelian container vessels carrying refinery components were detained by an armed coastal patrol in the Northern Strait. Freight insurance rates tripled in forty minutes. Awaiting your Rules of Engagement.\"",
            options = listOf(
                CrisisOption(
                    id = "naval_escort",
                    label = "Deploy Allied Naval Escort Group",
                    doctrine = "Deterrence",
                    capitalCost = 8,
                    approvalDelta = 3.5,
                    treasuryDelta = -15.0,
                    gdpDelta = 0.15,
                    inflationDelta = -0.25,
                    stabilityDelta = 2.5,
                    congressDelta = 3.0,
                    standingDelta = 5.5,
                    outcomeHeadline = "Aurelian destroyers escort commercial convoy through Northern Strait without shots fired."
                ),
                CrisisOption(
                    id = "backchannel_envoy",
                    label = "Dispatch Emergency Diplomatic Envoy",
                    doctrine = "De-escalation",
                    capitalCost = 6,
                    approvalDelta = 1.2,
                    treasuryDelta = -4.0,
                    gdpDelta = -0.10,
                    inflationDelta = 0.15,
                    stabilityDelta = 3.0,
                    congressDelta = 0.5,
                    standingDelta = 3.0,
                    outcomeHeadline = "48-hour diplomatic marathon secures vessel release via maritime tribunal."
                ),
                CrisisOption(
                    id = "strategic_reserve",
                    label = "Reroute Cargo & Tap Strategic Reserves",
                    doctrine = "Domestic Buffer",
                    capitalCost = 4,
                    approvalDelta = -0.8,
                    treasuryDelta = -18.0,
                    gdpDelta = -0.20,
                    inflationDelta = -0.15,
                    stabilityDelta = 1.0,
                    congressDelta = -1.5,
                    standingDelta = -2.5,
                    outcomeHeadline = "Executive taps energy reserves while shippers reroute around contested strait."
                )
            )
        ),
        HotlineCrisis(
            id = "grid_cyber_intrusion",
            callerName = "Director Rafael Costa",
            department = "CYBER & INFRASTRUCTURE SHIELD",
            urgencyCode = "PRIORITY 1 • CYBER",
            title = "Regional Substation Malware Alert",
            transcript = "\"We detected dormant wiper code inside three Northern Belt substation controllers. Taking them offline prevents hardware destruction but triggers rolling 4-hour blackouts during rush hour.\"",
            options = listOf(
                CrisisOption(
                    id = "controlled_isolation",
                    label = "Authorize Controlled Isolation & Disclosure",
                    doctrine = "Resilient Candor",
                    capitalCost = 7,
                    approvalDelta = 1.8,
                    treasuryDelta = -9.0,
                    gdpDelta = -0.15,
                    inflationDelta = 0.05,
                    stabilityDelta = 4.5,
                    congressDelta = 2.5,
                    standingDelta = 3.0,
                    outcomeHeadline = "Grid operators purge cyber intrusion safely; brief blackouts praised for averting catastrophe."
                ),
                CrisisOption(
                    id = "silent_patch",
                    label = "Attempt Live Hot-Patch Without Outage",
                    doctrine = "High-Risk Containment",
                    capitalCost = 5,
                    approvalDelta = 2.6,
                    treasuryDelta = -4.0,
                    gdpDelta = 0.05,
                    inflationDelta = 0.0,
                    stabilityDelta = -2.0,
                    congressDelta = 0.0,
                    standingDelta = 1.0,
                    outcomeHeadline = "Cyber teams neutralize substation malware live; oversight committee demands briefings."
                ),
                CrisisOption(
                    id = "emergency_cyber_fund",
                    label = "Invoke Emergency Defense Production Retrofit",
                    doctrine = "Full Modernization",
                    capitalCost = 10,
                    approvalDelta = 3.4,
                    treasuryDelta = -22.0,
                    gdpDelta = 0.20,
                    inflationDelta = 0.10,
                    stabilityDelta = 5.0,
                    congressDelta = 3.0,
                    standingDelta = 3.5,
                    outcomeHeadline = "President activates national grid hardening retrofit after thwarted cyber attack."
                )
            )
        ),
        HotlineCrisis(
            id = "port_union_strike",
            callerName = "Secretary Naomi Mercer",
            department = "DEPARTMENT OF LABOR & TRADE",
            urgencyCode = "URGENT • ECONOMIC",
            title = "Southern Ports Automation Walkout",
            transcript = "\"Thirty-two thousand dockworkers walked off cranes at dawn over automated gantry contracts. Retailers estimate $1.8B/day in stalled inventory if gates stay shut through Friday.\"",
            options = listOf(
                CrisisOption(
                    id = "mediate_retraining",
                    label = "Broker Wage & Retraining Accord",
                    doctrine = "Tripartite Mediation",
                    capitalCost = 10,
                    approvalDelta = 4.2,
                    treasuryDelta = -14.0,
                    gdpDelta = 0.25,
                    inflationDelta = -0.20,
                    stabilityDelta = 4.0,
                    congressDelta = 2.0,
                    standingDelta = 1.5,
                    outcomeHeadline = "Ports reopen within 36 hours under landmark presidential labor-automation compact."
                ),
                CrisisOption(
                    id = "cooling_off_order",
                    label = "Invoke 60-Day Statutory Cooling-Off Period",
                    doctrine = "Executive Continuity",
                    capitalCost = 6,
                    approvalDelta = -2.4,
                    treasuryDelta = 2.0,
                    gdpDelta = 0.30,
                    inflationDelta = -0.30,
                    stabilityDelta = -2.5,
                    congressDelta = 1.5,
                    standingDelta = 1.0,
                    outcomeHeadline = "Executive cooling-off order restores freight flow amid fierce union protests."
                ),
                CrisisOption(
                    id = "let_bargain",
                    label = "Stay Out & Protect Collective Bargaining",
                    doctrine = "Non-Intervention",
                    capitalCost = 2,
                    approvalDelta = 0.6,
                    treasuryDelta = -6.0,
                    gdpDelta = -0.45,
                    inflationDelta = 0.45,
                    stabilityDelta = -1.5,
                    congressDelta = -1.0,
                    standingDelta = -0.5,
                    outcomeHeadline = "Week-long port standoff slows supply chains before private settlement emerges."
                )
            )
        ),
        HotlineCrisis(
            id = "sovereign_rating_watch",
            callerName = "Secretary Julian Alverez",
            department = "TREASURY DEPARTMENT",
            urgencyCode = "MARKET ALERT • FISCAL",
            title = "Credit Agencies Issue Negative Outlook",
            transcript = "\"Two global ratings agencies just put Aurelian 10-year bonds on negative watch citing entitlement drift and legislative brinkmanship. Tomorrow's Treasury auction needs reassurance.\"",
            options = listOf(
                CrisisOption(
                    id = "bipartisan_commission",
                    label = "Convene Bipartisan Fiscal Compact",
                    doctrine = "Institutional Reform",
                    capitalCost = 9,
                    approvalDelta = 2.0,
                    treasuryDelta = 18.0,
                    gdpDelta = 0.15,
                    inflationDelta = -0.35,
                    stabilityDelta = 3.5,
                    congressDelta = 4.5,
                    standingDelta = 4.0,
                    outcomeHeadline = "Bipartisan deficit framework steadies bond auction; yields retreat 18 bps."
                ),
                CrisisOption(
                    id = "freeze_overhead",
                    label = "Order Immediate 5% Agency Hiring Freeze",
                    doctrine = "Austerity Signal",
                    capitalCost = 5,
                    approvalDelta = -1.6,
                    treasuryDelta = 24.0,
                    gdpDelta = -0.20,
                    inflationDelta = -0.40,
                    stabilityDelta = 1.5,
                    congressDelta = 1.5,
                    standingDelta = 3.0,
                    outcomeHeadline = "Executive spending freeze reassures bondholders while sparking civil service pushback."
                ),
                CrisisOption(
                    id = "pro_growth_defense",
                    label = "Reject Austerity & Champion Growth Plan",
                    doctrine = "Expansionist Defense",
                    capitalCost = 3,
                    approvalDelta = 1.8,
                    treasuryDelta = -10.0,
                    gdpDelta = 0.30,
                    inflationDelta = 0.35,
                    stabilityDelta = -2.2,
                    congressDelta = -2.0,
                    standingDelta = -2.5,
                    outcomeHeadline = "President dismisses ratings warning; borrowing costs tick higher on fiscal debate."
                )
            )
        ),
        HotlineCrisis(
            id = "heartland_drought_shock",
            callerName = "Governor Elaine Cho",
            department = "HEARTLAND EMERGENCY COMPACT",
            urgencyCode = "DISASTER • CLIMATE",
            title = "Severe Aquifer & Harvest Emergency",
            transcript = "\"Four weeks of 41°C heat have scorched the Heartland wheat belt. Grocery chains are already warning of double-digit food inflation by autumn without emergency irrigation and relief.\"",
            options = listOf(
                CrisisOption(
                    id = "disaster_bridge_loans",
                    label = "Release Emergency Relief & Grain Reserve",
                    doctrine = "Rapid Stabilization",
                    capitalCost = 7,
                    approvalDelta = 4.0,
                    treasuryDelta = -18.0,
                    gdpDelta = 0.10,
                    inflationDelta = -0.45,
                    stabilityDelta = 4.0,
                    congressDelta = 3.0,
                    standingDelta = 1.5,
                    outcomeHeadline = "Federal grain release & farm bridge loans curb food inflation spike."
                ),
                CrisisOption(
                    id = "water_pipeline_pact",
                    label = "Launch Inter-State Water & Drip Tech Pact",
                    doctrine = "Structural Adaptation",
                    capitalCost = 10,
                    approvalDelta = 3.2,
                    treasuryDelta = -24.0,
                    gdpDelta = 0.30,
                    inflationDelta = -0.30,
                    stabilityDelta = 3.5,
                    congressDelta = 2.0,
                    standingDelta = 2.5,
                    outcomeHeadline = "Long-term Heartland water modernization earns cross-party governor praise."
                ),
                CrisisOption(
                    id = "import_waiver",
                    label = "Lift Food Import Quotas Temporarily",
                    doctrine = "Consumer Relief",
                    capitalCost = 4,
                    approvalDelta = 0.5,
                    treasuryDelta = -3.0,
                    gdpDelta = -0.05,
                    inflationDelta = -0.55,
                    stabilityDelta = -1.2,
                    congressDelta = -2.2,
                    standingDelta = 2.0,
                    outcomeHeadline = "Temporary food import waiver keeps supermarket prices flat; farm lobbies furious."
                )
            )
        ),
        HotlineCrisis(
            id = "cabinet_ethics_leak",
            callerName = "Press Secretary Maya Lin",
            department = "WEST WING PRESS OFFICE",
            urgencyCode = "BREAKING • MEDIA",
            title = "Procurement Lobbying Leak Hits Front Page",
            transcript = "\"The Aurelian Herald goes to print in 90 minutes with emails showing a Deputy Infrastructure Minister dined with a shortlisted bridge contractor. Opposition leaders are already calling for hearings.\"",
            options = listOf(
                CrisisOption(
                    id = "dismiss_and_audit",
                    label = "Demand Immediate Resignation & Open Audit",
                    doctrine = "Zero Tolerance",
                    capitalCost = 6,
                    approvalDelta = 2.8,
                    treasuryDelta = -2.0,
                    gdpDelta = 0.0,
                    inflationDelta = 0.0,
                    stabilityDelta = 4.2,
                    congressDelta = 2.0,
                    standingDelta = 2.0,
                    outcomeHeadline = "Swift presidential dismissal & open contract audit defuse West Wing ethics storm."
                ),
                CrisisOption(
                    id = "inspector_review",
                    label = "Suspend Official Pending Independent Review",
                    doctrine = "Due Process",
                    capitalCost = 4,
                    approvalDelta = 0.4,
                    treasuryDelta = 0.0,
                    gdpDelta = 0.0,
                    inflationDelta = 0.0,
                    stabilityDelta = 1.0,
                    congressDelta = -0.8,
                    standingDelta = 0.5,
                    outcomeHeadline = "White House refers procurement emails to Inspector General; press coverage lingers."
                ),
                CrisisOption(
                    id = "defend_deputy",
                    label = "Stand By Deputy & Call Leak Partisan",
                    doctrine = "Counter-Attack",
                    capitalCost = 0,
                    approvalDelta = -4.2,
                    treasuryDelta = 0.0,
                    gdpDelta = 0.0,
                    inflationDelta = 0.0,
                    stabilityDelta = -4.5,
                    congressDelta = -4.0,
                    standingDelta = -1.5,
                    outcomeHeadline = "Defiant West Wing response fuels week-long Senate inquiry and approval dip."
                )
            )
        ),
        HotlineCrisis(
            id = "trade_summit_ultimatum",
            callerName = "Amb. Elena Rostova",
            department = "FOREIGN MINISTRY",
            urgencyCode = "DIPLOMATIC • TRADE",
            title = "Pacific Trade Bloc Tariff Ultimatum",
            transcript = "\"Our largest export partner just threatened a 20% retaliatory tariff on Aurelian precision machinery unless we open domestic cloud-procurement tenders within ten days.\"",
            options = listOf(
                CrisisOption(
                    id = "reciprocal_accord",
                    label = "Negotiate Reciprocal Digital & Industrial Pact",
                    doctrine = "Smart Trade",
                    capitalCost = 9,
                    approvalDelta = 2.5,
                    treasuryDelta = 12.0,
                    gdpDelta = 0.45,
                    inflationDelta = -0.25,
                    stabilityDelta = 2.5,
                    congressDelta = 2.5,
                    standingDelta = 5.0,
                    outcomeHeadline = "Landmark reciprocal trade accord averts tariff war and lifts manufacturing orders."
                ),
                CrisisOption(
                    id = "counter_tariffs",
                    label = "Hold Firm & Prepare Targeted Counter-Tariffs",
                    doctrine = "Economic Sovereignty",
                    capitalCost = 6,
                    approvalDelta = 2.2,
                    treasuryDelta = 8.0,
                    gdpDelta = -0.30,
                    inflationDelta = 0.40,
                    stabilityDelta = 0.8,
                    congressDelta = 1.5,
                    standingDelta = -3.0,
                    outcomeHeadline = "Tough trade stance cheers industrial belt even as consumer import costs edge up."
                ),
                CrisisOption(
                    id = "grant_concession",
                    label = "Open Cloud Tenders to Preserve Exports",
                    doctrine = "De-escalation",
                    capitalCost = 3,
                    approvalDelta = -1.8,
                    treasuryDelta = 4.0,
                    gdpDelta = 0.20,
                    inflationDelta = -0.15,
                    stabilityDelta = -1.5,
                    congressDelta = -2.5,
                    standingDelta = 2.5,
                    outcomeHeadline = "Trade concessions keep factories humming but draw bipartisan national-security criticism."
                )
            )
        )
    )

    fun buildDynamicDebate(state: SimulationUiState): List<DebateQuestion> {
        val inflationNote = if (state.inflation <= 3.0) {
            "Fact-check: Inflation stands at a disciplined ${String.format("%.1f", state.inflation)}% — bolsters your credibility."
        } else {
            "Fact-check: Elevated ${String.format("%.1f", state.inflation)}% inflation gives Sen. Thorne ammunition."
        }
        val gdpNote = if (state.gdpGrowth >= 2.2) {
            "Fact-check: Strong ${String.format("%.1f", state.gdpGrowth)}% GDP growth backs your expansion record."
        } else {
            "Fact-check: Sluggish ${String.format("%.1f", state.gdpGrowth)}% growth puts pressure on your economic defense."
        }
        val billsNote = if (state.billsSignedCount >= 4) {
            "Fact-check: ${state.billsSignedCount} enacted laws demonstrate legislative delivery."
        } else {
            "Fact-check: Only ${state.billsSignedCount} major laws signed; critics cite Capitol gridlock."
        }

        val inflationBonus = if (state.inflation <= 3.0) 1.6 else -0.8
        val gdpBonus = if (state.gdpGrowth >= 2.2) 1.8 else -0.7
        val billBonus = if (state.billsSignedCount >= 4) 1.5 else -0.6

        return listOf(
            DebateQuestion(
                roundNumber = 1,
                moderator = "Clara Vance • Aurelian National Broadcast",
                prompt = "\"President ${state.presidentName}, families in the Northern Belt and Heartland still watch grocery and energy bills closely. With inflation at ${String.format("%.1f", state.inflation)}% and GDP growth at ${String.format("%.1f", state.gdpGrowth)}%, why should voters trust you with another four years?\"",
                choices = listOf(
                    DebateChoice(
                        label = "Run on Your Hard Economic Numbers",
                        stance = "Data-Driven Record",
                        nationalSwing = 1.4 + gdpBonus + inflationBonus * 0.5,
                        targetRegionId = "north_belt",
                        regionalSwing = 2.8 + gdpBonus,
                        factCheckNote = "$gdpNote $inflationNote"
                    ),
                    DebateChoice(
                        label = "Pivot to Future Middle-Class Tax & Cost Relief",
                        stance = "Forward Vision",
                        nationalSwing = 2.1,
                        targetRegionId = "heartland",
                        regionalSwing = 3.2,
                        factCheckNote = "Swing voters respond well to concrete household relief pledges."
                    ),
                    DebateChoice(
                        label = "Attack Challenger Thorne's Unfunded Promises",
                        stance = "Sharp Counter-Punch",
                        nationalSwing = 1.6,
                        targetRegionId = "sunbelt_coast",
                        regionalSwing = 2.9,
                        factCheckNote = "Fiscal moderates applaud scrutiny of challenger deficit math."
                    )
                )
            ),
            DebateQuestion(
                roundNumber = 2,
                moderator = "David Okonkwo • Capitol Wire",
                prompt = "\"You have signed ${state.billsSignedCount} major bills and handled ${state.crisesResolvedCount} national crises on the Resolute Desk. Sen. Thorne claims Washington is too divided. Can you actually pass reforms next term?\"",
                choices = listOf(
                    DebateChoice(
                        label = "Cite Enacted Laws & Bipartisan Results",
                        stance = "Proven Governance",
                        nationalSwing = 1.5 + billBonus,
                        targetRegionId = "capital_metro",
                        regionalSwing = 3.0 + billBonus,
                        factCheckNote = billsNote
                    ),
                    DebateChoice(
                        label = "Highlight Steady Leadership During Crises",
                        stance = "Commander-in-Chief",
                        nationalSwing = 2.2,
                        targetRegionId = "mountain_west",
                        regionalSwing = 3.1,
                        factCheckNote = "Crisis poise resonates strongly with undecided independents."
                    ),
                    DebateChoice(
                        label = "Promise Bold Executive Action If Congress Stalls",
                        stance = "Decisive Mandate",
                        nationalSwing = 1.4,
                        targetRegionId = "southern_ports",
                        regionalSwing = 2.6,
                        factCheckNote = "Energizes your base while slightly cautioning institutionalists."
                    )
                )
            ),
            DebateQuestion(
                roundNumber = 3,
                moderator = "Clara Vance • Closing Statement",
                prompt = "\"Final 60 seconds: Every region from the Sunbelt Coast to the Southern Ports is watching. What is your closing case to the citizens of Aurelia?\"",
                choices = listOf(
                    DebateChoice(
                        label = "Unity, Institutional Strength & Shared Prosperity",
                        stance = "Statesperson Closing",
                        nationalSwing = 2.3,
                        targetRegionId = "capital_metro",
                        regionalSwing = 2.4,
                        factCheckNote = "Broad suburban & moderate surge in post-debate snap polls."
                    ),
                    DebateChoice(
                        label = "Industrial Renewal & Protecting Working Families",
                        stance = "Blue-Collar Closing",
                        nationalSwing = 2.0,
                        targetRegionId = "north_belt",
                        regionalSwing = 4.0,
                        factCheckNote = "Strong snap-poll jump across Northern Belt and Southern Ports."
                    ),
                    DebateChoice(
                        label = "Innovation, Clean Grid & Global Leadership",
                        stance = "Next-Century Closing",
                        nationalSwing = 2.0,
                        targetRegionId = "sunbelt_coast",
                        regionalSwing = 3.9,
                        factCheckNote = "High-turnout enthusiasm across Sunbelt Coast and younger voters."
                    )
                )
            )
        )
    }
}
