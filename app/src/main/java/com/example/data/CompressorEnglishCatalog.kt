package com.example.data

data class LocalizedCompressorContent(
    val isEnglish: Boolean,
    val titleMain: String,
    val titleSecondary: String,
    val summaryOverview: String,
    val generalSpecs: List<SpecRow>,
    val motorSpecsCommon: List<SpecRow>,
    val motor50HzSpecs: List<SpecRow>,
    val motor60HzSpecs: List<SpecRow>,
    val safetyParameters: List<SafetySpecRow>,
    val safetyOperatingPrinciples: List<String>,
    val principleStages: List<PrincipleStage>,
    val componentParts: List<ComponentPart>,
    val preStartSopSteps: List<String>,
    val manualStopSopSteps: List<String>,
    val diagnosticCases: List<DiagnosticCase>,
    val observationTasks: List<ObservationTask>,
    val hotspotTitles: List<String>,
    val hotspotDescriptions: List<String>
)

object CompressorEnglishCatalog {

    const val EQUIPMENT_NAME_EN_SHORT = "Main Air Compressor"
    const val EQUIPMENT_SUBTITLE_EN = "Yanmar 2T · Mitsubishi 11 kW Two-Stage"

    const val summaryOverviewEn =
        "The plant comprises 02 parallel Main Air Compressor units: No.2 Air Compressor (left, near the Engine Control Console) and No.1 Air Compressor (right). " +
            "Each YANMAR two-stage water-cooled reciprocating air compressor head (embossed '2T' on the cylinder block) is directly coupled (1:1 ratio) to a " +
            "Mitsubishi Electric SUPER LINE SB-I 11 kW 3-phase induction motor mounted on a Common Baseplate bolted to the engine room floor."

    val generalSpecsEn = listOf(
        SpecRow(
            "Equipment Name",
            "Main Air Compressor",
            "02 parallel units: No.1 (right) & No.2 (left) per SOLAS & Classification rules"
        ),
        SpecRow(
            "Primary Duty",
            "High-Pressure Starting & Control Air",
            "Starts Main Engine & Diesel Generators; supplies Control Air, ship's whistle & Service Air"
        ),
        SpecRow(
            "Compressor Head",
            "YANMAR · 2T Series (2-Stage)",
            "Vertical single-acting reciprocating piston, water-jacket cooled"
        ),
        SpecRow(
            "Stage 1 Pressure (LP)",
            "3 – 4 bar (0.3 – 0.4 MPa)",
            "Workshop manual also notes 3 – 6 bar depending on operating load"
        ),
        SpecRow(
            "Stage 2 Pressure (HP)",
            "25 – 30 bar (2.5 – 3.0 MPa)",
            "Delivered to 02 Main Air Reservoirs (starting air bottles)"
        ),
        SpecRow(
            "Compression Ratio / Stage",
            "≈ 4 to 5.5× per stage (√30 ≈ 5.48)",
            "Balanced stage ratio reduces discharge temperature and compression work"
        ),
        SpecRow(
            "Control & Service Air",
            "6 – 8 bar (via reducing valve)",
            "Engine room automation, ship's horn, and pneumatic workshop tools"
        ),
        SpecRow(
            "Drive Coupling",
            "1:1 Direct Coaxial Coupling",
            "Concentric alignment on a Common Baseplate inside steel coupling guard"
        ),
        SpecRow(
            "Lubrication System",
            "Oil Pump + Splash Lubrication",
            "Copper oil lines to main bearings plus crankcase splash for liners & gudgeon pins"
        ),
        SpecRow(
            "Identification Paint",
            "Industrial Marine Green",
            "Overhead HP air manifold painted white/light grey; twin white air receivers"
        )
    )

    val motorSpecsCommonEn = listOf(
        SpecRow(
            "Manufacturer",
            "MITSUBISHI ELECTRIC CORP. JAPAN",
            "Square terminal box lid embossed with Mitsubishi floral/fan emblem"
        ),
        SpecRow(
            "Series / Type",
            "SUPER LINE · Model SB-I",
            "3-phase squirrel-cage induction motor, finned cast-iron frame, TEFC"
        ),
        SpecRow(
            "Rated Output",
            "11 kW (≈ 14.75 HP)",
            "1 HP = 0.746 kW · Continuous Duty Rating CONT (S1)"
        ),
        SpecRow(
            "Poles / Phases",
            "6 Pole (p = 3 pole pairs) · 3 Phase",
            "Synchronous speed: 1000 RPM (50 Hz) / 1200 RPM (60 Hz)"
        ),
        SpecRow(
            "Frame Size",
            "180M · Cast Code G123",
            "180 mm shaft center height, Medium body length (M)"
        ),
        SpecRow(
            "Insulation & Ambient",
            "INS CLASS E (max 120°C) · AMB 40°C",
            "Designed for tropical marine engine room conditions up to 40°C"
        ),
        SpecRow(
            "Drive-End Bearing (DE)",
            "6309ZZ (45 mm Bore)",
            "100 mm OD, 25 mm width, double-shielded steel dust/grease seals"
        ),
        SpecRow(
            "Non-Drive Bearing (NDE)",
            "6308ZZ (40 mm Bore) / Doc 6306ZZ",
            "Nameplate specifies 6308ZZ (90×23 mm); verify physical bearing vs 6306ZZ note before replacement"
        ),
        SpecRow(
            "Date & Serial / Part No.",
            "DATE 2007 · Serial 03698",
            "Part No: 891973-02 · JIC C: 4210 / 4004 · JP: 2.2 · JC: 0"
        )
    )

    val motor50HzSpecsEn = listOf(
        SpecRow("Supply Frequency", "50 Hz", "Shore power / industrial 50 Hz grid"),
        SpecRow("Rated Voltage", "380 V (3-Phase AC)", "Three-phase alternating current supply"),
        SpecRow("Rated Current (AMP)", "22 A", "Do not exceed 22 A during steady running"),
        SpecRow("Rated Speed (RPM)", "900 RPM", "100 RPM induction slip below 1000 RPM synchronous speed")
    )

    val motor60HzSpecsEn = listOf(
        SpecRow("Supply Frequency", "60 Hz", "Standard shipboard marine 60 Hz grid"),
        SpecRow("Rated Voltage", "440 V (3-Phase AC)", "Three-phase alternating current supply"),
        SpecRow("Rated Current (AMP)", "19 A", "Current drops from 22 A to 19 A as voltage rises to 440 V at 11 kW"),
        SpecRow("Rated Speed (RPM)", "1100 RPM", "Air delivery flow increases ~20–22% compared to 50 Hz")
    )

    val safetyParametersEn = listOf(
        SafetySpecRow(
            parameter = "Stage Pressure Limits (LP / HP)",
            limitValue = "LP: 3–4 bar · HP: 25–30 bar",
            consequenceAndRule = "Cylinder head and line Relief/Safety Valves lift on overpressure; never run with the main discharge stop valve closed."
        ),
        SafetySpecRow(
            parameter = "Maximum Running Current (Ammeter)",
            limitValue = "≤ 22 A (380V/50Hz) · ≤ 19 A (440V/60Hz)",
            consequenceAndRule = "Overcurrent trips the thermal overload relay (typically caused by loaded start, single-phasing, or piston seizure)."
        ),
        SafetySpecRow(
            parameter = "Winding & Oil Flashpoint Limits",
            limitValue = "Stator ≤ 120°C (Class E) · Ambient ≤ 40°C · Oil ~200°C",
            consequenceAndRule = "Single-stage 30 bar compression or loss of cooling water pushes gas >400°C, risking lubricating oil explosion in discharge piping."
        ),
        SafetySpecRow(
            parameter = "AUTO Pressure Switch Setpoints",
            limitValue = "Cut-in: 20–24 bar · Cut-out: 30 bar",
            consequenceAndRule = "Lead (Duty) compressor starts at ~24 bar; Lag (Standby) cuts in at ~20 bar during heavy maneuvering; auto stops at 30 bar."
        ),
        SafetySpecRow(
            parameter = "Marine Redundancy (SOLAS & Class)",
            limitValue = "Minimum 02 Main Units (No.1 & No.2)",
            consequenceAndRule = "Guarantees 1 Duty + 1 Standby unit, or parallel operation for rapid receiver topping-up during port maneuvering."
        ),
        SafetySpecRow(
            parameter = "Mechanical & Electrical Protection",
            limitValue = "Coupling 900–1100 RPM · Flexible Conduit",
            consequenceAndRule = "Keep the green steel Coupling Guard secured at all times and route power cables inside oil-resistant flexible conduit."
        )
    )

    val safetyOperatingPrinciplesEn = listOf(
        "Principle 1 – Unloaded Start: Always open all Drain/Unloader valves before pressing START to purge condensate/oil (preventing liquid knock/water hammer) and reduce starting torque so the 11 kW motor inrush current stays safe.",
        "Principle 2 – Clear Discharge Path: Fully open the Main Discharge Stop Valve (green handwheel marked OPEN) and air receiver inlet valve before starting. Reciprocating compressors pump positively; starting against a closed discharge valve causes explosive overpressure.",
        "Principle 3 – Continuous Cooling Water Before & After Run: Fully open both red cooling water valves before startup. On Manual Stop, DO NOT close the red cooling water valves immediately—wait until the cylinders cool down to prevent localized boiling, limescale scaling, and thermal distortion.",
        "Principle 4 – Lube Oil & Phase Rotation Check: Verify crankcase oil level and clarity via the sight glass (no milky water emulsion) before startup. After any 3-phase wiring work, confirm cooling fan / flywheel rotation matches the cast direction arrow.",
        "Principle 5 – Periodic Draining & Valve Maintenance: During continuous manual operation, crack open the drain valves every 15–30 minutes for a few seconds to blow down separator water and oil. Clean carbon deposits on suction/delivery plate valves and intake air filter regularly."
    )

    val principleStagesEn = listOf(
        PrincipleStage(
            stepNumber = 1,
            titleVi = "Stage 1: Low-Pressure Compression (LP)",
            titleEn = "Suction Filter → Stage 1 Cylinder",
            pressureRange = "1 bar → 3 – 4 bar",
            description = "As the LP piston moves downward, automatic spring-loaded suction plate valves open by pressure differential to draw ambient air through the intake filter. On the upstroke, air is compressed to 3–4 bar (4–6 bar in lab notes) and discharged."
        ),
        PrincipleStage(
            stepNumber = 2,
            titleVi = "Intercooler & Moisture Separation",
            titleEn = "Water-Cooled Intermediate Cooling",
            pressureRange = "3 – 4 bar (Cooled)",
            description = "Hot Stage 1 air flows through the water-cooled intercooler coils to drop close to ambient temperature. This reduces Stage 2 compression power, protects lube oil from auto-ignition (~200°C), and condenses moisture."
        ),
        PrincipleStage(
            stepNumber = 3,
            titleVi = "Stage 2: High-Pressure Compression (HP)",
            titleEn = "Stage 2 Cylinder (Smaller Bore)",
            pressureRange = "3 – 4 bar → 25 – 30 bar",
            description = "Cooled intermediate air enters the smaller-diameter HP cylinder and is compressed to rated receiver pressure of 25–30 bar (2.5–3.0 MPa). Optimal compression ratio per stage is ≈ √30 ≈ 5.48."
        ),
        PrincipleStage(
            stepNumber = 4,
            titleVi = "Aftercooler & YANMAR Oil-Water Separator",
            titleEn = "Final Cooling, Separation & Delivery",
            pressureRange = "25 – 30 bar → Air Receivers",
            description = "High-pressure air passes through the aftercooler and YANMAR oil-water separator to strip remaining condensate and oil mist, then flows past the OPEN discharge stop valve and non-return valve into the twin main air receivers."
        )
    )

    val componentPartsEn = listOf(
        ComponentPart(
            id = "crankcase",
            nameVi = "Crankcase & Front Cover (Lubrication)",
            nameEn = "Crankshaft, Oil Pump & Sight Glass",
            functionDesc = "Houses the crankshaft, connecting rods, main bearings, and lubricating oil sump. The bolted front cover integrates the gear/plunger oil pump, oil sight glass, and copper lube lines combined with splash lubrication for cylinder walls and piston pins.",
            inspectionNote = "Check oil level in the sight glass and confirm oil is clear (not milky) before every start."
        ),
        ComponentPart(
            id = "cylinder_block_head",
            nameVi = "Cylinder Block (2T) & Cylinder Head",
            nameEn = "Water Jacket & Automatic Plate Valves",
            functionDesc = "Vertical cylinder block embossed '2T' with cast-in cooling water jackets. The bolted cylinder head houses spring-loaded Automatic Plate Valves (suction & delivery for LP/HP) actuated purely by pressure difference with no camshaft.",
            inspectionNote = "Curved green overhead pipe feeds cooling water directly to the hot cylinder head discharge zone."
        ),
        ComponentPart(
            id = "separator",
            nameVi = "Cooler & YANMAR Oil-Water Separator",
            nameEn = "Square Flange Embossed YANMAR",
            functionDesc = "Vertical cylindrical assembly beside the cylinder block with a square flange embossed 'YANMAR'. Cools compressed air and separates condensed moisture and carryover lube oil so receivers receive dry, clean air.",
            inspectionNote = "Crack open the copper drain valve every 15–30 minutes during manual runs to blow down condensate."
        ),
        ComponentPart(
            id = "discharge_valve",
            nameVi = "Main Discharge Stop Valve & Non-Return Valve",
            nameEn = "Green Handwheel (OPEN) & Check Valve",
            functionDesc = "Flanged globe valve atop the compressor featuring a large green handwheel embossed 'OPEN' with direction arrow, sealed by a high-temp gasket and 4 flange bolts. Downstream non-return valve blocks 30 bar receiver air from spinning the compressor backward when stopped.",
            inspectionNote = "Mandatory: open the Main Discharge Stop Valve completely before pressing START."
        ),
        ComponentPart(
            id = "water_valves",
            nameVi = "Cooling Water Valves & Drain/Unloader Valves",
            nameEn = "Twin Red Handwheels & Copper Drains",
            functionDesc = "Two red handwheel stop valves on the green floor pipes control cooling water Inlet and Outlet. Small copper-piped valves under the separator and cylinder side drain condensate to the floor trench and unload cylinder pressure for startup.",
            inspectionNote = "Open both red water valves before startup; close only after the compressor has cooled completely."
        ),
        ComponentPart(
            id = "coupling_safety",
            nameVi = "Coupling Guard, Eyebolts & Protection Switches",
            nameEn = "1:1 Direct Drive & Safety Interlocks",
            functionDesc = "1:1 direct coupling enclosed in a green steel guard labeled MAIN AIR COMPRESSOR. Side crankcase pressure/temperature switches trip and alarm at the Engine Control Console. Top eyebolts assist lifting; diamond floor plates have handles over hidden pipe trenches.",
            inspectionNote = "Verify coupling guard bolts are tight and oil pressure/temperature protection switches are connected."
        )
    )

    val preStartSopStepsEn = listOf(
        "Step 1: Inspect crankcase lubricating oil level via the front cover sight glass (correct mark, clear oil with no milky water contamination).",
        "Step 2: Fully open both red handwheel cooling water valves (Inlet & Outlet) at the front base of the compressor.",
        "Step 3: Fully open the Main Discharge Stop Valve (large green OPEN handwheel on top) and the main air receiver charging valve.",
        "Step 4: Fully open all Drain / Unloader valves to purge accumulated condensate/oil (preventing water hammer) and ensure an Unloaded Start.",
        "Step 5: Verify coupling guard safety and 3-phase power supply, then press START. Once the motor reaches steady rated speed (5–10 s) and condensate blows clear, close the drain valves to begin charging the air receivers."
    )

    val manualStopSopStepsEn = listOf(
        "Step 1: Open the Drain / Unloader valves to depressurize, unload the compressor mechanically, and blow out moisture inside the coolers (preventing standby corrosion).",
        "Step 2: Press the STOP button to cut power to the 11 kW Mitsubishi electric motor.",
        "Step 3: Close the Main Discharge Stop Valve tightly atop the compressor.",
        "Step 4: Wait until the cylinder block and head cool down completely before closing the two red cooling water valves (prevents localized boiling, limescale scaling, and cylinder head warping)."
    )

    val diagnosticCasesEn = listOf(
        DiagnosticCase(
            symptom = "Motor hums loudly, current spikes, and thermal overload trips immediately on START",
            cause = "Unloader/drain valves left closed (loaded start), discharge stop valve left closed, loss of 1 phase in 3-phase supply, or piston/crankshaft seizure from low oil.",
            action = "Cut power immediately; verify unloader and discharge valves are open, measure 3-phase voltage balance, and check crankcase oil level.",
            qaRef = "QA-086"
        ),
        DiagnosticCase(
            symptom = "Abnormal overheating of cylinder block and discharge air while running",
            cause = "Red cooling water valves not fully open, cooling water pump not running, or water jackets/intercooler tubes fouled with scale/sludge.",
            action = "Immediately check both red cooling water valves and cooling pump operation; descale and flush water jackets and cooler coils.",
            qaRef = "QA-087"
        ),
        DiagnosticCase(
            symptom = "Stage 1 intermediate pressure gauge reads abnormally high (> 4–6 bar)",
            cause = "Stage 2 (HP) suction plate valve is leaking, fouled open with carbon, or has a broken spring/plate allowing HP air to blow back into the LP interstage.",
            action = "Stop the compressor, remove Stage 2 suction valve assembly from the cylinder head, clean carbon or replace damaged valve plates/springs.",
            qaRef = "QA-088"
        ),
        DiagnosticCase(
            symptom = "Stage 1 pressure too low; compressor takes excessively long to fill receivers",
            cause = "Clogged intake air filter, leaking Stage 1 suction/delivery valves due to carbon buildup, worn Stage 1 piston rings blowing by to crankcase, or partially open drain valve.",
            action = "Clean intake air filter, lap/overhaul Stage 1 plate valves, inspect piston rings, and confirm drain/unloader valves seat tightly.",
            qaRef = "QA-089"
        ),
        DiagnosticCase(
            symptom = "Crankcase lubricating oil turns milky white",
            cause = "Oil emulsification caused by cooling water leaking into the crankcase through a blown cylinder liner water-jacket gasket or perforated cooler tube.",
            action = "Stop immediately! Pressure-test water jackets and cooler coils to fix the leak, flush the sump, and refill with fresh lubricating oil.",
            qaRef = "QA-090"
        ),
        DiagnosticCase(
            symptom = "Grinding noise at motor shaft ends or heavy metallic knock in cylinder / crankcase",
            cause = "Motor bearing roar: dry/pitted 6309ZZ (DE) or 6308ZZ (NDE) bearing. Cylinder head knock: broken valve spring/plate or liquid water hammer. Deep crankcase knock: worn crankpin bearing or oil starvation.",
            action = "Stop unit; replace exact bearing codes (6309ZZ 45 mm / 6308ZZ 40 mm — non-interchangeable), inspect head plate valves, or check big-end bearing clearance.",
            qaRef = "QA-091 / QA-093 / QA-099"
        )
    )

    val observationTasksEn = listOf(
        ObservationTask(
            id = "task_1",
            title = "Distinguish Unit No.1 and Unit No.2",
            instruction = "Check the white painted lettering on the rear motor fan cowls: the left unit nearest the Engine Control Console is NO.2 AIR COMPRESSOR; the right unit is NO.1."
        ),
        ObservationTask(
            id = "task_2",
            title = "Verify Mitsubishi Motor Nameplate",
            instruction = "Locate SUPER LINE Model SB-I, 11 kW, 6 POLE, Frame 180M, rated 380V/22A/900RPM (50Hz) and 440V/19A/1100RPM (60Hz), manufactured 2007."
        ),
        ObservationTask(
            id = "task_3",
            title = "Inspect Cast Markings on Compressor Head",
            instruction = "Locate the embossed '2T' designation on the vertical cylinder block side and the embossed 'YANMAR' lettering on the square separator flange."
        ),
        ObservationTask(
            id = "task_4",
            title = "Identify the 4 Primary Valve Groups",
            instruction = "Point out: (1) Top green handwheel Discharge Stop Valve ('OPEN'); (2) Twin red cooling water valves at the base; (3) Copper drain/unloader valves; (4) Non-return valve toward the white air receivers."
        ),
        ObservationTask(
            id = "task_5",
            title = "Check Oil Sight Glass & Protection Switches",
            instruction = "Inspect the oil level sight glass on the crankcase front cover and locate the pressure/temperature protection switches mounted on the crankcase side."
        )
    )

    val hotspotTitlesVi = listOf(
        "1. Động cơ Mitsubishi SB-I 11 kW",
        "2. Khớp nối trục trực tiếp 1:1",
        "3. Đầu nén YANMAR 2T",
        "4. Van chặn đẩy & Áp kế",
        "5. Hai van nước làm mát tay quay đỏ"
    )

    val hotspotDescriptionsVi = listOf(
        "Động cơ điện không đồng bộ 3 pha Mitsubishi Electric SUPER LINE SB-I, 11 kW, 6 cực, vỏ gang khía tản nhiệt, khung 180M.",
        "Hộp bảo vệ khớp nối trực tiếp bằng thép sơn xanh lá công nghiệp, dán nhãn MAIN AIR COMPRESSOR bảo vệ an toàn ở 900–1100 RPM.",
        "Đầu nén piston 2 cấp YANMAR ký hiệu đúc nổi 2T bên hông xi lanh, tích hợp áo nước làm mát và cụm van lá tự động trên đỉnh.",
        "Đường ống góp khí nén cao áp sơn trắng/xám sáng nối từ van chặn cầu vô lăng xanh (OPEN) và đồng hồ áp kế về 2 chai gió chính.",
        "Hai van tay quay màu đỏ điều khiển nước làm mát cấp vào (Inlet) và hồi ra (Outlet) — bắt buộc mở hoàn toàn trước khi chạy máy."
    )

    val hotspotTitlesEn = listOf(
        "1. Mitsubishi SB-I 11 kW Motor",
        "2. 1:1 Direct Coupling Guard",
        "3. YANMAR 2T Compressor Head",
        "4. Discharge Stop Valve & Gauge",
        "5. Twin Red Cooling Water Valves"
    )

    val hotspotDescriptionsEn = listOf(
        "Mitsubishi Electric SUPER LINE Model SB-I 3-phase induction motor, 11 kW, 6-pole, finned cast-iron frame 180M, TEFC cooled.",
        "Industrial green steel coupling guard labeled MAIN AIR COMPRESSOR protecting operators from the 900–1100 RPM 1:1 direct shaft coupling.",
        "YANMAR two-stage reciprocating compressor head embossed '2T' on the cylinder block with integrated water jackets and automatic plate valves.",
        "White/light-grey overhead HP air manifold connecting the green 'OPEN' globe discharge valve and pressure gauge to the twin main air receivers.",
        "Two red handwheel valves regulating cooling water Inlet and Outlet at the machine base — must be fully opened prior to startup."
    )
}
