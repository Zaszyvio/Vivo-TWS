fun triggerCheckUpdate(showToastIfLatest: Boolean) {
        fetchRemoteUpdate { info, err ->
            if (err != null || info == null) {
                updateStatusText = err ?: "Error"
                showUpdateDialog = false
                if (showToastIfLatest) {
                    Toast.makeText(context, updateStatusText, Toast.LENGTH_SHORT).show()
                }
                return@fetchRemoteUpdate
            }
            val cleanApkUrl = sanitizeApkUrl(info.apkUrl)
            if (info.versionCode > LOCAL_VERSION_CODE && cleanApkUrl.isNotEmpty()) {
                availableUpdate = info.copy(apkUrl = cleanApkUrl)
                showUpdateDialog = true
                updateStatusText = "发现新版本 ${info.versionName}"
            } else {
                availableUpdate = null
                showUpdateDialog = false
                updateStatusText = String.format(getUiStrings(lang).latestVersionFmt, LOCAL_VERSION_NAME)
                if (showToastIfLatest) {
                    Toast.makeText(context, updateStatusText, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun persistAll(pushCloud: Boolean = false) {
        saveStoreSpaceData(currentStore.id)
        prefs.edit().apply {
            putBoolean("is_dark", isDark)
            putString("custom_bg_path", customBgPath)
            putFloat("bg_scale", bgScale)
            putFloat("bg_offset_x", bgOffsetX)
            putFloat("bg_offset_y", bgOffsetY)
            putFloat("bg_dim_alpha", bgDimAlpha)
            putBoolean("bg_fit_full", bgFitFull)
            putString("app_lang", lang)
            putFloat("btn_opacity", glassOpacity)
            putFloat("tab_opacity", glassOpacity)
            putFloat("font_scale", fontScale)
            putFloat("droplet_strength", dropletStrength)
            putBoolean("auto_sync_cloud", autoSyncCloud)
            putString("sheet_url", sheetUrl.trim())
            putString("apk_qr_url", sanitizeApkUrl(apkQrUrl))
            putBoolean("google_logged_in", googleLoggedIn)
            putString("google_email", googleEmail.trim())
            putString("google_name", googleDisplayName.trim())
            putString("active_store_id", currentStore.id)
            putString("active_role", currentRole.code)
            apply()
        }
        if (pushCloud && autoSyncCloud && sheetUrl.trim().isNotEmpty()) {
            pushGoogleSheetData(sheetUrl, currentStore, phoneStocks.toList(), accessoryStocks.toList()) { _, msg ->
                stockSyncMsg = msg
            }
        }
    }

    fun applyGoogleSignIn(emailInput: String, nameInput: String, chosenStore: StoreBranch, chosenRole: UserRole) {
        val cleanEmail = emailInput.trim().ifEmpty { "${chosenStore.id}@gmail.com" }
        val cleanName = nameInput.trim().ifEmpty {
            cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase(Locale.ROOT) }
        }

        val storeHasLockedManager = lockedManagerStores[chosenStore.id] == true
        val storeLockedEmail = lockedManagerEmails[chosenStore.id].orEmpty()

        if (chosenRole == UserRole.MANAGER && storeHasLockedManager) {
            if (storeLockedEmail.isNotBlank() && !storeLockedEmail.equals(cleanEmail, ignoreCase = true)) {
                Toast.makeText(context, "${chosenStore.displayName} 已有店长（$storeLockedEmail），无法重复登录店长", Toast.LENGTH_LONG).show()
                return
            }
            if (storeLockedEmail.isBlank() && currentRole != UserRole.MANAGER) {
                Toast.makeText(context, "${chosenStore.displayName} 已锁定唯一店长，店员不能进入店长页", Toast.LENGTH_LONG).show()
                return
            }
        }

        if (googleLoggedIn && currentRole == UserRole.MANAGER && (lockedManagerStores[currentStore.id] == true)) {
            if (chosenRole != UserRole.MANAGER || chosenStore.id != currentStore.id) {
                Toast.makeText(context, "店长已锁定，不能自行切换身份或门店；需联系管理员解锁", Toast.LENGTH_LONG).show()
                return
            }
        }

        val storeChanged = chosenStore.id != currentStore.id
        if (!storeChanged) {
            saveStoreSpaceData(currentStore.id)
        }
        googleEmail = cleanEmail
        googleDisplayName = cleanName
        currentStore = chosenStore
        currentRole = chosenRole
        googleLoggedIn = true
        showLoginDialog = false

        if (chosenRole == UserRole.MANAGER) {
            setStoreManagerLock(chosenStore.id, true, cleanEmail)
        }

        if (storeChanged) {
            loadStoreSpaceData(chosenStore.id)
        }
        prefs.edit().apply {
            putBoolean("google_logged_in", true)
            putString("google_email", cleanEmail)
            putString("google_name", cleanName)
            putString("active_store_id", chosenStore.id)
            putString("active_role", chosenRole.code)
            apply()
        }
        Toast.makeText(
            context,
            "${chosenStore.displayName} · ${chosenRole.label(lang)}",
            Toast.LENGTH_SHORT
        ).show()
    }

    fun pullFromSheetNow() {
        if (isPullingFromSheet) return
        val targetUrl = sheetUrl.trim()
        if (targetUrl.isEmpty()) {
            Toast.makeText(context, ui.sheetPlaceholder, Toast.LENGTH_SHORT).show()
            return
        }

        isPullingFromSheet = true
        pullGoogleSheetData(targetUrl, currentStore.id) { remotePhones, remoteAcc, remoteShifts, remoteNames, err ->
            isPullingFromSheet = false
            if (err != null) {
                stockSyncMsg = err
                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                return@pullGoogleSheetData
            }

            if (remotePhones != null) {
                phoneStocks.clear()
                phoneStocks.addAll(remotePhones)
            }
            if (remoteAcc != null) {
                accessoryStocks.clear()
                accessoryStocks.addAll(remoteAcc)
            }
            if (remoteShifts != null) {
                shifts.clear()
                shifts.putAll(remoteShifts)
            }
            if (remoteNames != null) {
                remoteNames.forEach { (idx, name) ->
                    staffNames[idx] = name
                }
            }

            persistAll(pushCloud = false)
            stockSyncMsg = "${currentStore.shortTag}: ${phoneStocks.size}P / ${accessoryStocks.size}A"
            Toast.makeText(context, "OK", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(apkQrUrl, showLinkQrDialog) {
        if (showLinkQrDialog && qrBitmap == null) {
            fetchQrBitmap(apkQrUrl) { bmp -> qrBitmap = bmp }
        }
    }

    fun setShiftOnDate(staffIdx: Int, date: LocalDate, code: String) {
        val key = "${staffIdx}_$date"
        if (code.isBlank()) {
            shifts.remove(key)
        } else {
            shifts[key] = code
        }
        saveStoreSpaceData(currentStore.id)
    }

    fun setShift(code: String) {
        setShiftOnDate(activeStaff, selectedDate, code)
    }

    fun clearShiftsByScope(scopeIdx: Int, anchor: LocalDate) {
        val targetDates: List<LocalDate> = when (scopeIdx) {
            0 -> listOf(anchor)
            2 -> {
                val ym = YearMonth.from(anchor)
                (1..ym.lengthOfMonth()).map { day -> ym.atDay(day) }
            }
            else -> {
                val monday = anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                (0..6).map { offset -> monday.plusDays(offset.toLong()) }
            }
        }
        targetDates.forEach { d ->
            for (staffIdx in 0..3) {
                shifts.remove("${staffIdx}_$d")
            }
        }
        saveStoreSpaceData(currentStore.id)
        val scopeName = when (scopeIdx) {
            0 -> ui.scopeDay
            2 -> ui.scopeMonth
            else -> ui.scopeWeek
        }
        rosterHint = "${ui.clearLabel} · $scopeName"
        Toast.makeText(context, rosterHint, Toast.LENGTH_SHORT).show()
    }

    fun assignAutoSchedule(scopeIdx: Int, anchor: LocalDate) {
        val activePool = (0..3)
            .map { idx -> idx to (staffNames[idx]?.trim() ?: "") }
            .filter { (_, name) ->
                name.isNotEmpty() && !name.matches(Regex("^(员工|Staff|Staf)\\s*[1-9]\\d*$", RegexOption.IGNORE_CASE))
            }
        val candidates = if (activePool.isNotEmpty()) {
            activePool
        } else {
            listOf(
                0 to (staffNames[0]?.trim().takeUnless { it.isNullOrEmpty() } ?: "Staff 0"),
                1 to (staffNames[1]?.trim().takeUnless { it.isNullOrEmpty() } ?: "Staff 1")
            )
        }

        val targetDates: List<LocalDate> = when (scopeIdx) {
            0 -> listOf(anchor)
            2 -> {
                val ym = YearMonth.from(anchor)
                (1..ym.lengthOfMonth()).map { day -> ym.atDay(day) }
            }
            else -> {
                val monday = anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                (0..6).map { offset -> monday.plusDays(offset.toLong()) }
            }
        }

        val staffCount = candidates.size

        targetDates.forEachIndexed { dIdx, d ->
            val dowOffset = (d.dayOfWeek.value - 1).coerceIn(0, 6)
            val weekSeed = ((d.toEpochDay() / 7L) % 7L).toInt().coerceIn(0, 6)

            val dayAssignments = mutableListOf<Pair<Int, String>>()
            candidates.forEachIndexed { cIdx, (staffIdx, _) ->
                val configuredOff = if (offSelectionMode == 1) {
                    fixedOffDays[staffIdx] ?: -1
                } else {
                    customOffDays[staffIdx] ?: ((cIdx * 2 + weekSeed) % 7)
                }

                val isOff = (configuredOff in 0..6 && dowOffset == configuredOff) ||
                    (configuredOff !in 0..6 && (cIdx + dIdx + weekSeed) % 7 == 0)

                val code = if (isOff) {
                    "offday"
                } else if (staffCount <= 2) {
                    if ((cIdx + dIdx) % 2 == 0) "早班" else "晚班"
                } else {
                    val slot = (cIdx + dIdx + weekSeed) % 3
                    if (slot == 0) "早班" else "晚班"
                }
                dayAssignments.add(staffIdx to code)
            }

            if (staffCount == 2) {
                val firstOff = dayAssignments[0].second == "offday"
                val secondOff = dayAssignments[1].second == "offday"
                if (firstOff && !secondOff) {
                    dayAssignments[1] = dayAssignments[1].first to "full day"
                } else if (secondOff && !firstOff) {
                    dayAssignments[0] = dayAssignments[0].first to "full day"
                } else if (dayAssignments[0].second == dayAssignments[1].second) {
                    dayAssignments[1] = dayAssignments[1].first to if (dayAssignments[0].second == "早班") "晚班" else "早班"
                }
            }

            dayAssignments.forEach { (staffIdx, code) ->
                shifts["${staffIdx}_$d"] = code
            }
        }
        saveStoreSpaceData(currentStore.id)

        val scopeName = when (scopeIdx) {
            0 -> ui.scopeDay
            2 -> ui.scopeMonth
            else -> ui.scopeWeek
        }
        rosterHint = "${ui.autoScheduleLabel} · $scopeName"
        Toast.makeText(context, rosterHint, Toast.LENGTH_SHORT).show()
    }

    val colorScheme = remember(isDark, palette) {
        if (isDark) {
            darkColorScheme(
                primary = palette.accent,
                background = palette.pageBg,
                surface = palette.pageBg,
                onPrimary = Color.White,
                onBackground = palette.text,
                onSurface = palette.text
            )
        } else {
            lightColorScheme(
                primary = palette.accent,
                background = palette.pageBg,
                surface = palette.pageBg,
                onPrimary = Color.White,
                onBackground = palette.text,
                onSurface = palette.text
            )
        }
    }

    val monthMeta = remember(currentMonth) {
        val daysInMonth = currentMonth.lengthOfMonth()
        val firstDayOffset = (currentMonth.atDay(1).dayOfWeek.value - 1).coerceIn(0, 6)
        val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7
        Triple(daysInMonth, firstDayOffset, totalCells)
    }

    val shiftsSnapshot = shifts.toMap()
    val namesSnapshot = staffNames.toMap()

    val weekSummaries = remember(selectedDate, namesSnapshot, shiftsSnapshot) {
        buildWeekRosterSummaries(selectedDate, namesSnapshot, shiftsSnapshot)
    }

    val monthlyStats = remember(currentMonth, namesSnapshot, shiftsSnapshot) {
        (0..3).map { idx ->
            val name = namesSnapshot[idx]?.ifBlank { "Staff $idx" } ?: "Staff $idx"
            var workDays = 0
            var offOrLeaveDays = 0
            for (d in 1..currentMonth.lengthOfMonth()) {
                when (shiftsSnapshot["${idx}_${currentMonth.atDay(d)}"]) {
                    "早班", "晚班", "full day", "FULL", "M", "N", "training" -> workDays++
                    "offday", "OFF", "MC", "AL", "UL", "annual leave", "unpaid leave" -> offOrLeaveDays++
                }
            }
            Triple(name, workDays, offOrLeaveDays)
        }
    }

    val filteredPhones = remember(phoneStocks.toList(), phoneCatFilter, phoneSearch) {
        val q = phoneSearch.trim()
        phoneStocks.filter { item ->
            val normCat = normalizePhoneCategory(item.category, item.model)
            val matchCat = phoneCatFilter == "ALL" || normCat.equals(phoneCatFilter, ignoreCase = true)
            val matchQ = q.isEmpty() || item.model.contains(q, true) || item.color.contains(q, true)
            matchCat && matchQ
        }
    }

    val filteredAccessories = remember(accessoryStocks.toList(), accSearch) {
        val q = accSearch.trim()
        accessoryStocks.filter { item ->
            q.isEmpty() ||
                item.model.contains(q, true) ||
                item.color.contains(q, true) ||
                item.itemType.contains(q, true)
        }
    }

    val isManager = currentRole == UserRole.MANAGER
    val headerTitle = when (currentTab) {
        0 -> "${currentStore.displayName} · ${ui.tabRoster}"
        1 -> if (stockPageMode == StockPageMode.PHONES) {
            "${currentStore.displayName} · ${ui.phonePageTab}"
        } else {
            "${currentStore.displayName} · ${ui.accPageTab}"
        }
        else -> "${currentStore.displayName} · ${ui.tabSettings}"
    }

    MaterialTheme(colorScheme = colorScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = if (customBgBitmap != null) Color.Transparent else palette.pageBg
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (customBgBitmap != null) Color.Transparent else palette.pageBg)
            ) {
                val screenWPx = with(LocalDensity.current) { maxWidth.toPx() }
                val screenHPx = with(LocalDensity.current) { maxHeight.toPx() }

                if (customBgBitmap != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black)
                    )
                    Image(
                        bitmap = customBgBitmap.asImageBitmap(),
                        contentDescription = "Custom Background",
                        contentScale = if (bgFitFull) ContentScale.Fit else ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = bgScale
                                scaleY = bgScale
                                translationX = bgOffsetX * (screenWPx * 0.45f)
                                translationY = bgOffsetY * (screenHPx * 0.45f)
                            }
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = bgDimAlpha.coerceIn(0f, 0.85f)))
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { handleTopRightSecretTap() }
                        ) {
                            Text(
                                text = headerTitle,
                                color = if (customBgBitmap != null) Color.White else palette.text,
                                fontSize = (18.5 * fontScale).sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            val lockBadge = if (isManager && lockedManagerStores[currentStore.id] == true) " [已锁定]" else ""
                            Text(
                                text = "${currentRole.label(lang)}$lockBadge · ${if (googleEmail.isNotBlank()) googleEmail else "Guest"}",
                                color = palette.accent,
                                fontSize = (11 * fontScale).sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.pointerInput(Unit) {
                                detectTapGestures(
                                    onTap = {
                                        handleTopRightSecretTap()
                                        showLoginDialog = true
                                    }
                                )
                            }
                        ) {
                            GlassActionButton(
                                text = ui.switchAccountBtn,
                                palette = palette,
                                glassOpacity = glassOpacity,
                                fontScale = fontScale,
                                sheenStrength = dropletStrength,
                                compact = true
                            ) {
                                handleTopRightSecretTap()
                                showLoginDialog = true
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = {
                            val dir = if (targetState > initialState) 1 else -1
                            (slideInHorizontally(
                                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                            ) { fullWidth -> dir * (fullWidth / 14) } + fadeIn(
                                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
                            )).togetherWith(
                                slideOutHorizontally(
                                    animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                                ) { fullWidth -> -dir * (fullWidth / 18) } + fadeOut(
                                    animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
                                )
                            )
                        },
                        label = "tabSmoothTransition",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) { targetTab ->
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 14.dp,
                                end = 14.dp,
                                top = 2.dp,
                                bottom = 96.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (targetTab == 0) {
                                item(key = "roster_calendar") {
                                    val (daysInMonth, firstDayOffset, totalCells) = monthMeta
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${currentMonth.year} / ${currentMonth.monthValue}",
                                                    color = palette.text,
                                                    fontSize = (16 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    GlassActionButton(ui.prevMonth, palette, glassOpacity, fontScale, dropletStrength, compact = true) {
                                                        currentMonth = currentMonth.minusMonths(1)
                                                    }
                                                    GlassActionButton(ui.nextMonth, palette, glassOpacity, fontScale, dropletStrength, compact = true) {
                                                        currentMonth = currentMonth.plusMonths(1)
                                                    }
                                                }
                                            }

                                            val staffLabels = (0..3).map { idx ->
                                                staffNames[idx]?.takeIf { it.isNotBlank() } ?: "Staff $idx"
                                            }
                                            SlidingDropletSelectorRow(
                                                items = staffLabels,
                                                selectedIndex = activeStaff,
                                                onSelect = { activeStaff = it },
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                dropletStrength = dropletStrength,
                                                heightDp = 36
                                            )

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                WEEK_SHORT_NAMES.forEach { wkName ->
                                                    Box(
                                                        modifier = Modifier.weight(1f),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = wkName,
                                                            color = palette.muted,
                                                            fontSize = (11 * fontScale).sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            maxLines = 1,
                                                            softWrap = false
                                                        )
                                                    }
                                                }
                                            }

                                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                                for (week in 0 until (totalCells / 7)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                    ) {
                                                        for (dow in 0..6) {
                                                            val cellIdx = week * 7 + dow
                                                            val dayNum = cellIdx - firstDayOffset + 1
                                                            if (dayNum in 1..daysInMonth) {
                                                                val date = currentMonth.atDay(dayNum)
                                                                val code = shifts["${activeStaff}_$date"] ?: ""
                                                                val isPicked = date == selectedDate
                                                                val (badgeBg, badgeFg, badgeText) = shiftBadgeStyle(code)
                                                                Box(
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .height(44.dp)
                                                                        .clip(RoundedCornerShape(10.dp))
                                                                        .background(
                                                                            if (isPicked) palette.accent.copy(alpha = 0.28f)
                                                                            else if (palette.isDark) Color(0xFF1C1C20) else Color(0xFFF3F4F6)
                                                                        )
                                                                        .border(
                                                                            1.dp,
                                                                            if (isPicked) palette.accent else Color.White.copy(alpha = 0.10f),
                                                                            RoundedCornerShape(10.dp)
                                                                        )
                                                                        .tapPressFeedback { selectedDate = date },
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                                        Text(
                                                                            text = "$dayNum",
                                                                            color = palette.text,
                                                                            fontSize = (12 * fontScale).sp,
                                                                            fontWeight = FontWeight.Bold
                                                                        )
                                                                        if (code.isNotEmpty()) {
                                                                            Box(
                                                                                modifier = Modifier
                                                                                    .clip(RoundedCornerShape(5.dp))
                                                                                    .background(badgeBg)
                                                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                                                            ) {
                                                                                Text(
                                                                                    text = badgeText,
                                                                                    color = badgeFg,
                                                                                    fontSize = (8.5 * fontScale).sp,
                                                                                    fontWeight = FontWeight.Bold,
                                                                                    maxLines = 1
                                                                                )
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            } else {
                                                                Spacer(modifier = Modifier.weight(1f).height(44.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            val curShift = shifts["${activeStaff}_$selectedDate"] ?: ui.unassigned
                                            Text(
                                                text = String.format(ui.selectedDateFmt, selectedDate.toString(), curShift),
                                                color = palette.muted,
                                                fontSize = (12 * fontScale).sp
                                            )

                                            if (isManager) {
                                                val mainShiftOptions = listOf(
                                                    "full day" to ui.shiftFull,
                                                    "早班" to ui.shiftMorning,
                                                    "晚班" to ui.shiftNight,
                                                    "offday" to ui.shiftOff
                                                )
                                                val mainSelectedIdx = mainShiftOptions.indexOfFirst { it.first == curShift }
                                                SlidingDropletSelectorRow(
                                                    items = mainShiftOptions.map { it.second },
                                                    selectedIndex = mainSelectedIdx,
                                                    onSelect = { idx -> setShift(mainShiftOptions[idx].first) },
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    dropletStrength = dropletStrength,
                                                    heightDp = 34
                                                )

                                                val leaveOptions = listOf(
                                                    "MC" to ui.shiftMc,
                                                    "AL" to ui.shiftAl,
                                                    "UL" to ui.shiftUl
                                                )
                                                val leaveSelectedIdx = leaveOptions.indexOfFirst { it.first == curShift }
                                                SlidingDropletSelectorRow(
                                                    items = leaveOptions.map { it.second },
                                                    selectedIndex = leaveSelectedIdx,
                                                    onSelect = { idx -> setShift(leaveOptions[idx].first) },
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    dropletStrength = dropletStrength,
                                                    heightDp = 34
                                                )

                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(if (palette.isDark) Color(0xFF19191D) else Color(0xFFF9FAFB))
                                                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                                                        .padding(10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        SlidingDropletSelectorRow(
                                                            items = listOf(ui.scopeDay, ui.scopeWeek, ui.scopeMonth),
                                                            selectedIndex = autoScheduleScope,
                                                            onSelect = { autoScheduleScope = it },
                                                            palette = palette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            dropletStrength = dropletStrength,
                                                            heightDp = 34,
                                                            modifier = Modifier.weight(1.15f)
                                                        )
                                                        GlassActionButton(
                                                            text = ui.autoScheduleLabel,
                                                            palette = palette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            sheenStrength = dropletStrength,
                                                            emphasized = true,
                                                            compact = true,
                                                            modifier = Modifier.weight(1f)
                                                        ) { assignAutoSchedule(autoScheduleScope, selectedDate) }
                                                    }

                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        GlassActionButton(
                                                            text = ui.offModeVaried,
                                                            palette = palette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            sheenStrength = dropletStrength,
                                                            emphasized = offSelectionMode == 0,
                                                            compact = true,
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            offSelectionMode = 0
                                                            showOffPickerDialog = true
                                                        }
                                                        GlassActionButton(
                                                            text = ui.offModeFixed,
                                                            palette = palette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            sheenStrength = dropletStrength,
                                                            emphasized = offSelectionMode == 1,
                                                            compact = true,
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            offSelectionMode = 1
                                                            showOffPickerDialog = true
                                                        }
                                                    }
                                                }

                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(if (palette.isDark) Color(0xFF19191D) else Color(0xFFF9FAFB))
                                                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                                                        .padding(10.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    SlidingDropletSelectorRow(
                                                        items = listOf(ui.scopeDay, ui.scopeWeek, ui.scopeMonth),
                                                        selectedIndex = clearScope,
                                                        onSelect = { clearScope = it },
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        dropletStrength = dropletStrength,
                                                        heightDp = 34,
                                                        modifier = Modifier.weight(1.15f)
                                                    )
                                                    GlassActionButton(
                                                        text = ui.clearLabel,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) { clearShiftsByScope(clearScope, selectedDate) }
                                                }
                                            } else {
                                                Text(
                                                    text = ui.staffReadOnlyHint,
                                                    color = palette.muted,
                                                    fontSize = (11.5 * fontScale).sp
                                                )
                                            }
                                        }
                                    }
                                }

                                item(key = "roster_week_summary") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = ui.weekOverviewTitle,
                                                    color = palette.text,
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    GlassActionButton(
                                                        text = ui.copyWeekBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true
                                                    ) {
                                                        val txt = formatWeekRosterText(currentStore.displayName, weekSummaries)
                                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                        cm.setPrimaryClip(ClipData.newPlainText(currentStore.displayName, txt))
                                                        rosterHint = txt.lines().firstOrNull() ?: ui.copyWeekBtn
                                                        Toast.makeText(context, ui.copyWeekBtn, Toast.LENGTH_SHORT).show()
                                                    }
                                                    GlassActionButton(
                                                        text = ui.makeScheduleImgBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        emphasized = true,
                                                        compact = true
                                                    ) {
                                                        Thread {
                                                            try {
                                                                val uri = createRosterBitmapAndGetUri(context, currentStore.displayName, weekSummaries)
                                                                Handler(Looper.getMainLooper()).post {
                                                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                                        type = "image/png"
                                                                        putExtra(Intent.EXTRA_STREAM, uri)
                                                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                                    }
                                                                    context.startActivity(Intent.createChooser(shareIntent, ui.makeScheduleImgBtn))
                                                                }
                                                            } catch (_: Exception) {
                                                                Handler(Looper.getMainLooper()).post {
                                                                    Toast.makeText(context, "PNG", Toast.LENGTH_SHORT).show()
                                                                }
                                                            }
                                                        }.start()
                                                    }
                                                }
                                            }

                                            if (rosterHint.isNotBlank()) {
                                                Text(
                                                    text = rosterHint,
                                                    color = palette.muted,
                                                    fontSize = (11.5 * fontScale).sp
                                                )
                                            }

                                            weekSummaries.forEach { day ->
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(if (palette.isDark) Color(0xFF19191D) else Color(0xFFF9FAFB))
                                                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                                        .padding(10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "${day.shortDay} (${day.shortDate})",
                                                            color = palette.accent,
                                                            fontSize = (12.5 * fontScale).sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        if (isManager) {
                                                            GlassActionButton(
                                                                text = ui.modifyScheduleBtn,
                                                                palette = palette,
                                                                glassOpacity = glassOpacity,
                                                                fontScale = fontScale,
                                                                sheenStrength = dropletStrength,
                                                                compact = true
                                                            ) {
                                                                editingSummary = day
                                                            }
                                                        }
                                                    }
                                                    Text(
                                                        text = "${ui.fullDayLabel}: ${if (day.fullDay.isEmpty()) "-" else day.fullDay.joinToString(", ")} | ${ui.morningLabel}: ${if (day.morning.isEmpty()) "-" else day.morning.joinToString(", ")} | ${ui.nightLabel}: ${if (day.night.isEmpty()) "-" else day.night.joinToString(", ")}",
                                                        color = palette.text,
                                                        fontSize = (11.5 * fontScale).sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                item(key = "roster_month_stats") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = String.format(ui.monthStatsTitle, currentMonth.toString()),
                                                fontSize = (15 * fontScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.text
                                            )
                                            for (row in 0..1) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                    for (col in 0..1) {
                                                        val (name, workDays, offDays) = monthlyStats[row * 2 + col]
                                                        Column(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .clip(RoundedCornerShape(14.dp))
                                                                .background(if (palette.isDark) Color(0xFF19191D) else Color(0xFFF9FAFB))
                                                                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                                                                .padding(10.dp),
                                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Text(
                                                                text = name,
                                                                fontSize = (13.5 * fontScale).sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = palette.text
                                                            )
                                                            Text(
                                                                text = String.format(ui.monthWorkOffFmt, workDays, offDays),
                                                                fontSize = (12 * fontScale).sp,
                                                                color = palette.muted
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } else if (targetTab == 1) {
                                item(key = "stock_mode_switcher") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        SlidingDropletSelectorRow(
                                            items = listOf(ui.phonePageTab, ui.accPageTab),
                                            selectedIndex = if (stockPageMode == StockPageMode.PHONES) 0 else 1,
                                            onSelect = { idx ->
                                                stockPageMode = if (idx == 0) StockPageMode.PHONES else StockPageMode.ACCESSORIES
                                            },
                                            palette = palette,
                                            glassOpacity = glassOpacity,
                                            fontScale = fontScale,
                                            dropletStrength = dropletStrength,
                                            heightDp = 38
                                        )
                                    }
                                }

                                if (stockPageMode == StockPageMode.PHONES) {
                                    if (isManager) {
                                        item(key = "phone_add_card") {
                                            GlassCard(palette, glassOpacity, dropletStrength) {
                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Text(
                                                        text = ui.addPhoneHeader,
                                                        fontSize = (15 * fontScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = palette.text
                                                    )
                                                    val phoneCatOptions = listOf(
                                                        "X" to ui.catX,
                                                        "V" to ui.catV,
                                                        "Y" to ui.catY,
                                                        "iQOO" to ui.catIqoo
                                                    )
                                                    val catIdx = phoneCatOptions.indexOfFirst { it.first == newPhoneCat }.coerceAtLeast(0)
                                                    SlidingDropletSelectorRow(
                                                        items = phoneCatOptions.map { it.second },
                                                        selectedIndex = catIdx,
                                                        onSelect = { idx -> newPhoneCat = phoneCatOptions[idx].first },
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = (fontScale * 0.88f).coerceAtLeast(0.78f),
                                                        dropletStrength = dropletStrength,
                                                        heightDp = 34
                                                    )
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Box(modifier = Modifier.weight(1.25f)) {
                                                            LiquidInput(
                                                                value = newPhoneModel,
                                                                onValueChange = {
                                                                    newPhoneModel = it
                                                                    if (it.isNotBlank()) {
                                                                        newPhoneCat = normalizePhoneCategory("", it)
                                                                    }
                                                                },
                                                                placeholder = ui.newPhoneModelPlaceholder,
                                                                palette = palette,
                                                                fontScale = fontScale
                                                            )
                                                        }
                                                        Box(modifier = Modifier.weight(0.85f)) {
                                                            LiquidInput(
                                                                value = newPhoneColor,
                                                                onValueChange = { newPhoneColor = it },
                                                                placeholder = ui.newColorPlaceholder,
                                                                palette = palette,
                                                                fontScale = fontScale
                                                            )
                                                        }
                                                        GlassActionButton(ui.addBtn, palette, glassOpacity, fontScale, dropletStrength, emphasized = true) {
                                                            if (newPhoneModel.isNotBlank()) {
                                                                val finalCat = normalizePhoneCategory(newPhoneCat, newPhoneModel)
                                                                phoneStocks.add(
                                                                    0,
                                                                    StoreStockItem(
                                                                        id = "p_${System.currentTimeMillis()}",
                                                                        model = newPhoneModel.trim(),
                                                                        color = newPhoneColor.trim().ifEmpty { "Standard" },
                                                                        category = finalCat,
                                                                        stock = 1,
                                                                        sold = 0
                                                                    )
                                                                )
                                                                newPhoneModel = ""
                                                                newPhoneColor = ""
                                                                triggerSyncPush()
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item(key = "phone_filter_card") {
                                        GlassCard(palette, glassOpacity, dropletStrength) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = String.format(ui.phoneStockHeaderFmt, filteredPhones.size),
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.text
                                                )
                                                val filterOptions = listOf(
                                                    "ALL" to ui.catAll,
                                                    "X" to ui.catX,
                                                    "V" to ui.catV,
                                                    "Y" to ui.catY,
                                                    "iQOO" to ui.catIqoo
                                                )
                                                val filterIdx = filterOptions.indexOfFirst { it.first == phoneCatFilter }.coerceAtLeast(0)
                                                SlidingDropletSelectorRow(
                                                    items = filterOptions.map { it.second },
                                                    selectedIndex = filterIdx,
                                                    onSelect = { idx -> phoneCatFilter = filterOptions[idx].first },
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = (fontScale * 0.85f).coerceAtLeast(0.75f),
                                                    dropletStrength = dropletStrength,
                                                    heightDp = 34
                                                )
                                                LiquidInput(
                                                    value = phoneSearch,
                                                    onValueChange = { phoneSearch = it },
                                                    placeholder = ui.searchPlaceholder,
                                                    palette = palette,
                                                    fontScale = fontScale
                                                )
                                            }
                                        }
                                    }

                                    items(filteredPhones, key = { it.id }) { item ->
                                        GlassCard(palette, glassOpacity, dropletStrength) {
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = item.model,
                                                            fontSize = (15.5 * fontScale).sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = palette.text
                                                        )
                                                        Text(
                                                            text = "${item.color} · ${normalizePhoneCategory(item.category, item.model)}",
                                                            fontSize = (12 * fontScale).sp,
                                                            color = palette.muted
                                                        )
                                                    }
                                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(14.dp))
                                                                .background(palette.accent.copy(alpha = 0.16f))
                                                                .border(1.dp, palette.accent.copy(alpha = 0.38f), RoundedCornerShape(14.dp))
                                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                                        ) {
                                                            Text(ui.stockLabel, fontSize = (10 * fontScale).sp, fontWeight = FontWeight.SemiBold, color = palette.accent)
                                                            Text("${item.stock}", fontSize = (20 * fontScale).sp, fontWeight = FontWeight.ExtraBold, color = palette.text)
                                                        }
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(14.dp))
                                                                .background(palette.inputBg)
                                                                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                        ) {
                                                            Text(ui.soldLabel, fontSize = (10 * fontScale).sp, fontWeight = FontWeight.Medium, color = palette.muted)
                                                            Text("${item.sold}", fontSize = (16 * fontScale).sp, fontWeight = FontWeight.Bold, color = palette.accent)
                                                        }
                                                    }
                                                }

                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                                    fun updatePhone(updated: StoreStockItem) {
                                                        val idx = phoneStocks.indexOfFirst { it.id == item.id }
                                                        if (idx >= 0) {
                                                            phoneStocks[idx] = updated
                                                            triggerSyncPush()
                                                        }
                                                    }
                                                    GlassActionButton(
                                                        text = ui.returnBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        updatePhone(item.copy(stock = (item.stock - 1).coerceAtLeast(0)))
                                                    }
                                                    GlassActionButton(
                                                        text = ui.plusOneBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        emphasized = true,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        updatePhone(item.copy(stock = item.stock + 1))
                                                    }
                                                    GlassActionButton(
                                                        text = ui.minusOneBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        if (item.stock > 0) {
                                                            updatePhone(
                                                                item.copy(
                                                                    stock = item.stock - 1,
                                                                    sold = item.sold + 1
                                                                )
                                                            )
                                                        }
                                                    }
                                                    if (isManager) {
                                                        GlassActionButton(
                                                            text = ui.deleteBtn,
                                                            palette = palette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            sheenStrength = dropletStrength,
                                                            compact = true,
                                                            modifier = Modifier.weight(0.85f)
                                                        ) {
                                                            deleteStockItem(item, isAccessory = false)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    if (isManager) {
                                        item(key = "acc_add_card") {
                                            GlassCard(palette, glassOpacity, dropletStrength) {
                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Text(
                                                        text = ui.addAccHeader,
                                                        fontSize = (15 * fontScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = palette.text
                                                    )
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Box(modifier = Modifier.weight(1.2f)) {
                                                            LiquidInput(
                                                                value = newAccModel,
                                                                onValueChange = { newAccModel = it },
                                                                placeholder = ui.newAccModelPlaceholder,
                                                                palette = palette,
                                                                fontScale = fontScale
                                                            )
                                                        }
                                                        Box(modifier = Modifier.weight(0.8f)) {
                                                            LiquidInput(
                                                                value = newAccColor,
                                                                onValueChange = { newAccColor = it },
                                                                placeholder = ui.newColorPlaceholder,
                                                                palette = palette,
                                                                fontScale = fontScale
                                                            )
                                                        }
                                                        Box(modifier = Modifier.weight(0.8f)) {
                                                            LiquidInput(
                                                                value = newAccType,
                                                                onValueChange = { newAccType = it },
                                                                placeholder = ui.newItemTypePlaceholder,
                                                                palette = palette,
                                                                fontScale = fontScale
                                                            )
                                                        }
                                                        GlassActionButton(ui.addBtn, palette, glassOpacity, fontScale, dropletStrength, emphasized = true) {
                                                            if (newAccModel.isNotBlank()) {
                                                                accessoryStocks.add(
                                                                    0,
                                                                    StoreStockItem(
                                                                        id = "a_${System.currentTimeMillis()}",
                                                                        model = newAccModel.trim(),
                                                                        color = newAccColor.trim().ifEmpty { "Standard" },
                                                                        category = "Accessory",
                                                                        stock = 1,
                                                                        sold = 0,
                                                                        itemType = newAccType.trim().ifEmpty { "ACCESSORY" }
                                                                    )
                                                                )
                                                                newAccModel = ""
                                                                newAccColor = ""
                                                                triggerSyncPush()
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item(key = "acc_filter_card") {
                                        GlassCard(palette, glassOpacity, dropletStrength) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = String.format(ui.accStockHeaderFmt, filteredAccessories.size),
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.text
                                                )
                                                LiquidInput(
                                                    value = accSearch,
                                                    onValueChange = { accSearch = it },
                                                    placeholder = ui.searchPlaceholder,
                                                    palette = palette,
                                                    fontScale = fontScale
                                                )
                                            }
                                        }
                                    }

                                    items(filteredAccessories, key = { it.id }) { item ->
                                        GlassCard(palette, glassOpacity, dropletStrength) {
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = item.model,
                                                            fontSize = (15.5 * fontScale).sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = palette.text
                                                        )
                                                        Text(
                                                            text = "${item.color} · ${item.itemType}",
                                                            fontSize = (12 * fontScale).sp,
                                                            color = palette.muted
                                                        )
                                                    }
                                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(14.dp))
                                                                .background(palette.accent.copy(alpha = 0.16f))
                                                                .border(1.dp, palette.accent.copy(alpha = 0.38f), RoundedCornerShape(14.dp))
                                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                                        ) {
                                                            Text(ui.stockLabel, fontSize = (10 * fontScale).sp, fontWeight = FontWeight.SemiBold, color = palette.accent)
                                                            Text("${item.stock}", fontSize = (20 * fontScale).sp, fontWeight = FontWeight.ExtraBold, color = palette.text)
                                                        }
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(14.dp))
                                                                .background(palette.inputBg)
                                                                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                        ) {
                                                            Text(ui.soldLabel, fontSize = (10 * fontScale).sp, fontWeight = FontWeight.Medium, color = palette.muted)
                                                            Text("${item.sold}", fontSize = (16 * fontScale).sp, fontWeight = FontWeight.Bold, color = palette.accent)
                                                        }
                                                    }
                                                }

                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                                    fun updateAcc(updated: StoreStockItem) {
                                                        val idx = accessoryStocks.indexOfFirst { it.id == item.id }
                                                        if (idx >= 0) {
                                                            accessoryStocks[idx] = updated
                                                            triggerSyncPush()
                                                        }
                                                    }
                                                    GlassActionButton(
                                                        text = ui.returnBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        updateAcc(item.copy(stock = (item.stock - 1).coerceAtLeast(0)))
                                                    }
                                                    GlassActionButton(
                                                        text = ui.plusOneBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        emphasized = true,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        updateAcc(item.copy(stock = item.stock + 1))
                                                    }
                                                    GlassActionButton(
                                                        text = ui.minusOneBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        if (item.stock > 0) {
                                                            updateAcc(
                                                                item.copy(
                                                                    stock = item.stock - 1,
                                                                    sold = item.sold + 1
                                                                )
                                                            )
                                                        }
                                                    }
                                                    if (isManager) {
                                                        GlassActionButton(
                                                            text = ui.deleteBtn,
                                                            palette = palette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            sheenStrength = dropletStrength,
                                                            compact = true,
                                                            modifier = Modifier.weight(0.85f)
                                                        ) {
                                                            deleteStockItem(item, isAccessory = true)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                item(key = "settings_account_card") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = ui.googleLoginTitle,
                                                fontSize = (15 * fontScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.text
                                            )
                                            Text(
                                                text = "${currentStore.displayName} · ${currentRole.label(lang)}",
                                                fontSize = (12.5 * fontScale).sp,
                                                color = palette.accent,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            if (googleEmail.isNotBlank()) {
                                                Text(
                                                    text = "$googleDisplayName ($googleEmail)",
                                                    fontSize = (12 * fontScale).sp,
                                                    color = palette.muted
                                                )
                                            }
                                            Spacer(Modifier.height(2.dp))
                                            GlassActionButton(
                                                text = ui.switchAccountBtn,
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                emphasized = true,
                                                compact = true,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                showLoginDialog = true
                                            }
                                        }
                                    }
                                }

                                item(key = "settings_theme_lang_card") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = ui.themeModeTitle,
                                                fontSize = (15 * fontScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.text
                                            )
                                            SlidingDropletSelectorRow(
                                                items = listOf(ui.lightBtn, ui.darkBtn),
                                                selectedIndex = if (isDark) 1 else 0,
                                                onSelect = { idx ->
                                                    isDark = idx == 1
                                                    persistAll(pushCloud = false)
                                                },
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                dropletStrength = dropletStrength,
                                                heightDp = 36
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                GlassActionButton(
                                                    text = if (customBgBitmap != null) "更换背景照片" else "选择背景照片",
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = (fontScale * 0.9f).coerceAtLeast(0.8f),
                                                    sheenStrength = dropletStrength,
                                                    emphasized = true,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    bgPhotoPicker.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                }
                                                GlassActionButton(
                                                    text = "恢复纯黑背景",
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = (fontScale * 0.9f).coerceAtLeast(0.8f),
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    customBgPath = ""
                                                    bgScale = 1.0f
                                                    bgOffsetX = 0f
                                                    bgOffsetY = 0f
                                                    bgDimAlpha = 0.25f
                                                    bgFitFull = true
                                                    isDark = true
                                                    try {
                                                        File(context.filesDir, "custom_bg_photo.jpg").delete()
                                                    } catch (_: Exception) {
                                                    }
                                                    persistAll(pushCloud = false)
                                                    Toast.makeText(context, "已恢复纯黑背景", Toast.LENGTH_SHORT).show()
                                                }
                                            }

                                            if (customBgBitmap != null) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(if (palette.isDark) Color(0xFF19191D) else Color(0xFFF9FAFB))
                                                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                                                        .padding(10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    SlidingDropletSelectorRow(
                                                        items = listOf("完整显示(不裁剪)", "铺满屏幕"),
                                                        selectedIndex = if (bgFitFull) 0 else 1,
                                                        onSelect = { idx ->
                                                            bgFitFull = (idx == 0)
                                                            bgScale = 1.0f
                                                            bgOffsetX = 0f
                                                            bgOffsetY = 0f
                                                            persistAll(pushCloud = false)
                                                        },
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = (fontScale * 0.88f).coerceAtLeast(0.78f),
                                                        dropletStrength = dropletStrength,
                                                        heightDp = 34
                                                    )

                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "壁纸缩放: ${(bgScale * 100).roundToInt()}%",
                                                            fontSize = (12 * fontScale).sp,
                                                            color = palette.text,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                        GlassActionButton(
                                                            text = "重置位置",
                                                            palette = palette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = (fontScale * 0.85f).coerceAtLeast(0.78f),
                                                            sheenStrength = dropletStrength,
                                                            compact = true
                                                        ) {
                                                            bgScale = 1.0f
                                                            bgOffsetX = 0f
                                                            bgOffsetY = 0f
                                                            bgDimAlpha = 0.25f
                                                            persistAll(pushCloud = false)
                                                        }
                                                    }
                                                    Slider(
                                                        value = bgScale,
                                                        onValueChange = { bgScale = it },
                                                        onValueChangeFinished = { persistAll(pushCloud = false) },
                                                        valueRange = 0.5f..2.2f
                                                    )

                                                    Text(
                                                        text = "左右位置: ${(bgOffsetX * 100).roundToInt()}%",
                                                        fontSize = (12 * fontScale).sp,
                                                        color = palette.text
                                                    )
                                                    Slider(
                                                        value = bgOffsetX,
                                                        onValueChange = { bgOffsetX = it },
                                                        onValueChangeFinished = { persistAll(pushCloud = false) },
                                                        valueRange = -1f..1f
                                                    )

                                                    Text(
                                                        text = "上下位置: ${(bgOffsetY * 100).roundToInt()}%",
                                                        fontSize = (12 * fontScale).sp,
                                                        color = palette.text
                                                    )
                                                    Slider(
                                                        value = bgOffsetY,
                                                        onValueChange = { bgOffsetY = it },
                                                        onValueChangeFinished = { persistAll(pushCloud = false) },
                                                        valueRange = -1f..1f
                                                    )

                                                    Text(
                                                        text = "壁纸遮暗: ${(bgDimAlpha * 100).roundToInt()}%",
                                                        fontSize = (12 * fontScale).sp,
                                                        color = palette.text
                                                    )
                                                    Slider(
                                                        value = bgDimAlpha,
                                                        onValueChange = { bgDimAlpha = it },
                                                        onValueChangeFinished = { persistAll(pushCloud = false) },
                                                        valueRange = 0f..0.85f
                                                    )
                                                }
                                            }

                                            val langOptions = listOf("zh" to "简体中文", "en" to "English", "ms" to "Bahasa Melayu")
                                            val langIdx = langOptions.indexOfFirst { it.first == lang }.coerceAtLeast(0)
                                            SlidingDropletSelectorRow(
                                                items = langOptions.map { it.second },
                                                selectedIndex = langIdx,
                                                onSelect = { idx ->
                                                    val code = langOptions[idx].first
                                                    lang = code
                                                    updateStatusText = String.format(getUiStrings(code).latestVersionFmt, LOCAL_VERSION_NAME)
                                                    persistAll(pushCloud = false)
                                                },
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                dropletStrength = dropletStrength,
                                                heightDp = 36
                                            )
                                            GlassActionButton(
                                                text = ui.openAdjustBtn,
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                compact = true,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                showAdjustDialog = true
                                            }
                                        }
                                    }
                                }

                                if (isManager) {
                                    item(key = "settings_staff_card") {
                                        GlassCard(palette, glassOpacity, dropletStrength) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = "${currentStore.displayName} · ${ui.staffTitle}",
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.text
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    (0..3).forEach { idx ->
                                                        Box(modifier = Modifier.weight(1f)) {
                                                            LiquidInput(
                                                                value = staffNames[idx] ?: "",
                                                                onValueChange = { staffNames[idx] = it },
                                                                placeholder = "Staff $idx",
                                                                palette = palette,
                                                                fontScale = fontScale
                                                            )
                                                        }
                                                    }
                                                }
                                                GlassActionButton(
                                                    text = ui.saveStaff,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    emphasized = true,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    persistAll(pushCloud = false)
                                                    Toast.makeText(context, ui.saveStaff, Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                    }

                                    item(key = "settings_sheet_card") {
                                        GlassCard(palette, glassOpacity, dropletStrength) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = ui.sheetSyncTitle,
                                                        fontSize = (15 * fontScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = palette.text
                                                    )
                                                    Switch(
                                                        checked = autoSyncCloud,
                                                        onCheckedChange = {
                                                            autoSyncCloud = it
                                                            persistAll(pushCloud = false)
                                                        }
                                                    )
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Box(modifier = Modifier.weight(1f)) {
                                                        LiquidInput(
                                                            value = sheetUrl,
                                                            onValueChange = { sheetUrl = it },
                                                            placeholder = ui.sheetPlaceholder,
                                                            palette = palette,
                                                            fontScale = fontScale
                                                        )
                                                    }
                                                    GlassActionButton(ui.saveBtn, palette, glassOpacity, fontScale, dropletStrength, emphasized = true) {
                                                        persistAll(pushCloud = false)
                                                        stockSyncMsg = if (sheetUrl.trim().isNotEmpty()) "OK" else "-"
                                                        Toast.makeText(context, ui.saveBtn, Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                    GlassActionButton(
                                                        text = if (isPullingFromSheet) ui.pullingBtn else ui.pullCloudBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) { pullFromSheetNow() }
                                                    GlassActionButton(
                                                        text = ui.pushCloudBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        persistAll(pushCloud = false)
                                                        if (sheetUrl.trim().isEmpty()) {
                                                            Toast.makeText(context, ui.sheetPlaceholder, Toast.LENGTH_SHORT).show()
                                                        } else {
                                                            pushGoogleSheetData(sheetUrl, currentStore, phoneStocks.toList(), accessoryStocks.toList()) { _, msg ->
                                                                stockSyncMsg = msg
                                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                            }
                                                        }
                                                    }
                                                }
                                                if (stockSyncMsg.isNotBlank()) {
                                                    Text(
                                                        text = stockSyncMsg,
                                                        fontSize = (11.5 * fontScale).sp,
                                                        color = palette.muted
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                item(key = "settings_tools_card") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = updateStatusText,
                                                fontSize = (12 * fontScale).sp,
                                                color = palette.muted
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                GlassActionButton(
                                                    text = if (isDownloadingUpdate) "..." else ui.checkUpdateBtn,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    emphasized = true,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) { triggerCheckUpdate(showToastIfLatest = true) }
                                                GlassActionButton(
                                                    text = ui.releaseNotesBtn,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) { showReleaseNotes = true }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                GlassActionButton(
                                                    text = ui.openLinkQrBtn,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    qrBitmap = null
                                                    showLinkQrDialog = true
                                                }
                                                GlassActionButton(
                                                    text = ui.crashLogTitle,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    lastCrashLog = prefs.getString(KEY_LAST_CRASH, "") ?: ""
                                                    showCrashDialog = true
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                GlassActionButton(
                                                    text = ui.clearCacheBtn,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
                                                    qrBitmap = null
                                                    Toast.makeText(context, ui.clearCacheBtn, Toast.LENGTH_SHORT).show()
                                                }
                                                if (isManager) {
                                                    GlassActionButton(
                                                        text = ui.resetStockBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        phoneStocks.clear()
                                                        phoneStocks.addAll(defaultPhoneStocks())
                                                        accessoryStocks.clear()
                                                        accessoryStocks.addAll(defaultAccessoryStocks())
                                                        triggerSyncPush()
                                                        Toast.makeText(context, ui.resetStockBtn, Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        GlassDropletBottomBar(
                            tabs = listOf(ui.tabRoster, ui.tabStock, ui.tabSettings),
                            selectedIndex = currentTab,
                            onSelect = { currentTab = it },
                            palette = palette,
                            glassOpacity = glassOpacity,
                            fontScale = fontScale,
                            dropletStrength = dropletStrength
                        )
                    }
                }

                if (showLoginDialog) {
                    var draftEmail by remember(googleEmail) { mutableStateOf(googleEmail) }
                    var draftName by remember(googleDisplayName) { mutableStateOf(googleDisplayName) }
                    var draftStore by remember(currentStore) { mutableStateOf(currentStore) }
                    var draftRole by remember(currentRole) { mutableStateOf(currentRole) }

                    FrostedGlassModal(
                        title = ui.googleLoginTitle,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.googleSignInBtn,
                        onDismiss = {
                            if (googleLoggedIn) showLoginDialog = false
                        },
                        onConfirm = {
                            applyGoogleSignIn(draftEmail, draftName, draftStore, draftRole)
                        }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = ui.googleLoginDesc,
                                fontSize = (12 * fontScale).sp,
                                color = palette.muted
                            )
                            LiquidInput(
                                value = draftEmail,
                                onValueChange = { draftEmail = it },
                                placeholder = ui.googleEmailPlaceholder,
                                palette = palette,
                                fontScale = fontScale
                            )
                            LiquidInput(
                                value = draftName,
                                onValueChange = { draftName = it },
                                placeholder = ui.googleNamePlaceholder,
                                palette = palette,
                                fontScale = fontScale
                            )
                            Text(
                                text = ui.selectStoreLabel,
                                fontSize = (12.5 * fontScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.text
                            )
                            ALLOWED_STORES.forEach { st ->
                                val selected = draftStore.id == st.id
                                val isLocked = lockedManagerStores[st.id] == true
                                GlassActionButton(
                                    text = if (isLocked) "${st.displayName} [店长已锁定]" else st.displayName,
                                    palette = palette,
                                    glassOpacity = glassOpacity,
                                    fontScale = (fontScale * 0.9f).coerceAtLeast(0.8f),
                                    sheenStrength = dropletStrength,
                                    emphasized = selected,
                                    compact = true,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    draftStore = st
                                }
                            }
                            Text(
                                text = ui.selectRoleLabel,
                                fontSize = (12.5 * fontScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.text
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(UserRole.MANAGER, UserRole.STAFF).forEach { roleItem ->
                                    GlassActionButton(
                                        text = roleItem.label(lang),
                                        palette = palette,
                                        glassOpacity = glassOpacity,
                                        fontScale = fontScale,
                                        sheenStrength = dropletStrength,
                                        emphasized = draftRole == roleItem,
                                        compact = true,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        draftRole = roleItem
                                    }
                                }
                            }
                        }
                    }
                }

                if (showAdminPasswordDialog) {
                    FrostedGlassModal(
                        title = "管理员密码验证",
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = {
                            showAdminPasswordDialog = false
                            adminPasswordInput = ""
                        },
                        onConfirm = {
                            if (adminPasswordInput.trim() == ADMIN_UNLOCK_PASSWORD) {
                                showAdminPasswordDialog = false
                                adminPasswordInput = ""
                                showAdminUnlockPage = true
                            } else {
                                Toast.makeText(context, "密码错误", Toast.LENGTH_SHORT).show()
                            }
                        },
                        dismissText = ui.clearLabel,
                        onDismissAction = {
                            showAdminPasswordDialog = false
                            adminPasswordInput = ""
                        }
                    ) {
                        LiquidInput(
                            value = adminPasswordInput,
                            onValueChange = { adminPasswordInput = it },
                            placeholder = "输入管理员密码",
                            palette = palette,
                            fontScale = fontScale
                        )
                    }
                }

                if (showAdminUnlockPage) {
                    FrostedGlassModal(
                        title = "门店店长锁定管理",
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { showAdminUnlockPage = false }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ALLOWED_STORES.forEach { st ->
                                val isLocked = lockedManagerStores[st.id] == true
                                val lockedEmail = lockedManagerEmails[st.id].orEmpty()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (palette.isDark) Color(0xFF19191D) else Color(0xFFF9FAFB))
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = st.displayName,
                                            fontSize = (13 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.text
                                        )
                                        Text(
                                            text = if (isLocked) "已锁定: ${lockedEmail.ifBlank { "Manager" }}" else "未锁定",
                                            fontSize = (11 * fontScale).sp,
                                            color = if (isLocked) palette.accent else palette.muted
                                        )
                                    }
                                    GlassActionButton(
                                        text = if (isLocked) "解锁" else "锁定",
                                        palette = palette,
                                        glassOpacity = glassOpacity,
                                        fontScale = (fontScale * 0.88f).coerceAtLeast(0.78f),
                                        sheenStrength = dropletStrength,
                                        emphasized = isLocked,
                                        compact = true
                                    ) {
                                        if (isLocked) {
                                            setStoreManagerLock(st.id, false, "")
                                            Toast.makeText(context, "${st.displayName} 店长已解锁", Toast.LENGTH_SHORT).show()
                                        } else {
                                            setStoreManagerLock(st.id, true, googleEmail)
                                            Toast.makeText(context, "${st.displayName} 店长已锁定", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showAdjustDialog) {
                    FrostedGlassModal(
                        title = ui.a11yTitle,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { showAdjustDialog = false }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                "${ui.glassOpacityLabel}: ${glassModeLabel(glassOpacity, lang)}",
                                fontSize = 13.sp,
                                color = palette.text,
                                fontWeight = FontWeight.SemiBold
                            )
                            Slider(
                                value = glassOpacity,
                                onValueChange = { glassOpacity = it },
                                onValueChangeFinished = { persistAll() },
                                valueRange = 0f..1f
                            )
                            Text("${ui.dropletScaleLabel}: ${(dropletStrength * 100).toInt()}%", fontSize = 13.sp, color = palette.text)
                            Slider(
                                value = dropletStrength,
                                onValueChange = { dropletStrength = it },
                                onValueChangeFinished = { persistAll() },
                                valueRange = 0.3f..1.5f
                            )
                            Text("${ui.fontScaleLabel}: ${(fontScale * 100).toInt()}%", fontSize = 13.sp, color = palette.text)
                            Slider(
                                value = fontScale,
                                onValueChange = { fontScale = it },
                                onValueChangeFinished = { persistAll() },
                                valueRange = 0.85f..1.25f
                            )
                        }
                    }
                }

                if (showLinkQrDialog) {
                    FrostedGlassModal(
                        title = ui.qrTitle,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { showLinkQrDialog = false }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LiquidInput(
                                value = apkQrUrl,
                                onValueChange = { apkQrUrl = it },
                                placeholder = ui.apkUrlPlaceholder,
                                palette = palette,
                                fontScale = 1f
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                GlassActionButton(
                                    text = ui.genQrBtn,
                                    palette = palette,
                                    glassOpacity = glassOpacity,
                                    fontScale = 1f,
                                    sheenStrength = dropletStrength,
                                    emphasized = true,
                                    compact = true,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    apkQrUrl = sanitizeApkUrl(apkQrUrl)
                                    persistAll(pushCloud = false)
                                    fetchQrBitmap(apkQrUrl) { bmp -> qrBitmap = bmp }
                                }
                                GlassActionButton(
                                    text = ui.directDownloadBtn,
                                    palette = palette,
                                    glassOpacity = glassOpacity,
                                    fontScale = 1f,
                                    sheenStrength = dropletStrength,
                                    compact = true,
                                    modifier = Modifier.weight(1f)
                                ) { openApkDownload(apkQrUrl) }
                            }
                            if (qrBitmap != null) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White)
                                        .padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(
                                        bitmap = qrBitmap!!.asImageBitmap(),
                                        contentDescription = "QR",
                                        modifier = Modifier.size(150.dp)
                                    )
                                    Text(
                                        text = apkQrUrl,
                                        fontSize = 10.sp,
                                        color = Color(0xFF0F172A),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                if (showCrashDialog) {
                    FrostedGlassModal(
                        title = ui.crashLogTitle,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.copyLogBtn,
                        onDismiss = { showCrashDialog = false },
                        onConfirm = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText(ui.crashLogTitle, lastCrashLog.ifBlank { "-" }))
                            Toast.makeText(context, ui.copyLogBtn, Toast.LENGTH_SHORT).show()
                        },
                        dismissText = ui.clearLogBtn,
                        onDismissAction = {
                            lastCrashLog = ""
                            prefs.edit().remove(KEY_LAST_CRASH).apply()
                            showCrashDialog = false
                        }
                    ) {
                        Text(
                            text = lastCrashLog.ifBlank { ui.crashLogEmpty },
                            fontSize = 12.sp,
                            color = palette.text
                        )
                    }
                }

                if (showOffPickerDialog && isManager) {
                    val isFixedMode = offSelectionMode == 1
                    FrostedGlassModal(
                        title = if (isFixedMode) ui.offModeFixed else ui.offModeVaried,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { showOffPickerDialog = false }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            (0..3).forEach { sIdx ->
                                val sName = staffNames[sIdx]?.trim().takeUnless { it.isNullOrEmpty() } ?: "Staff $sIdx"
                                val chosenIdx = if (isFixedMode) {
                                    fixedOffDays[sIdx] ?: -1
                                } else {
                                    customOffDays[sIdx] ?: ((sIdx * 2) % 7)
                                }
                                val takenByOthers = if (isFixedMode) {
                                    (0..3).filter { other -> other != sIdx }.mapNotNull { other ->
                                        val d = fixedOffDays[other] ?: -1
                                        if (d in 0..6) d else null
                                    }.toSet()
                                } else {
                                    emptySet()
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "$sName: ${if (chosenIdx in 0..6) WEEK_SHORT_NAMES[chosenIdx] else ui.unassigned}",
                                        fontSize = (12.5 * fontScale).sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.text
                                    )
                                    SlidingDropletSelectorRow(
                                        items = WEEK_SHORT_NAMES,
                                        selectedIndex = chosenIdx,
                                        onSelect = { dayIdx ->
                                            if (isFixedMode) {
                                                if (dayIdx !in takenByOthers) {
                                                    fixedOffDays[sIdx] = if (fixedOffDays[sIdx] == dayIdx) -1 else dayIdx
                                                    saveStoreSpaceData(currentStore.id)
                                                }
                                            } else {
                                                customOffDays[sIdx] = dayIdx
                                                saveStoreSpaceData(currentStore.id)
                                            }
                                        },
                                        palette = palette,
                                        glassOpacity = glassOpacity,
                                        fontScale = (fontScale * 0.88f).coerceAtLeast(0.78f),
                                        dropletStrength = dropletStrength,
                                        heightDp = 32,
                                        disabledIndices = takenByOthers
                                    )
                                }
                            }
                        }
                    }
                }

                val dayToEdit = editingSummary
                if (dayToEdit != null && isManager) {
                    val targetDateObj = LocalDate.parse(dayToEdit.dateStr)
                    FrostedGlassModal(
                        title = "${ui.modifyScheduleBtn} · ${dayToEdit.shortDay} (${dayToEdit.shortDate})",
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { editingSummary = null }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            (0..3).forEach { sIdx ->
                                val sName = staffNames[sIdx]?.trim().takeUnless { it.isNullOrEmpty() } ?: "Staff $sIdx"
                                val curVal = shifts["${sIdx}_$targetDateObj"] ?: ""
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "$sName: ${curVal.ifBlank { ui.unassigned }}",
                                        fontSize = (12.5 * fontScale).sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.text
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        val quickShifts = listOf(
                                            "full day" to ui.shiftFull,
                                            "早班" to ui.shiftMorning,
                                            "晚班" to ui.shiftNight,
                                            "offday" to ui.shiftOff,
                                            "MC" to ui.shiftMc,
                                            "AL" to ui.shiftAl,
                                            "UL" to ui.shiftUl,
                                            "" to "-"
                                        )
                                        quickShifts.forEach { (codeVal, shortTxt) ->
                                            val isActive = curVal == codeVal
                                            GlassActionButton(
                                                text = shortTxt,
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = (fontScale * 0.85f).coerceAtLeast(0.78f),
                                                sheenStrength = dropletStrength,
                                                emphasized = isActive,
                                                compact = true,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                setShiftOnDate(sIdx, targetDateObj, codeVal)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showUpdateDialog && availableUpdate != null) {
                    val info = availableUpdate!!
                    FrostedGlassModal(
                        title = info.versionName,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.checkUpdateBtn,
                        onDismiss = { showUpdateDialog = false },
                        onConfirm = { startInAppUpdate(info) },
                        dismissText = ui.confirmBtn,
                        onDismissAction = { showUpdateDialog = false }
                    ) {
                        Text(
                            info.notes.ifBlank { "${info.versionName} (${info.versionCode})" },
                            color = palette.text
                        )
                    }
                }

                if (showReleaseNotes) {
                    FrostedGlassModal(
                        title = ui.releaseNotesBtn,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { showReleaseNotes = false }
                    ) {
                        Text(
                            availableUpdate?.notes?.takeIf { it.isNotBlank() }
                                ?: "$LOCAL_VERSION_NAME ($LOCAL_VERSION_CODE)",
                            color = palette.text
                        )
                    }
                }
            }
        }
    }
}
fun triggerCheckUpdate(showToastIfLatest: Boolean) {
        fetchRemoteUpdate { info, err ->
            if (err != null || info == null) {
                updateStatusText = err ?: "Error"
                showUpdateDialog = false
                if (showToastIfLatest) {
                    Toast.makeText(context, updateStatusText, Toast.LENGTH_SHORT).show()
                }
                return@fetchRemoteUpdate
            }
            val cleanApkUrl = sanitizeApkUrl(info.apkUrl)
            if (info.versionCode > LOCAL_VERSION_CODE && cleanApkUrl.isNotEmpty()) {
                availableUpdate = info.copy(apkUrl = cleanApkUrl)
                showUpdateDialog = true
                updateStatusText = "发现新版本 ${info.versionName}"
            } else {
                availableUpdate = null
                showUpdateDialog = false
                updateStatusText = String.format(getUiStrings(lang).latestVersionFmt, LOCAL_VERSION_NAME)
                if (showToastIfLatest) {
                    Toast.makeText(context, updateStatusText, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun persistAll(pushCloud: Boolean = false) {
        saveStoreSpaceData(currentStore.id)
        prefs.edit().apply {
            putBoolean("is_dark", isDark)
            putString("custom_bg_path", customBgPath)
            putFloat("bg_scale", bgScale)
            putFloat("bg_offset_x", bgOffsetX)
            putFloat("bg_offset_y", bgOffsetY)
            putFloat("bg_dim_alpha", bgDimAlpha)
            putBoolean("bg_fit_full", bgFitFull)
            putString("app_lang", lang)
            putFloat("btn_opacity", glassOpacity)
            putFloat("tab_opacity", glassOpacity)
            putFloat("font_scale", fontScale)
            putFloat("droplet_strength", dropletStrength)
            putBoolean("auto_sync_cloud", autoSyncCloud)
            putString("sheet_url", sheetUrl.trim())
            putString("apk_qr_url", sanitizeApkUrl(apkQrUrl))
            putBoolean("google_logged_in", googleLoggedIn)
            putString("google_email", googleEmail.trim())
            putString("google_name", googleDisplayName.trim())
            putString("active_store_id", currentStore.id)
            putString("active_role", currentRole.code)
            apply()
        }
        if (pushCloud && autoSyncCloud && sheetUrl.trim().isNotEmpty()) {
            pushGoogleSheetData(sheetUrl, currentStore, phoneStocks.toList(), accessoryStocks.toList()) { _, msg ->
                stockSyncMsg = msg
            }
        }
    }

    fun applyGoogleSignIn(emailInput: String, nameInput: String, chosenStore: StoreBranch, chosenRole: UserRole) {
        val cleanEmail = emailInput.trim().ifEmpty { "${chosenStore.id}@gmail.com" }
        val cleanName = nameInput.trim().ifEmpty {
            cleanEmail.substringBefore("@").replaceFirstChar { it.uppercase(Locale.ROOT) }
        }

        val storeHasLockedManager = lockedManagerStores[chosenStore.id] == true
        val storeLockedEmail = lockedManagerEmails[chosenStore.id].orEmpty()

        if (chosenRole == UserRole.MANAGER && storeHasLockedManager) {
            if (storeLockedEmail.isNotBlank() && !storeLockedEmail.equals(cleanEmail, ignoreCase = true)) {
                Toast.makeText(context, "${chosenStore.displayName} 已有店长（$storeLockedEmail），无法重复登录店长", Toast.LENGTH_LONG).show()
                return
            }
            if (storeLockedEmail.isBlank() && currentRole != UserRole.MANAGER) {
                Toast.makeText(context, "${chosenStore.displayName} 已锁定唯一店长，店员不能进入店长页", Toast.LENGTH_LONG).show()
                return
            }
        }

        if (googleLoggedIn && currentRole == UserRole.MANAGER && (lockedManagerStores[currentStore.id] == true)) {
            if (chosenRole != UserRole.MANAGER || chosenStore.id != currentStore.id) {
                Toast.makeText(context, "店长已锁定，不能自行切换身份或门店；需联系管理员解锁", Toast.LENGTH_LONG).show()
                return
            }
        }

        val storeChanged = chosenStore.id != currentStore.id
        if (!storeChanged) {
            saveStoreSpaceData(currentStore.id)
        }
        googleEmail = cleanEmail
        googleDisplayName = cleanName
        currentStore = chosenStore
        currentRole = chosenRole
        googleLoggedIn = true
        showLoginDialog = false

        if (chosenRole == UserRole.MANAGER) {
            setStoreManagerLock(chosenStore.id, true, cleanEmail)
        }

        if (storeChanged) {
            loadStoreSpaceData(chosenStore.id)
        }
        prefs.edit().apply {
            putBoolean("google_logged_in", true)
            putString("google_email", cleanEmail)
            putString("google_name", cleanName)
            putString("active_store_id", chosenStore.id)
            putString("active_role", chosenRole.code)
            apply()
        }
        Toast.makeText(
            context,
            "${chosenStore.displayName} · ${chosenRole.label(lang)}",
            Toast.LENGTH_SHORT
        ).show()
    }

    fun pullFromSheetNow() {
        if (isPullingFromSheet) return
        val targetUrl = sheetUrl.trim()
        if (targetUrl.isEmpty()) {
            Toast.makeText(context, ui.sheetPlaceholder, Toast.LENGTH_SHORT).show()
            return
        }

        isPullingFromSheet = true
        pullGoogleSheetData(targetUrl, currentStore.id) { remotePhones, remoteAcc, remoteShifts, remoteNames, err ->
            isPullingFromSheet = false
            if (err != null) {
                stockSyncMsg = err
                Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                return@pullGoogleSheetData
            }

            if (remotePhones != null) {
                phoneStocks.clear()
                phoneStocks.addAll(remotePhones)
            }
            if (remoteAcc != null) {
                accessoryStocks.clear()
                accessoryStocks.addAll(remoteAcc)
            }
            if (remoteShifts != null) {
                shifts.clear()
                shifts.putAll(remoteShifts)
            }
            if (remoteNames != null) {
                remoteNames.forEach { (idx, name) ->
                    staffNames[idx] = name
                }
            }

            persistAll(pushCloud = false)
            stockSyncMsg = "${currentStore.shortTag}: ${phoneStocks.size}P / ${accessoryStocks.size}A"
            Toast.makeText(context, "OK", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(apkQrUrl, showLinkQrDialog) {
        if (showLinkQrDialog && qrBitmap == null) {
            fetchQrBitmap(apkQrUrl) { bmp -> qrBitmap = bmp }
        }
    }

    fun setShiftOnDate(staffIdx: Int, date: LocalDate, code: String) {
        val key = "${staffIdx}_$date"
        if (code.isBlank()) {
            shifts.remove(key)
        } else {
            shifts[key] = code
        }
        saveStoreSpaceData(currentStore.id)
    }

    fun setShift(code: String) {
        setShiftOnDate(activeStaff, selectedDate, code)
    }

    fun clearShiftsByScope(scopeIdx: Int, anchor: LocalDate) {
        val targetDates: List<LocalDate> = when (scopeIdx) {
            0 -> listOf(anchor)
            2 -> {
                val ym = YearMonth.from(anchor)
                (1..ym.lengthOfMonth()).map { day -> ym.atDay(day) }
            }
            else -> {
                val monday = anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                (0..6).map { offset -> monday.plusDays(offset.toLong()) }
            }
        }
        targetDates.forEach { d ->
            for (staffIdx in 0..3) {
                shifts.remove("${staffIdx}_$d")
            }
        }
        saveStoreSpaceData(currentStore.id)
        val scopeName = when (scopeIdx) {
            0 -> ui.scopeDay
            2 -> ui.scopeMonth
            else -> ui.scopeWeek
        }
        rosterHint = "${ui.clearLabel} · $scopeName"
        Toast.makeText(context, rosterHint, Toast.LENGTH_SHORT).show()
    }

    fun assignAutoSchedule(scopeIdx: Int, anchor: LocalDate) {
        val activePool = (0..3)
            .map { idx -> idx to (staffNames[idx]?.trim() ?: "") }
            .filter { (_, name) ->
                name.isNotEmpty() && !name.matches(Regex("^(员工|Staff|Staf)\\s*[1-9]\\d*$", RegexOption.IGNORE_CASE))
            }
        val candidates = if (activePool.isNotEmpty()) {
            activePool
        } else {
            listOf(
                0 to (staffNames[0]?.trim().takeUnless { it.isNullOrEmpty() } ?: "Staff 0"),
                1 to (staffNames[1]?.trim().takeUnless { it.isNullOrEmpty() } ?: "Staff 1")
            )
        }

        val targetDates: List<LocalDate> = when (scopeIdx) {
            0 -> listOf(anchor)
            2 -> {
                val ym = YearMonth.from(anchor)
                (1..ym.lengthOfMonth()).map { day -> ym.atDay(day) }
            }
            else -> {
                val monday = anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                (0..6).map { offset -> monday.plusDays(offset.toLong()) }
            }
        }

        val staffCount = candidates.size

        targetDates.forEachIndexed { dIdx, d ->
            val dowOffset = (d.dayOfWeek.value - 1).coerceIn(0, 6)
            val weekSeed = ((d.toEpochDay() / 7L) % 7L).toInt().coerceIn(0, 6)

            val dayAssignments = mutableListOf<Pair<Int, String>>()
            candidates.forEachIndexed { cIdx, (staffIdx, _) ->
                val configuredOff = if (offSelectionMode == 1) {
                    fixedOffDays[staffIdx] ?: -1
                } else {
                    customOffDays[staffIdx] ?: ((cIdx * 2 + weekSeed) % 7)
                }

                val isOff = (configuredOff in 0..6 && dowOffset == configuredOff) ||
                    (configuredOff !in 0..6 && (cIdx + dIdx + weekSeed) % 7 == 0)

                val code = if (isOff) {
                    "offday"
                } else if (staffCount <= 2) {
                    if ((cIdx + dIdx) % 2 == 0) "早班" else "晚班"
                } else {
                    val slot = (cIdx + dIdx + weekSeed) % 3
                    if (slot == 0) "早班" else "晚班"
                }
                dayAssignments.add(staffIdx to code)
            }

            if (staffCount == 2) {
                val firstOff = dayAssignments[0].second == "offday"
                val secondOff = dayAssignments[1].second == "offday"
                if (firstOff && !secondOff) {
                    dayAssignments[1] = dayAssignments[1].first to "full day"
                } else if (secondOff && !firstOff) {
                    dayAssignments[0] = dayAssignments[0].first to "full day"
                } else if (dayAssignments[0].second == dayAssignments[1].second) {
                    dayAssignments[1] = dayAssignments[1].first to if (dayAssignments[0].second == "早班") "晚班" else "早班"
                }
            }

            dayAssignments.forEach { (staffIdx, code) ->
                shifts["${staffIdx}_$d"] = code
            }
        }
        saveStoreSpaceData(currentStore.id)

        val scopeName = when (scopeIdx) {
            0 -> ui.scopeDay
            2 -> ui.scopeMonth
            else -> ui.scopeWeek
        }
        rosterHint = "${ui.autoScheduleLabel} · $scopeName"
        Toast.makeText(context, rosterHint, Toast.LENGTH_SHORT).show()
    }

    val colorScheme = remember(isDark, palette) {
        if (isDark) {
            darkColorScheme(
                primary = palette.accent,
                background = palette.pageBg,
                surface = palette.pageBg,
                onPrimary = Color.White,
                onBackground = palette.text,
                onSurface = palette.text
            )
        } else {
            lightColorScheme(
                primary = palette.accent,
                background = palette.pageBg,
                surface = palette.pageBg,
                onPrimary = Color.White,
                onBackground = palette.text,
                onSurface = palette.text
            )
        }
    }

    val monthMeta = remember(currentMonth) {
        val daysInMonth = currentMonth.lengthOfMonth()
        val firstDayOffset = (currentMonth.atDay(1).dayOfWeek.value - 1).coerceIn(0, 6)
        val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7
        Triple(daysInMonth, firstDayOffset, totalCells)
    }

    val shiftsSnapshot = shifts.toMap()
    val namesSnapshot = staffNames.toMap()

    val weekSummaries = remember(selectedDate, namesSnapshot, shiftsSnapshot) {
        buildWeekRosterSummaries(selectedDate, namesSnapshot, shiftsSnapshot)
    }

    val monthlyStats = remember(currentMonth, namesSnapshot, shiftsSnapshot) {
        (0..3).map { idx ->
            val name = namesSnapshot[idx]?.ifBlank { "Staff $idx" } ?: "Staff $idx"
            var workDays = 0
            var offOrLeaveDays = 0
            for (d in 1..currentMonth.lengthOfMonth()) {
                when (shiftsSnapshot["${idx}_${currentMonth.atDay(d)}"]) {
                    "早班", "晚班", "full day", "FULL", "M", "N", "training" -> workDays++
                    "offday", "OFF", "MC", "AL", "UL", "annual leave", "unpaid leave" -> offOrLeaveDays++
                }
            }
            Triple(name, workDays, offOrLeaveDays)
        }
    }

    val filteredPhones = remember(phoneStocks.toList(), phoneCatFilter, phoneSearch) {
        val q = phoneSearch.trim()
        phoneStocks.filter { item ->
            val normCat = normalizePhoneCategory(item.category, item.model)
            val matchCat = phoneCatFilter == "ALL" || normCat.equals(phoneCatFilter, ignoreCase = true)
            val matchQ = q.isEmpty() || item.model.contains(q, true) || item.color.contains(q, true)
            matchCat && matchQ
        }
    }

    val filteredAccessories = remember(accessoryStocks.toList(), accSearch) {
        val q = accSearch.trim()
        accessoryStocks.filter { item ->
            q.isEmpty() ||
                item.model.contains(q, true) ||
                item.color.contains(q, true) ||
                item.itemType.contains(q, true)
        }
    }

    val isManager = currentRole == UserRole.MANAGER
    val headerTitle = when (currentTab) {
        0 -> "${currentStore.displayName} · ${ui.tabRoster}"
        1 -> if (stockPageMode == StockPageMode.PHONES) {
            "${currentStore.displayName} · ${ui.phonePageTab}"
        } else {
            "${currentStore.displayName} · ${ui.accPageTab}"
        }
        else -> "${currentStore.displayName} · ${ui.tabSettings}"
    }

    MaterialTheme(colorScheme = colorScheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = if (customBgBitmap != null) Color.Transparent else palette.pageBg
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .background(if (customBgBitmap != null) Color.Transparent else palette.pageBg)
            ) {
                val screenWPx = with(LocalDensity.current) { maxWidth.toPx() }
                val screenHPx = with(LocalDensity.current) { maxHeight.toPx() }

                if (customBgBitmap != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black)
                    )
                    Image(
                        bitmap = customBgBitmap.asImageBitmap(),
                        contentDescription = "Custom Background",
                        contentScale = if (bgFitFull) ContentScale.Fit else ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = bgScale
                                scaleY = bgScale
                                translationX = bgOffsetX * (screenWPx * 0.45f)
                                translationY = bgOffsetY * (screenHPx * 0.45f)
                            }
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = bgDimAlpha.coerceIn(0f, 0.85f)))
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { handleTopRightSecretTap() }
                        ) {
                            Text(
                                text = headerTitle,
                                color = if (customBgBitmap != null) Color.White else palette.text,
                                fontSize = (18.5 * fontScale).sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            val lockBadge = if (isManager && lockedManagerStores[currentStore.id] == true) " [已锁定]" else ""
                            Text(
                                text = "${currentRole.label(lang)}$lockBadge · ${if (googleEmail.isNotBlank()) googleEmail else "Guest"}",
                                color = palette.accent,
                                fontSize = (11 * fontScale).sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.pointerInput(Unit) {
                                detectTapGestures(
                                    onTap = {
                                        handleTopRightSecretTap()
                                        showLoginDialog = true
                                    }
                                )
                            }
                        ) {
                            GlassActionButton(
                                text = ui.switchAccountBtn,
                                palette = palette,
                                glassOpacity = glassOpacity,
                                fontScale = fontScale,
                                sheenStrength = dropletStrength,
                                compact = true
                            ) {
                                handleTopRightSecretTap()
                                showLoginDialog = true
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = {
                            val dir = if (targetState > initialState) 1 else -1
                            (slideInHorizontally(
                                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
                            ) { fullWidth -> dir * (fullWidth / 14) } + fadeIn(
                                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
                            )).togetherWith(
                                slideOutHorizontally(
                                    animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing)
                                ) { fullWidth -> -dir * (fullWidth / 18) } + fadeOut(
                                    animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
                                )
                            )
                        },
                        label = "tabSmoothTransition",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) { targetTab ->
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(
                                start = 14.dp,
                                end = 14.dp,
                                top = 2.dp,
                                bottom = 96.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (targetTab == 0) {
                                item(key = "roster_calendar") {
                                    val (daysInMonth, firstDayOffset, totalCells) = monthMeta
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${currentMonth.year} / ${currentMonth.monthValue}",
                                                    color = palette.text,
                                                    fontSize = (16 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    GlassActionButton(ui.prevMonth, palette, glassOpacity, fontScale, dropletStrength, compact = true) {
                                                        currentMonth = currentMonth.minusMonths(1)
                                                    }
                                                    GlassActionButton(ui.nextMonth, palette, glassOpacity, fontScale, dropletStrength, compact = true) {
                                                        currentMonth = currentMonth.plusMonths(1)
                                                    }
                                                }
                                            }

                                            val staffLabels = (0..3).map { idx ->
                                                staffNames[idx]?.takeIf { it.isNotBlank() } ?: "Staff $idx"
                                            }
                                            SlidingDropletSelectorRow(
                                                items = staffLabels,
                                                selectedIndex = activeStaff,
                                                onSelect = { activeStaff = it },
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                dropletStrength = dropletStrength,
                                                heightDp = 36
                                            )

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                WEEK_SHORT_NAMES.forEach { wkName ->
                                                    Box(
                                                        modifier = Modifier.weight(1f),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = wkName,
                                                            color = palette.muted,
                                                            fontSize = (11 * fontScale).sp,
                                                            fontWeight = FontWeight.SemiBold,
                                                            maxLines = 1,
                                                            softWrap = false
                                                        )
                                                    }
                                                }
                                            }

                                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                                for (week in 0 until (totalCells / 7)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                    ) {
                                                        for (dow in 0..6) {
                                                            val cellIdx = week * 7 + dow
                                                            val dayNum = cellIdx - firstDayOffset + 1
                                                            if (dayNum in 1..daysInMonth) {
                                                                val date = currentMonth.atDay(dayNum)
                                                                val code = shifts["${activeStaff}_$date"] ?: ""
                                                                val isPicked = date == selectedDate
                                                                val (badgeBg, badgeFg, badgeText) = shiftBadgeStyle(code)
                                                                Box(
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .height(44.dp)
                                                                        .clip(RoundedCornerShape(10.dp))
                                                                        .background(
                                                                            if (isPicked) palette.accent.copy(alpha = 0.28f)
                                                                            else if (palette.isDark) Color(0xFF1C1C20) else Color(0xFFF3F4F6)
                                                                        )
                                                                        .border(
                                                                            1.dp,
                                                                            if (isPicked) palette.accent else Color.White.copy(alpha = 0.10f),
                                                                            RoundedCornerShape(10.dp)
                                                                        )
                                                                        .tapPressFeedback { selectedDate = date },
                                                                    contentAlignment = Alignment.Center
                                                                ) {
                                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                                        Text(
                                                                            text = "$dayNum",
                                                                            color = palette.text,
                                                                            fontSize = (12 * fontScale).sp,
                                                                            fontWeight = FontWeight.Bold
                                                                        )
                                                                        if (code.isNotEmpty()) {
                                                                            Box(
                                                                                modifier = Modifier
                                                                                    .clip(RoundedCornerShape(5.dp))
                                                                                    .background(badgeBg)
                                                                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                                                                            ) {
                                                                                Text(
                                                                                    text = badgeText,
                                                                                    color = badgeFg,
                                                                                    fontSize = (8.5 * fontScale).sp,
                                                                                    fontWeight = FontWeight.Bold,
                                                                                    maxLines = 1
                                                                                )
                                                                            }
                                                                        }
                                                                    }
                                                                }
                                                            } else {
                                                                Spacer(modifier = Modifier.weight(1f).height(44.dp))
                                                            }
                                                        }
                                                    }
                                                }
                                            }

                                            val curShift = shifts["${activeStaff}_$selectedDate"] ?: ui.unassigned
                                            Text(
                                                text = String.format(ui.selectedDateFmt, selectedDate.toString(), curShift),
                                                color = palette.muted,
                                                fontSize = (12 * fontScale).sp
                                            )

                                            if (isManager) {
                                                val mainShiftOptions = listOf(
                                                    "full day" to ui.shiftFull,
                                                    "早班" to ui.shiftMorning,
                                                    "晚班" to ui.shiftNight,
                                                    "offday" to ui.shiftOff
                                                )
                                                val mainSelectedIdx = mainShiftOptions.indexOfFirst { it.first == curShift }
                                                SlidingDropletSelectorRow(
                                                    items = mainShiftOptions.map { it.second },
                                                    selectedIndex = mainSelectedIdx,
                                                    onSelect = { idx -> setShift(mainShiftOptions[idx].first) },
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    dropletStrength = dropletStrength,
                                                    heightDp = 34
                                                )

                                                val leaveOptions = listOf(
                                                    "MC" to ui.shiftMc,
                                                    "AL" to ui.shiftAl,
                                                    "UL" to ui.shiftUl
                                                )
                                                val leaveSelectedIdx = leaveOptions.indexOfFirst { it.first == curShift }
                                                SlidingDropletSelectorRow(
                                                    items = leaveOptions.map { it.second },
                                                    selectedIndex = leaveSelectedIdx,
                                                    onSelect = { idx -> setShift(leaveOptions[idx].first) },
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    dropletStrength = dropletStrength,
                                                    heightDp = 34
                                                )

                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(if (palette.isDark) Color(0xFF19191D) else Color(0xFFF9FAFB))
                                                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                                                        .padding(10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        SlidingDropletSelectorRow(
                                                            items = listOf(ui.scopeDay, ui.scopeWeek, ui.scopeMonth),
                                                            selectedIndex = autoScheduleScope,
                                                            onSelect = { autoScheduleScope = it },
                                                            palette = palette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            dropletStrength = dropletStrength,
                                                            heightDp = 34,
                                                            modifier = Modifier.weight(1.15f)
                                                        )
                                                        GlassActionButton(
                                                            text = ui.autoScheduleLabel,
                                                            palette = palette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            sheenStrength = dropletStrength,
                                                            emphasized = true,
                                                            compact = true,
                                                            modifier = Modifier.weight(1f)
                                                        ) { assignAutoSchedule(autoScheduleScope, selectedDate) }
                                                    }

                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        GlassActionButton(
                                                            text = ui.offModeVaried,
                                                            palette = palette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            sheenStrength = dropletStrength,
                                                            emphasized = offSelectionMode == 0,
                                                            compact = true,
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            offSelectionMode = 0
                                                            showOffPickerDialog = true
                                                        }
                                                        GlassActionButton(
                                                            text = ui.offModeFixed,
                                                            palette = palette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            sheenStrength = dropletStrength,
                                                            emphasized = offSelectionMode == 1,
                                                            compact = true,
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            offSelectionMode = 1
                                                            showOffPickerDialog = true
                                                        }
                                                    }
                                                }

                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(if (palette.isDark) Color(0xFF19191D) else Color(0xFFF9FAFB))
                                                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                                                        .padding(10.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    SlidingDropletSelectorRow(
                                                        items = listOf(ui.scopeDay, ui.scopeWeek, ui.scopeMonth),
                                                        selectedIndex = clearScope,
                                                        onSelect = { clearScope = it },
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        dropletStrength = dropletStrength,
                                                        heightDp = 34,
                                                        modifier = Modifier.weight(1.15f)
                                                    )
                                                    GlassActionButton(
                                                        text = ui.clearLabel,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) { clearShiftsByScope(clearScope, selectedDate) }
                                                }
                                            } else {
                                                Text(
                                                    text = ui.staffReadOnlyHint,
                                                    color = palette.muted,
                                                    fontSize = (11.5 * fontScale).sp
                                                )
                                            }
                                        }
                                    }
                                }

                                item(key = "roster_week_summary") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = ui.weekOverviewTitle,
                                                    color = palette.text,
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    GlassActionButton(
                                                        text = ui.copyWeekBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true
                                                    ) {
                                                        val txt = formatWeekRosterText(currentStore.displayName, weekSummaries)
                                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                        cm.setPrimaryClip(ClipData.newPlainText(currentStore.displayName, txt))
                                                        rosterHint = txt.lines().firstOrNull() ?: ui.copyWeekBtn
                                                        Toast.makeText(context, ui.copyWeekBtn, Toast.LENGTH_SHORT).show()
                                                    }
                                                    GlassActionButton(
                                                        text = ui.makeScheduleImgBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        emphasized = true,
                                                        compact = true
                                                    ) {
                                                        Thread {
                                                            try {
                                                                val uri = createRosterBitmapAndGetUri(context, currentStore.displayName, weekSummaries)
                                                                Handler(Looper.getMainLooper()).post {
                                                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                                        type = "image/png"
                                                                        putExtra(Intent.EXTRA_STREAM, uri)
                                                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                                    }
                                                                    context.startActivity(Intent.createChooser(shareIntent, ui.makeScheduleImgBtn))
                                                                }
                                                            } catch (_: Exception) {
                                                                Handler(Looper.getMainLooper()).post {
                                                                    Toast.makeText(context, "PNG", Toast.LENGTH_SHORT).show()
                                                                }
                                                            }
                                                        }.start()
                                                    }
                                                }
                                            }

                                            if (rosterHint.isNotBlank()) {
                                                Text(
                                                    text = rosterHint,
                                                    color = palette.muted,
                                                    fontSize = (11.5 * fontScale).sp
                                                )
                                            }

                                            weekSummaries.forEach { day ->
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(if (palette.isDark) Color(0xFF19191D) else Color(0xFFF9FAFB))
                                                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                                                        .padding(10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "${day.shortDay} (${day.shortDate})",
                                                            color = palette.accent,
                                                            fontSize = (12.5 * fontScale).sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        if (isManager) {
                                                            GlassActionButton(
                                                                text = ui.modifyScheduleBtn,
                                                                palette = palette,
                                                                glassOpacity = glassOpacity,
                                                                fontScale = fontScale,
                                                                sheenStrength = dropletStrength,
                                                                compact = true
                                                            ) {
                                                                editingSummary = day
                                                            }
                                                        }
                                                    }
                                                    Text(
                                                        text = "${ui.fullDayLabel}: ${if (day.fullDay.isEmpty()) "-" else day.fullDay.joinToString(", ")} | ${ui.morningLabel}: ${if (day.morning.isEmpty()) "-" else day.morning.joinToString(", ")} | ${ui.nightLabel}: ${if (day.night.isEmpty()) "-" else day.night.joinToString(", ")}",
                                                        color = palette.text,
                                                        fontSize = (11.5 * fontScale).sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                item(key = "roster_month_stats") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = String.format(ui.monthStatsTitle, currentMonth.toString()),
                                                fontSize = (15 * fontScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.text
                                            )
                                            for (row in 0..1) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                    for (col in 0..1) {
                                                        val (name, workDays, offDays) = monthlyStats[row * 2 + col]
                                                        Column(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .clip(RoundedCornerShape(14.dp))
                                                                .background(if (palette.isDark) Color(0xFF19191D) else Color(0xFFF9FAFB))
                                                                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                                                                .padding(10.dp),
                                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Text(
                                                                text = name,
                                                                fontSize = (13.5 * fontScale).sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = palette.text
                                                            )
                                                            Text(
                                                                text = String.format(ui.monthWorkOffFmt, workDays, offDays),
                                                                fontSize = (12 * fontScale).sp,
                                                                color = palette.muted
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } else if (targetTab == 1) {
                                item(key = "stock_mode_switcher") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        SlidingDropletSelectorRow(
                                            items = listOf(ui.phonePageTab, ui.accPageTab),
                                            selectedIndex = if (stockPageMode == StockPageMode.PHONES) 0 else 1,
                                            onSelect = { idx ->
                                                stockPageMode = if (idx == 0) StockPageMode.PHONES else StockPageMode.ACCESSORIES
                                            },
                                            palette = palette,
                                            glassOpacity = glassOpacity,
                                            fontScale = fontScale,
                                            dropletStrength = dropletStrength,
                                            heightDp = 38
                                        )
                                    }
                                }

                                if (stockPageMode == StockPageMode.PHONES) {
                                    if (isManager) {
                                        item(key = "phone_add_card") {
                                            GlassCard(palette, glassOpacity, dropletStrength) {
                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Text(
                                                        text = ui.addPhoneHeader,
                                                        fontSize = (15 * fontScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = palette.text
                                                    )
                                                    val phoneCatOptions = listOf(
                                                        "X" to ui.catX,
                                                        "V" to ui.catV,
                                                        "Y" to ui.catY,
                                                        "iQOO" to ui.catIqoo
                                                    )
                                                    val catIdx = phoneCatOptions.indexOfFirst { it.first == newPhoneCat }.coerceAtLeast(0)
                                                    SlidingDropletSelectorRow(
                                                        items = phoneCatOptions.map { it.second },
                                                        selectedIndex = catIdx,
                                                        onSelect = { idx -> newPhoneCat = phoneCatOptions[idx].first },
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = (fontScale * 0.88f).coerceAtLeast(0.78f),
                                                        dropletStrength = dropletStrength,
                                                        heightDp = 34
                                                    )
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Box(modifier = Modifier.weight(1.25f)) {
                                                            LiquidInput(
                                                                value = newPhoneModel,
                                                                onValueChange = {
                                                                    newPhoneModel = it
                                                                    if (it.isNotBlank()) {
                                                                        newPhoneCat = normalizePhoneCategory("", it)
                                                                    }
                                                                },
                                                                placeholder = ui.newPhoneModelPlaceholder,
                                                                palette = palette,
                                                                fontScale = fontScale
                                                            )
                                                        }
                                                        Box(modifier = Modifier.weight(0.85f)) {
                                                            LiquidInput(
                                                                value = newPhoneColor,
                                                                onValueChange = { newPhoneColor = it },
                                                                placeholder = ui.newColorPlaceholder,
                                                                palette = palette,
                                                                fontScale = fontScale
                                                            )
                                                        }
                                                        GlassActionButton(ui.addBtn, palette, glassOpacity, fontScale, dropletStrength, emphasized = true) {
                                                            if (newPhoneModel.isNotBlank()) {
                                                                val finalCat = normalizePhoneCategory(newPhoneCat, newPhoneModel)
                                                                phoneStocks.add(
                                                                    0,
                                                                    StoreStockItem(
                                                                        id = "p_${System.currentTimeMillis()}",
                                                                        model = newPhoneModel.trim(),
                                                                        color = newPhoneColor.trim().ifEmpty { "Standard" },
                                                                        category = finalCat,
                                                                        stock = 1,
                                                                        sold = 0
                                                                    )
                                                                )
                                                                newPhoneModel = ""
                                                                newPhoneColor = ""
                                                                triggerSyncPush()
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item(key = "phone_filter_card") {
                                        GlassCard(palette, glassOpacity, dropletStrength) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = String.format(ui.phoneStockHeaderFmt, filteredPhones.size),
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.text
                                                )
                                                val filterOptions = listOf(
                                                    "ALL" to ui.catAll,
                                                    "X" to ui.catX,
                                                    "V" to ui.catV,
                                                    "Y" to ui.catY,
                                                    "iQOO" to ui.catIqoo
                                                )
                                                val filterIdx = filterOptions.indexOfFirst { it.first == phoneCatFilter }.coerceAtLeast(0)
                                                SlidingDropletSelectorRow(
                                                    items = filterOptions.map { it.second },
                                                    selectedIndex = filterIdx,
                                                    onSelect = { idx -> phoneCatFilter = filterOptions[idx].first },
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = (fontScale * 0.85f).coerceAtLeast(0.75f),
                                                    dropletStrength = dropletStrength,
                                                    heightDp = 34
                                                )
                                                LiquidInput(
                                                    value = phoneSearch,
                                                    onValueChange = { phoneSearch = it },
                                                    placeholder = ui.searchPlaceholder,
                                                    palette = palette,
                                                    fontScale = fontScale
                                                )
                                            }
                                        }
                                    }

                                    items(filteredPhones, key = { it.id }) { item ->
                                        GlassCard(palette, glassOpacity, dropletStrength) {
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = item.model,
                                                            fontSize = (15.5 * fontScale).sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = palette.text
                                                        )
                                                        Text(
                                                            text = "${item.color} · ${normalizePhoneCategory(item.category, item.model)}",
                                                            fontSize = (12 * fontScale).sp,
                                                            color = palette.muted
                                                        )
                                                    }
                                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(14.dp))
                                                                .background(palette.accent.copy(alpha = 0.16f))
                                                                .border(1.dp, palette.accent.copy(alpha = 0.38f), RoundedCornerShape(14.dp))
                                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                                        ) {
                                                            Text(ui.stockLabel, fontSize = (10 * fontScale).sp, fontWeight = FontWeight.SemiBold, color = palette.accent)
                                                            Text("${item.stock}", fontSize = (20 * fontScale).sp, fontWeight = FontWeight.ExtraBold, color = palette.text)
                                                        }
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(14.dp))
                                                                .background(palette.inputBg)
                                                                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                        ) {
                                                            Text(ui.soldLabel, fontSize = (10 * fontScale).sp, fontWeight = FontWeight.Medium, color = palette.muted)
                                                            Text("${item.sold}", fontSize = (16 * fontScale).sp, fontWeight = FontWeight.Bold, color = palette.accent)
                                                        }
                                                    }
                                                }

                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                                    fun updatePhone(updated: StoreStockItem) {
                                                        val idx = phoneStocks.indexOfFirst { it.id == item.id }
                                                        if (idx >= 0) {
                                                            phoneStocks[idx] = updated
                                                            triggerSyncPush()
                                                        }
                                                    }
                                                    GlassActionButton(
                                                        text = ui.returnBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        updatePhone(item.copy(stock = (item.stock - 1).coerceAtLeast(0)))
                                                    }
                                                    GlassActionButton(
                                                        text = ui.plusOneBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        emphasized = true,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        updatePhone(item.copy(stock = item.stock + 1))
                                                    }
                                                    GlassActionButton(
                                                        text = ui.minusOneBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        if (item.stock > 0) {
                                                            updatePhone(
                                                                item.copy(
                                                                    stock = item.stock - 1,
                                                                    sold = item.sold + 1
                                                                )
                                                            )
                                                        }
                                                    }
                                                    if (isManager) {
                                                        GlassActionButton(
                                                            text = ui.deleteBtn,
                                                            palette = palette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            sheenStrength = dropletStrength,
                                                            compact = true,
                                                            modifier = Modifier.weight(0.85f)
                                                        ) {
                                                            deleteStockItem(item, isAccessory = false)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    if (isManager) {
                                        item(key = "acc_add_card") {
                                            GlassCard(palette, glassOpacity, dropletStrength) {
                                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Text(
                                                        text = ui.addAccHeader,
                                                        fontSize = (15 * fontScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = palette.text
                                                    )
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Box(modifier = Modifier.weight(1.2f)) {
                                                            LiquidInput(
                                                                value = newAccModel,
                                                                onValueChange = { newAccModel = it },
                                                                placeholder = ui.newAccModelPlaceholder,
                                                                palette = palette,
                                                                fontScale = fontScale
                                                            )
                                                        }
                                                        Box(modifier = Modifier.weight(0.8f)) {
                                                            LiquidInput(
                                                                value = newAccColor,
                                                                onValueChange = { newAccColor = it },
                                                                placeholder = ui.newColorPlaceholder,
                                                                palette = palette,
                                                                fontScale = fontScale
                                                            )
                                                        }
                                                        Box(modifier = Modifier.weight(0.8f)) {
                                                            LiquidInput(
                                                                value = newAccType,
                                                                onValueChange = { newAccType = it },
                                                                placeholder = ui.newItemTypePlaceholder,
                                                                palette = palette,
                                                                fontScale = fontScale
                                                            )
                                                        }
                                                        GlassActionButton(ui.addBtn, palette, glassOpacity, fontScale, dropletStrength, emphasized = true) {
                                                            if (newAccModel.isNotBlank()) {
                                                                accessoryStocks.add(
                                                                    0,
                                                                    StoreStockItem(
                                                                        id = "a_${System.currentTimeMillis()}",
                                                                        model = newAccModel.trim(),
                                                                        color = newAccColor.trim().ifEmpty { "Standard" },
                                                                        category = "Accessory",
                                                                        stock = 1,
                                                                        sold = 0,
                                                                        itemType = newAccType.trim().ifEmpty { "ACCESSORY" }
                                                                    )
                                                                )
                                                                newAccModel = ""
                                                                newAccColor = ""
                                                                triggerSyncPush()
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    item(key = "acc_filter_card") {
                                        GlassCard(palette, glassOpacity, dropletStrength) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = String.format(ui.accStockHeaderFmt, filteredAccessories.size),
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.text
                                                )
                                                LiquidInput(
                                                    value = accSearch,
                                                    onValueChange = { accSearch = it },
                                                    placeholder = ui.searchPlaceholder,
                                                    palette = palette,
                                                    fontScale = fontScale
                                                )
                                            }
                                        }
                                    }

                                    items(filteredAccessories, key = { it.id }) { item ->
                                        GlassCard(palette, glassOpacity, dropletStrength) {
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = item.model,
                                                            fontSize = (15.5 * fontScale).sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = palette.text
                                                        )
                                                        Text(
                                                            text = "${item.color} · ${item.itemType}",
                                                            fontSize = (12 * fontScale).sp,
                                                            color = palette.muted
                                                        )
                                                    }
                                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(14.dp))
                                                                .background(palette.accent.copy(alpha = 0.16f))
                                                                .border(1.dp, palette.accent.copy(alpha = 0.38f), RoundedCornerShape(14.dp))
                                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                                        ) {
                                                            Text(ui.stockLabel, fontSize = (10 * fontScale).sp, fontWeight = FontWeight.SemiBold, color = palette.accent)
                                                            Text("${item.stock}", fontSize = (20 * fontScale).sp, fontWeight = FontWeight.ExtraBold, color = palette.text)
                                                        }
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(14.dp))
                                                                .background(palette.inputBg)
                                                                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                        ) {
                                                            Text(ui.soldLabel, fontSize = (10 * fontScale).sp, fontWeight = FontWeight.Medium, color = palette.muted)
                                                            Text("${item.sold}", fontSize = (16 * fontScale).sp, fontWeight = FontWeight.Bold, color = palette.accent)
                                                        }
                                                    }
                                                }

                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                                                    fun updateAcc(updated: StoreStockItem) {
                                                        val idx = accessoryStocks.indexOfFirst { it.id == item.id }
                                                        if (idx >= 0) {
                                                            accessoryStocks[idx] = updated
                                                            triggerSyncPush()
                                                        }
                                                    }
                                                    GlassActionButton(
                                                        text = ui.returnBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        updateAcc(item.copy(stock = (item.stock - 1).coerceAtLeast(0)))
                                                    }
                                                    GlassActionButton(
                                                        text = ui.plusOneBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        emphasized = true,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        updateAcc(item.copy(stock = item.stock + 1))
                                                    }
                                                    GlassActionButton(
                                                        text = ui.minusOneBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        if (item.stock > 0) {
                                                            updateAcc(
                                                                item.copy(
                                                                    stock = item.stock - 1,
                                                                    sold = item.sold + 1
                                                                )
                                                            )
                                                        }
                                                    }
                                                    if (isManager) {
                                                        GlassActionButton(
                                                            text = ui.deleteBtn,
                                                            palette = palette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = fontScale,
                                                            sheenStrength = dropletStrength,
                                                            compact = true,
                                                            modifier = Modifier.weight(0.85f)
                                                        ) {
                                                            deleteStockItem(item, isAccessory = true)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                item(key = "settings_account_card") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = ui.googleLoginTitle,
                                                fontSize = (15 * fontScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.text
                                            )
                                            Text(
                                                text = "${currentStore.displayName} · ${currentRole.label(lang)}",
                                                fontSize = (12.5 * fontScale).sp,
                                                color = palette.accent,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            if (googleEmail.isNotBlank()) {
                                                Text(
                                                    text = "$googleDisplayName ($googleEmail)",
                                                    fontSize = (12 * fontScale).sp,
                                                    color = palette.muted
                                                )
                                            }
                                            Spacer(Modifier.height(2.dp))
                                            GlassActionButton(
                                                text = ui.switchAccountBtn,
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                emphasized = true,
                                                compact = true,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                showLoginDialog = true
                                            }
                                        }
                                    }
                                }

                                item(key = "settings_theme_lang_card") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = ui.themeModeTitle,
                                                fontSize = (15 * fontScale).sp,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.text
                                            )
                                            SlidingDropletSelectorRow(
                                                items = listOf(ui.lightBtn, ui.darkBtn),
                                                selectedIndex = if (isDark) 1 else 0,
                                                onSelect = { idx ->
                                                    isDark = idx == 1
                                                    persistAll(pushCloud = false)
                                                },
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                dropletStrength = dropletStrength,
                                                heightDp = 36
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                GlassActionButton(
                                                    text = if (customBgBitmap != null) "更换背景照片" else "选择背景照片",
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = (fontScale * 0.9f).coerceAtLeast(0.8f),
                                                    sheenStrength = dropletStrength,
                                                    emphasized = true,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    bgPhotoPicker.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                }
                                                GlassActionButton(
                                                    text = "恢复纯黑背景",
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = (fontScale * 0.9f).coerceAtLeast(0.8f),
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    customBgPath = ""
                                                    bgScale = 1.0f
                                                    bgOffsetX = 0f
                                                    bgOffsetY = 0f
                                                    bgDimAlpha = 0.25f
                                                    bgFitFull = true
                                                    isDark = true
                                                    try {
                                                        File(context.filesDir, "custom_bg_photo.jpg").delete()
                                                    } catch (_: Exception) {
                                                    }
                                                    persistAll(pushCloud = false)
                                                    Toast.makeText(context, "已恢复纯黑背景", Toast.LENGTH_SHORT).show()
                                                }
                                            }

                                            if (customBgBitmap != null) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(if (palette.isDark) Color(0xFF19191D) else Color(0xFFF9FAFB))
                                                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                                                        .padding(10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    SlidingDropletSelectorRow(
                                                        items = listOf("完整显示(不裁剪)", "铺满屏幕"),
                                                        selectedIndex = if (bgFitFull) 0 else 1,
                                                        onSelect = { idx ->
                                                            bgFitFull = (idx == 0)
                                                            bgScale = 1.0f
                                                            bgOffsetX = 0f
                                                            bgOffsetY = 0f
                                                            persistAll(pushCloud = false)
                                                        },
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = (fontScale * 0.88f).coerceAtLeast(0.78f),
                                                        dropletStrength = dropletStrength,
                                                        heightDp = 34
                                                    )

                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Text(
                                                            text = "壁纸缩放: ${(bgScale * 100).roundToInt()}%",
                                                            fontSize = (12 * fontScale).sp,
                                                            color = palette.text,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                        GlassActionButton(
                                                            text = "重置位置",
                                                            palette = palette,
                                                            glassOpacity = glassOpacity,
                                                            fontScale = (fontScale * 0.85f).coerceAtLeast(0.78f),
                                                            sheenStrength = dropletStrength,
                                                            compact = true
                                                        ) {
                                                            bgScale = 1.0f
                                                            bgOffsetX = 0f
                                                            bgOffsetY = 0f
                                                            bgDimAlpha = 0.25f
                                                            persistAll(pushCloud = false)
                                                        }
                                                    }
                                                    Slider(
                                                        value = bgScale,
                                                        onValueChange = { bgScale = it },
                                                        onValueChangeFinished = { persistAll(pushCloud = false) },
                                                        valueRange = 0.5f..2.2f
                                                    )

                                                    Text(
                                                        text = "左右位置: ${(bgOffsetX * 100).roundToInt()}%",
                                                        fontSize = (12 * fontScale).sp,
                                                        color = palette.text
                                                    )
                                                    Slider(
                                                        value = bgOffsetX,
                                                        onValueChange = { bgOffsetX = it },
                                                        onValueChangeFinished = { persistAll(pushCloud = false) },
                                                        valueRange = -1f..1f
                                                    )

                                                    Text(
                                                        text = "上下位置: ${(bgOffsetY * 100).roundToInt()}%",
                                                        fontSize = (12 * fontScale).sp,
                                                        color = palette.text
                                                    )
                                                    Slider(
                                                        value = bgOffsetY,
                                                        onValueChange = { bgOffsetY = it },
                                                        onValueChangeFinished = { persistAll(pushCloud = false) },
                                                        valueRange = -1f..1f
                                                    )

                                                    Text(
                                                        text = "壁纸遮暗: ${(bgDimAlpha * 100).roundToInt()}%",
                                                        fontSize = (12 * fontScale).sp,
                                                        color = palette.text
                                                    )
                                                    Slider(
                                                        value = bgDimAlpha,
                                                        onValueChange = { bgDimAlpha = it },
                                                        onValueChangeFinished = { persistAll(pushCloud = false) },
                                                        valueRange = 0f..0.85f
                                                    )
                                                }
                                            }

                                            val langOptions = listOf("zh" to "简体中文", "en" to "English", "ms" to "Bahasa Melayu")
                                            val langIdx = langOptions.indexOfFirst { it.first == lang }.coerceAtLeast(0)
                                            SlidingDropletSelectorRow(
                                                items = langOptions.map { it.second },
                                                selectedIndex = langIdx,
                                                onSelect = { idx ->
                                                    val code = langOptions[idx].first
                                                    lang = code
                                                    updateStatusText = String.format(getUiStrings(code).latestVersionFmt, LOCAL_VERSION_NAME)
                                                    persistAll(pushCloud = false)
                                                },
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                dropletStrength = dropletStrength,
                                                heightDp = 36
                                            )
                                            GlassActionButton(
                                                text = ui.openAdjustBtn,
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = fontScale,
                                                sheenStrength = dropletStrength,
                                                compact = true,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                showAdjustDialog = true
                                            }
                                        }
                                    }
                                }

                                if (isManager) {
                                    item(key = "settings_staff_card") {
                                        GlassCard(palette, glassOpacity, dropletStrength) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = "${currentStore.displayName} · ${ui.staffTitle}",
                                                    fontSize = (15 * fontScale).sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = palette.text
                                                )
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    (0..3).forEach { idx ->
                                                        Box(modifier = Modifier.weight(1f)) {
                                                            LiquidInput(
                                                                value = staffNames[idx] ?: "",
                                                                onValueChange = { staffNames[idx] = it },
                                                                placeholder = "Staff $idx",
                                                                palette = palette,
                                                                fontScale = fontScale
                                                            )
                                                        }
                                                    }
                                                }
                                                GlassActionButton(
                                                    text = ui.saveStaff,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    emphasized = true,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    persistAll(pushCloud = false)
                                                    Toast.makeText(context, ui.saveStaff, Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        }
                                    }

                                    item(key = "settings_sheet_card") {
                                        GlassCard(palette, glassOpacity, dropletStrength) {
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = ui.sheetSyncTitle,
                                                        fontSize = (15 * fontScale).sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = palette.text
                                                    )
                                                    Switch(
                                                        checked = autoSyncCloud,
                                                        onCheckedChange = {
                                                            autoSyncCloud = it
                                                            persistAll(pushCloud = false)
                                                        }
                                                    )
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Box(modifier = Modifier.weight(1f)) {
                                                        LiquidInput(
                                                            value = sheetUrl,
                                                            onValueChange = { sheetUrl = it },
                                                            placeholder = ui.sheetPlaceholder,
                                                            palette = palette,
                                                            fontScale = fontScale
                                                        )
                                                    }
                                                    GlassActionButton(ui.saveBtn, palette, glassOpacity, fontScale, dropletStrength, emphasized = true) {
                                                        persistAll(pushCloud = false)
                                                        stockSyncMsg = if (sheetUrl.trim().isNotEmpty()) "OK" else "-"
                                                        Toast.makeText(context, ui.saveBtn, Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                    GlassActionButton(
                                                        text = if (isPullingFromSheet) ui.pullingBtn else ui.pullCloudBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) { pullFromSheetNow() }
                                                    GlassActionButton(
                                                        text = ui.pushCloudBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        persistAll(pushCloud = false)
                                                        if (sheetUrl.trim().isEmpty()) {
                                                            Toast.makeText(context, ui.sheetPlaceholder, Toast.LENGTH_SHORT).show()
                                                        } else {
                                                            pushGoogleSheetData(sheetUrl, currentStore, phoneStocks.toList(), accessoryStocks.toList()) { _, msg ->
                                                                stockSyncMsg = msg
                                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                            }
                                                        }
                                                    }
                                                }
                                                if (stockSyncMsg.isNotBlank()) {
                                                    Text(
                                                        text = stockSyncMsg,
                                                        fontSize = (11.5 * fontScale).sp,
                                                        color = palette.muted
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                item(key = "settings_tools_card") {
                                    GlassCard(palette, glassOpacity, dropletStrength) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = updateStatusText,
                                                fontSize = (12 * fontScale).sp,
                                                color = palette.muted
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                GlassActionButton(
                                                    text = if (isDownloadingUpdate) "..." else ui.checkUpdateBtn,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    emphasized = true,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) { triggerCheckUpdate(showToastIfLatest = true) }
                                                GlassActionButton(
                                                    text = ui.releaseNotesBtn,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) { showReleaseNotes = true }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                GlassActionButton(
                                                    text = ui.openLinkQrBtn,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    qrBitmap = null
                                                    showLinkQrDialog = true
                                                }
                                                GlassActionButton(
                                                    text = ui.crashLogTitle,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    lastCrashLog = prefs.getString(KEY_LAST_CRASH, "") ?: ""
                                                    showCrashDialog = true
                                                }
                                            }
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                GlassActionButton(
                                                    text = ui.clearCacheBtn,
                                                    palette = palette,
                                                    glassOpacity = glassOpacity,
                                                    fontScale = fontScale,
                                                    sheenStrength = dropletStrength,
                                                    compact = true,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
                                                    qrBitmap = null
                                                    Toast.makeText(context, ui.clearCacheBtn, Toast.LENGTH_SHORT).show()
                                                }
                                                if (isManager) {
                                                    GlassActionButton(
                                                        text = ui.resetStockBtn,
                                                        palette = palette,
                                                        glassOpacity = glassOpacity,
                                                        fontScale = fontScale,
                                                        sheenStrength = dropletStrength,
                                                        compact = true,
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        phoneStocks.clear()
                                                        phoneStocks.addAll(defaultPhoneStocks())
                                                        accessoryStocks.clear()
                                                        accessoryStocks.addAll(defaultAccessoryStocks())
                                                        triggerSyncPush()
                                                        Toast.makeText(context, ui.resetStockBtn, Toast.LENGTH_SHORT).show()
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        GlassDropletBottomBar(
                            tabs = listOf(ui.tabRoster, ui.tabStock, ui.tabSettings),
                            selectedIndex = currentTab,
                            onSelect = { currentTab = it },
                            palette = palette,
                            glassOpacity = glassOpacity,
                            fontScale = fontScale,
                            dropletStrength = dropletStrength
                        )
                    }
                }

                if (showLoginDialog) {
                    var draftEmail by remember(googleEmail) { mutableStateOf(googleEmail) }
                    var draftName by remember(googleDisplayName) { mutableStateOf(googleDisplayName) }
                    var draftStore by remember(currentStore) { mutableStateOf(currentStore) }
                    var draftRole by remember(currentRole) { mutableStateOf(currentRole) }

                    FrostedGlassModal(
                        title = ui.googleLoginTitle,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.googleSignInBtn,
                        onDismiss = {
                            if (googleLoggedIn) showLoginDialog = false
                        },
                        onConfirm = {
                            applyGoogleSignIn(draftEmail, draftName, draftStore, draftRole)
                        }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = ui.googleLoginDesc,
                                fontSize = (12 * fontScale).sp,
                                color = palette.muted
                            )
                            LiquidInput(
                                value = draftEmail,
                                onValueChange = { draftEmail = it },
                                placeholder = ui.googleEmailPlaceholder,
                                palette = palette,
                                fontScale = fontScale
                            )
                            LiquidInput(
                                value = draftName,
                                onValueChange = { draftName = it },
                                placeholder = ui.googleNamePlaceholder,
                                palette = palette,
                                fontScale = fontScale
                            )
                            Text(
                                text = ui.selectStoreLabel,
                                fontSize = (12.5 * fontScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.text
                            )
                            ALLOWED_STORES.forEach { st ->
                                val selected = draftStore.id == st.id
                                val isLocked = lockedManagerStores[st.id] == true
                                GlassActionButton(
                                    text = if (isLocked) "${st.displayName} [店长已锁定]" else st.displayName,
                                    palette = palette,
                                    glassOpacity = glassOpacity,
                                    fontScale = (fontScale * 0.9f).coerceAtLeast(0.8f),
                                    sheenStrength = dropletStrength,
                                    emphasized = selected,
                                    compact = true,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    draftStore = st
                                }
                            }
                            Text(
                                text = ui.selectRoleLabel,
                                fontSize = (12.5 * fontScale).sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.text
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(UserRole.MANAGER, UserRole.STAFF).forEach { roleItem ->
                                    GlassActionButton(
                                        text = roleItem.label(lang),
                                        palette = palette,
                                        glassOpacity = glassOpacity,
                                        fontScale = fontScale,
                                        sheenStrength = dropletStrength,
                                        emphasized = draftRole == roleItem,
                                        compact = true,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        draftRole = roleItem
                                    }
                                }
                            }
                        }
                    }
                }

                if (showAdminPasswordDialog) {
                    FrostedGlassModal(
                        title = "管理员密码验证",
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = {
                            showAdminPasswordDialog = false
                            adminPasswordInput = ""
                        },
                        onConfirm = {
                            if (adminPasswordInput.trim() == ADMIN_UNLOCK_PASSWORD) {
                                showAdminPasswordDialog = false
                                adminPasswordInput = ""
                                showAdminUnlockPage = true
                            } else {
                                Toast.makeText(context, "密码错误", Toast.LENGTH_SHORT).show()
                            }
                        },
                        dismissText = ui.clearLabel,
                        onDismissAction = {
                            showAdminPasswordDialog = false
                            adminPasswordInput = ""
                        }
                    ) {
                        LiquidInput(
                            value = adminPasswordInput,
                            onValueChange = { adminPasswordInput = it },
                            placeholder = "输入管理员密码",
                            palette = palette,
                            fontScale = fontScale
                        )
                    }
                }

                if (showAdminUnlockPage) {
                    FrostedGlassModal(
                        title = "门店店长锁定管理",
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { showAdminUnlockPage = false }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ALLOWED_STORES.forEach { st ->
                                val isLocked = lockedManagerStores[st.id] == true
                                val lockedEmail = lockedManagerEmails[st.id].orEmpty()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (palette.isDark) Color(0xFF19191D) else Color(0xFFF9FAFB))
                                        .padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = st.displayName,
                                            fontSize = (13 * fontScale).sp,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.text
                                        )
                                        Text(
                                            text = if (isLocked) "已锁定: ${lockedEmail.ifBlank { "Manager" }}" else "未锁定",
                                            fontSize = (11 * fontScale).sp,
                                            color = if (isLocked) palette.accent else palette.muted
                                        )
                                    }
                                    GlassActionButton(
                                        text = if (isLocked) "解锁" else "锁定",
                                        palette = palette,
                                        glassOpacity = glassOpacity,
                                        fontScale = (fontScale * 0.88f).coerceAtLeast(0.78f),
                                        sheenStrength = dropletStrength,
                                        emphasized = isLocked,
                                        compact = true
                                    ) {
                                        if (isLocked) {
                                            setStoreManagerLock(st.id, false, "")
                                            Toast.makeText(context, "${st.displayName} 店长已解锁", Toast.LENGTH_SHORT).show()
                                        } else {
                                            setStoreManagerLock(st.id, true, googleEmail)
                                            Toast.makeText(context, "${st.displayName} 店长已锁定", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showAdjustDialog) {
                    FrostedGlassModal(
                        title = ui.a11yTitle,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { showAdjustDialog = false }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                "${ui.glassOpacityLabel}: ${glassModeLabel(glassOpacity, lang)}",
                                fontSize = 13.sp,
                                color = palette.text,
                                fontWeight = FontWeight.SemiBold
                            )
                            Slider(
                                value = glassOpacity,
                                onValueChange = { glassOpacity = it },
                                onValueChangeFinished = { persistAll() },
                                valueRange = 0f..1f
                            )
                            Text("${ui.dropletScaleLabel}: ${(dropletStrength * 100).toInt()}%", fontSize = 13.sp, color = palette.text)
                            Slider(
                                value = dropletStrength,
                                onValueChange = { dropletStrength = it },
                                onValueChangeFinished = { persistAll() },
                                valueRange = 0.3f..1.5f
                            )
                            Text("${ui.fontScaleLabel}: ${(fontScale * 100).toInt()}%", fontSize = 13.sp, color = palette.text)
                            Slider(
                                value = fontScale,
                                onValueChange = { fontScale = it },
                                onValueChangeFinished = { persistAll() },
                                valueRange = 0.85f..1.25f
                            )
                        }
                    }
                }

                if (showLinkQrDialog) {
                    FrostedGlassModal(
                        title = ui.qrTitle,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { showLinkQrDialog = false }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LiquidInput(
                                value = apkQrUrl,
                                onValueChange = { apkQrUrl = it },
                                placeholder = ui.apkUrlPlaceholder,
                                palette = palette,
                                fontScale = 1f
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                GlassActionButton(
                                    text = ui.genQrBtn,
                                    palette = palette,
                                    glassOpacity = glassOpacity,
                                    fontScale = 1f,
                                    sheenStrength = dropletStrength,
                                    emphasized = true,
                                    compact = true,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    apkQrUrl = sanitizeApkUrl(apkQrUrl)
                                    persistAll(pushCloud = false)
                                    fetchQrBitmap(apkQrUrl) { bmp -> qrBitmap = bmp }
                                }
                                GlassActionButton(
                                    text = ui.directDownloadBtn,
                                    palette = palette,
                                    glassOpacity = glassOpacity,
                                    fontScale = 1f,
                                    sheenStrength = dropletStrength,
                                    compact = true,
                                    modifier = Modifier.weight(1f)
                                ) { openApkDownload(apkQrUrl) }
                            }
                            if (qrBitmap != null) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Color.White)
                                        .padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Image(
                                        bitmap = qrBitmap!!.asImageBitmap(),
                                        contentDescription = "QR",
                                        modifier = Modifier.size(150.dp)
                                    )
                                    Text(
                                        text = apkQrUrl,
                                        fontSize = 10.sp,
                                        color = Color(0xFF0F172A),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                if (showCrashDialog) {
                    FrostedGlassModal(
                        title = ui.crashLogTitle,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.copyLogBtn,
                        onDismiss = { showCrashDialog = false },
                        onConfirm = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText(ui.crashLogTitle, lastCrashLog.ifBlank { "-" }))
                            Toast.makeText(context, ui.copyLogBtn, Toast.LENGTH_SHORT).show()
                        },
                        dismissText = ui.clearLogBtn,
                        onDismissAction = {
                            lastCrashLog = ""
                            prefs.edit().remove(KEY_LAST_CRASH).apply()
                            showCrashDialog = false
                        }
                    ) {
                        Text(
                            text = lastCrashLog.ifBlank { ui.crashLogEmpty },
                            fontSize = 12.sp,
                            color = palette.text
                        )
                    }
                }

                if (showOffPickerDialog && isManager) {
                    val isFixedMode = offSelectionMode == 1
                    FrostedGlassModal(
                        title = if (isFixedMode) ui.offModeFixed else ui.offModeVaried,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { showOffPickerDialog = false }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            (0..3).forEach { sIdx ->
                                val sName = staffNames[sIdx]?.trim().takeUnless { it.isNullOrEmpty() } ?: "Staff $sIdx"
                                val chosenIdx = if (isFixedMode) {
                                    fixedOffDays[sIdx] ?: -1
                                } else {
                                    customOffDays[sIdx] ?: ((sIdx * 2) % 7)
                                }
                                val takenByOthers = if (isFixedMode) {
                                    (0..3).filter { other -> other != sIdx }.mapNotNull { other ->
                                        val d = fixedOffDays[other] ?: -1
                                        if (d in 0..6) d else null
                                    }.toSet()
                                } else {
                                    emptySet()
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "$sName: ${if (chosenIdx in 0..6) WEEK_SHORT_NAMES[chosenIdx] else ui.unassigned}",
                                        fontSize = (12.5 * fontScale).sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.text
                                    )
                                    SlidingDropletSelectorRow(
                                        items = WEEK_SHORT_NAMES,
                                        selectedIndex = chosenIdx,
                                        onSelect = { dayIdx ->
                                            if (isFixedMode) {
                                                if (dayIdx !in takenByOthers) {
                                                    fixedOffDays[sIdx] = if (fixedOffDays[sIdx] == dayIdx) -1 else dayIdx
                                                    saveStoreSpaceData(currentStore.id)
                                                }
                                            } else {
                                                customOffDays[sIdx] = dayIdx
                                                saveStoreSpaceData(currentStore.id)
                                            }
                                        },
                                        palette = palette,
                                        glassOpacity = glassOpacity,
                                        fontScale = (fontScale * 0.88f).coerceAtLeast(0.78f),
                                        dropletStrength = dropletStrength,
                                        heightDp = 32,
                                        disabledIndices = takenByOthers
                                    )
                                }
                            }
                        }
                    }
                }

                val dayToEdit = editingSummary
                if (dayToEdit != null && isManager) {
                    val targetDateObj = LocalDate.parse(dayToEdit.dateStr)
                    FrostedGlassModal(
                        title = "${ui.modifyScheduleBtn} · ${dayToEdit.shortDay} (${dayToEdit.shortDate})",
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { editingSummary = null }
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            (0..3).forEach { sIdx ->
                                val sName = staffNames[sIdx]?.trim().takeUnless { it.isNullOrEmpty() } ?: "Staff $sIdx"
                                val curVal = shifts["${sIdx}_$targetDateObj"] ?: ""
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "$sName: ${curVal.ifBlank { ui.unassigned }}",
                                        fontSize = (12.5 * fontScale).sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.text
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        val quickShifts = listOf(
                                            "full day" to ui.shiftFull,
                                            "早班" to ui.shiftMorning,
                                            "晚班" to ui.shiftNight,
                                            "offday" to ui.shiftOff,
                                            "MC" to ui.shiftMc,
                                            "AL" to ui.shiftAl,
                                            "UL" to ui.shiftUl,
                                            "" to "-"
                                        )
                                        quickShifts.forEach { (codeVal, shortTxt) ->
                                            val isActive = curVal == codeVal
                                            GlassActionButton(
                                                text = shortTxt,
                                                palette = palette,
                                                glassOpacity = glassOpacity,
                                                fontScale = (fontScale * 0.85f).coerceAtLeast(0.78f),
                                                sheenStrength = dropletStrength,
                                                emphasized = isActive,
                                                compact = true,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                setShiftOnDate(sIdx, targetDateObj, codeVal)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (showUpdateDialog && availableUpdate != null) {
                    val info = availableUpdate!!
                    FrostedGlassModal(
                        title = info.versionName,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.checkUpdateBtn,
                        onDismiss = { showUpdateDialog = false },
                        onConfirm = { startInAppUpdate(info) },
                        dismissText = ui.confirmBtn,
                        onDismissAction = { showUpdateDialog = false }
                    ) {
                        Text(
                            info.notes.ifBlank { "${info.versionName} (${info.versionCode})" },
                            color = palette.text
                        )
                    }
                }

                if (showReleaseNotes) {
                    FrostedGlassModal(
                        title = ui.releaseNotesBtn,
                        palette = palette,
                        glassOpacity = glassOpacity,
                        fontScale = fontScale,
                        dropletStrength = dropletStrength,
                        confirmText = ui.confirmBtn,
                        onDismiss = { showReleaseNotes = false }
                    ) {
                        Text(
                            availableUpdate?.notes?.takeIf { it.isNotBlank() }
                                ?: "$LOCAL_VERSION_NAME ($LOCAL_VERSION_CODE)",
                            color = palette.text
                        )
                    }
                }
            }
        }
    }
}
