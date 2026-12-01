package com.example.ui.screens

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

enum class ManualCategory(
    val code: String,
    val labelZh: String,
    val labelEn: String,
) {
    ALL("ALL", "全部模块", "All"),
    GETTING_STARTED("GETTING_STARTED", "快速入门", "Getting Started"),
    ANIMALS_VIVARIUM("ANIMALS_VIVARIUM", "动物与 3D", "Animals & 3D"),
    INLIFE_CLINPATH("INLIFE_CLINPATH", "采集与临检", "In-Life & ClinPath"),
    ANALYTICS_EXPORT("ANALYTICS_EXPORT", "图表与导出", "Charts & Export"),
    GLP_COMPLIANCE("GLP_COMPLIANCE", "GLP 合规", "GLP Compliance"),
}

enum class ManualTargetFeature {
    WORKBENCH,
    STUDIES,
    VIVARIUM_3D,
    ANIMAL_ENTRY,
    ANIMAL_LIST,
    ANIMAL_GROUPING,
    IN_LIFE,
    CLINPATH_BOARD,
    CLINPATH_ENTRY,
    SUMMARY_ANALYTICS,
    AUDIT,
    QR_SCANNER,
}

data class ManualSection(
    val id: String,
    val number: String,
    val category: ManualCategory,
    val titleZh: String,
    val titleEn: String,
    val summaryZh: String,
    val summaryEn: String,
    val stepsZh: List<String>,
    val stepsEn: List<String>,
    val tipZh: String,
    val tipEn: String,
    val targetFeature: ManualTargetFeature? = null,
    val targetLabelZh: String? = null,
    val targetLabelEn: String? = null,
)

object UserManualCatalog {
    const val ASSET_HTML_FILENAME = "PreClin_LIMS_Operations_Manual.html"

    val sections: List<ManualSection> = listOf(
        ManualSection(
            id = "auth_modes",
            number = "01",
            category = ManualCategory.GETTING_STARTED,
            titleZh = "登录模式、账号隔离与主题语言设置",
            titleEn = "Sign-In Modes, Isolation & Appearance",
            summaryZh = "支持 Demo 本地体验模式与 Google 安全云端同步模式，并可随时切换浅/深色主题与中英双语。",
            summaryEn = "Choose between the offline Demo sandbox (demo/demo) and Google cloud sync with per-user Firestore isolation.",
            stepsZh = listOf(
                "Demo 快速体验：在登录页输入默认账号 demo、密码 demo，进入本地沙盒并自动加载 28 天 SD 大鼠 GLP 毒理示范专题。",
                "Google 云端同步：点击 Google 登录完成授权后，所有研究数据均写入个人隔离的 Cloud Firestore 集合并实时同步。",
                "外观与语言：在「合规审计」页顶部可切换跟随系统 / 浅色 / 深色主题及中文 / English 界面，设置即时持久化。",
                "研究员角色维护：点击个人卡片编辑图标，可修改姓名、职务（如专题负责人 SD）及部门信息。"
            ),
            stepsEn = listOf(
                "Demo Sandbox: Sign in with demo / demo to explore a preloaded 28-day SD rat GLP toxicology dataset offline.",
                "Google Cloud Sync: Sign in with Google via Credential Manager for per-user Firestore isolation and real-time sync.",
                "Theme & Language: Switch System/Light/Dark theme and English/Chinese inside the GLP Audit & Settings tab.",
                "Profile Role: Tap Edit on your researcher card to update display name, title, and department."
            ),
            tipZh = "处于 Demo 模式时，顶部横幅提供「切换 Google 登录」按钮，可一键退出沙盒进入云端模式。",
            tipEn = "While in Demo mode, tap 'Switch to Google' on the top banner anytime to sign in with your cloud account.",
            targetFeature = ManualTargetFeature.AUDIT,
            targetLabelZh = "前往设置与审计",
            targetLabelEn = "Open Audit & Settings",
        ),
        ManualSection(
            id = "workbench_overview",
            number = "02",
            category = ManualCategory.GETTING_STARTED,
            titleZh = "总览工作台与一键示范专题",
            titleEn = "Workbench Dashboard & Demo Study",
            summaryZh = "实时汇总在研专题、在组动物、待签核记录与异常警示 KPI，提供全模块快捷入口。",
            summaryEn = "Real-time KPIs, mean body weight curve, and one-tap shortcuts to every LIMS workflow.",
            stepsZh = listOf(
                "导入示范专题：工作区为空时点击「导入示范 GLP 专题」，一键生成 GLP-TOX-2026-001 专题、9 只动物、体重、临检与供试品数据。",
                "2×2 实时 KPI：点击任意 KPI 卡片（在研专题、受试动物在组、待电子签名、异常警示）即可跳转对应业务视图。",
                "快捷操作矩阵：支持快速直达 3D 虚拟动物房、专题汇总图表、动物档案、动物登记、分组管理与临检录入。"
            ),
            stepsEn = listOf(
                "Load Sample GLP Study: Populate GLP-TOX-2026-001 with 4 cohorts, 9 animals, in-life weights, clinpath, and test articles.",
                "2x2 KPI Strip: Tap any KPI card to jump straight to studies, animal registry, pending e-sign queue, or alerts.",
                "Quick Ops Tiles: One-tap access to 3D Vivarium, Summary Charts, Animal Entry, Grouping, and ClinPath Entry."
            ),
            tipZh = "工作台下方的全组体重曲线会随在体称重采集自动实时重绘。",
            tipEn = "The mean body weight chart on the Workbench updates live whenever new weight measurements are logged.",
            targetFeature = ManualTargetFeature.WORKBENCH,
            targetLabelZh = "返回总览工作台",
            targetLabelEn = "Go to Workbench",
        ),
        ManualSection(
            id = "vivarium_3d",
            number = "03",
            category = ManualCategory.ANIMALS_VIVARIUM,
            titleZh = "3D 虚拟动物房与笼旁高频作业",
            titleEn = "3D Vivarium & Cage-Side Operations",
            summaryZh = "交互式 3D 笼架视图实时反映 RACK-A~D 与检疫区占用状态，点击笼位即可完成 6 大笼旁操作。",
            summaryEn = "Inspect RACK-A through D and Quarantine cages in interactive 3D and perform 6 cage-side tasks.",
            stepsZh = listOf(
                "空间交互：拖拽旋转 3D 笼架视角，使用顶部筛选条切换全部笼架或检疫区，点击重置按钮恢复默认视角。",
                "空笼位操作：点击空笼位可直接进行「新动物入组」或从已有动物执行「转笼移入」。",
                "在养笼位 6 项作业：点击已占用笼位，在底部 Dock 直接执行检疫核查/放行、饲喂饮水、给药、体温监测、体重称量或转笼。"
            ),
            stepsEn = listOf(
                "3D Controls: Drag to orbit racks, filter by All Racks or Quarantine, and reset camera anytime.",
                "Empty Cage Dock: Tap an empty cage to enroll a new subject or transfer an existing animal into that slot.",
                "Occupied Cage Ops: Perform quarantine release/hold, feeding, dosing, temperature check, body weight, or transfer."
            ),
            tipZh = "在 3D 笼位触发检疫放行或转笼时，动物的笼位编号与在组状态会同步更新。",
            tipEn = "Quarantine release and cage transfers immediately sync the animal's cageId and status.",
            targetFeature = ManualTargetFeature.VIVARIUM_3D,
            targetLabelZh = "打开 3D 动物房",
            targetLabelEn = "Open 3D Vivarium",
        ),
        ManualSection(
            id = "studies_animal_entry",
            number = "04",
            category = ManualCategory.ANIMALS_VIVARIUM,
            titleZh = "实验专题与受试动物信息登记",
            titleEn = "Studies & Animal Subject Registration",
            summaryZh = "创建毒理/药代专题并完成受试动物编号、来源、性别、体重、健康状态及项目分配，Firestore 实时同步。",
            summaryEn = "Create GLP/Non-GLP studies and enroll test animals with code, vendor source, sex, weight, health status, and study cohort.",
            stepsZh = listOf(
                "专题管理：在「专题」页新建研究项目并配置剂量组；专题详情页支持状态流转（方案中 → 在体实验 → 报告中 → 已锁库）。",
                "动物编号与来源：在「受试动物登记」页录入或自动生成唯一动物编号（手动修改后不会因切换组别被覆盖），填写或选择来源供应商。",
                "性别、出生日期与体重：选择性别（M/F）、利用周龄按钮快捷计算出生日期，并输入基线体重（g）。",
                "健康状态智能联动：选择五级健康状态（健康/观察中/轻度异常/恢复期/危重），选择观察或危重时自动建议检疫入组流转。",
                "分配项目与实时同步：选定研究项目与剂量组后保存，登记结果实时同步至底部在组名录及动物档案总览，并自动写入审计日志。"
            ),
            stepsEn = listOf(
                "Study Lifecycle: Create studies with dose groups and transition status across Protocol, In-Life, Reporting, and Locked.",
                "Code & Source: Enter or auto-generate a unique Animal Code (manual edits stay locked) and pick or type the vendor source.",
                "Sex, DOB & Weight: Choose Sex (M/F), compute birth date via age-in-weeks presets, and enter baseline weight (g).",
                "Health Status Mapping: Select 5-tier health status; Observation or Critical automatically suggests Quarantine intake.",
                "Cohort Assignment & Sync: Assign to target study & dose group and save; live Firestore snapshot updates roster & audit logs."
            ),
            tipZh = "专题锁库（LOCKED）后将强制阻止新增动物与数据修改，确保 GLP 报告冻结期间的数据完整性。",
            tipEn = "Locked studies block new animal enrollments and edits to preserve finalized GLP data integrity.",
            targetFeature = ManualTargetFeature.ANIMAL_ENTRY,
            targetLabelZh = "前往受试动物登记",
            targetLabelEn = "Open Animal Entry",
        ),
        ManualSection(
            id = "animal_list_grouping",
            number = "05",
            category = ManualCategory.ANIMALS_VIVARIUM,
            titleZh = "受试动物档案与分组队列管理",
            titleEn = "Animal Registry & Cohort Grouping",
            summaryZh = "多维度检索动物档案，并支持单个/批量调组、性别体重分层自动平衡及剂量组增删改同步。",
            summaryEn = "Search the animal registry and manage cohorts via single/batch move, stratified auto-balance, and cohort editing.",
            stepsZh = listOf(
                "动物档案检索：按编号、来源、笼位、RFID、性别、物种或专题筛选，点击详情弹窗可查看体重增减率、来源与健康状态徽章。",
                "队列分布统计：在「动物分组队列」页实时查看各剂量组动物数量、雄/雌性别比例与平均体重。",
                "单个与批量调组：支持单只调组或勾选多只动物批量迁移，并强制填写调整原因记入审计追踪。",
                "分层自动平衡：一键按性别与基线体重分布将受试动物均匀分配到各实验组。",
                "剂量组维护：支持新增、编辑（自动同步组内动物组别标签）及移除剂量组，并支持对分组方案发起电子签名。"
            ),
            stepsEn = listOf(
                "Registry Search: Filter by code, source, cage, RFID, sex, species, or study; inspect weight delta and health pills.",
                "Cohort Dashboard: View live animal counts, M/F split, and mean baseline weight per dose group.",
                "Single & Batch Move: Reassign one or multiple animals with a mandatory audit reason.",
                "Stratified Auto-Balance: Automatically balance subjects across cohorts by sex and baseline weight.",
                "Manage Cohorts: Add, rename/re-dose (auto-syncing enrolled animals), remove groups, or e-sign the cohort plan."
            ),
            tipZh = "移除非空剂量组时，系统要求指定重分配目标组，防止出现无组别归属的受试动物。",
            tipEn = "Removing a non-empty cohort requires selecting a reassignment target group so no animal becomes orphaned.",
            targetFeature = ManualTargetFeature.ANIMAL_GROUPING,
            targetLabelZh = "打开分组管理",
            targetLabelEn = "Open Cohort Grouping",
        ),
        ManualSection(
            id = "in_life_capture",
            number = "06",
            category = ManualCategory.INLIFE_CLINPATH,
            titleZh = "在体实验数据采集 (称重/观察/给药)",
            titleEn = "In-Life Capture (Weight, Obs & Dosing)",
            summaryZh = "在「采集」标签页录入体重摄食、标准化临床症状观察与给药体积核对，支持异常预警与签核。",
            summaryEn = "Record body weights, standardized clinical observations, and calculated dosing volumes in the In-Life tab.",
            stepsZh = listOf(
                "体重与摄食：输入当前实测体重与余粮重量；较基线下降超过 10% 时自动触发警示提示。",
                "临床观察词库：选择部位分类、标准体征词库与严重程度分级（正常 / 轻度 G1 / 中度 G2 / 重度 G3）。",
                "给药体积计算：输入配制浓度（mg/mL）与批号，系统依据最新体重与剂量自动计算应给药体积（mL）。",
                "记录签核锁定：点击记录卡片「电子签名」完成复核。"
            ),
            stepsEn = listOf(
                "Body Weight & Food: Log measured weight and food remaining; >10% drop from baseline triggers an automatic alert.",
                "Standardized Clinical Obs: Pick body system, lexicon finding, and severity grade (Normal through Severe G3).",
                "Dosing Calculator: Enter formulation concentration and lot number to auto-compute target volume (mL).",
                "Record Sign-Off: Tap E-Sign on any in-life record card to lock it."
            ),
            tipZh = "给药记录中的计算体积可直接用于核对实际灌胃/注射剂量偏差。",
            tipEn = "Auto-computed dose volumes help verify cage-side syringe draw accuracy before administration.",
            targetFeature = ManualTargetFeature.IN_LIFE,
            targetLabelZh = "前往在体采集",
            targetLabelEn = "Open In-Life Tab",
        ),
        ManualSection(
            id = "clinpath_trends_export",
            number = "07",
            category = ManualCategory.INLIFE_CLINPATH,
            titleZh = "临床病理录入、血液学动态趋势图与报告导出",
            titleEn = "ClinPath Entry, Hematology Trends & Export",
            summaryZh = "关联动物 ID 录入血液学/生化指标，通过折线图追踪个体血液学趋势，并筛选导出 CSV/PDF 报告。",
            summaryEn = "Record animal-linked hematology & biochemistry values, inspect longitudinal WBC/RBC/HGB/PLT trends, and export CSV/PDF.",
            stepsZh = listOf(
                "临检数据录入：在「临检数据录入」页搜索并绑定特定动物 ID，录入血液学（WBC/RBC/HGB/PLT）与血生化（ALT/AST/BUN/CREA），系统自动标红偏高/偏低并拦截越界值。",
                "选定动物血液学动态趋势图：在「临检药房」页与录入页底部均提供折线图，可切换受试动物与血液学指标（WBC/RBC/HGB/PLT），查看正常阴影区间与逐日变化曲线。",
                "节点交互详情：点击折线图上的采样点或下方时间点标签（D1/D7/D14/D28），即可查看该日样本编号、实测值与 QA 签核状态。",
                "未签核修改：未签核样本可点击「修改」并经电子签名确认后更新，同时记录修改前后数值差异。",
                "报告导出：点击「导出报告」，按动物 ID 与时间范围（全部/今日/近7天/近30天/自定义日期）筛选并导出 PDF 或 CSV 报告。"
            ),
            stepsEn = listOf(
                "ClinPath Entry: Search and bind an Animal ID, then enter Hematology (WBC/RBC/HGB/PLT) and Biochemistry (ALT/AST/BUN/CREA) with live range flags.",
                "Animal Hematology Trend Chart: Select any animal and switch WBC, RBC, HGB, or PLT to inspect longitudinal curves against the shaded normal range.",
                "Interactive Points: Tap chart nodes or Study Day chips (D1/D7/D14/D28) to inspect sample code, exact value, and QA status.",
                "Pre-ESign Editing: Edit unsigned samples via E-Sign confirmation with automatic Before/After diff logging.",
                "Report Export: Filter by Animal ID and date range to export formatted PDF or UTF-8 BOM CSV lab reports."
            ),
            tipZh = "趋势图默认优先选中拥有最多时间点样本的动物，便于打开界面即观察连续实验变化。",
            tipEn = "The trend chart automatically pre-selects the animal with the richest longitudinal sampling history.",
            targetFeature = ManualTargetFeature.CLINPATH_BOARD,
            targetLabelZh = "前往临检看板",
            targetLabelEn = "Open ClinPath Board",
        ),
        ManualSection(
            id = "summary_analytics_pharmacy",
            number = "08",
            category = ManualCategory.ANALYTICS_EXPORT,
            titleZh = "专题汇总图表分析与供试品药房",
            titleEn = "Summary Analytics & Test Article Pharmacy",
            summaryZh = "柱状图展示实验组动物分布，折线图对比组间病理指标均值变化，并支持供试品批号领用。",
            summaryEn = "Compare cohort sex distributions, multi-group biomarker trajectories, and COA-gated test article dispensing.",
            stepsZh = listOf(
                "动物分布柱状图：在「专题汇总图表」查看各剂量组雄性（♂）与雌性（♀）入组柱状图及专题异常概览。",
                "组间指标对比折线图：切换 8 项临床病理指标，对比不同剂量组（G1–G4）均值随天数的趋势差异与异常例数表。",
                "供试品台账与领用：在「临检药房 → 供试品药房」登记供试品/溶媒批号、纯度、效期与 COA 状态；仅 COA「已放行」批次可执行领用扣减。"
            ),
            stepsEn = listOf(
                "Cohort Column Chart: Inspect male/female subject counts across G1–G4 dose groups.",
                "Group Biomarker Trends: Switch any of the 8 biomarkers to compare group mean trajectories and abnormal rates.",
                "Test Article Pharmacy: Register compound lots with purity, storage, expiry, and COA approval before dispensing."
            ),
            tipZh = "通过对比低/中/高剂量组的均值折线，可快速识别剂量依赖性的肝肾或血液学毒性信号。",
            tipEn = "Comparing G1–G4 biomarker curves highlights dose-dependent hematology or hepatorenal toxicity signals.",
            targetFeature = ManualTargetFeature.SUMMARY_ANALYTICS,
            targetLabelZh = "打开汇总图表",
            targetLabelEn = "Open Summary Charts",
        ),
        ManualSection(
            id = "glp_esign_audit",
            number = "09",
            category = ManualCategory.GLP_COMPLIANCE,
            titleZh = "21 CFR Part 11 电子签名与 GLP 审计追踪",
            titleEn = "21 CFR Part 11 E-Sign & Audit Trail",
            summaryZh = "可复用电子签名组件强制校验四要素，所有数据创建与变更均沉淀含前后快照的完整审计追踪。",
            summaryEn = "Reusable E-Sign modal enforces PIN & attestation; every mutation logs operatorId and Before/After snapshots.",
            stepsZh = listOf(
                "电子签名校验：签核或修改关键数据时，必须选择签名意义、填写原因、输入 ≥4 位 PIN 并勾选法律效力声明。",
                "完整审计日志：自动记录操作类别、操作员 ID（operatorId）、时间、变更前数据（Before）与变更后数据（After）。",
                "分类与全文检索：在「合规审计」页支持按类别标签及操作员/动物/字段关键词检索审计流。"
            ),
            stepsEn = listOf(
                "E-Sign Enforcement: Requires signing meaning, reason, ≥4-character PIN, and legal attestation checkbox.",
                "Automated Audit Trail: Captures operatorId, timestamp, reason, and Before/After snapshots in Firestore.",
                "Audit Search & Filter: Filter by category chips or search by operator ID, animal code, or diff text."
            ),
            tipZh = "电子签名一经完成，对应临检样本、在体记录或专题将进入只读锁定状态，符合 GLP 不可篡改要求。",
            tipEn = "Once e-signed, clinpath samples, in-life records, and locked studies become immutable.",
            targetFeature = ManualTargetFeature.AUDIT,
            targetLabelZh = "查看审计日志",
            targetLabelEn = "Open Audit Trail",
        ),
        ManualSection(
            id = "qr_animal_scanner",
            number = "10",
            category = ManualCategory.ANIMALS_VIVARIUM,
            titleZh = "动物二维码扫描与全周期历史检索",
            titleEn = "QR Cage Tag Scanner & Subject History",
            summaryZh = "使用设备相机或相册二维码图片快速识别队列受试动物，一站式检索体重、摄食、给药、临检与审计历史。",
            summaryEn = "Scan cage QR tags via CameraX + ML Kit or Photo Picker to pull complete longitudinal subject records.",
            stepsZh = listOf(
                "相机扫码：在工作台点击「动物二维码扫描检索」或动物档案顶部扫码图标，授权相机后对准笼牌 QR 码即可自动识别。",
                "相册与手动回退：支持从系统照片选择器选取二维码图片识别，或输入动物编号、RFID 标签、笼号快速定位。",
                "全周期档案检索：命中动物后集中展示体重变化、在体采集（体重/摄食/给药/观察）、临检结果与 GLP 审计轨迹。"
            ),
            stepsEn = listOf(
                "Live Camera Scan: Open QR Cage Scanner from the Workbench or Animal Registry and align the cage QR label.",
                "Photo & Manual Lookup: Pick a QR image via Photo Picker or type an Animal ID, RFID tag, or Cage ID.",
                "Subject Record History: Inspect longitudinal in-life records, ClinPath labs, and GLP audit history in one view."
            ),
            tipZh = "在「受试动物档案」详情弹窗中可查看每只动物专属的可扫描笼牌 QR 标签。",
            tipEn = "Each animal's detail dialog in Animal Registry displays its scannable cage QR code label.",
            targetFeature = ManualTargetFeature.QR_SCANNER,
            targetLabelZh = "打开扫码检索",
            targetLabelEn = "Open QR Scanner",
        ),
    )

    fun filterSections(
        category: ManualCategory,
        query: String,
        isEnglish: Boolean,
    ): List<ManualSection> {
        val q = query.trim().lowercase()
        return sections.filter { sec ->
            val catOk = category == ManualCategory.ALL || sec.category == category
            if (!catOk) return@filter false
            if (q.isEmpty()) return@filter true
            val title = (if (isEnglish) sec.titleEn else sec.titleZh) + " " + sec.titleZh + " " + sec.titleEn
            val summary = sec.summaryZh + " " + sec.summaryEn
            val steps = (sec.stepsZh + sec.stepsEn).joinToString(" ")
            val tips = sec.tipZh + " " + sec.tipEn
            title.lowercase().contains(q) ||
                summary.lowercase().contains(q) ||
                steps.lowercase().contains(q) ||
                tips.lowercase().contains(q)
        }
    }

    fun exportHtmlManualToCache(context: Context): Result<File> = runCatching {
        val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
        val outFile = File(reportsDir, ASSET_HTML_FILENAME)
        context.assets.open(ASSET_HTML_FILENAME).use { input ->
            FileOutputStream(outFile).use { output ->
                input.copyTo(output)
            }
        }
        outFile
    }

    fun buildShareHtmlIntent(context: Context, file: File, title: String): Intent {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/html"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
