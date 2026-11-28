package nl.rhaydus.buildlogic

import org.gradle.api.file.RegularFileProperty

/**
 * Configuration for the `rhaydus.doc-budgets` gate ([DocBudgetsConventionPlugin]).
 *
 * - [configFile] is the project config whose `docGuard` object both the gate and the `doc-guard.sh` hook
 *   read. Defaults to `.claude/rhaydus.json` under the project directory; a missing file or key makes the
 *   gate a no-op.
 */
abstract class DocBudgetsExtension {
    abstract val configFile: RegularFileProperty
}
