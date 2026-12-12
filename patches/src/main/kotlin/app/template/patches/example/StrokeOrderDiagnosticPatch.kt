    }
}

@Suppress("unused")
val plecoStrokeOrderDiagnosticPatch = patch(
    name = "Pleco — Stroke Order diagnostics",
    description = "Read-only diagnostics for the bundled Stroke Order module and engine references.",
) {
    compatibleWith(PLECO_32101_COMPATIBILITY)

    execute {
        val entries = listApkEntries(MODULE_PREFIX).toSet()
        val manifestEntryPresent = MANIFEST_PATH in entries
        val databaseEntryPresent = DATABASE_PATH in entries

        val manifestFile = if (manifestEntryPresent) {
            resourceFile(MANIFEST_PATH, false).takeIf { it.exists() }
        } else {
            null
        }
        val databaseFile = if (databaseEntryPresent) {
            resourceFile(DATABASE_PATH, false).takeIf { it.exists() }
        } else {
            null
        }

        val manifestText = manifestFile?.readText(StandardCharsets.UTF_8).orEmpty()
        val databaseBytes = databaseFile?.readBytes() ?: ByteArray(0)
        val databaseHash = if (databaseBytes.isNotEmpty()) sha256(databaseBytes) else "unavailable"
        val databaseHeader = if (databaseBytes.isNotEmpty()) printableHeader(databaseBytes) else "unavailable"

        val engineLibraries = listApkEntries("lib/")
            .filter { it.substringAfterLast('/') == ENGINE_LIBRARY_NAME }
            .sorted()

        val featureClasses = classDefByStrings("PlecoEngineFeatureStroke")
        val demoClasses = classDefByStrings("Stroke Order Demo")
        val rendererClasses = classDefByStrings("StrokeOrderBox")

        val featureDetails = classDetails(featureClasses)
        val demoDetails = classDetails(demoClasses, maxMethods = 20)
        val rendererDetails = classDetails(rendererClasses, maxMethods = 20)

        val manifestHasExpectedId = manifestText.contains("id=\"$MODULE_ID\"")
        val manifestHasStrokeOrderName = manifestText.contains("Stroke Order Diagrams", ignoreCase = true)
        val manifestMentions28k = manifestText.contains("28,000")
        val hashMatchesUploadedApk = databaseHash.equals(UPLOADED_APK_DATABASE_SHA256, ignoreCase = true)

        val report = buildString {
            appendLine("PLECO STROKE ORDER DIAGNOSTICS")
            appendLine("Read-only inspection. No APK code, data, or entitlement state was changed.")
            appendLine("Target compatibility: com.pleco.chinesesystem / 3.2.101")
            appendLine()

            appendLine("[MODULE ARCHIVE ENTRIES]")
            appendLine("Module directory entries: ${entries.size}")
            appendLine("Manifest entry present: $manifestEntryPresent")
            appendLine("Database entry present: $databaseEntryPresent")
            entries.sorted().forEach { appendLine("  $it") }
            appendLine()

            appendLine("[MANIFEST]")
            appendLine("Manifest staged/readable: ${manifestFile != null}")
            appendLine("Expected module id present: $manifestHasExpectedId")
            appendLine("Stroke Order name present: $manifestHasStrokeOrderName")
            appendLine("Manifest advertises ~28,000 characters: $manifestMentions28k")
            appendLine(manifestText.take(2500).ifBlank { "Manifest content unavailable." })
            appendLine()

            appendLine("[DATABASE]")
            appendLine("Database staged/readable: ${databaseFile != null}")
            appendLine("Database bytes: ${databaseBytes.size}")
            appendLine("Database header: $databaseHeader")
            appendLine("Database SHA-256: $databaseHash")
            appendLine("Matches uploaded APK baseline: $hashMatchesUploadedApk")
            appendLine("Note: matching the APK hash identifies the same payload; it does not validate each database record.")
            appendLine()

            appendLine("[NATIVE ENGINE LIBRARIES]")
            if (engineLibraries.isEmpty()) appendLine("No libplecoengine.so entry found.")
            engineLibraries.forEach { appendLine(it) }
            appendLine()

            appendLine("[DEX: PlecoEngineFeatureStroke]")
            appendLine("Matching classes: ${featureClasses.size}")
            appendLine(featureDetails.take(7000))
            appendLine()

            appendLine("[DEX: Stroke Order Demo UI STRING]")
            appendLine("Matching classes: ${demoClasses.size}")
            appendLine(demoDetails.take(3500))
            appendLine()

            appendLine("[DEX: StrokeOrderBox RENDERER STRING]")
            appendLine("Matching classes: ${rendererClasses.size}")
            appendLine(rendererDetails.take(3500))
            appendLine()

            appendLine("[INTERPRETATION]")
            appendLine("- The manifest describes the module; it does not prove the database has every advertised record.")
            appendLine("- The database size and hash identify the bundled payload; they do not decode or count its records.")
            appendLine("- DEX string hits identify classes containing those strings; they do not prove runtime entitlement status.")
            appendLine("- Native library presence does not prove which feature-state result the engine returns at runtime.")
            appendLine("- This diagnostic does not change purchase, licensing, module registration, or feature flags.")
        }

        // Intentional stop: Morphe surfaces PatchException text. Run this patch
        // by itself and copy the complete diagnostic message from the failure.
        throw PatchException(report)
    }
}

